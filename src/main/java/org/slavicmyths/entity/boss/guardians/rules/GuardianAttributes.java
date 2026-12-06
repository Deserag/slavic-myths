package org.slavicmyths.entity.boss.guardians.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.*;

/** Canonical default attribute builders for four registered guardian types. */
public final class GuardianAttributes {
 private GuardianAttributes(){}
 public static AttributeSupplier.Builder guardian(boolean water){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,GuardianCombatRules.maximum(water)).add(Attributes.ARMOR,water?GuardianCombatRules.WATER_ARMOR:GuardianCombatRules.FIRE_ARMOR).add(Attributes.MOVEMENT_SPEED,water?GuardianCombatRules.WATER_SPEED:GuardianCombatRules.FIRE_SPEED).add(Attributes.ATTACK_DAMAGE,water?GuardianCombatRules.WATER_MELEE:GuardianCombatRules.FIRE_MELEE).add(Attributes.FOLLOW_RANGE,24).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
 public static AttributeSupplier.Builder echo(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,GuardianCombatRules.ECHO_HP).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.ATTACK_DAMAGE,GuardianCombatRules.ECHO_DAMAGE).add(Attributes.FOLLOW_RANGE,16);}
 public static AttributeSupplier.Builder prison(){return Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,3).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,0);}
}
