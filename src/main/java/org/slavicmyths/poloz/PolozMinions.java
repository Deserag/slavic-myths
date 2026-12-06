package org.slavicmyths.poloz;

import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;

import net.minecraft.world.entity.*;
public final class PolozMinions {
 public static boolean enemy(org.slavicmyths.entity.creatures.spirits.LandSpiritEntity minion,LivingEntity other){return org.slavicmyths.combat.CombatTargeting.canAttack(minion,other,org.slavicmyths.combat.CombatTargeting.Context.RETALIATION)&&minion.getPersistentData().hasUUID("summonedByPolozUUID")&&other instanceof Mob m&&m.getTarget()==minion&&!(other instanceof GreatPoloz)&&!(other instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity s&&s.morState()!=0)&&!other.getPersistentData().hasUUID("summonedByPolozUUID");}
 private PolozMinions(){}
}
