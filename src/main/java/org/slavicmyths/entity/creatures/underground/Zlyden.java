package org.slavicmyths.entity.creatures.underground;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes;

/** A small leaping pack spirit. Its short curse never destroys inventory or stacks indefinitely. */
public final class Zlyden extends CaveFolkloreMob {
    private static final String CURSE_UNTIL="slavicmyths:zlyden_curse_until";
    public Zlyden(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=3;}
    public static AttributeSupplier.Builder attributes(){return UndergroundAttributes.create(12,.29,3,20,0);}
    @Override protected void choose(){if(distanceToSqr(getTarget())<=16&&ready(Action.LUNGE)){begin(Action.LUNGE,30);playSound(SoundEvents.SILVERFISH_AMBIENT,.7F,1.3F);}}
    @Override protected void step(){
        if(action()!=Action.LUNGE)return;
        if(elapsed==8&&onGround()){
            var delta=aim.subtract(position()).multiply(1,0,1).normalize().scale(.62);
            setDeltaMovement(delta.x,.28,delta.z);hasImpulse=true;
        }
        if(elapsed==14&&strike(getTarget(),3,2)){
            var victim=getTarget();long now=level().getGameTime(),until=victim.getPersistentData().getLong(CURSE_UNTIL);
            if(now>=until||until-now>120){
                victim.getPersistentData().putLong(CURSE_UNTIL,now+120);
                victim.addEffect(new MobEffectInstance(MobEffects.HUNGER,80,0),this);
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80,0),this);
            }
        }
        if(elapsed>=30)finish(Action.LUNGE,54,18);
    }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return SoundEvents.SILVERFISH_AMBIENT;}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){return SoundEvents.SILVERFISH_HURT;}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return SoundEvents.SILVERFISH_DEATH;}
}
