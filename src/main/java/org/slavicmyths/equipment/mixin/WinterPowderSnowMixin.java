package org.slavicmyths.equipment.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.slavicmyths.content.accessories.winter.RegionalWinterAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PowderSnowBlock.class)
public abstract class WinterPowderSnowMixin {
 @Inject(method="canEntityWalkOnPowderSnow",at=@At("RETURN"),cancellable=true)
 private static void slavicmyths$winterTraveler(Entity entity,CallbackInfoReturnable<Boolean> ci){
  if(entity instanceof LivingEntity living&&RegionalWinterAccessories.wears(living,"northern_traveler_headband"))ci.setReturnValue(true);
 }
}
