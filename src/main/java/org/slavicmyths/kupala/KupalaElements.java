package org.slavicmyths.kupala;

import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.entity.boss.desert.effect.SolarBurnEffect;
import org.slavicmyths.combat.MythDamageSources;

/** Independent native-duration marks; never consume unrelated slowness or vanilla fire. */
public final class KupalaElements {
 public static final class FireMark extends MobEffect {
  public FireMark(){super(MobEffectCategory.HARMFUL,0xf16a23);}
  @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return duration%20==0;}
  @Override public boolean applyEffectTick(LivingEntity e,int amplifier){
   if(e.level() instanceof ServerLevel w&&e.isAlive()){
    w.sendParticles(ParticleTypes.FLAME,e.getX(),e.getY()+e.getBbHeight()*.6,e.getZ(),8,.24,.35,.24,.02);
    // The effect survives resistance. Only the fire damage is suppressed.
    if(!e.hasEffect(MobEffects.FIRE_RESISTANCE))e.hurt(e.damageSources().onFire(),1F);
   }return true;
  }
 }
 public static final class WaterMark extends MobEffect {
  public WaterMark(){super(MobEffectCategory.HARMFUL,0x309dd6);
   // Equivalent to Slowness II, independently removable from vanilla effects.
   addAttributeModifier(Attributes.MOVEMENT_SPEED,ResourceLocation.fromNamespaceAndPath("slavicmyths","kupala_water_slow"),AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,amplifier->-.30);
  }
 }
 public static void apply(KupalaBoss boss,LivingEntity victim,KupalaRules.Element element){
  if(!(victim.level() instanceof ServerLevel w)||!victim.isAlive())return;
  var reaction=KupalaRules.reaction(victim.hasEffect(ModEffects.KUPALA_FIRE),victim.hasEffect(ModEffects.KUPALA_WATER),element);
  switch(reaction){
   case FIRE -> victim.addEffect(new MobEffectInstance(ModEffects.KUPALA_FIRE,KupalaRules.FIRE_TICKS,0,false,true,true),boss);
   case WATER -> victim.addEffect(new MobEffectInstance(ModEffects.KUPALA_WATER,KupalaRules.WATER_TICKS,0,false,true,true),boss);
   case STEAM -> {
    victim.removeEffect(ModEffects.KUPALA_FIRE);victim.removeEffect(ModEffects.KUPALA_WATER);
    victim.hurt(MythDamageSources.caused("kupala_steam",boss),KupalaRules.STEAM_DAMAGE);
    if(victim.isAlive()){
     SolarBurnEffect.apply(victim,KupalaRules.STEAM_HEAT);
     // A bounded impulse rather than stacking vertical velocity across combos.
     if(org.slavicmyths.combat.CombatTargeting.canControl(boss,victim)){var v=victim.getDeltaMovement();victim.setDeltaMovement(v.x,Math.max(v.y,.43),v.z);victim.hurtMarked=true;}
    }
    victim.playSound(net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,1.4F,.85F);
    w.sendParticles(ParticleTypes.CLOUD,victim.getX(),victim.getY()+victim.getBbHeight()*.5,victim.getZ(),28,.45,.5,.45,.07);
   }
  }
 }
 private KupalaElements(){}
}
