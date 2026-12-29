package org.slavicmyths.content.runes.winter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.slavicmyths.morozko.FrostCold;
import org.slavicmyths.morozko.FrostWorld;
import net.minecraft.world.entity.Entity;

/** Owned rune behavior behind unchanged encounter/equipment callback adapters. */
public final class FrostRuneEffects {
public static void proc(LivingEntity e,LivingEntity t){proc(e,t,e);}
public static void proc(LivingEntity e,LivingEntity t,Entity direct){if(!org.slavicmyths.content.runes.Runes.has(WinterRuneWeapon.resolve(e,direct),"frost")||!FrostWorld.hostile(t,e))return;var n=e.getPersistentData();long now=e.level().getGameTime();if(now<n.getLong("FrostRuneReady"))return;n.putLong("FrostRuneReady",now+12);if(e.getRandom().nextFloat()<.25f&&!FrostCold.resistant(t)){t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80));t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80));if(t.getPersistentData().contains(FrostCold.KEY))FrostCold.add(t,10);}}
 private FrostRuneEffects() {}
}
