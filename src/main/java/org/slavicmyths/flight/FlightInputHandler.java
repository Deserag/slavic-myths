package org.slavicmyths.flight;

import net.minecraft.server.level.ServerPlayer;
import org.slavicmyths.network.MythPayloads;

/** Native pilot admission, input cooldown and cargo request. Wire decoding stays in FlightNetwork. */
final class FlightInputHandler {
    private FlightInputHandler() {}

    static void handle(ServerPlayer player, MythPayloads.FlightInput payload) {
        if( !(player.getVehicle() instanceof FlyingVessel vessel) || vessel.pilot()!=player
         || !vessel.owns(player) || !player.isAlive()) return;
        long now=player.level().getGameTime();
        if(player.getPersistentData().getLong("SlavicFlightPacket")>now)return;
        player.getPersistentData().putLong("SlavicFlightPacket",now+2);
        vessel.input(player,payload.forward(),payload.strafe(),payload.lift(),payload.yaw(),payload.brake());
        if(payload.cargo())vessel.openCargo(player);
    }
}
