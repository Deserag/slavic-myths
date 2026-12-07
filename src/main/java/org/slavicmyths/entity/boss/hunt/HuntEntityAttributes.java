package org.slavicmyths.entity.boss.hunt;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slavicmyths.hunt.BossKind;

/** Canonical hunt attribute builders; existing type-specific entry points remain compatible. */
public final class HuntEntityAttributes {
 private HuntEntityAttributes(){}
 public static AttributeSupplier.Builder basic(boolean o){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,o?250:300).add(Attributes.ATTACK_DAMAGE,o?10:9).add(Attributes.MOVEMENT_SPEED,o?.245:.335).add(Attributes.ARMOR,o?10:7).add(Attributes.ARMOR_TOUGHNESS,o?2:0).add(Attributes.KNOCKBACK_RESISTANCE,o?.55:.25).add(Attributes.FOLLOW_RANGE,o?32:36);}
 public static AttributeSupplier.Builder elemental(boolean fire){AttributeSupplier.Builder a=Mob.createMobAttributes().add(Attributes.MAX_HEALTH,fire?200:160).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.MOVEMENT_SPEED,fire?.24:.29).add(Attributes.ARMOR,fire?5:4).add(Attributes.KNOCKBACK_RESISTANCE,fire?.35:.75).add(Attributes.FOLLOW_RANGE,fire?40:38);return fire?a.add(Attributes.FLYING_SPEED,.34):a;}
 public static AttributeSupplier.Builder worldBoss(BossKind k){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,k.hp).add(Attributes.ATTACK_DAMAGE,k==BossKind.LIKHO?11:12).add(Attributes.MOVEMENT_SPEED,k.speed).add(Attributes.ARMOR,k.armor).add(Attributes.ARMOR_TOUGHNESS,k.toughness).add(Attributes.KNOCKBACK_RESISTANCE,k.resistance).add(Attributes.FOLLOW_RANGE,k.range);}
 public static AttributeSupplier.Builder cursedVolkolak(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,700).add(Attributes.ATTACK_DAMAGE,15).add(Attributes.MOVEMENT_SPEED,.42).add(Attributes.ARMOR,7).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.6).add(Attributes.STEP_HEIGHT,1);}
 public static AttributeSupplier.Builder projection(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1).add(Attributes.MOVEMENT_SPEED,0);}
}
