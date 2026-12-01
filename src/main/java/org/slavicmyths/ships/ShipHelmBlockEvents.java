package org.slavicmyths.ships;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Dedicated world-block helm interaction for real modular ships.
 *
 * A modular helm is a vanilla fence positioned far from its Boat marker:
 * entity interaction and legacy 7x11 hitboxes cannot be relied upon.
 * Only the precise hull-owned helm cell is accepted, and the entity's
 * authoritative tryHelm() still validates rider, position and line of sight.
 */
@EventBusSubscriber(modid = "slavicmyths")
public final class ShipHelmBlockEvents {
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos hit = event.getPos();
        if (!level.getBlockState(hit).is(Blocks.DARK_OAK_FENCE)) return;
        boolean key = player.getMainHandItem().is(RaftContent.SHIPYARD_KEY.get())
                || player.getOffhandItem().is(RaftContent.SHIPYARD_KEY.get());
        if (!key && player.isSecondaryUseActive()) return;
        for (FirstShipEntity ship : level.getEntitiesOfClass(FirstShipEntity.class,
                new AABB(hit).inflate(96D, 48D, 96D))) {
            ShipBuildConfiguration config = ship.modularConfiguration();
            if (config == null || !ship.isNativeHull() || ship.isMoving() || ship.isRemoved()) continue;
            int y = config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                    && config.hullRevision() == 4
                    ? (config.bridge() || config.decks() >= 2 ? 22 : 17)
                    : (int)ship.helmSeatHeight();
            int z = config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                    && config.hullRevision() == 4
                    ? -config.length() / 2 + 8
                    : (int)ship.helmWheelZ();
            BlockPos helm = FirstShipBlockHull.world(
                    ship.blockAnchor(), ship.quarterTurns(), 0, y, z);
            if (!hit.equals(helm)) continue;
            if (key) {
                event.setCancellationResult(ship.packFromHelmBlock(player, hit));
                event.setCanceled(true);
                return;
            }
            if (ship.tryHelmFromBlock(player, hit)) {
                event.setCancellationResult(InteractionResult.CONSUME);
                event.setCanceled(true);
            }
            return;
        }
    }

    private ShipHelmBlockEvents() {}
}
