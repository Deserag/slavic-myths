package org.slavicmyths.travel;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record KotomkaNetwork() implements CustomPacketPayload {
    public static final Type<KotomkaNetwork> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths", "open_kotomka"));
    public static final StreamCodec<FriendlyByteBuf, KotomkaNetwork> CODEC = StreamCodec.unit(new KotomkaNetwork());
    @Override public Type<KotomkaNetwork> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu == player.inventoryMenu
                    && !(player.getVehicle() instanceof org.slavicmyths.flight.FlyingVessel)) KotomkaMenu.open(player, KotomkaMenu.EQUIPPED);
        }));
    }
}
