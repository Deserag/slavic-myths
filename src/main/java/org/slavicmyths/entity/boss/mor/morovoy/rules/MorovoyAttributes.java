package org.slavicmyths.entity.boss.mor.morovoy.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

/** Native attribute builders, including the staff-aligned raven's existing minion variant. */
public final class MorovoyAttributes {
 private MorovoyAttributes(){}
 public static AttributeSupplier.Builder zmey(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,MorovoyZmeyCombatRules.INTERNAL_HP).add(Attributes.ARMOR,14).add(Attributes.ARMOR_TOUGHNESS,8).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FLYING_SPEED,.32).add(Attributes.ATTACK_DAMAGE,40).add(Attributes.FOLLOW_RANGE,88).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder raven(boolean minion) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, minion ? MorovoyRavenRules.MINION_HP : MorovoyRavenRules.BOSS_HP).add(Attributes.MOVEMENT_SPEED, .28).add(Attributes.FLYING_SPEED, minion ? .65 : .5).add(Attributes.FOLLOW_RANGE, minion ? 28 : 68).add(Attributes.ATTACK_DAMAGE, minion ? 4 : 13).add(Attributes.KNOCKBACK_RESISTANCE, minion ? .1 : .8);
    }
}
