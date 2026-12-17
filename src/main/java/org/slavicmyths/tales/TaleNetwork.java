package org.slavicmyths.tales;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class TaleNetwork {
    public record Snapshot(CompoundTag data,boolean open,boolean full) implements CustomPacketPayload {
        public Snapshot {data=data.copy();} @Override public CompoundTag data(){return data.copy();}
        public static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","tales_snapshot"));
        // Leave headroom below the existing 900 kB packet budget. NBT accounting bounds inflation.
        private static final int MAX_COMPRESSED_BYTES=850_000;
        private static final long MAX_NBT_ACCOUNTED_BYTES=16L*1024*1024;
        public static final StreamCodec<RegistryFriendlyByteBuf,Snapshot> CODEC=StreamCodec.of(Snapshot::encode,Snapshot::decode);
        private static void encode(RegistryFriendlyByteBuf b,Snapshot p){
            try{
                var bytes=new ByteArrayOutputStream();
                NbtIo.writeCompressed(p.data,bytes);
                if(bytes.size()>MAX_COMPRESSED_BYTES)throw new IllegalArgumentException("Tale snapshot exceeds compressed packet budget: "+bytes.size());
                b.writeByteArray(bytes.toByteArray());
                b.writeBoolean(p.open);b.writeBoolean(p.full);
            }catch(IOException ex){throw new IllegalArgumentException("Cannot encode tale snapshot",ex);}
        }
        private static Snapshot decode(RegistryFriendlyByteBuf b){
            byte[] compressed=b.readByteArray(MAX_COMPRESSED_BYTES);
            try{
                var n=NbtIo.readCompressed(new ByteArrayInputStream(compressed),NbtAccounter.create(MAX_NBT_ACCOUNTED_BYTES));
                return new Snapshot(n,b.readBoolean(),b.readBoolean());
            }catch(IOException ex){throw new IllegalArgumentException("Cannot decode tale snapshot",ex);}
        }
        @Override public Type<Snapshot> type(){return TYPE;}
    }
    public record Read(String entry) implements CustomPacketPayload {
        public static final Type<Read> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","tales_read"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Read> CODEC=StreamCodec.of((b,p)->b.writeUtf(p.entry,128),b->new Read(b.readUtf(128)));
        @Override public Type<Read> type(){return TYPE;}
    }
    public static final class Received extends Event {public final Snapshot payload;public Received(Snapshot p){payload=p;}}
    public static void register(RegisterPayloadHandlersEvent e){var r=e.registrar("1.6.10");r.playToClient(Snapshot.TYPE,Snapshot.CODEC,(p,c)->NeoForge.EVENT_BUS.post(new Received(p)));r.playToServer(Read.TYPE,Read.CODEC,(p,c)->{if(c.player() instanceof ServerPlayer player)TaleService.read(player,p.entry);});}
    public static void send(ServerPlayer p,CompoundTag n,boolean open,boolean full){PacketDistributor.sendToPlayer(p,new Snapshot(n,open,full));}
    private TaleNetwork(){}
}
