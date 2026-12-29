package org.slavicmyths.content.runes.winter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slavicmyths.karachun.NightCombat;
import org.slavicmyths.karachun.NightConfig;
import org.slavicmyths.karachun.NightStatus;

/** Rune-only suffix after unchanged accepted encounter damage/credit handling. */
public final class NightRuneEffects {
public static void afterHit(LivingDamageEvent.Post e,Entity from){if(from instanceof LivingEntity l&&NightCombat.valid(e.getEntity(),l)&&org.slavicmyths.content.runes.Runes.has(WinterRuneWeapon.resolve(l,e.getSource().getDirectEntity()),"waning")){var t=e.getEntity();var n=t.getPersistentData();long now=t.level().getGameTime();if(now>=n.getLong("Night192RuneReady")){n.putLong("Night192RuneReady",now+20);if(l.getRandom().nextDouble()<NightConfig.value("runeChance"))NightStatus.add(t,l.getUUID(),NightConfig.value("runeGain"),0,false);}}}
 private NightRuneEffects() {}
}
