package org.slavicmyths.dozhinnik;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.combat.CombatTargeting;
/** Independent root, not vanilla Slowness. Brief immunity prevents permanent chain trapping. */
public final class DozhinnikRoot extends MobEffect {
 public DozhinnikRoot(){super(MobEffectCategory.HARMFUL,0x597c32);addAttributeModifier(Attributes.MOVEMENT_SPEED,ResourceLocation.fromNamespaceAndPath("slavicmyths","dozhinnik_root_speed"),-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);}
 public static boolean apply(DozhinnikBoss boss,Player p,int duration){
  if(!(p.level() instanceof ServerLevel w)||!boss.eligible(p)||!CombatTargeting.canAttack(boss,p,CombatTargeting.Context.CONTROL)||p.hasEffect(ModEffects.DOZHINNIK_ROOT))return false;
  long now=w.getGameTime();if(p.getPersistentData().getLong("DozhinnikRootReady")>now)return false;
  if(!p.addEffect(new MobEffectInstance(ModEffects.DOZHINNIK_ROOT,duration,0,false,true,true),boss))return false;
  p.getPersistentData().putLong("DozhinnikRootReady",now+duration+40);if(p.isFallFlying())p.stopFallFlying();return true;
 }
 @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return true;}
 @Override public boolean applyEffectTick(LivingEntity e,int amplifier){
  if(e instanceof Player p&&(p.isCreative()||p.isSpectator()))return false;
  if(e.level() instanceof ServerLevel w){if(e instanceof Player p&&p.isFallFlying())p.stopFallFlying();var v=e.getDeltaMovement();e.setDeltaMovement(0,Math.min(0,v.y),0);e.hurtMarked=true;if(e.tickCount%5==0)w.sendParticles(ParticleTypes.HAPPY_VILLAGER,e.getX(),e.getY()+.25,e.getZ(),4,.35,.2,.35,0);}
  return true;
 }
}
