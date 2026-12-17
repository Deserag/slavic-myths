package org.slavicmyths.ships.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.slavicmyths.ships.FirstShipMovingDeckEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Replace only free-crew positional packets; preserve the normal vanilla path
 * for land movement, riders, rotation-only packets and unsupported players. */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class MovingShipCrewClientPacketMixin {
    @ModifyVariable(method="send(Lnet/minecraft/network/protocol/Packet;)V",at=@At("HEAD"),argsOnly=true)
    private Packet<?> slavicmyths$encodeCrewFrame(Packet<?> packet) {
        if (!(packet instanceof ServerboundMovePlayerPacket move)) return packet;
        var player=Minecraft.getInstance().player;
        if(player==null||player.connection!=(Object)this) return packet;
        var relative=FirstShipMovingDeckEvents.relativeClientMove(player,move);
        return relative==null?packet:new ServerboundCustomPayloadPacket(relative);
    }
}
