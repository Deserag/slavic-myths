package org.slavicmyths.entity.boss.nether.navya;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.navya.NavyaContent.Kind;
import org.slavicmyths.entity.boss.nether.navya.NavyaMob.Action;

/** Per-instance authoritative cooldowns and ordered attack/navigation policy. */
final class NavyaCombatSchedule {
    private final NavyaMob owner;
    private int recovery,rootsCooldown,shotCooldown,dashCooldown,throwCooldown,summonCooldown;
    NavyaCombatSchedule(NavyaMob owner){this.owner=owner;}
    void tick(){
        if(recovery>0) recovery--;if(rootsCooldown>0)rootsCooldown--;if(shotCooldown>0)shotCooldown--;if(dashCooldown>0)dashCooldown--;if(throwCooldown>0)throwCooldown--;if(summonCooldown>0)summonCooldown--;
    }
    void complete(){recovery=owner.kind==Kind.GUARDIAN?(owner.secondPhase()?14:20):26;}
    void afterLoad(){recovery=Math.max(recovery,30);}
    void write(CompoundTag tag){
        tag.putIntArray("NavyaCooldowns",new int[]{recovery,rootsCooldown,shotCooldown,dashCooldown,throwCooldown,summonCooldown});
    }
    void read(CompoundTag tag){
        int[] cooldowns=tag.getIntArray("NavyaCooldowns");if(cooldowns.length==6){recovery=clamp(cooldowns[0]);rootsCooldown=clamp(cooldowns[1]);shotCooldown=clamp(cooldowns[2]);dashCooldown=clamp(cooldowns[3]);throwCooldown=clamp(cooldowns[4]);summonCooldown=clamp(cooldowns[5]);}
    }
    private static int clamp(int value){return Math.max(0,Math.min(1200,value));}
    void chooseOrPursue(LivingEntity target,double distance){
            if(recovery>0 || !owner.hasLineOfSight(target)) {owner.getNavigation().moveTo(target,.9);return;}
            if(owner.kind==Kind.GUARDIAN && throwCooldown==0 && (distance>7||target.getY()>owner.getY()+3) && distance<36) {owner.begin(Action.THROW);throwCooldown=owner.secondPhase()?140:180;return;}
            if(owner.kind==Kind.GUARDIAN && summonCooldown==0 && owner.summonState().size()<2 && distance<16) {owner.begin(Action.SUMMON);summonCooldown=500;return;}
            if((owner.kind==Kind.GUARDIAN || owner.kind==Kind.ROOTLING) && rootsCooldown==0 && distance<16) {owner.begin(Action.ROOTS);rootsCooldown=owner.kind==Kind.GUARDIAN?(owner.secondPhase()?120:150):180;return;}
            if((owner.kind==Kind.NAVKA || owner.kind==Kind.CRAWLER) && shotCooldown==0 && distance>4 && distance<26) {owner.begin(Action.SHOT);shotCooldown=owner.kind==Kind.NAVKA?70:110;return;}
            if(owner.kind==Kind.CRAWLER && dashCooldown==0 && distance>4 && distance<10) {owner.begin(Action.DASH);dashCooldown=160;return;}
            if(distance<(owner.kind==Kind.GUARDIAN?6:owner.kind==Kind.CRAWLER?3.2:2.8)) {owner.begin(Action.MELEE);return;}
            if(owner.flying())owner.getMoveControl().setWantedPosition(target.getX(),target.getY()+2,target.getZ(),.8);
            else owner.getNavigation().moveTo(target,1);
    }
}
