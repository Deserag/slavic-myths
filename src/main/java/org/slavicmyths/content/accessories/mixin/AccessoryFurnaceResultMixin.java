package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FurnaceResultSlot.class)
public abstract class AccessoryFurnaceResultMixin {
    @Shadow private Player player;
    @Shadow private int removeCount;
    @Inject(method="checkTakeAchievements",at=@At("HEAD"))
    private void slavicmyths$portions(ItemStack stack,CallbackInfo ci){
        PeacefulAccessories.cooked(player,stack,removeCount);
    }
}
