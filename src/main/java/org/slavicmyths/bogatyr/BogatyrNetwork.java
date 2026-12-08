package org.slavicmyths.bogatyr;

import org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
public final class BogatyrNetwork {
    public record Call(int action) implements CustomPacketPayload {
        public static final Type<Call> TYPE=new Type<>(BogatyrContent.id("bogatyr_call"));
        public static final StreamCodec<FriendlyByteBuf,Call> CODEC=StreamCodec.of((b,p)->b.writeVarInt(p.action),b->new Call(b.readVarInt()));
        public Type<Call> type(){return TYPE;}
    }
    public static void register(RegisterPayloadHandlersEvent e){e.registrar("1.7.1").playToServer(Call.TYPE,Call.CODEC,(payload,c)->{BogatyrCallHandler.handle(c.player(),payload);});}
    private BogatyrNetwork(){}
}
