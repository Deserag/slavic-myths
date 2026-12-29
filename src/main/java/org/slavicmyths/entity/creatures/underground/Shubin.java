package org.slavicmyths.entity.creatures.underground;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes;

/** A noisy miner spirit: a locked, telegraphed stone line can be dodged sideways. */
public final class Shubin extends CaveFolkloreMob {
    public Shubin(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=6;}
    public static AttributeSupplier.Builder attributes(){return UndergroundAttributes.create(28,.235,5,24,.15);}
    @Override protected void choose(){
        if(distanceToSqr(getTarget())<=2.6*2.6&&ready(Action.MELEE)){begin(Action.MELEE,28);playSound(SoundEvents.STONE_HIT,.7F,.7F);}
        else if(distanceToSqr(getTarget())<=12*12&&ready(Action.THROW)){begin(Action.THROW,38);playSound(SoundEvents.STONE_HIT,1,.55F);}
    }
    @Override protected void step(){
        if(action()==Action.MELEE){if(elapsed==14)strike(getTarget(),5,2.6);if(elapsed>=28)finish(Action.MELEE,42,16);return;}
        if(action()!=Action.THROW)return;
        Vec3 direction=aim.subtract(position()).multiply(1,0,1).normalize();
        if(elapsed<20&&elapsed%4==0){
            for(int i=1;i<=6;i++){var point=position().add(direction.scale(i*1.6));stoneDust(point.x,point.y+.15,point.z,2);}
            if(elapsed%8==0)playSound(SoundEvents.STONE_HIT,.65F,.6F+elapsed*.01F);
        }
        if(elapsed==20&&level() instanceof ServerLevel world){
            playSound(SoundEvents.STONE_BREAK,1,.65F);
            for(var victim:victims(position(),12)){
                Vec3 offset=victim.position().subtract(position());double along=offset.dot(direction);
                double across=offset.subtract(direction.scale(along)).horizontalDistanceSqr();
                if(along>=0&&along<=12&&across<=.85*.85&&Math.abs(offset.y)<=2&&hasLineOfSight(victim)
                    &&victim.hurt(damageSources().mobAttack(this),6)){
                    victim.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,60,0),this);
                    stoneDust(victim.getX(),victim.getY()+.4,victim.getZ(),8);
                }
            }
        }
        if(elapsed>=38)finish(Action.THROW,140,20);
    }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound(){return SoundEvents.STONE_HIT;}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){return SoundEvents.STRAY_HURT;}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return SoundEvents.STRAY_DEATH;}
    @Override public int getAmbientSoundInterval(){return 150;}
}
