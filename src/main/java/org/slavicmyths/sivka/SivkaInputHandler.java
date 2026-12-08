package org.slavicmyths.sivka;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Server admission for the existing mounted Sivka input protocol. */
final class SivkaInputHandler {
    private SivkaInputHandler() {}

    static void handle(Player sender, SivkaNetwork.Input i) {
        if(!(sender instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||!(p.getVehicle() instanceof SivkaEntity h)||h.getId()!=i.entity()||!h.owns(p)||!Float.isFinite(i.forward())||!Float.isFinite(i.strafe())||!Float.isFinite(i.yaw())||Math.abs(i.forward())>1||Math.abs(i.strafe())>1)return;
        h.input(i);
    }
}
