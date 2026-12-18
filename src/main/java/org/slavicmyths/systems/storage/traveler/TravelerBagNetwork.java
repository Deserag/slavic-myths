package org.slavicmyths.systems.storage.traveler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record TravelerBagNetwork() implements CustomPacketPayload {
    public static final Type<TravelerBagNetwork> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths", "open_traveler_bag"));
    public static final StreamCodec<FriendlyByteBuf, TravelerBagNetwork> CODEC = StreamCodec.unit(new TravelerBagNetwork());
    @Override public Type<TravelerBagNetwork> type() { return TYPE; }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (payload, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu == player.inventoryMenu
                    && !(player.getVehicle() instanceof org.slavicmyths.flight.FlyingVessel)) TravelerBagMenu.open(player, TravelerBagMenu.EQUIPPED);
        }));
    }
}
