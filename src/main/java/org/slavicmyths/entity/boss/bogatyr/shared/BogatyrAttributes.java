package org.slavicmyths.entity.boss.bogatyr.shared;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.bogatyr.BogatyrRules;

/** Original default native attribute builders, preserving existing rule values. */
public final class BogatyrAttributes {
    private BogatyrAttributes(){}
    public static AttributeSupplier.Builder bogatyr_ilya(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,280).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.FOLLOW_RANGE,48).add(Attributes.KNOCKBACK_RESISTANCE,.5);}
    public static AttributeSupplier.Builder bogatyr_idol(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,BogatyrRules.BOSS_HP).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.ATTACK_DAMAGE,20).add(Attributes.FOLLOW_RANGE,72).add(Attributes.KNOCKBACK_RESISTANCE,1).add(Attributes.STEP_HEIGHT,1);}
    public static AttributeSupplier.Builder finist_finist(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,170).add(Attributes.ARMOR,12).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.FOLLOW_RANGE,24).add(Attributes.KNOCKBACK_RESISTANCE,.12);}
    public static AttributeSupplier.Builder finist_kartaus(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1200).add(Attributes.ARMOR,10).add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.MOVEMENT_SPEED,.21).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.7);}
    public static AttributeSupplier.Builder finist_banner(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,45).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder finist_anchor(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,12).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder kalin_kalin(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1024).add(Attributes.ARMOR,24).add(Attributes.ARMOR_TOUGHNESS,12).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.KNOCKBACK_RESISTANCE,.8).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder kalin_horse(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,300).add(Attributes.ARMOR,16).add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.KNOCKBACK_RESISTANCE,1);}
    public static AttributeSupplier.Builder kalin_common(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.ARMOR,4).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder kalin_elite(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,90).add(Attributes.ARMOR,12).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder kalin_archer(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,35).add(Attributes.ARMOR,3).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder kalin_spearman(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,55).add(Attributes.ARMOR,8).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder kalin_shield_bearer(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,65).add(Attributes.ARMOR,14).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.22).add(Attributes.FOLLOW_RANGE,40);}
    public static AttributeSupplier.Builder marinka_dobrynya(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,230).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.35);}
    public static AttributeSupplier.Builder marinka_marinka(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1000).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.65);}
    public static AttributeSupplier.Builder marinka_anchor(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,80).add(Attributes.MOVEMENT_SPEED,0);}
    public static AttributeSupplier.Builder marinka_tur(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,35).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.ATTACK_DAMAGE,5);}
    public static AttributeSupplier.Builder skim_alyosha(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,175).add(Attributes.ARMOR,6).add(Attributes.MOVEMENT_SPEED,.34).add(Attributes.FOLLOW_RANGE,28).add(Attributes.KNOCKBACK_RESISTANCE,.12);}
    public static AttributeSupplier.Builder skim_skim(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,1100).add(Attributes.ARMOR,8).add(Attributes.ARMOR_TOUGHNESS,2).add(Attributes.MOVEMENT_SPEED,.28).add(Attributes.FOLLOW_RANGE,36).add(Attributes.KNOCKBACK_RESISTANCE,.85);}
}
