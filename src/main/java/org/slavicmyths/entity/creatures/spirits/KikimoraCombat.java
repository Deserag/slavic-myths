package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.slavicmyths.entity.creatures.spirits.KikimoraEntity.Behavior;

/** Native Kikimora ability timeline and transient execution state. */
final class KikimoraCombat {
    private final KikimoraEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private boolean firstStrike,secondStrike;
    KikimoraCombat(KikimoraEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    void tick(){
        if(spirit.getTarget()==null){attack.cancel();return;}
        if(Math.abs(spirit.getTarget().getY()-spirit.getY())>=3){spirit.setBehavior(Behavior.FLEE_REPOSITION);reposition();attack.cancel();return;}
        if(attack.ready()){
            double d=spirit.distanceToSqr(spirit.getTarget());
            if(d>=16&&d<=49&&spirit.hasLineOfSight(spirit.getTarget())){spirit.setBehavior(Behavior.AMBUSH);attack.start(14,28,24,40);spirit.getNavigation().stop();spirit.voice("attack",.5F);firstStrike=secondStrike=false;}
            else if(d<16&&spirit.hasLineOfSight(spirit.getTarget())){spirit.setBehavior(Behavior.SCRATCH_COMBO);attack.start(12,28,24,40);spirit.getNavigation().stop();spirit.voice("attack",.5F);firstStrike=secondStrike=false;}
            else{spirit.setBehavior(Behavior.STALK);spirit.chase(.85);return;}
        }
        if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();spirit.state(3);}
        boolean active=attack.tick();
        if(active){spirit.setBehavior(Behavior.SCRATCH_COMBO);spirit.getNavigation().moveTo(spirit.getTarget(),1.6);}
        if(attack.phase()==AttackTimeline.Phase.ACTIVE){
            if(attack.elapsed()<=10&&!firstStrike&&spirit.strikeTarget(6,2.3,.15F)){firstStrike=true;spirit.getTarget().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30));}
            if(attack.elapsed()>=22&&!secondStrike){spirit.faceTarget();if(spirit.strikeTarget(4,2.3,.1F))secondStrike=true;}
        }
        else if(attack.phase()==AttackTimeline.Phase.RECOVERY){spirit.setBehavior(Behavior.FLEE_REPOSITION);spirit.state(4);if(attack.elapsed()%8==0)reposition();}
        else if(attack.phase()==AttackTimeline.Phase.COOLDOWN){spirit.setBehavior(Behavior.COOLDOWN);spirit.state(1);}
    }
    private void reposition(){if(spirit.getTarget()==null)return;var away=spirit.position().subtract(spirit.getTarget().position()).multiply(1,0,1).normalize();spirit.getNavigation().moveTo(spirit.getX()+away.x*6,spirit.getY(),spirit.getZ()+away.z*6,1.3);}
}
