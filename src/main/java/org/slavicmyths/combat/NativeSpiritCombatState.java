package org.slavicmyths.combat;

import net.minecraft.world.entity.player.Player;

/** Read-only spirit state used by combat admission and intent; native entities retain the rules. */
public interface NativeSpiritCombatState {
    int morState();
    boolean usesOrdinarySpiritIntent();
    boolean permits(Player player);
}
