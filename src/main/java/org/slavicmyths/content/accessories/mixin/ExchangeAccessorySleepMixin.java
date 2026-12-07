package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.content.accessories.ExchangeAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Mob.class)
public abstract class ExchangeAccessorySleepMixin {
    @Inject(method="serverAiStep",at=@At("HEAD"),cancellable=true)
    private void slavicmyths$sleep(CallbackInfo ci){Mob m=(Mob)(Object)this;if(ExchangeAccessories.asleep(m)){m.getNavigation().stop();m.setTarget(null);Vec3 v=m.getDeltaMovement();m.setDeltaMovement(0,v.y,0);ci.cancel();}}
}
