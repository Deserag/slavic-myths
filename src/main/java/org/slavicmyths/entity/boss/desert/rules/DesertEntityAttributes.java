package org.slavicmyths.entity.boss.desert.rules;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

/** Single owner of the default attribute builders for the desert entity family. */
public final class DesertEntityAttributes {
    private DesertEntityAttributes() {}

    public static AttributeSupplier.Builder antQueen(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,AntRules.QUEEN_HP).add(Attributes.ATTACK_DAMAGE,20).add(Attributes.ARMOR,12).add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,48).add(Attributes.MOVEMENT_SPEED,.20);}

    public static AttributeSupplier.Builder antMinion(boolean f){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,f?AntRules.FLYING_HP:AntRules.WORKER_HP).add(Attributes.ATTACK_DAMAGE,f?3:4).add(Attributes.ARMOR,0).add(Attributes.MOVEMENT_SPEED,f?.38:.32).add(Attributes.FOLLOW_RANGE,f?32:24);}

    public static AttributeSupplier.Builder hala(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,HalaRules.HP).add(Attributes.ATTACK_DAMAGE,14).add(Attributes.ARMOR,14).add(Attributes.ARMOR_TOUGHNESS,5).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,64).add(Attributes.MOVEMENT_SPEED,.23);}

    public static AttributeSupplier.Builder indrik(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,IndrikRules.INTERNAL_HP).add(Attributes.ATTACK_DAMAGE,18).add(Attributes.ARMOR,16).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,64).add(Attributes.MOVEMENT_SPEED,.25);}

    public static AttributeSupplier.Builder lamya(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,LamyaRules.INTERNAL_HP).add(Attributes.ATTACK_DAMAGE,32).add(Attributes.ARMOR,20).add(Attributes.ARMOR_TOUGHNESS,8).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,64).add(Attributes.MOVEMENT_SPEED,.29);}

    public static AttributeSupplier.Builder sandKing(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,800).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.ARMOR,14).add(Attributes.ARMOR_TOUGHNESS,8).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,48).add(Attributes.MOVEMENT_SPEED,.27);}

    public static AttributeSupplier.Builder stormIdol(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,StormIdolRules.INTERNAL_HP).add(Attributes.ATTACK_DAMAGE,24).add(Attributes.ARMOR,18).add(Attributes.ARMOR_TOUGHNESS,6).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.FOLLOW_RANGE,64).add(Attributes.MOVEMENT_SPEED,.28);}
}
