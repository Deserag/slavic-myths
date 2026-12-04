package org.slavicmyths.accessories.mixin;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.accessories.BossAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(LivingEntity.class)
public abstract class BossAccessoryArmorMixin {
    @ModifyArgs(method="getDamageAfterArmorAbsorb",at=@At(value="INVOKE",target="Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterAbsorb(Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/damagesource/DamageSource;FF)F"))
    private void slavicmyths$penetration(Args args){
        DamageSource source=args.get(2);LivingEntity target=(LivingEntity)(Object)this;
        if(BossAccessories.pierces(source,target))args.set(3,((Float)args.get(3))*.75F);
    }
}
