package org.slavicmyths.entity.creatures.end.sirin;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.world.dimensions.end.SirinPalacePlan;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** Only completed palace sites, only loaded chunks. A saved bit per post prevents repopulation after death. */
public final class SirinGuardPopulation extends SavedData {
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","sirin_palace");
    private final Map<Long,Long> spawned=new HashMap<>();
    private static SirinGuardPopulation get(ServerLevel w){return w.getDataStorage().computeIfAbsent(
        new SavedData.Factory<>(SirinGuardPopulation::new,(tag,registries)->load(tag)),"slavicmyths_sirin_guards");}
    private static SirinGuardPopulation load(CompoundTag tag){
        var data=new SirinGuardPopulation();
        for(var raw:tag.getList("Sites",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;data.spawned.put(row.getLong("Origin"),row.getLong("Posts"));}
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        var list=new ListTag();for(var e:spawned.entrySet()){var row=new CompoundTag();row.putLong("Origin",e.getKey());row.putLong("Posts",e.getValue());list.add(row);}tag.put("Sites",list);return tag;
    }
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||
           (!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD))||
           w.getDifficulty()==Difficulty.PEACEFUL||!w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);if(structure==null)return;
        var data=get(w);
        var origins=new HashSet<BlockPos>();
        for(var p:w.players()){
            if(p.isSpectator()||!p.isAlive())continue;
            int cx=p.blockPosition().getX()>>4,cz=p.blockPosition().getZ()>>4;
            var bounds=new BoundingBox(p.blockPosition().getX()-56,w.getMinBuildHeight(),p.blockPosition().getZ()-56,
                p.blockPosition().getX()+56,w.getMaxBuildHeight()-1,p.blockPosition().getZ()+56);
            var manual=new HashSet<Long>();
            for(var record:ManualStructureRecords.get(w).overlapping(bounds)){
                if(!record.family().equals("site/sirin_palace")&&!record.family().equals("construction"))continue;
                var box=record.bounds();int x=(box.minX()+box.maxX())/2,z=(box.minZ()+box.maxZ())/2;
                manual.add(ChunkPos.asLong(x>>4,z>>4));
                if(record.family().equals("site/sirin_palace"))origins.add(new BlockPos(x,box.minY()-SirinPalacePlan.BOTTOM,z));
            }
            if(!w.dimension().equals(Level.END))continue;
            for(int x=cx-3;x<=cx+3;x++)for(int z=cz-3;z<=cz+3;z++){
                var chunk=w.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
                var refs=chunk.getAllReferences().get(structure);if(refs==null)continue;
                for(long ref:refs){
                    if(manual.contains(ref))continue;
                    var owner=new ChunkPos(ref);
                    var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                    if(center!=null){var start=center.getStartForStructure(structure);if(start==null||!start.isValid())continue;}
                    origins.add(new BlockPos(owner.getMiddleBlockX(),SirinPalacePlan.FLOOR_Y,owner.getMiddleBlockZ()));
                }
            }
        }
        int budget=8;
        for(var origin:origins){
            long key=origin.asLong(),mask=data.spawned.getOrDefault(key,0L);
            // Bit 56 is reserved for the single palace ruler; never respawn after defeat.
            long bossBit=1L<<56;
            var floor=origin.above(SirinPalacePlan.ARENA_Y+1);
            if((mask&bossBit)==0&&w.hasChunkAt(floor)){
                boolean nearby=false;for(var p:w.players())if(!p.isSpectator()&&p.isAlive()&&p.distanceToSqr(floor.getX()+.5,floor.getY(),floor.getZ()+.5)<48*48){nearby=true;break;}
                if(nearby){
                    var at=net.minecraft.world.phys.Vec3.atBottomCenterOf(floor).add(0,2.5,0);
                    var boss=org.slavicmyths.entity.boss.end.sirin.SirinContent.TYPE.get().create(w);
                    if(boss!=null){boss.moveTo(at.x,at.y,at.z,0,0);boss.bind(floor);
                        boolean existing=!w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.sirin.Sirin.class,new net.minecraft.world.phys.AABB(floor).inflate(29),b->b.arena().equals(floor)).isEmpty();
                        if(existing||w.noCollision(boss,boss.getBoundingBox())&&w.addFreshEntity(boss)){mask|=bossBit;data.spawned.put(key,mask);data.setDirty();}
                    }
                }
            }
            for(var post:SirinGuardPosts.POSTS){
                long bit=1L<<post.id();if((mask&bit)!=0)continue;
                var at=origin.offset(post.x(),post.y(),post.z());
                if(!w.hasChunkAt(at))continue;
                boolean near=false;for(var p:w.players())if(!p.isSpectator()&&p.isAlive()&&p.distanceToSqr(at.getX()+.5,at.getY(),at.getZ()+.5)<56*56){near=true;break;}
                if(!near)continue;
                var mob=SirinGuardContent.TYPE.get().create(w);if(mob==null)continue;
                boolean clear=false;
                for(int dy=0;dy<=3;dy++){
                    mob.moveTo(at.getX()+.5,at.getY()+dy,at.getZ()+.5,0,0);
                    if(w.noCollision(mob,mob.getBoundingBox())&&w.getFluidState(mob.blockPosition()).isEmpty()){clear=true;break;}
                }
                if(!clear)continue;
                // World save may lag a chunk save: detect a resident with the same stable post ID.
                String identity=Long.toUnsignedString(key)+":"+post.id();
                var existing=w.getEntitiesOfClass(SirinGuard.class,mob.getBoundingBox().inflate(26),
                    g->identity.equals(g.getPersistentData().getString("SirinPost")));
                if(!existing.isEmpty()){mask|=bit;data.spawned.put(key,mask);data.setDirty();continue;}
                mob.configure(post.profile(),mob.blockPosition());mob.getPersistentData().putString("SirinPost",identity);
                if(w.addFreshEntity(mob)){mask|=bit;data.spawned.put(key,mask);data.setDirty();if(--budget==0)return;}
            }
        }
    }
}
