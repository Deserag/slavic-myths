package org.slavicmyths.accessories.mixin;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.accessories.BossAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(LivingEntity.class)
public abstract class BossAccessoryEffectMixin {
    @ModifyVariable(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private MobEffectInstance slavicmyths$slowDuration(MobEffectInstance effect){return org.slavicmyths.accessories.NetherAccessories.incomingEffect((LivingEntity)(Object)this,BossAccessories.incomingEffect((LivingEntity)(Object)this,effect));}
}
