package org.slavicmyths.entity.boss.badlands.network;
import org.slavicmyths.entity.boss.badlands.effect.BasiliskStone;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Untrusted keepalive: every request is independently checked on the server. */
public final class BasiliskNetwork {
 public record Rescue(int targetId) implements CustomPacketPayload {
  public static final Type<Rescue> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("slavicmyths","basilisk_rescue"));
  public static final StreamCodec<FriendlyByteBuf,Rescue> CODEC=StreamCodec.of((buf,p)->buf.writeVarInt(p.targetId()),buf->new Rescue(buf.readVarInt()));
  @Override public Type<Rescue> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){
  e.registrar("1").playToServer(Rescue.TYPE,Rescue.CODEC,(request,context)->{
   if(context.player() instanceof ServerPlayer r&&r.level().getEntity(request.targetId()) instanceof ServerPlayer p)BasiliskStone.requestRescue(r,p);
  });
 }
 private BasiliskNetwork(){}
}
