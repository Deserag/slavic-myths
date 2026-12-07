package org.slavicmyths.equipment.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.content.accessories.winter.RegionalWinterAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(LivingEntity.class)
public abstract class WinterTravelFrictionMixin {
 @Redirect(method="travel",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"),require=0)
 private float slavicmyths$trackerFriction(BlockState state,LevelReader level,BlockPos pos,Entity entity){
  if(entity instanceof LivingEntity living&&RegionalWinterAccessories.wears(living,"snow_tracker_belt")&&RegionalWinterAccessories.snowSurface(living))return .6F;
  return state.getFriction(level,pos,entity);
 }
}
