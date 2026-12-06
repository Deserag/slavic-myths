package org.slavicmyths.entity.boss.underground.rules;

import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;

/** Native attribute order and original values supplied by the existing registrar. */
public final class UndergroundAttributes {
 private UndergroundAttributes(){}
 public static AttributeSupplier.Builder create(double hp,double speed,double damage,double range,double kb){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.MOVEMENT_SPEED,speed).add(Attributes.ATTACK_DAMAGE,damage).add(Attributes.FOLLOW_RANGE,range).add(Attributes.KNOCKBACK_RESISTANCE,kb);}
}
