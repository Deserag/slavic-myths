package org.slavicmyths.ships;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * All helm actions are server-authoritative. A malicious client cannot steer
 * an unmounted ship, relocate an unrelated ship, or pack without a real key.
 */
public final class FirstShipNetwork {
    public static final int BOARD = 1, HELM = 2, MODULE_MAIN = 3, MODULE_OFF = 4;
    public static final int FORWARD = 5, BACKWARD = 6, LEFT = 7, RIGHT = 8, PACK = 9;
    public static final int RIG_CONFIGURE = 10, RIG_REMOVE = 11;
    public static final int FORWARD_LEFT = 12, FORWARD_RIGHT = 13;
    public static final int BACKWARD_LEFT = 14, BACKWARD_RIGHT = 15, HELM_IDLE = 16;
    public static final int DISMOUNT_ACK = 17, PACK_HELM = 18;
    public static final int LIFT_UP = 19, LIFT_DOWN = 20, LIFT_IDLE = 21;
    public static final int CARGO_BASE = 1000;

    public record Command(int shipId, int action) implements CustomPacketPayload {
        public static final Type<Command> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("slavicmyths", "first_ship_action"));
        public static final StreamCodec<FriendlyByteBuf, Command> CODEC = StreamCodec.of(
                (buffer, packet) -> {
                    buffer.writeVarInt(packet.shipId);
                    buffer.writeVarInt(packet.action);
                },
                buffer -> new Command(buffer.readVarInt(), buffer.readVarInt()));
        @Override public Type<Command> type() { return TYPE; }
    }

    /**
     * Client-selected local block placement on an already detached ship.
     * The server always determines the actual item and rejects invalid
     * cells, unsupported blocks, protected stairs and excessive reach.
     */
    public record PlaceCargo(int shipId, int x, int y, int z, int hand)
            implements CustomPacketPayload {
        public static final Type<PlaceCargo> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("slavicmyths",
                        "first_ship_place_cargo"));
        public static final StreamCodec<FriendlyByteBuf, PlaceCargo> CODEC =
                StreamCodec.of((buffer, packet) -> {
                    buffer.writeVarInt(packet.shipId);
                    buffer.writeVarInt(packet.x);
                    buffer.writeVarInt(packet.y);
                    buffer.writeVarInt(packet.z);
                    buffer.writeVarInt(packet.hand);
                }, buffer -> new PlaceCargo(buffer.readVarInt(),
                        buffer.readVarInt(), buffer.readVarInt(),
                        buffer.readVarInt(), buffer.readVarInt()));
        @Override public Type<PlaceCargo> type() { return TYPE; }
    }

    public record UseMovingDoor(int shipId, int x, int y, int z)
            implements CustomPacketPayload {
        public static final Type<UseMovingDoor> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("slavicmyths", "first_ship_use_door"));
        public static final StreamCodec<FriendlyByteBuf, UseMovingDoor> CODEC =
                StreamCodec.of((buffer, packet) -> {
                    buffer.writeVarInt(packet.shipId);
                    buffer.writeVarInt(packet.x);
                    buffer.writeVarInt(packet.y);
                    buffer.writeVarInt(packet.z);
                }, buffer -> new UseMovingDoor(buffer.readVarInt(), buffer.readVarInt(),
                        buffer.readVarInt(), buffer.readVarInt()));
        @Override public Type<UseMovingDoor> type() { return TYPE; }
    }

    public record BreakMovingBlock(int shipId, int x, int y, int z)
            implements CustomPacketPayload {
        public static final Type<BreakMovingBlock> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("slavicmyths", "first_ship_break_block"));
        public static final StreamCodec<FriendlyByteBuf, BreakMovingBlock> CODEC =
                StreamCodec.of((buffer, packet) -> {
                    buffer.writeVarInt(packet.shipId);
                    buffer.writeVarInt(packet.x);
                    buffer.writeVarInt(packet.y);
                    buffer.writeVarInt(packet.z);
                }, buffer -> new BreakMovingBlock(buffer.readVarInt(), buffer.readVarInt(),
                        buffer.readVarInt(), buffer.readVarInt()));
        @Override public Type<BreakMovingBlock> type() { return TYPE; }
    }

    /** Boat tracking does not reliably stream continuous ship pose around dismount. */
    public record MotionPose(int shipId, double x, double y, double z, float yaw,
                             double speed, double turn)
            implements CustomPacketPayload {
        public static final Type<MotionPose> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath("slavicmyths", "first_ship_motion_pose"));
        public static final StreamCodec<FriendlyByteBuf, MotionPose> CODEC = StreamCodec.of(
                (buffer, pose) -> {
                    buffer.writeVarInt(pose.shipId);
                    buffer.writeDouble(pose.x);
                    buffer.writeDouble(pose.y);
                    buffer.writeDouble(pose.z);
                    buffer.writeFloat(pose.yaw);
                    buffer.writeDouble(pose.speed);
                    buffer.writeDouble(pose.turn);
                }, buffer -> new MotionPose(buffer.readVarInt(), buffer.readDouble(),
                        buffer.readDouble(), buffer.readDouble(), buffer.readFloat(),
                        buffer.readDouble(), buffer.readDouble()));
        @Override public Type<MotionPose> type() { return TYPE; }
    }


    public record CrewMove(int shipId,double x,double y,double z,boolean rot,float yaw,float pitch,boolean grounded)
            implements CustomPacketPayload {
        public static final Type<CrewMove> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","first_ship_crew_move"));
        public static final StreamCodec<FriendlyByteBuf,CrewMove> CODEC=StreamCodec.of(
                (b,p)->{b.writeVarInt(p.shipId);b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);b.writeBoolean(p.rot);b.writeFloat(p.yaw);b.writeFloat(p.pitch);b.writeBoolean(p.grounded);},
                b->new CrewMove(b.readVarInt(),b.readDouble(),b.readDouble(),b.readDouble(),b.readBoolean(),b.readFloat(),b.readFloat(),b.readBoolean()));
        @Override public Type<CrewMove> type(){return TYPE;}
    }

    public static void sendMotionPose(FirstShipEntity ship) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(ship, new MotionPose(ship.getId(),
                ship.getX(), ship.getY(), ship.getZ(), ship.getYRot(),
                ship.serverMovingSpeed(), ship.serverMovingTurn()));
    }


    public record SailRefit(int menuId,String expected,String requested,boolean imported) implements CustomPacketPayload {
        public static final Type<SailRefit> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","shipyard_sail_refit"));
        public static final StreamCodec<FriendlyByteBuf,SailRefit> CODEC=StreamCodec.of(
            (b,p)->{b.writeVarInt(p.menuId);b.writeUtf(p.expected,16000);b.writeUtf(p.requested,16000);b.writeBoolean(p.imported);},
            b->new SailRefit(b.readVarInt(),b.readUtf(16000),b.readUtf(16000),b.readBoolean()));
        @Override public Type<SailRefit> type(){return TYPE;}
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2.6.7");
        registrar.playToServer(CrewMove.TYPE,CrewMove.CODEC,(packet,context)->context.enqueueWork(()->{
            if(context.player() instanceof ServerPlayer player) FirstShipMovingDeckEvents.acceptRelativeMove(player,packet);
        }));
        registrar.playToServer(SailRefit.TYPE,SailRefit.CODEC,(packet,context)->context.enqueueWork(()->{
            if(context.player() instanceof ServerPlayer player&&player.containerMenu instanceof ShipyardMenu menu)
                menu.applySails(player,packet.menuId(),packet.expected(),packet.requested(),packet.imported());
        }));
        registrar.playToClient(MotionPose.TYPE, MotionPose.CODEC, (pose, context) -> {
            context.enqueueWork(() -> {
                if (context.player().level().getEntity(pose.shipId()) instanceof FirstShipEntity ship)
                    ship.acceptCaptainMotionPose(pose.x(), pose.y(), pose.z(), pose.yaw(),
                            pose.speed(), pose.turn());
            });
        });
        registrar.playToServer(PlaceCargo.TYPE, PlaceCargo.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
                    ShipCargoPacketHandler.place(context.player(), packet);
                }));
        registrar.playToServer(UseMovingDoor.TYPE, UseMovingDoor.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
                    ShipCargoPacketHandler.door(context.player(), packet);
                }));
        registrar.playToServer(BreakMovingBlock.TYPE, BreakMovingBlock.CODEC,
                (packet, context) -> context.enqueueWork(() -> {
                    ShipCargoPacketHandler.breakBlock(context.player(), packet);
                }));
        registrar.playToServer(Command.TYPE, Command.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
            ShipCommandHandler.handle(context.player(), packet);
        }));
    }

    private FirstShipNetwork() {}
}
