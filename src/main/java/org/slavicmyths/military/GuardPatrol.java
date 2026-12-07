package org.slavicmyths.military;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.schedule.Activity;

/** Guard's native anchor, workstation grace and owned walking memory. */
final class GuardPatrol {
 private long path,patrol;
 private BlockPos anchor;
 private WalkTarget ownWalk;
 BlockPos anchor(){return anchor;}
 boolean canPath(long now){return now>=path;}
 boolean refresh(ServerLevel l,Villager v,long now){
  if(v.isTrading()||v.isBaby())return false;var data=v.getPersistentData();var job=v.getBrain().getMemory(MemoryModuleType.JOB_SITE);if(job.isPresent()&&job.get().dimension().equals(l.dimension())){anchor=job.get().pos();data.putLong("GuardAnchor",anchor.asLong());}
  if(anchor==null&&data.contains("GuardAnchor"))anchor=BlockPos.of(data.getLong("GuardAnchor"));if(anchor==null)return false;
  if(l.hasChunkAt(anchor)&&!l.getBlockState(anchor).is(Military.TABLE.get())){if(!data.contains("GuardLostSince"))data.putLong("GuardLostSince",now);if(now-data.getLong("GuardLostSince")>=Military.LOST_TABLE_GRACE){data.putBoolean("GuardAllowDemotion",true);v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.NONE));v.refreshBrain(l);GuardBehavior.cleanup(v);return false;}}else if(l.hasChunkAt(anchor))data.remove("GuardLostSince");
  return true;
 }
 void clearWalk(Villager v){if(v.getBrain().getMemory(MemoryModuleType.WALK_TARGET).orElse(null)==ownWalk)v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);}
 void walk(Villager v,BlockPos p,long now){path=now+40;var route=v.getNavigation().createPath(p,1);if(route==null||!route.canReach()||route.getEndNode()==null)return;ownWalk=new WalkTarget(new BlockPosTracker(route.getEndNode().asBlockPos()),.65F,0);v.getBrain().setMemory(MemoryModuleType.WALK_TARGET,ownWalk);}

 void patrol(Villager v,long now){
 if(v.isSleeping()||!v.getBrain().isActive(Activity.WORK)&&!v.getBrain().isActive(Activity.IDLE))return;if(v.blockPosition().distSqr(anchor)>32*32){if(now>=path)walk(v,anchor,now);}else if(now>=patrol&&!v.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)){patrol=now+300;var p=net.minecraft.world.entity.ai.util.DefaultRandomPos.getPos(v,12,3);if(p!=null&&p.distanceToSqr(anchor.getCenter())<=32*32)walk(v,BlockPos.containing(p),now);}
 }
}
