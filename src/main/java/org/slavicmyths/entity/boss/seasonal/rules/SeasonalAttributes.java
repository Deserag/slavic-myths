package org.slavicmyths.entity.boss.seasonal.rules;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.kupala.KupalaRules;
import org.slavicmyths.maslenitsa.MaslenitsaRules;

/** Canonical native attribute builders, preserving existing registry callbacks. */
public final class SeasonalAttributes {
    private SeasonalAttributes() {}
    public static AttributeSupplier.Builder dozhinnik(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,DozhinnikRules.MAX_HP).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.ATTACK_DAMAGE,14).add(Attributes.FOLLOW_RANGE,DozhinnikRules.TARGET_RANGE).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder kupala(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,KupalaRules.MAX_HP).add(Attributes.ARMOR,12).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.ATTACK_DAMAGE,22).add(Attributes.FOLLOW_RANGE,KupalaRules.TARGET_RANGE).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder maslenitsa(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,MaslenitsaRules.MAX_HP).add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.ATTACK_DAMAGE,24).add(Attributes.ARMOR,8).add(Attributes.FOLLOW_RANGE,42).add(Attributes.KNOCKBACK_RESISTANCE,.85);}
}
