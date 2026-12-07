package org.slavicmyths.entity.boss.winter.rules;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.icequeen.QueenContent;
import org.slavicmyths.icequeen.QueenRules;
import org.slavicmyths.morozko.FrostRules;

/** Default attribute builders only; per-trial configuration and health migration stay native. */
public final class WinterBossAttributes {
    private WinterBossAttributes() {}
    public static AttributeSupplier.Builder captain() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.MAX_HP).add(Attributes.ARMOR,14).add(Attributes.ATTACK_DAMAGE,org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.AXE_DAMAGE).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.75);
    }

    public static AttributeSupplier.Builder queen() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,QueenRules.HP).add(Attributes.ATTACK_DAMAGE,24).add(Attributes.ARMOR,10).add(Attributes.ARMOR_TOUGHNESS,4).add(Attributes.KNOCKBACK_RESISTANCE,.8).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.FOLLOW_RANGE,64);
    }

    public static AttributeSupplier.Builder queenMinion(QueenContent.Kind k) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,k.hp).add(Attributes.ATTACK_DAMAGE,k.damage).add(Attributes.ARMOR,k==QueenContent.Kind.MELEE_COPY?8:k==QueenContent.Kind.RANGED_COPY?4:0).add(Attributes.MOVEMENT_SPEED,k==QueenContent.Kind.LARGE_GOLEM?.22:.31).add(Attributes.FOLLOW_RANGE,52);
    }

    public static AttributeSupplier.Builder karachun() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.MOVEMENT_SPEED,.2).add(Attributes.ARMOR,10).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.9);
    }

    public static AttributeSupplier.Builder morozko() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH,FrostRules.BOSS_HP).add(Attributes.MOVEMENT_SPEED,.22).add(Attributes.ARMOR,8).add(Attributes.ATTACK_DAMAGE,FrostRules.MELEE).add(Attributes.FOLLOW_RANGE,28).add(Attributes.KNOCKBACK_RESISTANCE,.8);
    }

    public static AttributeSupplier.Builder wolverine() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,WolverineRules.MAX_HP)
            .add(Attributes.ATTACK_DAMAGE,12).add(Attributes.ARMOR,10).add(Attributes.ARMOR_TOUGHNESS,4)
            .add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.FOLLOW_RANGE,48)
            .add(Attributes.KNOCKBACK_RESISTANCE,.85).add(Attributes.STEP_HEIGHT,1.1);
    }

    public static AttributeSupplier.Builder owl(boolean spirit) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,spirit?OwlRules.SPIRIT_HP:OwlRules.BOSS_HP).add(Attributes.ARMOR,spirit?0:10).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.FLYING_SPEED,.55).add(Attributes.FOLLOW_RANGE,64).add(Attributes.ATTACK_DAMAGE,spirit?5:16).add(Attributes.KNOCKBACK_RESISTANCE,spirit?0:.8);
    }
}
