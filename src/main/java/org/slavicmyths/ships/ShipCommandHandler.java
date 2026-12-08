package org.slavicmyths.ships;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import static org.slavicmyths.ships.FirstShipNetwork.*;

/** Server-authoritative ship command admission and dispatch; wire codecs stay in FirstShipNetwork. */
final class ShipCommandHandler {
    private ShipCommandHandler() {}

    static void handle(Player sender, FirstShipNetwork.Command packet) {
        if (!(sender instanceof ServerPlayer player)
                || !player.isAlive() || player.isSpectator()) return;
        if (!(player.level().getEntity(packet.shipId()) instanceof FirstShipEntity ship)
                || ship.isRemoved() || ship.level() != player.level()) return;
        // Native hull center is 5.5 blocks away from its sharpest extremity.
        ShipBuildConfiguration configuration = ship.modularConfiguration();
        double reach = configuration == null ? 14D : configuration.physicalRadius() + 7D;
        double dx = player.getX() - ship.getX(), dz = player.getZ() - ship.getZ();
        if (dx * dx + dz * dz > reach * reach
                || Math.abs(player.getY() - ship.getY()) > (configuration == null ? 14D : 50D))
            return;
        int action = packet.action();
        if ("true".equals(System.getenv("GITHUB_ACTIONS"))
                && "github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT"))
                && action >= CARGO_BASE)
            System.out.println("SHIP_COMMAND_SERVER action=" + action
                    + " ship=" + ship.getId() + " player=" + player.position());
        if (action >= LIFT_UP && action <= LIFT_IDLE) {
            ship.flightHelm(player, action); return;
        }
        if (action == DISMOUNT_ACK) {
            ship.confirmDismount(player);
            return;
        }
        if ((action >= FORWARD && action <= RIGHT)
                || (action >= FORWARD_LEFT && action <= HELM_IDLE)) {
            ship.helmStep(player, action);
            return;
        }
        if (action >= CARGO_BASE && action < CARGO_BASE + 8192) {
            ship.openMovingCargo(player, action - CARGO_BASE);
            return;
        }
        if (player.isPassenger()) return;
        if (action == RIG_CONFIGURE || action == RIG_REMOVE) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Оснащение меняется в корабельном верстаке: вкладка «Модификации»"), true);
            return;
        }
        if (action == PACK_HELM) ship.packFromMovingHelm(player);
        else if (action == HELM && !player.isShiftKeyDown()) ship.tryHelm(player);
        else if (action == BOARD && !player.isShiftKeyDown()) ship.tryBoard(player);
        else if (action == PACK && player.isShiftKeyDown()
                && (player.getItemInHand(InteractionHand.MAIN_HAND).is(RaftContent.SHIPYARD_KEY.get())
                    || player.getItemInHand(InteractionHand.OFF_HAND).is(RaftContent.SHIPYARD_KEY.get())))
            ship.packWithKey(player);
        // MODULE_* retained as historical protocol ids, but real chests
        // now use normal vanilla right-click and physical BlockEntities.
    }
}
