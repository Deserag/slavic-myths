package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.world.entity.npc.Villager;
import org.slavicmyths.content.accessories.MilitiaAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Villager.class)
public abstract class AccessoryGuardMixin {
    @Inject(method="customServerAiStep",at=@At("HEAD"),cancellable=true)
    private void slavicmyths$temporaryGuard(CallbackInfo ci){if(MilitiaAccessories.summoned((Villager)(Object)this))ci.cancel();}
}
