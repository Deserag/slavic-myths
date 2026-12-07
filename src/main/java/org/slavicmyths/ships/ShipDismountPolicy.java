package org.slavicmyths.ships;

import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Native safe dismount search; the Boat callback and handoff remain in the entity. */
final class ShipDismountPolicy {
    private ShipDismountPolicy() {}

    static Vec3 locate(FirstShipEntity ship, LivingEntity passenger, IntSupplier floorIndexSupplier) {
        if (ship.modularConfiguration() != null) {
            int floorIndex = floorIndexSupplier.getAsInt();
            // Helm seats may sit on half coordinates for odd-length hulls;
            // support cells are integer local block positions.
            double baseZ = Math.round(ship.helmSeatZ());
            for (double z : new double[]{baseZ + 1D, baseZ + 2D, baseZ - 1D, baseZ}) {
                for (double x : new double[]{1D, -1D, 2D, -2D, 0D}) {
                    if (!ShipDeckContact.supports(ship, x, z, floorIndex)) continue;
                    FirstShipHull.Point point = FirstShipHull.toWorld(
                            x, z, ship.getX(), ship.getZ(), ship.getYRot());
                    Vec3 target = new Vec3(point.x(), ship.getY() + ship.helmSeatHeight() + .05D,
                            point.z());
                    AABB bounds = passenger.getBoundingBox().move(
                            target.subtract(passenger.position()));
                    if (ship.level().noCollision(passenger, bounds)) return target;
                }
            }
            FirstShipHull.Point fallback = FirstShipHull.toWorld(0D,
                    baseZ + 2D, ship.getX(), ship.getZ(), ship.getYRot());
            org.slf4j.LoggerFactory.getLogger(FirstShipEntity.class).warn(
                    "Modular ship dismount used elevated fallback: ship={} bridge={} baseZ={} pos={}",
                    ship.getUUID(), ship.modularConfiguration().bridge(), baseZ, ship.position());
            return new Vec3(fallback.x(), ship.getY() + ship.helmSeatHeight() + 3D, fallback.z());
        }
        double[][] safeCells = {{1D, -2D}, {-1D, -2D}, {0D, -2D},
                {1D, -3D}, {-1D, -3D}, {0D, -3D},
                {2D, -2D}, {-2D, -2D}, {0D, 0D}, {1D, 0D}, {-1D, 0D}};
        for (double[] cell : safeCells) {
            if (!FirstShipHull.mainDeckSupports(cell[0], cell[1])) continue;
            FirstShipHull.Point point = FirstShipHull.toWorld(cell[0], cell[1],
                    ship.getX(), ship.getZ(), ship.getYRot());
            Vec3 target = new Vec3(point.x(), ship.deckY() + 0.05D, point.z());
            BlockPos floor = BlockPos.containing(point.x(), ship.deckY() - .15D, point.z());
            if (!ship.level().hasChunkAt(floor) || (!ship.isMoving() && ship.level().getBlockState(floor).isAir())) continue;
            AABB area = passenger.getBoundingBox().move(target.subtract(passenger.position()));
            if (ship.level().noCollision(passenger, area)) return target;
        }
        // Never return the entity's waterline centre inside solid hold blocks.
        // A high, unobstructed point above the deck is safer than suffocation.
        FirstShipHull.Point stern = FirstShipHull.toWorld(1D, -2D,
                ship.getX(), ship.getZ(), ship.getYRot());
        for (int above = 1; above <= 8; above++) {
            Vec3 fallback = new Vec3(stern.x(), ship.deckY() + above + .05D, stern.z());
            if (ship.level().noCollision(passenger,
                    passenger.getBoundingBox().move(fallback.subtract(passenger.position()))))
                return fallback;
        }
        return new Vec3(stern.x(), ship.deckY() + 16D, stern.z());
    }

}
