package org.slavicmyths.accessories.mixin;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.savanna.RegionalSavannaAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class SavannaControlMixin {
    @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"),cancellable=true)
    private void slavicmyths$savannaControl(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> ci){
        if(org.slavicmyths.badlands.RegionalBadlandsAccessories.ordinaryControl((LivingEntity)(Object)this,effect,source)||RegionalSavannaAccessories.blockOrdinaryControl((LivingEntity)(Object)this,effect,source))ci.setReturnValue(false);
    }
    @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("RETURN"))
    private void slavicmyths$navyaSlowSource(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> ci){
        if(ci.getReturnValueZ())org.slavicmyths.netherboss.NetherProgressionRunes.noteSlowness((LivingEntity)(Object)this,effect,source);
    }
}
