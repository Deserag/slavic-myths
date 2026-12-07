package org.slavicmyths.content.runes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;

/** Read-only native item/rune calculations shared by presentation and server execution. */
public final class RuneItemQueries {
static int count(ItemStack s,String id){return RuneRework.supports(s,id)?RuneRework.copies(s,id):0;}
public static double projectileBonus(ItemStack bow){if(!RuneRework.ranged(bow))return 0;int copies=count(bow,"wind"),legacy=RuneRework.legacyCopies(bow,"wind");return Math.min(RuneBalance.PROJECTILE_CAP,legacy*RuneDefinition.n("wind","arrow_speed")+RuneBalance.WIND_PROJECTILE*(RuneBalance.effective(copies)-legacy));}
 static int armorCount(LivingEntity e,String id){int n=0;for(ItemStack s:e.getArmorSlots())n+=count(s,id);return n;}
 private RuneItemQueries() {}
}
