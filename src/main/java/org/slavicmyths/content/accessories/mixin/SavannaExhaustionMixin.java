package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.content.accessories.savanna.RegionalSavannaAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Player.class)
public abstract class SavannaExhaustionMixin {
    @ModifyVariable(method="causeFoodExhaustion(F)V",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private float slavicmyths$saigaExhaustion(float amount){return (Object)this instanceof ServerPlayer p?RegionalSavannaAccessories.exhaustion(p,amount):amount;}
}
