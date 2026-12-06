package org.slavicmyths.content.runes.winter;
import net.minecraft.world.entity.LivingEntity;
import static org.slavicmyths.morozko.FrostCold.resistant;

/** Owned rune behavior behind unchanged encounter/equipment callback adapters. */
public final class FrostResistanceRules {
public static boolean resistant(LivingEntity e){for(var s:e.getArmorSlots())if(org.slavicmyths.content.runes.Runes.has(s,"frost_resistance"))return true;return false;}
 private FrostResistanceRules() {}
}
