package org.slavicmyths.world.dimensions.end.mixin;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.slavicmyths.entity.boss.end.whale.WhaleCollision;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A physical whale surface is not an unsupported flying player. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class WhaleSupportPacketMixin {
    @Inject(method="noBlocksAround",at=@At("RETURN"),cancellable=true,require=0)
    private void slavicmyths$whaleSupport(Entity entity,CallbackInfoReturnable<Boolean> ci){
        if(ci.getReturnValue()&&WhaleCollision.supported(entity))ci.setReturnValue(false);
    }
}
