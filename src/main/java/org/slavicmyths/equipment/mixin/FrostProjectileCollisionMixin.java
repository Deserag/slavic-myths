package org.slavicmyths.equipment.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.slavicmyths.morozko.FrostMirrorProjectiles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Projectile.class)
public abstract class FrostProjectileCollisionMixin {
    @Inject(method="canHitEntity",at=@At("RETURN"),cancellable=true)
    private void slavicmyths$skipFriendlyIceCopies(Entity target,CallbackInfoReturnable<Boolean> ci){
        if(ci.getReturnValue()&&!FrostMirrorProjectiles.canCollide((Projectile)(Object)this,target))ci.setReturnValue(false);
    }
}
