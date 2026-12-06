package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.content.accessories.BossAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(LivingEntity.class)
public abstract class BossAccessoryEffectMixin {
    @Inject(method="canBeAffected",at=@At("RETURN"),cancellable=true)
    private void slavicmyths$desertSlowImmunity(MobEffectInstance effect,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci){
        if(org.slavicmyths.content.accessories.desert.RegionalDesertAccessories.slowImmune((LivingEntity)(Object)this,effect.getEffect()))ci.setReturnValue(false);
    }
    @ModifyVariable(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private MobEffectInstance slavicmyths$slowDuration(MobEffectInstance effect){return org.slavicmyths.content.accessories.NetherAccessories.incomingEffect((LivingEntity)(Object)this,BossAccessories.incomingEffect((LivingEntity)(Object)this,effect));}
}
