package org.slavicmyths.netherboss;

import net.minecraft.world.level.biome.Biomes;

import net.minecraft.resources.ResourceKey;

import org.slavicmyths.world.biomes.NetherBiomeCatalog;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** Sparse, deterministic Nether encounters; only loaded terrain is inspected or modified. */
@net.neoforged.fml.common.EventBusSubscriber(modid="slavicmyths")
public final class NetherEncounterSpawns {
    private static final int REGION=512, ACTIVATE=112, MIN_DISTANCE=192;
    private record Definition(String key,String[] ids,Set<ResourceKey<Biome>> biomes) {}
    private static final Set<ResourceKey<Biome>> WILD_BIOMES = Set.of(
        Biomes.NETHER_WASTES, Biomes.SOUL_SAND_VALLEY, Biomes.CRIMSON_FOREST,
        Biomes.WARPED_FOREST, Biomes.BASALT_DELTAS,
        NetherBiomeCatalog.NAVYA_GROVE, NetherBiomeCatalog.BLACK_CINDER,
        NetherBiomeCatalog.LOST_HALLS, NetherBiomeCatalog.BURNING_ISLANDS);
    private static final List<Definition> WILDERNESS=List.of(
        new Definition("gneteya_tryaseya",new String[]{"slavicmyths:gneteya","slavicmyths:tryaseya"},WILD_BIOMES),
        new Definition("agneya_ledeya",new String[]{"slavicmyths:agneya","slavicmyths:ledeya"},WILD_BIOMES),
        new Definition("viy",new String[]{"slavicmyths:viy"},WILD_BIOMES),
        new Definition("neveya",new String[]{"slavicmyths:neveya"},WILD_BIOMES),
        new Definition("lomeya",new String[]{"slavicmyths:lomeya"},WILD_BIOMES));
    private static final List<Definition> POSAD_BOSSES=List.of(
        new Definition("bauk",new String[]{"slavicmyths:bauk"},Set.of(Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST, Biomes.NETHER_WASTES)),
        new Definition("cursed_mytar",new String[]{"slavicmyths:cursed_mytar"},Set.of(Biomes.NETHER_WASTES, Biomes.SOUL_SAND_VALLEY, Biomes.BASALT_DELTAS))
    );
    private static long hash(long seed,long x,long z,long salt){long n=seed^x*0x9E3779B97F4A7C15L^z*0xC2B2AE3D27D4EB4FL^salt;n^=n>>>30;n*=0xBF58476D1CE4E5B9L;n^=n>>>27;n*=0x94D049BB133111EBL;return n^(n>>>31);}
    private static boolean matchesBiome(ServerLevel w, BlockPos pos, Set<ResourceKey<Biome>> allowed) {
        return w.getBiome(pos).unwrapKey().map(allowed::contains).orElse(false);
    }
    private static BlockPos safe(ServerLevel w,BlockPos xz,Definition d){
        if(!w.hasChunkAt(xz))return null;
        for(int y=Math.min(112,w.getMaxBuildHeight()-10);y>=34;y--){
            BlockPos p=new BlockPos(xz.getX(),y,xz.getZ());
            if(!matchesBiome(w,p,d.biomes)||!w.getFluidState(p.below()).isEmpty()||!w.getBlockState(p.below()).isFaceSturdy(w,p.below(),Direction.UP))continue;
            boolean open=true;
            for(int dx=-2;dx<=2&&open;dx++)for(int dz=-2;dz<=2&&open;dz++)for(int dy=0;dy<6;dy++){
                BlockPos q=p.offset(dx,dy,dz);
                if(!w.hasChunkAt(q)||!w.getFluidState(q).isEmpty()||!w.getBlockState(q).getCollisionShape(w,q).isEmpty()){open=false;break;}
            }
            if(open)return p;
        }
        return null;
    }
    private static boolean supported(Definition d){for(String id:d.ids){ResourceLocation name=ResourceLocation.tryParse(id);if(name==null||!BuiltInRegistries.ENTITY_TYPE.containsKey(name))return false;}return true;}
    private static boolean spawn(ServerLevel w,Definition d,BlockPos at,NetherEncounterRecords records,NetherEncounterRecords.Encounter encounter){
        List<Entity> created=new ArrayList<>();
        for(int i=0;i<d.ids.length;i++){
            EntityType<?> type=BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(d.ids[i]));
            Entity entity=type.create(w);
            if(!(entity instanceof Mob)){created.forEach(Entity::discard);return false;}
            entity.moveTo(at.getX()+.5+i*3,at.getY(),at.getZ()+.5,0,0);
            if(!w.noCollision(entity)){created.forEach(Entity::discard);return false;}
            ((Mob)entity).setPersistenceRequired();
            entity.getPersistentData().putString("SlavicNetherEncounter",encounter.key);
            if(!w.addFreshEntity(entity)){created.forEach(Entity::discard);return false;}
            created.add(entity);
        }
        if(created.size()==2&&created.get(0) instanceof org.slavicmyths.entity.boss.sisters.SisterBoss a
            &&created.get(1) instanceof org.slavicmyths.entity.boss.sisters.SisterBoss b){
            UUID pair=UUID.nameUUIDFromBytes(encounter.key.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            a.link(pair,b.getUUID());b.link(pair,a.getUUID());
        }
        records.markSpawned(encounter);
        return true;
    }
    @SubscribeEvent public static void player(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player)||player.tickCount%80!=0)return;
        ServerLevel w=player.serverLevel();
        if(w.dimension()!=Level.NETHER||w.getDifficulty()==Difficulty.PEACEFUL||player.isSpectator())return;
        NetherEncounterRecords records=NetherEncounterRecords.get(w);
        for(var site:ManualStructureRecords.get(w).entries()){
            if(!site.family().equals("nether_posad")||site.arrival().distSqr(player.blockPosition())>2400D*2400D)continue;
            for(int index=0;index<POSAD_BOSSES.size();index++){
                Definition d=POSAD_BOSSES.get(index);
                if(!supported(d))continue;
                String key="posad:"+site.id()+":"+d.key;
                long seed=hash(w.getSeed(),site.id().getMostSignificantBits(),site.id().getLeastSignificantBits(),index);
                int radius=500+(int)Math.floorMod(seed,1501);
                double angle=Math.floorMod(seed>>>19,1000000)/1000000D*Math.PI*2D;
                BlockPos candidate=site.arrival().offset((int)(Math.cos(angle)*radius),0,(int)(Math.sin(angle)*radius));
                var encounter=records.reserve(key,d.key,candidate);
                if(encounter.spawned||player.blockPosition().distSqr(candidate)>256D*256D)continue;
                for(int attempt=0;attempt<64;attempt++){
                    long h=hash(seed,attempt,0,313);
                    BlockPos xz=candidate.offset((int)Math.floorMod(h,193)-96,0,(int)Math.floorMod(h>>>24,193)-96);
                    BlockPos location=safe(w,xz,d);
                    if(location==null||location.distSqr(player.blockPosition())>ACTIVATE*ACTIVATE||location.distSqr(player.blockPosition())<32*32)continue;
                    double fromCity=Math.sqrt(Math.pow(location.getX()-site.arrival().getX(),2)+Math.pow(location.getZ()-site.arrival().getZ(),2));
                    if(fromCity<500||fromCity>2000)continue;
                    boolean tooClose=false;
                    for(var other:records.encounters.values())if(other!=encounter&&other.anchor.distSqr(location)<500D*500D){tooClose=true;break;}
                    if(tooClose)continue;
                    records.relocate(encounter,location);
                    spawn(w,d,location,records,encounter);
                    break;
                }
            }
        }

        int rx=Math.floorDiv(player.getBlockX(),REGION),rz=Math.floorDiv(player.getBlockZ(),REGION);
        for(int x=rx-1;x<=rx+1;x++)for(int z=rz-1;z<=rz+1;z++){
            if(WILDERNESS.isEmpty())continue;
            long roll=hash(w.getSeed(),x,z,101);
            Definition d=WILDERNESS.get((int)Math.floorMod(roll>>>8,WILDERNESS.size()));
            if(!supported(d))continue;
            String key="wild512:"+x+":"+z;
            int cx=x*REGION+96+(int)Math.floorMod(roll>>>16,REGION-192);
            int cz=z*REGION+96+(int)Math.floorMod(roll>>>36,REGION-192);
            BlockPos candidate=new BlockPos(cx,64,cz);
            if(player.blockPosition().distSqr(candidate)>256*256)continue;
            var encounter=records.reserve(key,d.key,candidate);
            if(encounter.spawned)continue;
            if(player.blockPosition().distSqr(encounter.anchor)>256*256)continue;
            BlockPos location=null;
            for(int attempt=0;attempt<48;attempt++){
                long h=hash(roll,attempt,0,117);
                BlockPos xz=encounter.anchor.offset((int)Math.floorMod(h,193)-96,0,(int)Math.floorMod(h>>>24,193)-96);
                if(!w.hasChunkAt(xz))continue;
                BlockPos found=safe(w,xz,d);
                if(found==null||found.distSqr(player.blockPosition())>ACTIVATE*ACTIVATE||found.distSqr(player.blockPosition())<32*32)continue;
                boolean close=false;
                for(var other:records.encounters.values())if(other!=encounter&&other.spawned&&other.anchor.distSqr(found)<MIN_DISTANCE*MIN_DISTANCE){close=true;break;}
                if(!close){location=found;break;}
            }
            if(location!=null){records.relocate(encounter,location);spawn(w,d,location,records,encounter);}
        }
    }
    private NetherEncounterSpawns(){}
}
