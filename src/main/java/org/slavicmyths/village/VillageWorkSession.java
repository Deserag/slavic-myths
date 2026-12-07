package org.slavicmyths.village;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;

/** One transient work session owns only the exact WALK_TARGET it installed. */
final class VillageWorkSession {
    private long began,fishingSince;
    private WalkTarget ownedWalk;
    long began(){return began;}
    void start(Villager v,long now,BlockPos target,BlockPos approach,String task){
        began=now;fishingSince=-1;ownedWalk=null;
        if(!VillageWorkNavigation.close(v,target)||task.equals("FARM_APPROACH")){
            ownedWalk=new WalkTarget(new BlockPosTracker(approach==null?target:approach),.5F,0);
            v.getBrain().setMemory(MemoryModuleType.WALK_TARGET,ownedWalk);
        }
        v.getBrain().setMemory(MemoryModuleType.LOOK_TARGET,new BlockPosTracker(target));
    }
    boolean fishingReady(Villager v,long now){
        if(fishingSince<0){fishingSince=now;v.playSound(net.minecraft.sounds.SoundEvents.FISHING_BOBBER_SPLASH,.5F,1);}
        return now-fishingSince>=100;
    }
    void release(Villager v){
        var walk=v.getBrain().getMemory(MemoryModuleType.WALK_TARGET);
        if(walk.isPresent()&&walk.get()==ownedWalk){v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);v.getNavigation().stop();}
    }
}
