package org.slavicmyths.content.runes;
import net.minecraft.world.entity.player.Player;

/** Common read-only HUD/server queries and existing persisted view namespace. */
public final class RareRuneView {
 public static final String STATE_KEY="RareRunes";
public static int tier(Player p){return RareRunes.equipped(p,"berserker")?RareRuneRules.tier(p.getHealth(),p.getMaxHealth()):0;}
 private RareRuneView() {}
}
