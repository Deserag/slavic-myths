package org.slavicmyths.ships;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Native moving-cargo packet admission. Entity methods own authoritative mutations. */
final class ShipCargoPacketHandler {
    private ShipCargoPacketHandler() {}

    static void place(Player sender, FirstShipNetwork.PlaceCargo packet) {
        if (!(sender instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()
                || packet.hand() < 0 || packet.hand() > 1) return;
        if (!(player.level().getEntity(packet.shipId())
                instanceof FirstShipEntity ship)
                || ship.isRemoved() || !ship.isMoving()
                || ship.level() != player.level()) return;
        ship.placeMovingCargo(player,
                new BlockPos(packet.x(), packet.y(), packet.z()),
                packet.hand() == 0 ? InteractionHand.MAIN_HAND
                        : InteractionHand.OFF_HAND);
    }

    static void door(Player sender, FirstShipNetwork.UseMovingDoor packet) {
        if (!(sender instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()) return;
        if (player.level().getEntity(packet.shipId()) instanceof FirstShipEntity ship
                && ship.level() == player.level())
            ship.useMovingDoor(player,
                    new BlockPos(packet.x(), packet.y(), packet.z()));
    }

    static void breakBlock(Player sender, FirstShipNetwork.BreakMovingBlock packet) {
        if (!(sender instanceof ServerPlayer player)
                || !player.isAlive()) return;
        if (player.level().getEntity(packet.shipId()) instanceof FirstShipEntity ship
                && ship.level() == player.level())
            ship.breakMovingBlock(player,
                    new BlockPos(packet.x(), packet.y(), packet.z()));
    }
}
