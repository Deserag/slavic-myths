package org.slavicmyths.entity.boss.mor.ninemor.rules;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;

/** Native registered attributes; effective damage scaling remains distinct. */
public final class NineMorAttributes {
 private NineMorAttributes(){}
    public static AttributeSupplier.Builder create() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, NineMorCombatRules.INTERNAL_MAX_HEALTH)
            .add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 6)
            .add(Attributes.MOVEMENT_SPEED, .25).add(Attributes.FLYING_SPEED, .32)
            .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.ATTACK_DAMAGE, 12)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }
}
