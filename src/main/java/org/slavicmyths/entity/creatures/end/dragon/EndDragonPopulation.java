package org.slavicmyths.entity.creatures.end.dragon;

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
import org.slavicmyths.world.dimensions.end.DragonMotherIslandPlan;
import org.slavicmyths.worldgen.ManualStructureRecords;

/** Persistent one-time resident posts; no forced chunk loading and no endless population respawn. */
public final class EndDragonPopulation extends SavedData {
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("slavicmyths","dragon_mother_island");
    public record Post(int id,int x,int y,int z,EndDragonProfile profile){}
    public static final List<Post> POSTS=List.of(
        new Post(0,-20,1,-18,EndDragonProfile.YOUNG),new Post(1,-20,1,18,EndDragonProfile.YOUNG),
        new Post(2,20,1,-18,EndDragonProfile.YOUNG),new Post(3,20,1,18,EndDragonProfile.YOUNG),
        new Post(4,-43,19,0,EndDragonProfile.YOUNG),new Post(5,43,19,0,EndDragonProfile.YOUNG),
        new Post(6,-48,-17,-10,EndDragonProfile.YOUNG),new Post(7,-58,-17,-11,EndDragonProfile.YOUNG),
        new Post(8,-11,1,8,EndDragonProfile.JUVENILE),new Post(9,11,1,-7,EndDragonProfile.JUVENILE),
        new Post(10,-36,1,-12,EndDragonProfile.JUVENILE),new Post(11,-108,10,-32,EndDragonProfile.JUVENILE),
        new Post(12,107,42,33,EndDragonProfile.JUVENILE),new Post(13,0,1,0,EndDragonProfile.ADULT),
        new Post(14,-49,-1,104,EndDragonProfile.ADULT),new Post(15,31,20,-107,EndDragonProfile.ADULT));
    private final Map<Long,Long> spawned=new HashMap<>();
    private static EndDragonPopulation get(ServerLevel w){return w.getDataStorage().computeIfAbsent(
        new SavedData.Factory<>(EndDragonPopulation::new,(tag,registries)->load(tag)),"slavicmyths_dragon_family");}
    private static EndDragonPopulation load(CompoundTag tag){
        var data=new EndDragonPopulation();for(var raw:tag.getList("Sites",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)raw;data.spawned.put(row.getLong("Origin"),row.getLong("Posts"));
        }return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        var list=new ListTag();for(var e:spawned.entrySet()){var row=new CompoundTag();row.putLong("Origin",e.getKey());row.putLong("Posts",e.getValue());list.add(row);}
        tag.put("Sites",list);return tag;
    }
    /** Same bounded physical placement used by the resident spawner and the native test.
     * Returns an unadded, configured mob, or null. No generation/forced chunk loads. */
    public static EndFamilyDragon createResident(ServerLevel w,BlockPos origin,Post post){
        var at=origin.offset(post.x(),post.y(),post.z());if(!w.hasChunkAt(at))return null;
        var mob=EndDragonContent.TYPE.get().create(w);if(mob==null)return null;
        // Seeded decoration may occupy the exact post; search nearby supported cells and four yaws.
        for(int i=0;i<=25;i++){
            int dx=i==0?0:((i-1)%5-2)*2,dz=i==0?0:((i-1)/5-2)*2;
            for(int dy:new int[]{0,1,-1,2,-2}){
                var spot=at.offset(dx,dy,dz);if(!w.hasChunkAt(spot))continue;
                mob.configure(post.profile(),spot);
                for(float yaw:new float[]{0,90,180,270}){
                    mob.moveTo(spot.getX()+.5,spot.getY(),spot.getZ()+.5,yaw,0);
                    if(mob.spawnSpaceClear(w))return mob;
                }
            }
        }
        mob.discard();return null;
    }
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||w.getGameTime()%40!=0||
           (!w.dimension().equals(Level.END)&&!w.dimension().equals(Level.OVERWORLD))||
           w.getDifficulty()==Difficulty.PEACEFUL||!w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))return;
        var structure=w.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ID);if(structure==null)return;
        var data=get(w);var origins=new HashSet<BlockPos>();
        for(var p:w.players()){
            if(p.isSpectator()||!p.isAlive())continue;
            int cx=p.blockPosition().getX()>>4,cz=p.blockPosition().getZ()>>4;
            var bounds=new BoundingBox(p.blockPosition().getX()-64,w.getMinBuildHeight(),p.blockPosition().getZ()-64,
                p.blockPosition().getX()+64,w.getMaxBuildHeight()-1,p.blockPosition().getZ()+64);
            var manual=new HashSet<Long>();
            for(var record:ManualStructureRecords.get(w).overlapping(bounds)){
                if(!record.family().equals("site/dragon_mother_island")&&!record.family().equals("construction"))continue;
                var box=record.bounds();int x=(box.minX()+box.maxX())/2,z=(box.minZ()+box.maxZ())/2;
                manual.add(ChunkPos.asLong(x>>4,z>>4));
                if(record.family().equals("site/dragon_mother_island"))origins.add(new BlockPos(x,box.minY()-DragonMotherIslandPlan.BOTTOM,z));
            }
            if(!w.dimension().equals(Level.END))continue;
            for(int x=cx-3;x<=cx+3;x++)for(int z=cz-3;z<=cz+3;z++){
                var chunk=w.getChunkSource().getChunkNow(x,z);if(chunk==null)continue;
                var refs=chunk.getAllReferences().get(structure);if(refs==null)continue;
                for(long ref:refs){
                    if(manual.contains(ref))continue;
                    var owner=new ChunkPos(ref);var center=w.getChunkSource().getChunkNow(owner.x,owner.z);
                    if(center!=null){var start=center.getStartForStructure(structure);if(start==null||!start.isValid())continue;}
                    origins.add(new BlockPos(owner.getMiddleBlockX(),DragonMotherIslandPlan.FLOOR_Y,owner.getMiddleBlockZ()));
                }
            }
        }
        int budget=4;
        for(var origin:origins){
            long key=origin.asLong(),mask=data.spawned.getOrDefault(key,0L);
            long motherBit=1L<<16;
            if((mask&motherBit)==0){
                var at=origin.offset(DragonMotherIslandPlan.ARENA_X+24,DragonMotherIslandPlan.ARENA_Y+1,DragonMotherIslandPlan.ARENA_Z);
                if(w.hasChunkAt(at)&&w.players().stream().anyMatch(p->!p.isSpectator()&&p.isAlive()&&p.distanceToSqr(at.getX()+.5,at.getY(),at.getZ()+.5)<56*56)){
                    var existing=w.getEntitiesOfClass(org.slavicmyths.entity.boss.end.dragonmother.MotherDragon.class,new net.minecraft.world.phys.AABB(at).inflate(85),
                        e->e.getPersistentData().getLong("MotherIsland")==key);
                    boolean placed=!existing.isEmpty();
                    if(!placed){
                        var mother=org.slavicmyths.entity.boss.end.dragonmother.MotherDragonContent.TYPE.get().create(w);
                        if(mother!=null){
                            mother.moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,0,0);mother.setHome(at);
                            mother.getPersistentData().putLong("MotherIsland",key);
                            if(w.noCollision(mother)&&w.getBlockState(at.below()).isFaceSturdy(w,at.below(),net.minecraft.core.Direction.UP))placed=w.addFreshEntity(mother);
                            if(!placed)mother.discard();
                        }
                    }
                    if(placed){mask|=motherBit;data.spawned.put(key,mask);data.setDirty();}
                }
            }
            for(var post:POSTS){
                long bit=1L<<post.id();if((mask&bit)!=0)continue;
                var at=origin.offset(post.x(),post.y(),post.z());if(!w.hasChunkAt(at))continue;
                boolean near=false;for(var p:w.players())if(!p.isSpectator()&&p.isAlive()&&p.distanceToSqr(at.getX()+.5,at.getY(),at.getZ()+.5)<56*56){near=true;break;}
                if(!near)continue;
                String identity=Long.toUnsignedString(key)+":"+post.id();
                var existing=w.getEntitiesOfClass(EndFamilyDragon.class,new net.minecraft.world.phys.AABB(at).inflate(post.profile().radius()+24),
                    g->identity.equals(g.getPersistentData().getString("DragonPost")));
                if(!existing.isEmpty()){mask|=bit;data.spawned.put(key,mask);data.setDirty();continue;}
                var mob=createResident(w,origin,post);
                if(mob==null)continue;
                mob.getPersistentData().putString("DragonPost",identity);
                if(w.addFreshEntity(mob)){mask|=bit;data.spawned.put(key,mask);data.setDirty();if(--budget==0)return;}
            }
        }
    }
}
