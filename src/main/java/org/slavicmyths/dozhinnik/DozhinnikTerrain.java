package org.slavicmyths.dozhinnik;

import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;
import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikRoot;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

/** Durable, per-dimension lease ledger. Only vacant air cells may be changed.
 * No forced chunks, no drops, no replacement of pre-existing terrain or fluids. */
@EventBusSubscriber(modid="slavicmyths")
public final class DozhinnikTerrain extends SavedData {
 private record Lease(UUID boss,BlockPos pos,Material material,int original,long expires){}
 private final Map<BlockPos,Lease> leases=new LinkedHashMap<>();
 public static DozhinnikTerrain get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(DozhinnikTerrain::new,(n,r)->{var d=new DozhinnikTerrain();d.load(n);return d;}),"slavicmyths_dozhinnik_terrain");}
 private static int original(BlockState s){return s.is(Blocks.AIR)?0:s.is(Blocks.CAVE_AIR)?1:s.is(Blocks.VOID_AIR)?2:-1;}
 private static BlockState restore(int kind){return (kind==1?Blocks.CAVE_AIR:kind==2?Blocks.VOID_AIR:Blocks.AIR).defaultBlockState();}
 private int count(UUID owner){int n=0;for(Lease l:leases.values())if(l.boss.equals(owner))n++;return n;}
 public static BlockPos ground(ServerLevel w,double x,double z,double yHint,int scan){
  BlockPos start=BlockPos.containing(x,Math.min(w.getMaxBuildHeight()-2,yHint),z);
  for(int d=0;d<=scan;d++){BlockPos p=start.below(d);if(p.getY()<=w.getMinBuildHeight()||!w.hasChunkAt(p))return null;
   BlockState s=w.getBlockState(p),below=w.getBlockState(p.below());
   // A crop is never replaced. Permit a temporary column in the air immediately above
   // a crop on farmland, so the ritual field remains a usable combat arena.
   boolean cropSupport=below.getBlock() instanceof net.minecraft.world.level.block.CropBlock&&w.getBlockState(p.below(2)).is(Blocks.FARMLAND);
   if(original(s)>=0&&(below.isFaceSturdy(w,p.below(),Direction.UP)||cropSupport)&&!DozhinnikContent.temporary(below.getBlock())&&w.getBlockEntity(p.below())==null&&below.getFluidState().isEmpty())return p;
  }return null;
 }
 public boolean place(ServerLevel w,DozhinnikBoss boss,BlockPos p,Material type){
  if(p==null||p.getY()<=w.getMinBuildHeight()||p.getY()>=w.getMaxBuildHeight()||!w.hasChunkAt(p)||!w.getWorldBorder().isWithinBounds(p)||leases.containsKey(p))return false;
  if(!capacity(count(boss.getUUID()),leases.size())||p.distToCenterSqr(boss.arenaCenter().x,boss.arenaCenter().y,boss.arenaCenter().z)>ARENA_RANGE*ARENA_RANGE)return false;
  int old=original(w.getBlockState(p));if(old<0||w.getBlockEntity(p)!=null)return false;
  // Never occupy a living entity's collision box with a solid summoned block.
  if(type!=Material.VINE&&!w.getEntitiesOfClass(LivingEntity.class,new AABB(p).inflate(.12),LivingEntity::isAlive).isEmpty())return false;
  // Avoid direct contact with mechanisms and fluid. Crops may remain underneath a temporary column; no edits to adjacent cells.
  for(Direction d:Direction.values()){BlockPos q=p.relative(d);if(!w.hasChunkAt(q)||w.getBlockEntity(q)!=null||!w.getFluidState(q).isEmpty())return false;}
  Lease l=new Lease(boss.getUUID(),p.immutable(),type,old,w.getGameTime()+lifetime(type));leases.put(l.pos,l);setDirty();
  if(!w.setBlock(p,DozhinnikContent.block(type).defaultBlockState(),2)){leases.remove(p);setDirty();return false;}
  w.sendParticles(ParticleTypes.POOF,p.getX()+.5,p.getY()+.5,p.getZ()+.5,3,.3,.3,.3,.02);return true;
 }
 public void end(ServerLevel w,UUID boss){
  for(var entry:leases.entrySet())if(entry.getValue().boss.equals(boss)){Lease l=entry.getValue();entry.setValue(new Lease(l.boss,l.pos,l.material,l.original,0));setDirty();}
  process(w,false);
 }
 private void process(ServerLevel w,boolean contacts){
  long now=w.getGameTime();var touched=new HashSet<UUID>();
  for(var it=leases.values().iterator();it.hasNext();){Lease l=it.next();if(!w.hasChunkAt(l.pos))continue;
   BlockState state=w.getBlockState(l.pos);
   if(!state.is(DozhinnikContent.block(l.material))){it.remove();setDirty();continue;}
   if(expires(now,l.expires,false)){if(w.setBlock(l.pos,restore(l.original),2)){it.remove();setDirty();}continue;}
   if(contacts&&l.material==Material.VINE&&w.getEntity(l.boss) instanceof DozhinnikBoss boss&&boss.isAlive()&&boss.active()){
    for(Player p:w.getEntitiesOfClass(Player.class,new AABB(l.pos).inflate(.10),q->boss.eligible(q)&&CombatTargeting.canAttack(boss,q,CombatTargeting.Context.CONTROL))){
     if(touched.add(p.getUUID()))DozhinnikRoot.apply(boss,p,boss.form()==1?40:60);
    }
   }
  }
 }
 @SubscribeEvent public static void tick(LevelTickEvent.Post e){if(e.getLevel() instanceof ServerLevel w&&w.getGameTime()%5==0)get(w).process(w,true);}
 private void load(CompoundTag n){for(Tag raw:n.getList("Leases",10)){if(leases.size()>=MAX_WORLD_BLOCKS)break;CompoundTag t=(CompoundTag)raw;if(!t.hasUUID("Boss"))continue;int m=t.getInt("Material");if(m<0||m>=Material.values().length)continue;BlockPos p=BlockPos.of(t.getLong("Pos"));leases.put(p,new Lease(t.getUUID("Boss"),p,Material.values()[m],Math.clamp(t.getInt("Original"),0,2),t.getLong("Expires")));}}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){ListTag list=new ListTag();for(Lease l:leases.values()){CompoundTag t=new CompoundTag();t.putUUID("Boss",l.boss);t.putLong("Pos",l.pos.asLong());t.putInt("Material",l.material.ordinal());t.putInt("Original",l.original);t.putLong("Expires",l.expires);list.add(t);}n.put("Leases",list);return n;}
}
