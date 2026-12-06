package org.slavicmyths.entity.boss.underground.rules;

import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;

/** Native attribute order and original values supplied by the existing registrar. */
public final class UndergroundAttributes {
 private UndergroundAttributes(){}
 public static AttributeSupplier.Builder create(double hp,double speed,double damage,double range,double kb){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,hp).add(Attributes.MOVEMENT_SPEED,speed).add(Attributes.ATTACK_DAMAGE,damage).add(Attributes.FOLLOW_RANGE,range).add(Attributes.KNOCKBACK_RESISTANCE,kb);}
 public static double podzemnikHealth(int v){return v==1?40:28;}
 public static double podzemnikSpeed(int v){return v==1?.24:.25;}
 public static double podzemnikDamage(int v){return v==1?6.5:5;}
 public static AttributeSupplier.Builder podzemnik(){return create(podzemnikHealth(0),podzemnikSpeed(0),podzemnikDamage(0),20,.1);}
 public static AttributeSupplier.Builder kladovik(){return create(200,.26,6,32,.3);}
 public static AttributeSupplier.Builder large(){return create(300,.22,10,28,.75);}
}
