package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.slavicmyths.entity.creatures.spirits.PoludnitsaEntity.Behavior;

/** Native Poludnitsa ability timeline and transient execution state. */
final class PoludnitsaCombat {
    private final PoludnitsaEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private boolean heat;
    PoludnitsaCombat(PoludnitsaEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    void tick(){
        if(spirit.form()>0 && spirit.form()<20){spirit.setBehavior(Behavior.TRANSFORM);spirit.windup=1;spirit.setForm(spirit.form()+1);spirit.getNavigation().stop();if(spirit.form()%4==0)spirit.particles(ParticleTypes.CLOUD,5);if(spirit.form()==20)spirit.windup=0;return;}
        if(spirit.getTarget()==null){attack.cancel();if(spirit.form()==20){spirit.setForm(0);spirit.setBehavior(Behavior.CALM);spirit.voice("transform",.4F);}return;}
        if(attack.ready()){
            if(spirit.level().getGameTime()>=spirit.nextPower&&spirit.attackable(spirit.getTarget(),7)){heat=true;attack.start(24,1,16,40);spirit.nextPower=spirit.level().getGameTime()+240;spirit.voice("power",.6F);spirit.particles(ParticleTypes.CLOUD,12);}
            else if(spirit.attackable(spirit.getTarget(),3)){heat=false;attack.start(20,1,16,30);spirit.voice("attack",.5F);}
            else{spirit.setBehavior(Behavior.CHASE);spirit.chase(1.2);return;}
        }
        if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();spirit.setBehavior(heat?Behavior.HEAT_PRESSURE:Behavior.SWEEP);}
        if(attack.tick()){
            if(heat){spirit.particles(ParticleTypes.CLOUD,20);for(Player player:spirit.level().getEntitiesOfClass(Player.class,spirit.getBoundingBox().inflate(6),p->spirit.attackable(p,6)))player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,60));}
            else{for(Player player:spirit.level().getEntitiesOfClass(Player.class,spirit.getBoundingBox().inflate(3),p->spirit.attackable(p,3)&&p.position().subtract(spirit.position()).multiply(1,0,1).normalize().dot(spirit.getLookAngle().multiply(1,0,1).normalize())>.25))player.hurt(spirit.damageSources().mobAttack(spirit),7);}
        }
        if(attack.phase()==AttackTimeline.Phase.RECOVERY){spirit.setBehavior(Behavior.RECOVERY);spirit.getNavigation().stop();}
    }
}
