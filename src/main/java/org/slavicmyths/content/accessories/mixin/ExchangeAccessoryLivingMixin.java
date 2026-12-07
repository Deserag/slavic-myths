package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import java.util.ArrayDeque;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.content.accessories.ExchangeAccessories;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(LivingEntity.class)
public abstract class ExchangeAccessoryLivingMixin {
    @Unique private final ArrayDeque<Float> slavicmyths$healBefore=new ArrayDeque<>();
    @Inject(method="heal",at=@At("HEAD"))
    private void slavicmyths$beforeHeal(float amount,CallbackInfo ci){slavicmyths$healBefore.push(((LivingEntity)(Object)this).getHealth());}
    @Inject(method="heal",at=@At("RETURN"))
    private void slavicmyths$afterHeal(float amount,CallbackInfo ci){if(!slavicmyths$healBefore.isEmpty())ExchangeAccessories.healed((LivingEntity)(Object)this,slavicmyths$healBefore.pop());}
    @Inject(method="getVisibilityPercent",at=@At("RETURN"),cancellable=true)
    private void slavicmyths$catstep(Entity observer,CallbackInfoReturnable<Double> ci){if(ExchangeAccessories.wears((LivingEntity)(Object)this,"catstep_belt"))ci.setReturnValue(ci.getReturnValue()*.65);if(observer instanceof LivingEntity mob&&org.slavicmyths.content.accessories.NetherAccessories.wears((LivingEntity)(Object)this,"whisper_necklace")&&org.slavicmyths.combat.CombatTargeting.isHostileTo((LivingEntity)(Object)this,mob))ci.setReturnValue(ci.getReturnValue()*.65);}
}
