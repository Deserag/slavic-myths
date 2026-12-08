package org.slavicmyths.military;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Original military menu request admission; the menu and quests retain all mutations. */
final class MilitaryRequestHandler {
    private MilitaryRequestHandler() {}

    static void handle(Player sender, MilitaryNetwork.Request p) {
        if (sender instanceof ServerPlayer player && player.containerMenu instanceof MilitaryMenu menu
                && menu.containerId == p.menu() && menu.stillValid(player)
                && player.serverLevel().hasChunkAt(menu.pos)) {
            MilitaryQuests.action(player, menu.pos, p.key(), p.action());
            MilitaryNetwork.sync(player, menu.pos);
        }
    }
}
