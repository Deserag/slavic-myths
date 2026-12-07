package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.slavicmyths.content.accessories.BrewingOwnership;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BrewingStandBlockEntity.class)
public abstract class AccessoryBrewingMixin {
    @Unique private static final ThreadLocal<BrewingOwnership.Attempt> slavicmyths$attempt=new ThreadLocal<>();
    @Inject(method="serverTick",at=@At("HEAD"))
    private static void slavicmyths$validate(Level level,BlockPos pos,BlockState state,BrewingStandBlockEntity stand,CallbackInfo ci){BrewingOwnership.validate(stand);}
    @Inject(method="doBrew",at=@At("HEAD"))
    private static void slavicmyths$start(Level level,BlockPos pos,NonNullList<ItemStack> items,CallbackInfo ci){slavicmyths$attempt.set(BrewingOwnership.start(level,pos));}
    @Inject(method="doBrew",at=@At("RETURN"))
    private static void slavicmyths$finish(Level level,BlockPos pos,NonNullList<ItemStack> items,CallbackInfo ci){try{BrewingOwnership.finish(level,pos,slavicmyths$attempt.get());}finally{slavicmyths$attempt.remove();}}
}
