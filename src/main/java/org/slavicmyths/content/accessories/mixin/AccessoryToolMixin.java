package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class AccessoryToolMixin {
    @Unique private static final ThreadLocal<ItemStack> slavicmyths$mining=new ThreadLocal<>();
    @Redirect(method="mineBlock",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/Item;mineBlock(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean slavicmyths$miningScope(Item item,ItemStack stack,Level level,BlockState state,BlockPos pos,LivingEntity entity){
        var old=slavicmyths$mining.get();
        if(entity instanceof ServerPlayer&&PeacefulAccessories.workingTool(stack)&&stack.getDestroySpeed(state)>1F)slavicmyths$mining.set(stack);
        try{return item.mineBlock(stack,level,state,pos,entity);}finally{if(old==null)slavicmyths$mining.remove();else slavicmyths$mining.set(old);}
    }
    @Inject(method="hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",at=@At("HEAD"),cancellable=true)
    private void slavicmyths$durability(int amount,ServerLevel level,LivingEntity entity,Consumer<Item> broken,CallbackInfo ci){
        if(amount>0&&entity instanceof ServerPlayer p&&slavicmyths$mining.get()==(Object)this&&PeacefulAccessories.savesTool(p))ci.cancel();
    }
}
