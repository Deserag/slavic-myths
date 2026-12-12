package org.slavicmyths.systems.storage;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class StorageNetwork {
    public record Search(int menu, String query) implements CustomPacketPayload {
        public static final Type<Search> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths", "storage_search"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Search> CODEC = StreamCodec.of(
                (buffer, value) -> { buffer.writeVarInt(value.menu); buffer.writeUtf(value.query, 96); },
                buffer -> new Search(buffer.readVarInt(), buffer.readUtf(96)));
        @Override public Type<Search> type() { return TYPE; }
    }
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Search.TYPE, Search.CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof StorageMenu menu && menu.containerId == payload.menu
                    && menu.stillValid(context.player())) menu.search(payload.query);
        });
    }
    private StorageNetwork() {}
}
