package org.slavicmyths.combat.mixin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(FoodData.class)
public abstract class ClassNaturalHealingMixin {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Player;heal(F)V"))
    private void slavicmyths$classNaturalHeal(Player player,float amount){
        org.slavicmyths.rpg.classes.DruzhinnikCombat.naturalHeal(player,amount);
    }
}
