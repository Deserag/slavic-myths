package org.slavicmyths.equipment.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.client.AcademyWornWeapons;
import org.slavicmyths.client.MarineAnchorRenderer;
import org.slavicmyths.content.weapons.marine.MarineWeapons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class WornWeaponItemLayerMixin {
 @Inject(method="renderArmWithItem",at=@At("HEAD"),cancellable=true)
 private void slavicmyths$hideWornItem(LivingEntity owner,ItemStack stack,ItemDisplayContext context,HumanoidArm arm,PoseStack pose,MultiBufferSource out,int light,CallbackInfo ci){
  if(owner instanceof AbstractClientPlayer&&(AcademyWornWeapons.isWorn(stack)
      ||stack.is(MarineWeapons.ANCHOR.get())&&MarineAnchorRenderer.inFlight(owner)))ci.cancel();
 }
}
