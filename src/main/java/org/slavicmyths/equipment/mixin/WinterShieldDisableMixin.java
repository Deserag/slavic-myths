package org.slavicmyths.equipment.mixin;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.slavicmyths.content.accessories.winter.RegionalWinterAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Player.class)
public abstract class WinterShieldDisableMixin {
 @Inject(method="blockUsingShield",at=@At("RETURN"),require=0)
 private void slavicmyths$captainShield(LivingEntity attacker,CallbackInfo ci){
  Player p=(Player)(Object)this;
  if(!p.level().isClientSide&&attacker instanceof ServerPlayer player&&RegionalWinterAccessories.wears(player,"ice_captain_charm")&&p.getCooldowns().isOnCooldown(Items.SHIELD))p.getCooldowns().addCooldown(Items.SHIELD,125);
 }
}
