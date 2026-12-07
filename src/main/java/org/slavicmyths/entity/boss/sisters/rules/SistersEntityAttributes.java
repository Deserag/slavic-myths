package org.slavicmyths.entity.boss.sisters.rules;

import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import org.slavicmyths.entity.boss.sisters.ViyServant;

/** Single owner of default living-entity attribute builders for sisters and Viy. */
public final class SistersEntityAttributes {
    private SistersEntityAttributes(){}
    public static AttributeSupplier.Builder agneyaBoss() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 1200)
            .add(Attributes.MOVEMENT_SPEED, .27)
            .add(Attributes.ATTACK_DAMAGE, 14)
            .add(Attributes.ARMOR, 10)
            .add(Attributes.FOLLOW_RANGE, 32)
            .add(Attributes.KNOCKBACK_RESISTANCE, .65);
    }
    public static AttributeSupplier.Builder gluheyaBoss() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1400)
            .add(Attributes.ATTACK_DAMAGE,16).add(Attributes.MOVEMENT_SPEED,.28)
            .add(Attributes.ARMOR,8).add(Attributes.FOLLOW_RANGE,50)
            .add(Attributes.KNOCKBACK_RESISTANCE,.50);
    }
    public static AttributeSupplier.Builder ledeyaBoss() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 800)
            .add(Attributes.MOVEMENT_SPEED, .26)
            .add(Attributes.ARMOR, 6)
            .add(Attributes.FOLLOW_RANGE, 32)
            .add(Attributes.KNOCKBACK_RESISTANCE, .45);
    }
    public static AttributeSupplier.Builder lomeyaBoss() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,2000)
            .add(Attributes.ATTACK_DAMAGE,26).add(Attributes.MOVEMENT_SPEED,.245)
            .add(Attributes.ARMOR,14).add(Attributes.KNOCKBACK_RESISTANCE,.85)
            .add(Attributes.FOLLOW_RANGE,40);
    }
    public static AttributeSupplier.Builder neveyaBoss() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,2400)
            .add(Attributes.ATTACK_DAMAGE,26).add(Attributes.MOVEMENT_SPEED,.28)
            .add(Attributes.ARMOR,14).add(Attributes.FOLLOW_RANGE,48)
            .add(Attributes.KNOCKBACK_RESISTANCE,1.0);
    }
    public static AttributeSupplier.Builder feverSpirit() { return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,18).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.ATTACK_DAMAGE,3).add(Attributes.FOLLOW_RANGE,24); }
    public static AttributeSupplier.Builder sisterBoss(boolean tryaseya) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,tryaseya?800:1200).add(Attributes.MOVEMENT_SPEED,tryaseya?.32:.205).add(Attributes.FLYING_SPEED,tryaseya?.5:.08).add(Attributes.FOLLOW_RANGE,48).add(Attributes.ATTACK_DAMAGE,tryaseya?7:19).add(Attributes.ARMOR,tryaseya?5:17).add(Attributes.KNOCKBACK_RESISTANCE,tryaseya?.25:.85);
    }
    public static AttributeSupplier.Builder viyBoss() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,2400)
            .add(Attributes.ATTACK_DAMAGE,30).add(Attributes.MOVEMENT_SPEED,.18)
            .add(Attributes.ARMOR,19).add(Attributes.KNOCKBACK_RESISTANCE,1.0)
            .add(Attributes.FOLLOW_RANGE,48);
    }
    public static AttributeSupplier.Builder viyServant(ViyServant.Kind kind) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,kind.health)
            .add(Attributes.ATTACK_DAMAGE,kind.damage).add(Attributes.MOVEMENT_SPEED,kind.speed)
            .add(Attributes.FOLLOW_RANGE,28).add(Attributes.KNOCKBACK_RESISTANCE,.1);
    }
}
