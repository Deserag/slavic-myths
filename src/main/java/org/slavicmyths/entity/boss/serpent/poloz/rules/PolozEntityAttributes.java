package org.slavicmyths.entity.boss.serpent.poloz.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Native default attribute definitions for the Poloz family. */
public final class PolozEntityAttributes {
    private PolozEntityAttributes() {}
    public static AttributeSupplier.Builder greatPoloz() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, PolozRules.MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, PolozRules.BASE_MOVEMENT_SPEED)
                .add(Attributes.KNOCKBACK_RESISTANCE, PolozRules.KNOCKBACK_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, PolozRules.FOLLOW_RANGE)
                .add(Attributes.ATTACK_DAMAGE, PolozRules.BASE_DAMAGE);
    }
}
