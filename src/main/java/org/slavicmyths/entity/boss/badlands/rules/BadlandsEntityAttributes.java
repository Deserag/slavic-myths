package org.slavicmyths.entity.boss.badlands.rules;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import org.slavicmyths.entity.boss.badlands.rules.AspidRules;
import org.slavicmyths.entity.boss.badlands.rules.BasiliskRules;
import org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules;
import org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules;
import org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;
import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;

/** Default attribute builders, preserving the original native builder and addition order. */
public final class BadlandsEntityAttributes {
    private BadlandsEntityAttributes() {}

    public static AttributeSupplier.Builder aspid(){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,AspidRules.BASE_HP)
            .add(Attributes.ARMOR,AspidRules.ARMOR).add(Attributes.ARMOR_TOUGHNESS,AspidRules.TOUGHNESS)
            .add(Attributes.ATTACK_DAMAGE,AspidRules.BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,.26)
            .add(Attributes.FLYING_SPEED,.75).add(Attributes.FOLLOW_RANGE,96)
            .add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);
    }

    public static AttributeSupplier.Builder basilisk(){return Monster.createMonsterAttributes()
    .add(Attributes.MAX_HEALTH,BasiliskRules.HP).add(Attributes.ARMOR,BasiliskRules.ARMOR).add(Attributes.ARMOR_TOUGHNESS,BasiliskRules.TOUGHNESS)
    .add(Attributes.ATTACK_DAMAGE,BasiliskRules.BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,BasiliskRules.SPEED_I)
    .add(Attributes.KNOCKBACK_RESISTANCE,BasiliskRules.KNOCKBACK_RESISTANCE).add(Attributes.FOLLOW_RANGE,BasiliskRules.FOLLOW_RANGE).add(Attributes.STEP_HEIGHT,1);}

    public static AttributeSupplier.Builder basiliskGuard(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,60).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.FOLLOW_RANGE,32);}

    public static AttributeSupplier.Builder clayGolem(){return Monster.createMonsterAttributes()
  .add(Attributes.MAX_HEALTH,ClayGolemRules.HP).add(Attributes.ARMOR,24).add(Attributes.ARMOR_TOUGHNESS,4)
  .add(Attributes.ATTACK_DAMAGE,40).add(Attributes.MOVEMENT_SPEED,.14)
  .add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);}

    public static AttributeSupplier.Builder clayGolemMinion(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,25).add(Attributes.ARMOR,3).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.FOLLOW_RANGE,24);}

    public static AttributeSupplier.Builder goldLizard(){return net.minecraft.world.entity.monster.Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,GoldLizardRules.HP).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.FOLLOW_RANGE,64).add(Attributes.KNOCKBACK_RESISTANCE,1);}

    public static AttributeSupplier.Builder griffonBoss(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,GriffonBossRules.HP).add(Attributes.ARMOR,GriffonBossRules.ARMOR).add(Attributes.ARMOR_TOUGHNESS,GriffonBossRules.TOUGHNESS).add(Attributes.ATTACK_DAMAGE,GriffonBossRules.BASE_DAMAGE).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FLYING_SPEED,.65).add(Attributes.FOLLOW_RANGE,80).add(Attributes.KNOCKBACK_RESISTANCE,.85);}

    public static AttributeSupplier.Builder copperMistress(){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,CopperMistress.HP).add(Attributes.ARMOR,16)
            .add(Attributes.ATTACK_DAMAGE,10).add(Attributes.MOVEMENT_SPEED,.25)
            .add(Attributes.FOLLOW_RANGE,48).add(Attributes.KNOCKBACK_RESISTANCE,1);
    }

    public static AttributeSupplier.Builder copperTrialGolem(){return IronGolem.createAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.32);}

    public static AttributeSupplier.Builder griffonVulture(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,22).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.FLYING_SPEED,.38).add(Attributes.ATTACK_DAMAGE,4).add(Attributes.FOLLOW_RANGE,72);}

    public static AttributeSupplier.Builder malachiteGuard(){return IronGolem.createAttributes().add(Attributes.MOVEMENT_SPEED,MalachiteGuard.SPEED).add(Attributes.ATTACK_DAMAGE,MalachiteGuard.DAMAGE);}
}
