package org.slavicmyths.entity.boss.savanna.rules;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.entity.boss.savanna.Div;
import org.slavicmyths.entity.boss.savanna.Polkan;
import org.slavicmyths.savanna.SkarapeyaRules;
/** Original native default attribute builders. */
public final class SavannaBossAttributes {
 private SavannaBossAttributes(){}
 public static AttributeSupplier.Builder div(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,Div.MAX_HP).add(Attributes.ARMOR,16).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.ATTACK_DAMAGE,32).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.FOLLOW_RANGE,64);}
 public static AttributeSupplier.Builder polkan(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,Polkan.MAX_HP).add(Attributes.ARMOR,18).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.ATTACK_DAMAGE,26).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.FOLLOW_RANGE,48);}
 public static AttributeSupplier.Builder skarapeya(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,SkarapeyaRules.HP).add(Attributes.ATTACK_DAMAGE,30).add(Attributes.ARMOR,20).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,.95).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.FOLLOW_RANGE,64);}
}
