package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.FishingHook;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class AccessoryFishingMixin {
    @Shadow private int timeUntilLured;
    @Shadow private int timeUntilHooked;
    @Unique private int slavicmyths$beforeLured,slavicmyths$beforeHooked;
    @Inject(method="catchingFish",at=@At("HEAD"))
    private void slavicmyths$before(BlockPos pos,CallbackInfo ci){slavicmyths$beforeLured=timeUntilLured;slavicmyths$beforeHooked=timeUntilHooked;}
    @Inject(method="catchingFish",at=@At("RETURN"))
    private void slavicmyths$after(BlockPos pos,CallbackInfo ci){
        if(!(((FishingHook)(Object)this).getOwner() instanceof ServerPlayer p)||!PeacefulAccessories.wears(p,"fisher_necklace"))return;
        if(slavicmyths$beforeLured<=0&&timeUntilLured>0)timeUntilLured=Math.max(1,(int)Math.ceil(timeUntilLured*.8));
        if(slavicmyths$beforeHooked<=0&&timeUntilHooked>0)timeUntilHooked=Math.max(1,(int)Math.ceil(timeUntilHooked*.8));
    }
}
