package org.slavicmyths.maslenitsa;

import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Event-discovered, saved effigy rituals; no scanning chunks/world. */
@EventBusSubscriber(modid="slavicmyths")
public final class MaslenitsaRitual extends SavedData{
 private static final int LIMIT=128,BURN=600;
 // relative to the foot log: logs at foot and arms, four hay blocks, carved pumpkin.
 private static final int[][] SHAPE={{0,0,0},{-1,1,1},{0,1,1},{1,1,1},{-1,2,0},{0,2,1},{1,2,0},{0,3,2}};
 private static final class Job{
  final BlockPos foot;final boolean z;int burn=-1;final UUID id;
  Job(BlockPos foot,boolean z,UUID id){this.foot=foot.immutable();this.z=z;this.id=id;}
 }
 private final Map<BlockPos,Job> jobs=new LinkedHashMap<>();
 private static MaslenitsaRitual get(ServerLevel w){return w.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MaslenitsaRitual::new,(n,r)->{var d=new MaslenitsaRitual();d.load(n);return d;}),"slavicmyths_maslenitsa_ritual");}
 private static BlockPos at(Job j,int[] cell){return j.z?j.foot.offset(0,cell[1],cell[0]):j.foot.offset(cell[0],cell[1],0);}
 private static boolean matches(BlockState s,int kind){return switch(kind){case 0->s.is(BlockTags.LOGS_THAT_BURN);case 1->s.is(Blocks.HAY_BLOCK);default->s.is(Blocks.CARVED_PUMPKIN);};}
 private static boolean fire(BlockState s){return s.is(Blocks.FIRE)||s.is(Blocks.SOUL_FIRE);}
 private static boolean loaded(ServerLevel w,Job j){
  for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(!w.hasChunkAt(j.foot.offset(x,0,z)))return false;return true;
 }
 private static boolean intact(ServerLevel w,Job j){for(int[] c:SHAPE)if(!matches(w.getBlockState(at(j,c)),c[2]))return false;return true;}
 private static boolean ignition(ServerLevel w,Job j){
  var below=w.getBlockState(j.foot.below());if(below.getBlock() instanceof CampfireBlock&&below.getValue(CampfireBlock.LIT))return true;
  for(int[] c:SHAPE){BlockPos p=at(j,c);if(fire(w.getBlockState(p)))return true;for(Direction d:Direction.values()){BlockPos q=p.relative(d);if(fire(w.getBlockState(q))||w.getFluidState(q).is(FluidTags.LAVA))return true;}}return false;
 }
 private static boolean usableSpace(ServerLevel w,Job j){
  if(j.foot.getY()+8>=w.getMaxBuildHeight())return false;
  Set<BlockPos> effigy=new HashSet<>();for(int[] c:SHAPE)effigy.add(at(j,c));
  for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)for(int y=0;y<7;y++){
   BlockPos p=j.foot.offset(x,y,z);if(effigy.contains(p))continue;
   BlockState s=w.getBlockState(p);if(!s.getCollisionShape(w,p).isEmpty()||!w.getFluidState(p).isEmpty())return false;
  }
  return w.getEntitiesOfClass(MaslenitsaBoss.class,new AABB(j.foot).inflate(48),MaslenitsaBoss::isAlive).isEmpty();
 }
 private void discover(ServerLevel w,BlockPos changed){
  // Candidate foot positions only from the eight pattern cells, two rotations.
  for(boolean z:new boolean[]{false,true})for(int[] c:SHAPE){
   BlockPos foot=z?changed.offset(0,-c[1],-c[0]):changed.offset(-c[0],-c[1],0);
   if(jobs.containsKey(foot)||jobs.size()>=LIMIT)continue;
   Job j=new Job(foot,z,UUID.randomUUID());
   if(loaded(w,j)&&intact(w,j)){jobs.put(foot.immutable(),j);setDirty();}
  }
 }
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void placed(BlockEvent.EntityPlaceEvent e){if(e.getLevel() instanceof ServerLevel w&&!e.isCanceled()){get(w).discover(w,e.getPos());if(w.getBlockState(e.getPos()).getBlock() instanceof CampfireBlock)get(w).discover(w,e.getPos().above());}}
 @SubscribeEvent public static void interact(PlayerInteractEvent.RightClickBlock e){if(e.getLevel() instanceof ServerLevel w){var data=get(w);data.discover(w,e.getPos());data.discover(w,e.getPos().relative(e.getFace()));data.discover(w,e.getPos().above());}}
 @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST) public static void broken(BlockEvent.BreakEvent e){
  if(e.getLevel() instanceof ServerLevel w&&!e.isCanceled()){
   var data=get(w);if(data.jobs.values().removeIf(j->Arrays.stream(SHAPE).anyMatch(c->at(j,c).equals(e.getPos()))))data.setDirty();
  }
 }
 @SubscribeEvent public static void tick(LevelTickEvent.Post e){if(e.getLevel() instanceof ServerLevel w&&w.getGameTime()%5==0)get(w).process(w);}
 private void process(ServerLevel w){
  for(Iterator<Job> it=jobs.values().iterator();it.hasNext();){
   Job j=it.next();if(!loaded(w,j))continue;
   if(w.getEntity(j.id)!=null){it.remove();setDirty();continue;}
   if(j.burn<0){
    if(!intact(w,j)&&!ignition(w,j)){it.remove();setDirty();continue;}
    if(!ignition(w,j)||!usableSpace(w,j))continue;
    j.burn=0;setDirty();
    w.playSound(null,j.foot,SoundEvents.FIRECHARGE_USE,SoundSource.BLOCKS,1,.65F);
   }
   // Natural fire may consume a member; manual break cancels via BreakEvent.
   boolean valid=true;for(int[] c:SHAPE){BlockState s=w.getBlockState(at(j,c));if(!matches(s,c[2])&&!s.isAir()&&!fire(s)){valid=false;break;}}
   if(!valid){it.remove();setDirty();continue;}
   j.burn=Math.min(BURN,j.burn+5);setDirty();
   if(j.burn%10==0)for(int[] c:SHAPE){
    BlockPos p=at(j,c);if(!w.getBlockState(p).isAir()){
     w.sendParticles(ParticleTypes.FLAME,p.getX()+.5,p.getY()+.5,p.getZ()+.5,3,.42,.48,.42,.025);
     w.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,p.getX()+.5,p.getY()+.8,p.getZ()+.5,2,.34,.25,.34,.025);
    }
   }
   // Consume in vertical order. Reserve the foot until commit, so there is no repeat summon from the empty site.
   if(j.burn>=200&&j.burn<BURN&&j.burn%45==0){
    int step=(j.burn-225)/45+1;if(step>=1&&step<SHAPE.length){BlockPos p=at(j,SHAPE[step]);if(matches(w.getBlockState(p),SHAPE[step][2]))w.setBlock(p,Blocks.AIR.defaultBlockState(),3);}
   }
   if(j.burn<BURN)continue;
   if(!usableSpace(w,j)){j.burn=BURN;continue;}
   var boss=MaslenitsaContent.BOSS.get().create(w);
   if(boss==null){j.burn=BURN;continue;}
   // Clear only the recognized blocks; restore remaining members if insertion fails.
   Map<BlockPos,BlockState> removed=new LinkedHashMap<>();
   for(int[] c:SHAPE){BlockPos p=at(j,c);BlockState state=w.getBlockState(p);if(matches(state,c[2])||fire(state)){removed.put(p,state);w.setBlock(p,Blocks.AIR.defaultBlockState(),3);}}
   boss.setUUID(j.id);boss.moveTo(j.foot.getX()+.5,j.foot.getY(),j.foot.getZ()+.5,j.z?90:0,0);
   if(!w.noCollision(boss)||!w.addFreshEntity(boss)){for(var entry:removed.entrySet())if(w.getBlockState(entry.getKey()).isAir())w.setBlock(entry.getKey(),entry.getValue(),3);j.burn=BURN;setDirty();continue;}
   {w.sendParticles(ParticleTypes.ASH,boss.getX(),boss.getY()+3,boss.getZ(),90,1.3,2.4,1.3,.04);w.playSound(null,j.foot,SoundEvents.FIRECHARGE_USE,SoundSource.HOSTILE,2,.55F);}
   it.remove();setDirty();
  }
 }
 private void load(CompoundTag n){for(Tag raw:n.getList("Jobs",10)){if(jobs.size()>=LIMIT)break;CompoundTag t=(CompoundTag)raw;if(!t.hasUUID("Boss"))continue;Job j=new Job(BlockPos.of(t.getLong("Foot")),t.getBoolean("Z"),t.getUUID("Boss"));j.burn=Math.clamp(t.getInt("Burn"),-1,BURN);jobs.put(j.foot,j);}}
 @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider r){ListTag list=new ListTag();for(Job j:jobs.values()){CompoundTag t=new CompoundTag();t.putLong("Foot",j.foot.asLong());t.putBoolean("Z",j.z);t.putInt("Burn",j.burn);t.putUUID("Boss",j.id);list.add(t);}n.put("Jobs",list);return n;}
}
