package org.slavicmyths.ships;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Existing one-step boarding interaction, using actual modular hull dimensions.
 * Only parked ships are handled here; no scans of the whole world or hull.
 */
public final class ShipBoarding {
    private ShipBoarding() {}

    private static int deckFloor(ShipBuildConfiguration config) {
        return config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                && config.hullRevision() == 4
                || config.shipClass() == ShipSectionPlan.ShipClass.LARGE
                && config.hullRevision() == 3 ? 2 : 1;
    }

    /** Near either side of this longitudinal station, never near a clamped far end. */
    public static boolean nearSide(ShipBuildConfiguration config, double x, double z) {
        if (config == null || config.withdrawn() || !Double.isFinite(x)
                || !Double.isFinite(z) || Math.abs(z) > config.length() / 2 + 1.5D)
            return false;
        int station = (int)Math.round(FirstShipHull.clamp(z,
                -config.length() / 2, config.length() / 2));
        int beam = ShipHullVoxelLayout.halfBeam(config.structure(), station);
        return beam >= 1 && Math.abs(x) >= Math.max(.5D, beam - 1.5D)
                && Math.abs(x) <= beam + 2.2D;
    }

    /** At most five longitudinal stations and four inboard cells per station. */
    public static List<BlockPos> landingCells(ShipBuildConfiguration config,
            double x, double z) {
        if (!nearSide(config, x, z)) return List.of();
        int side = x < 0D ? -1 : 1;
        int station = (int)Math.round(z);
        int y = (int)ShipDeckContact.height(config, deckFloor(config)) - 1;
        var layout = ShipDeckContact.layout(config);
        List<BlockPos> cells = new ArrayList<>();
        for (int dz = -2; dz <= 2; dz++) {
            int row = station + dz;
            if (Math.abs(row) > config.length() / 2) continue;
            int beam = ShipHullVoxelLayout.halfBeam(config.structure(), row);
            for (int inset = 1; inset <= 4; inset++) {
                int xx = beam - inset;
                if (xx < 0) continue;
                int cx = side * xx;
                double dx = cx - x, diffZ = row - z;
                if (dx * dx + diffZ * diffZ > 30.25D) continue;
                var part = layout.get(new ShipHullVoxelLayout.Cell(cx, y, row));
                if (part != ShipHullVoxelLayout.Part.DECK
                        && part != ShipHullVoxelLayout.Part.BRIDGE) continue;
                cells.add(new BlockPos(cx, y, row));
            }
        }
        cells.sort(Comparator.comparingDouble(cell -> {
            double dx = cell.getX() - x, dz = cell.getZ() - z;
            return dx * dx + dz * dz;
        }));
        return cells;
    }

    /** Both logical sides derive a target from the same real block ray and
     * current world state; the server does not trust a client-selected cell. */
    public static Vec3 target(FirstShipEntity ship, Player player) {
        ShipBuildConfiguration config = ship.modularConfiguration();
        if (config == null || config.withdrawn() || !ship.isNativeHull() || ship.isMoving()
                || ship.isRemoved() || player.level() != ship.level()
                || !player.isAlive() || player.isPassenger() || player.isSpectator()
                || player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()
                || player.getOffhandItem().is(RaftContent.SHIPYARD_KEY.get())
                || ship.getDeltaMovement().horizontalDistanceSqr() > .0025D) return null;
        double feet = player.getY() - ship.getY();
        if (feet < -1.6D || feet > 2.1D || player.getY() >= ship.deckY() - 1.1D)
            return null;
        FirstShipHull.Point local = FirstShipHull.toLocal(player.getX(), player.getZ(),
                ship.getX(), ship.getZ(), ship.shipYaw());
        if (!nearSide(config, local.x(), local.z())) return null;
        var level = ship.level();
        Vec3 eye = player.getEyePosition();
        BlockHitResult ray = level.clip(new ClipContext(eye,
                eye.add(player.getLookAngle().scale(5D)), ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, player));
        if (ray.getType() != HitResult.Type.BLOCK) return null;
        BlockPos hit = ray.getBlockPos();
        Vec3 center = Vec3.atCenterOf(hit);
        FirstShipHull.Point h = FirstShipHull.toLocal(center.x, center.z,
                ship.getX(), ship.getZ(), ship.shipYaw());
        int hy = hit.getY() - ship.blockAnchor().getY();
        int hx = (int)Math.round(h.x()), hz = (int)Math.round(h.z());
        if (hy < 0 || hy > 4 || Math.signum(local.x()) != Math.signum(hx)
                || Math.abs(hz - local.z()) > 5D
                || !nearSide(config, hx, hz)
                || !hit.equals(FirstShipBlockHull.world(ship.blockAnchor(),
                        ship.quarterTurns(), hx, hy, hz))) return null;
        var part = ShipDeckContact.layout(config).get(new ShipHullVoxelLayout.Cell(hx, hy, hz));
        var state = level.getBlockState(hit);
        if (part == ShipHullVoxelLayout.Part.HULL) {
            if (!state.is(Blocks.SPRUCE_PLANKS)) return null;
        } else if (part == ShipHullVoxelLayout.Part.FRAME || part == ShipHullVoxelLayout.Part.KEEL) {
            if (!state.is(Blocks.STRIPPED_SPRUCE_LOG)) return null;
        } else return null;
        for (BlockPos cell : landingCells(config, local.x(), local.z())) {
            BlockPos floor = FirstShipBlockHull.world(ship.blockAnchor(), ship.quarterTurns(),
                    cell.getX(), cell.getY(), cell.getZ());
            if (!level.hasChunkAt(floor)) continue;
            var support = level.getBlockState(floor);
            if (!support.is(Blocks.SPRUCE_PLANKS) && !support.is(Blocks.DARK_OAK_PLANKS))
                continue;
            Vec3 landing = new Vec3(floor.getX() + .5D, floor.getY() + 1.02D,
                    floor.getZ() + .5D);
            if (level.noCollision(player, player.getBoundingBox().move(landing.subtract(player.position()))))
                return landing;
        }
        return null;
    }
}
