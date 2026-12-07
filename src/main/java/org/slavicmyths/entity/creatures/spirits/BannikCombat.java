package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.entity.creatures.spirits.BannikEntity.Behavior;

/** Native Bannik ability timeline and transient execution state. */
final class BannikCombat {
    private final BannikEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private boolean steam;
    BannikCombat(BannikEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    void tick(){
        if(spirit.getTarget()==null){attack.cancel();return;}
        boolean wet=spirit.isInWaterOrBubble()||spirit.level().isRainingAt(spirit.blockPosition());
        if(steam&&wet&&attack.phase()==AttackTimeline.Phase.TELEGRAPH){attack.cancel();spirit.nextPower=spirit.level().getGameTime()+240;spirit.particles(ParticleTypes.CLOUD,8);return;}
        if(attack.ready()){
            if(!wet&&spirit.level().getGameTime()>=spirit.nextPower&&spirit.attackable(spirit.getTarget(),5)){steam=true;attack.start(24,1,20,40);spirit.setBehavior(Behavior.STEAM_PREP);spirit.state(4);spirit.nextPower=spirit.level().getGameTime()+240;spirit.voice("steam",.6F);}
            else if(spirit.attackable(spirit.getTarget(),2.6)){steam=false;attack.start(14,1,18,spirit.getHealth()<spirit.getMaxHealth()*.35F?34:40);spirit.setBehavior(Behavior.SLAP_COMBO);spirit.voice("attack",.5F);}
            else{spirit.chase(1);return;}
        }
        if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();if(steam&&spirit.tickCount%4==0)spirit.particles(ParticleTypes.CLOUD,2);}
        if(attack.tick()){
            if(steam){spirit.setBehavior(Behavior.STEAM_BURST);spirit.particles(ParticleTypes.CLOUD,45);for(Player player:spirit.level().getEntitiesOfClass(Player.class,spirit.getBoundingBox().inflate(5),p->spirit.attackable(p,5)&&p.position().subtract(spirit.position()).multiply(1,0,1).normalize().dot(spirit.getLookAngle().multiply(1,0,1).normalize())>.35)){player.hurt(spirit.damageSources().mobAttack(spirit),4);player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40));}}
            else spirit.strikeTarget(8,2.6,.6F);
        }
        if(attack.phase()==AttackTimeline.Phase.RECOVERY){spirit.setBehavior(Behavior.RECOVERY);spirit.state(3);spirit.getNavigation().stop();}
    }
}
