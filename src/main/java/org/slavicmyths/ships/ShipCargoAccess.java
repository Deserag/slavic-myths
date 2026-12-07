package org.slavicmyths.ships;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Existing moving cargo access/line-of-sight and pose-lag admission policy. */
final class ShipCargoAccess {
    private ShipCargoAccess() {}

    static boolean aboardMovingShip(FirstShipEntity ship, Player player, ShipBuildConfiguration modularConfiguration) {
        if (player == null || !ship.isMoving()) return false;
        FirstShipHull.Point aboard = FirstShipHull.toLocal(player.getX(), player.getZ(),
                ship.getX(), ship.getZ(), ship.getYRot());
        if (modularConfiguration == null)
            return FirstShipHull.withinHull(aboard.x(), aboard.z(), .1D)
                    && player.getY() >= ship.holdY() - .4D
                    && player.getY() <= ship.deckY() + 2.2D;
        return Math.abs(aboard.x()) <= modularConfiguration.width() / 2D + .6D
                && Math.abs(aboard.z()) <= modularConfiguration.length() / 2D + .6D
                && player.getY() >= ship.holdY() - .4D
                && player.getY() <= ship.getY() + 48D;
    }

    static boolean visibleMovingCell(FirstShipEntity ship, ServerPlayer player, BlockPos local) {
        FirstShipHull.Point point = FirstShipHull.toWorld(local.getX(), local.getZ(),
                ship.getX(), ship.getZ(), ship.getYRot());
        Vec3 eye = player.getEyePosition();
        Vec3 target = new Vec3(point.x(), ship.getY() + local.getY() + .5D, point.z());
        if (eye.distanceToSqr(target) > 36D) return false;
        var hit = ship.level().clip(new net.minecraft.world.level.ClipContext(eye, target,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        return hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK
                || eye.distanceToSqr(hit.getLocation()) + .5D >= eye.distanceToSqr(target);
    }

    /** Permit a nearby palette hit while the server hull pose catches up to the client. */
    static boolean movingCellWithinPoseLag(FirstShipEntity ship, ServerPlayer player, BlockPos local,
            BlockPos serverHit) {
        if (serverHit == null || local.distSqr(serverHit) > 6D
                || !visibleMovingCell(ship, player, local)) return false;
        FirstShipHull.Point point = FirstShipHull.toWorld(local.getX(), local.getZ(),
                ship.getX(), ship.getZ(), ship.getYRot());
        Vec3 aim = new Vec3(point.x(), ship.getY() + local.getY() + .5D,
                point.z()).subtract(player.getEyePosition());
        return aim.lengthSqr() <= 36D && aim.lengthSqr() > .01D
                && aim.normalize().dot(player.getLookAngle()) >= .70D;
    }

}
