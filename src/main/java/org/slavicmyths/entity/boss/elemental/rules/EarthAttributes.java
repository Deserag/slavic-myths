package org.slavicmyths.entity.boss.elemental.rules;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.earth.EarthRules;

/** Native defaults read the existing configurable EarthRules when the listener executes. */
public final class EarthAttributes {
    private EarthAttributes(){}
    public static AttributeSupplier.Builder spirit(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,EarthRules.HEALTH).add(Attributes.MOVEMENT_SPEED,EarthRules.SPEED).add(Attributes.ATTACK_DAMAGE,EarthRules.MELEE_RAW).add(Attributes.FOLLOW_RANGE,38).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);}
    public static AttributeSupplier.Builder servant(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,EarthRules.SERVANT_HEALTH).add(Attributes.MOVEMENT_SPEED,EarthRules.SERVANT_SPEED).add(Attributes.ATTACK_DAMAGE,EarthRules.SERVANT_RAW).add(Attributes.FOLLOW_RANGE,18);}
}
