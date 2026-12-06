package org.slavicmyths.entity.boss.serpent.gorynych.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.*;

/** Single native attribute builder; logical health remains separate. */
public final class GorynychEntityAttributes {
 private GorynychEntityAttributes(){}
 public static AttributeSupplier.Builder gorynych(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.FOLLOW_RANGE,24).add(Attributes.ARMOR,12).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,1);}
}
