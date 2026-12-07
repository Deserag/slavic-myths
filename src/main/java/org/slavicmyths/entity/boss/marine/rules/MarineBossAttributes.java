package org.slavicmyths.entity.boss.marine.rules;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity;
import org.slavicmyths.entity.boss.marine.OceanZmeyEntity;
import org.slavicmyths.entity.boss.marine.PharaohkaEntity;
import org.slavicmyths.entity.boss.marine.StratimBirdEntity;
import org.slavicmyths.entity.boss.marine.TsarPikeEntity;
import org.slavicmyths.entity.boss.marine.ZhelvaEntity;

/** Original attributes with distinct leader/ordinary Pharaohka variants. */
public final class MarineBossAttributes {
    private MarineBossAttributes() {}
    public static AttributeSupplier.Builder deepSeaSerpent() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH,1400)
            .add(Attributes.MOVEMENT_SPEED,.54)
            .add(Attributes.ATTACK_DAMAGE,DeepSeaSerpentEntity.BASE_DAMAGE)
            .add(Attributes.ARMOR,9)
            .add(Attributes.ARMOR_TOUGHNESS,2)
            .add(Attributes.FOLLOW_RANGE,48)
            .add(Attributes.KNOCKBACK_RESISTANCE,.85);
    }

    public static AttributeSupplier.Builder oceanZmey() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH,1800).add(Attributes.MOVEMENT_SPEED,.46)
            .add(Attributes.ATTACK_DAMAGE,26).add(Attributes.ARMOR,13)
            .add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.FOLLOW_RANGE,64)
            .add(Attributes.KNOCKBACK_RESISTANCE,.95);
    }

    public static AttributeSupplier.Builder pharaohka(boolean leader) {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, leader ? 550.0 : 32.0)
            .add(Attributes.MOVEMENT_SPEED, leader ? .44 : .35)
            .add(Attributes.ATTACK_DAMAGE, leader ? PharaohkaEntity.BOSS_BASE_DAMAGE : 5.0)
            .add(Attributes.ARMOR, leader ? 12.0 : 3.0)
            .add(Attributes.FOLLOW_RANGE, leader ? 40.0 : 28.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, leader ? .65 : .15);
    }

    public static AttributeSupplier.Builder stratimBird() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH,1024).add(Attributes.ARMOR,8)
            .add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.ATTACK_DAMAGE,22)
            .add(Attributes.MOVEMENT_SPEED,.65).add(Attributes.FLYING_SPEED,.65)
            .add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,.75);
    }

    public static AttributeSupplier.Builder tsarPike() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH,600)
            .add(Attributes.MOVEMENT_SPEED,.54)
            .add(Attributes.ATTACK_DAMAGE,TsarPikeEntity.BASE_DAMAGE)
            .add(Attributes.ARMOR,6)
            .add(Attributes.FOLLOW_RANGE,32)
            .add(Attributes.KNOCKBACK_RESISTANCE,.75);
    }

    public static AttributeSupplier.Builder zhelva() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, ZhelvaEntity.HEALTH)
            .add(Attributes.ATTACK_DAMAGE, ZhelvaEntity.BASE_DAMAGE)
            .add(Attributes.MOVEMENT_SPEED, .23)
            .add(Attributes.ARMOR, 14)
            .add(Attributes.ARMOR_TOUGHNESS, 2)
            .add(Attributes.FOLLOW_RANGE, 48)
            .add(Attributes.KNOCKBACK_RESISTANCE, .90);
    }
}
