package org.slavicmyths.entity.boss.badlands.ai;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import org.slavicmyths.badlands.mine.MountainMineBlocks;
import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;

/** Mining behavior restricted to authored kingdom mineral faces. */
public final class MalachiteMineGoal extends Goal {
        private final MalachiteGuard guard;
        BlockPos ore,stand;int elapsed;long next;
        public MalachiteMineGoal(MalachiteGuard guard){this.guard=guard;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        private boolean permitted(ServerLevel w){return guard.getTarget()==null&&guard.getPersistentData().contains("SlavicMalachiteOrigin")
            &&w.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);}
        @Override public boolean canUse(){
            if(!(guard.level() instanceof ServerLevel w)||w.getGameTime()<next||!permitted(w))return false;
            next=w.getGameTime()+80;ore=null;stand=null;
            BlockPos o=BlockPos.of(guard.getPersistentData().getLong("SlavicMalachiteOrigin"));
            double best=12*12;
            // Only authored mineral faces in the two kingdom mines; never strip arbitrary player terrain.
            for(int cx:new int[]{50,132})for(int sign:new int[]{-1,1})for(int z=65;z<=75;z+=2)for(int y=2;y<=4;y++){
                BlockPos candidate=o.offset(cx+sign*11,y,z),feet=o.offset(cx+sign*10,1,z);
                double d=guard.distanceToSqr(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
                if(d>=best||!mineable(w,candidate)||!w.hasChunkAt(feet)||!org.slavicmyths.badlands.StructureBossSpawn.air(w,feet)
                    ||!org.slavicmyths.badlands.StructureBossSpawn.air(w,feet.above()))continue;
                best=d;ore=candidate;stand=feet;
            }
            return ore!=null;
        }
        @Override public void start(){elapsed=0;guard.getNavigation().moveTo(stand.getX()+.5,stand.getY(),stand.getZ()+.5,1.05);}
        @Override public boolean canContinueToUse(){return guard.level() instanceof ServerLevel w&&permitted(w)&&ore!=null&&elapsed<200&&mineable(w,ore);}
        @Override public void tick(){
            if(!(guard.level() instanceof ServerLevel w)||ore==null)return;
            elapsed++;
            if(guard.distanceToSqr(stand.getX()+.5,stand.getY(),stand.getZ()+.5)>1.5){
                if(elapsed%20==0)guard.getNavigation().moveTo(stand.getX()+.5,stand.getY(),stand.getZ()+.5,1.05);
                return;
            }
            guard.getNavigation().stop();guard.getLookControl().setLookAt(ore.getX()+.5,ore.getY()+.5,ore.getZ()+.5);
            if(elapsed%15==0)guard.swing(InteractionHand.MAIN_HAND);
            if(elapsed>=60&&mineable(w,ore)&&permitted(w)){
                w.destroyBlock(ore,true,guard);ore=null;next=w.getGameTime()+600;
            }
        }
        @Override public void stop(){guard.getNavigation().stop();ore=null;stand=null;}
        private boolean mineable(ServerLevel w,BlockPos p){
        if(!w.hasChunkAt(p))return false;
        var s=w.getBlockState(p);
        return s.is(MountainMineBlocks.get("malachite_ore"))||s.is(MountainMineBlocks.get("jasper_ore"))||s.is(MountainMineBlocks.get("agate_ore"));
    }
}
