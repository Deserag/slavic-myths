package org.slavicmyths.entity.boss.bogatyr.core;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.bogatyr.BogatyrLedger;
import org.slavicmyths.bogatyr.BogatyrRules;
import org.slavicmyths.bogatyr.BogatyrRules.State;

/** Native retreat/recovery and authoritative refuge position. Public recovery budget remains on Ilya. */
final class IlyaRecovery {
    private final IlyaEntity hero;
    private Vec3 refuge;
    IlyaRecovery(IlyaEntity hero){this.hero=hero;}
    void startRetreat(IdolishcheEntity b){if(hero.recovering())return;if(!org.slavicmyths.skim.HeroCalls.beginRecovery(hero)){org.slavicmyths.skim.HeroCalls.retire(hero);return;}hero.getNavigation().stop();hero.setTarget(null);hero.begin(State.RETREAT_START,28);hero.cue("retreat_breath_01");refuge=null;var w=(ServerLevel)hero.level();var player=w.getServer().getPlayerList().getPlayer(hero.owner);Vec3 center=b!=null?b.origin:player!=null?player.position():hero.position();Vec3 away=hero.position().subtract(center).multiply(1,0,1).normalize();if(away.lengthSqr()<.1)away=new Vec3(1,0,0);int[] radii=b==null?new int[]{8,10,12}:new int[]{30,34,38};for(int distance:radii){var at=BogatyrLedger.safe(w,center.add(away.scale(distance)),.93,2.45,6);if(at!=null&&(b==null||at.distanceToSqr(b.origin)>=24*24)){var path=hero.getNavigation().createPath(net.minecraft.core.BlockPos.containing(at),0);if(path!=null&&path.canReach()){refuge=at;break;}}}hero.recoveryEnd=0;}
    void recovery(ServerLevel w,IdolishcheEntity b,ServerPlayer p){int t=hero.elapsed();switch(hero.state()){
        case RETREAT_START->{if(t>=28){hero.begin(State.RETREAT_MOVING,60);if(refuge!=null)hero.getNavigation().moveTo(refuge.x,refuge.y,refuge.z,1.2);}}
        case RETREAT_MOVING->{if(refuge!=null&&hero.distanceToSqr(refuge)<2){hero.begin(State.HEAL_DRINK,54);hero.recoveryEnd=w.getGameTime()+54+BogatyrRules.RECOVERY_TICKS;}else if(t>=60){if(refuge==null&&p!=null)refuge=BogatyrLedger.safe(w,b==null?p.position():b.origin.add(34,0,0),.93,2.45,6);if(refuge!=null&&(b==null||refuge.distanceToSqr(b.origin)>=576)){hero.dust(14);hero.teleportTo(refuge.x,refuge.y,refuge.z);hero.begin(State.HEAL_DRINK,54);hero.recoveryEnd=w.getGameTime()+54+BogatyrRules.RECOVERY_TICKS;}else hero.begin(State.DOWN_FOR_ENCOUNTER,0);}}
        case HEAL_DRINK->{if(t==14)hero.cue("herbal_drink_01");if(t>=54)hero.begin(State.RECOVERY,BogatyrRules.RECOVERY_TICKS);}
        case RECOVERY->{if(t%20==0)hero.heal(2);if(t%240==0)hero.cue("recover_breath_01");if(w.getGameTime()>=hero.recoveryEnd&&hero.getHealth()>=140){hero.returned=true;hero.begin(State.RETURNING,35);hero.cue("return_nonverbal_01");}}
        case RETURNING->{if(t>=35){org.slavicmyths.skim.HeroCalls.recovered(hero);hero.begin(State.GUARD,0);}}
        case DOWN_FOR_ENCOUNTER->{if(b==null){hero.begin(State.RECOVERY,1100);hero.recoveryEnd=w.getGameTime()+1100;}}
        default->{}
    }}

    void write(CompoundTag n){if(refuge!=null){n.putDouble("RefugeX",refuge.x);n.putDouble("RefugeY",refuge.y);n.putDouble("RefugeZ",refuge.z);}}
    void read(CompoundTag n){if(n.contains("RefugeX"))refuge=new Vec3(n.getDouble("RefugeX"),n.getDouble("RefugeY"),n.getDouble("RefugeZ"));}
}
