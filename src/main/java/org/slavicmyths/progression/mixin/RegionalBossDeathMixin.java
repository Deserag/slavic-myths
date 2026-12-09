package org.slavicmyths.progression.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slavicmyths.progression.RegionalAdvancements;

/** Credit only a real transition to vanilla's accepted dead state, not canceled LivingDeathEvent. */
@Mixin(LivingEntity.class)
abstract class RegionalBossDeathMixin {
    @Shadow protected boolean dead;
    @Unique private boolean slavicmyths$regionalWasDead;
    @Inject(method="die",at=@At("HEAD"))
    private void slavicmyths$beforeRegionalDeath(DamageSource source,CallbackInfo ci){slavicmyths$regionalWasDead=dead;}
    @Inject(method="die",at=@At("RETURN"))
    private void slavicmyths$afterRegionalDeath(DamageSource source,CallbackInfo ci){
        if(!slavicmyths$regionalWasDead&&dead)RegionalAdvancements.directDeath((LivingEntity)(Object)this,source);
    }
}
