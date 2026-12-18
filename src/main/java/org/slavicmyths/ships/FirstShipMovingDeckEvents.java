package org.slavicmyths.ships;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Dynamic deck and hold contact on a MOVING ship: its physical vanilla planks
 * have temporarily become an entity-owned palette, so normal world collision
 * cannot support a walker until the ship parks.
 *
 * Both logical sides apply only each ship TRANSFORM DELTA, not a teleport to a
 * fixed local offset every tick. Real walking input is kept; jumping is
 * allowed; the synthetic floor cancels falling only at the deck/hold surface.
 * This does not affect any stationary ship or existing raft.
 */
@EventBusSubscriber(modid = "slavicmyths")
public final class FirstShipMovingDeckEvents {
    private record Contact(int shipId, int floor, long poseFrame) {}
    private static final Map<Player, Contact> LAST =
            Collections.synchronizedMap(new WeakHashMap<>());

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        updateContact(event.getEntity(), false);
    }

    public static void finishClientTick(Player player) {
        if (player.level().isClientSide) updateContact(player, true);
    }

    private static void updateContact(Player player, boolean finalClientFrame) {
        if (!player.isAlive() || player.isPassenger() || player.isSpectator()
                || player.getAbilities().flying || player.isFallFlying()) {
            LAST.remove(player);
            return;
        }
        Contact last = LAST.get(player);
        for (FirstShipEntity ship : player.level().getEntitiesOfClass(
                FirstShipEntity.class, player.getBoundingBox().inflate(ShipBuildConfiguration.MAX_INTERACTION_REACH,
                        50D, ShipBuildConfiguration.MAX_INTERACTION_REACH))) {
            if (ship.isRemoved() || !ship.isMoving()) continue;
            boolean continuing = last != null && last.shipId() == ship.getId();
            // A newly dismounted player has already been placed at the
            // CURRENT hull pose by vanilla. Reapplying the previous hull
            // transform on that first free tick caused a visible snap.
            boolean pendingClientFrame = player.level().isClientSide && continuing
                    && ship.clientPoseFrame() != last.poseFrame();
            boolean newClientFrame = finalClientFrame && pendingClientFrame;
            double oldX = pendingClientFrame ? ship.clientPreviousX() : ship.getX();
            double oldZ = pendingClientFrame ? ship.clientPreviousZ() : ship.getZ();
            double oldYaw = pendingClientFrame ? ship.clientPreviousYaw() : ship.getYRot();
            Vec3 feet = player.position();
            FirstShipHull.Point relative = FirstShipHull.toLocal(
                    feet.x, feet.z, oldX, oldZ, oldYaw);
            int floor = continuing ? last.floor()
                    : ShipDeckContact.contactFloor(ship, relative.x(), relative.z(), feet.y);
            double stairY = ShipDeckContact.stairSurfaceHeight(
                    ship.modularConfiguration(), relative.x(), relative.z(),
                    feet.y - ship.getY());
            boolean deckSupported = floor >= 0 && floor != 5
                    && ShipDeckContact.supports(ship, relative.x(), relative.z(), floor);
            if (!deckSupported && Double.isFinite(stairY)) floor = 5;
            else if (!deckSupported) continue;
            double surface = ship.getY() + (floor == 5
                    ? stairY : ShipDeckContact.height(ship.modularConfiguration(), floor));
            if (feet.y < surface - .56D || feet.y > surface + 2.6D) continue;

            FirstShipHull.Point moved = FirstShipHull.transfer(feet.x, feet.z,
                    oldX, oldZ, oldYaw, ship.getX(), ship.getZ(), ship.getYRot());
            // On the server the ship tick is the sole owner of horizontal
            // transport. PlayerTick may run on either side of that tick.
            double targetX = newClientFrame ? moved.x() : feet.x;
            double targetZ = newClientFrame ? moved.z() : feet.z;
            boolean grounded = feet.y <= surface + .19D
                    && player.getDeltaMovement().y <= .09D;
            double targetY = grounded ? surface + .02D : feet.y;
            if (Math.abs(targetX - feet.x) > 1E-4D
                    || Math.abs(targetZ - feet.z) > 1E-4D)
                ShipDynamicCollision.carryWithWorldCollision(player, ship,
                        new Vec3(targetX - feet.x, 0D, targetZ - feet.z));
            if (Math.abs(targetY - player.getY()) > 1E-4D)
                player.setPos(player.getX(), targetY, player.getZ());
            if (grounded) {
                Vec3 velocity = player.getDeltaMovement();
                if (velocity.y < 0D)
                    player.setDeltaMovement(velocity.x, 0D, velocity.z);
                player.setOnGround(true);
                player.fallDistance = 0F;
            }
            // Early player ticks provide floor support before network movement;
            // only the final client callback consumes the hull transform.
            if (!player.level().isClientSide || finalClientFrame)
                LAST.put(player, new Contact(ship.getId(), floor, ship.clientPoseFrame()));
            return;
        }
        LAST.remove(player);
    }


    /**
     * The ship owns the authoritative transform of crew at every physics step.
     * PlayerTick.Post alone is insufficient: server players (including test
     * connections) may tick before the hull, or not tick in the expected order.
     * Re-evaluate each player's own current position in the OLD ship frame,
     * so normal walking input remains part of the resulting local position.
     */
    public static void carryServerCrew(FirstShipEntity ship, double oldX, double oldY, double oldZ,
                                       float oldYaw) {
        if (!(ship.level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        var config = ship.modularConfiguration();
        double reach = config == null ? 30D : config.physicalRadius() + 3D;
        for (Player player : server.getEntitiesOfClass(Player.class,
                new net.minecraft.world.phys.AABB(oldX - reach, oldY - 1D, oldZ - reach,
                        oldX + reach, oldY + 30D, oldZ + reach))) {
            if (!player.isAlive() || player.isPassenger() || player.isSpectator()
                    || player.getAbilities().flying || player.isFallFlying()) continue;
            Vec3 feet = player.position();
            FirstShipHull.Point local = FirstShipHull.toLocal(feet.x, feet.z,
                    oldX, oldZ, oldYaw);
            int floor = -1;
            Contact contact = LAST.get(player);
            if (contact != null && contact.shipId() == ship.getId()
                    && contact.floor() != 5
                    && ShipDeckContact.supports(ship, local.x(), local.z(), contact.floor()))
                floor = contact.floor();
            if (floor < 0) {
                for (int candidate = 4; candidate >= 0; candidate--) {
                    double candidateY = oldY + ShipDeckContact.height(ship.modularConfiguration(), candidate);
                    if (feet.y >= candidateY - .56D && feet.y <= candidateY + 2.6D
                            && ShipDeckContact.supports(ship, local.x(), local.z(), candidate)) {
                        floor = candidate;
                        break;
                    }
                }
            }
            double stairY = ShipDeckContact.stairSurfaceHeight(
                    ship.modularConfiguration(), local.x(), local.z(),
                    feet.y - oldY);
            if (floor < 0 && Double.isFinite(stairY)) floor = 5;
            if (floor < 0) continue;
            FirstShipHull.Point moved = FirstShipHull.toWorld(local.x(), local.z(),
                    ship.getX(), ship.getZ(), ship.getYRot());
            double surface = ship.getY() + (floor == 5
                    ? stairY : ShipDeckContact.height(ship.modularConfiguration(), floor));
            boolean grounded = feet.y <= surface - (ship.getY() - oldY) + .19D
                    && player.getDeltaMovement().y <= .09D;
            double targetY = grounded ? surface + .02D : feet.y + ship.getY() - oldY;
            double dx = moved.x() - feet.x, dz = moved.z() - feet.z;
            if (Math.abs(dx) > 1E-4D || Math.abs(dz) > 1E-4D)
                ShipDynamicCollision.carryWithWorldCollision(player, ship,
                        new Vec3(dx, 0D, dz));
            if (Math.abs(targetY - player.getY()) > 1E-4D)
                player.setPos(player.getX(), targetY, player.getZ());
            if (grounded) {
                Vec3 velocity = player.getDeltaMovement();
                if (velocity.y < 0D) player.setDeltaMovement(velocity.x, 0D, velocity.z);
                player.setOnGround(true);
                player.fallDistance = 0F;
            }
            // Vanilla last-good coordinates must follow the authoritative platform step,
            // not count platform travel again when the next walking packet arrives.
            if(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && serverPlayer.connection!=null)
                serverPlayer.connection.resetPosition();
            LAST.put(player, new Contact(ship.getId(), floor, ship.clientPoseFrame()));
        }
    }

    /** Convert a position packet using the same pose that has carried the local player.
     * If the hull has just advanced but the final client carry has not run yet,
     * the player still belongs to the preceding visual pose.
     */
    public static FirstShipNetwork.CrewMove relativeClientMove(Player player,
            net.minecraft.network.protocol.game.ServerboundMovePlayerPacket packet) {
        if (!player.level().isClientSide || !packet.hasPosition() || !crewEligible(player)) return null;
        Contact last = LAST.get(player);
        for (FirstShipEntity ship : nearby(player)) {
            if (ship.isRemoved() || !ship.isMoving()) continue;
            boolean continuing = last != null && last.shipId() == ship.getId();
            boolean previous = continuing && last.poseFrame() != ship.clientPoseFrame();
            double x = previous ? ship.clientPreviousX() : ship.getX();
            double z = previous ? ship.clientPreviousZ() : ship.getZ();
            double y = previous ? ship.yo : ship.getY();
            double yaw = previous ? ship.clientPreviousYaw() : ship.getYRot();
            var point = FirstShipHull.toLocal(packet.getX(player.getX()), packet.getZ(player.getZ()), x,z,yaw);
            double height = packet.getY(player.getY()) - y;
            if (!continuing && !nearDeck(ship,point,height)) continue;
            return new FirstShipNetwork.CrewMove(ship.getId(),point.x(),height,point.z(),
                    packet instanceof net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot,packet.getYRot(player.getYRot()),packet.getXRot(player.getXRot()),packet.isOnGround());
        }
        return null;
    }

    private static boolean crewEligible(Player p) {
        return p.isAlive() && !p.isPassenger() && !p.isSpectator()
                && !p.getAbilities().flying && !p.isFallFlying();
    }

    private static java.util.List<FirstShipEntity> nearby(Player p) {
        return p.level().getEntitiesOfClass(FirstShipEntity.class,
                p.getBoundingBox().inflate(ShipBuildConfiguration.MAX_INTERACTION_REACH,50D,
                        ShipBuildConfiguration.MAX_INTERACTION_REACH));
    }

    private static boolean nearDeck(FirstShipEntity ship,FirstShipHull.Point local,double height) {
        for(int floor=0;floor<=4;floor++) {
            double surface=ShipDeckContact.height(ship.modularConfiguration(),floor);
            if(height>=surface-.56D&&height<=surface+2.6D
                    &&ShipDeckContact.supports(ship,local.x(),local.z(),floor))return true;
        }
        return Double.isFinite(ShipDeckContact.stairSurfaceHeight(ship.modularConfiguration(),local.x(),local.z(),height));
    }

    /** Do not trust the client to establish a ship contact or to teleport.
     * The server independently checks its existing contact, bounds the local
     * displacement, then delegates to vanilla movement/collision validation.
     * A normal step off the edge is allowed; the next packet resumes ordinary
     * world-space movement when the client has lost deck contact.
     */
    public static void acceptRelativeMove(net.minecraft.server.level.ServerPlayer player,
            FirstShipNetwork.CrewMove packet) {
        if (!crewEligible(player) || !Double.isFinite(packet.x()) || !Double.isFinite(packet.y())
                || !Double.isFinite(packet.z()) || !Float.isFinite(packet.yaw()) || !Float.isFinite(packet.pitch())) return;
        if (!(player.level().getEntity(packet.shipId()) instanceof FirstShipEntity ship)
                || ship.isRemoved() || !ship.isMoving()) return;
        var current=FirstShipHull.toLocal(player.getX(),player.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
        double height=player.getY()-ship.getY();
        if (!nearDeck(ship,current,height)) return;
        double dx=packet.x()-current.x(),dy=packet.y()-height,dz=packet.z()-current.z();
        if(dx*dx+dy*dy+dz*dz>9D) {
            // Recover from a stale/invalid relative pose without accepting a teleport.
            player.connection.teleport(player.getX(),player.getY(),player.getZ(),player.getYRot(),player.getXRot());
            return;
        }
        var target=FirstShipHull.toWorld(packet.x(),packet.z(),ship.getX(),ship.getZ(),ship.getYRot());
        double targetY=ship.getY()+packet.y();
        // Vanilla retains its packet rate, movement, collision and floating checks.
        var move=packet.rot()
                ? new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot(target.x(),targetY,target.z(),packet.yaw(),packet.pitch(),packet.grounded())
                : new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos(target.x(),targetY,target.z(),packet.grounded());
        player.connection.handleMovePlayer(move);
    }

    private FirstShipMovingDeckEvents() {}
}
