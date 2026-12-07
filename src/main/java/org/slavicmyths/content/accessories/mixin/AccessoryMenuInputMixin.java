package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.slavicmyths.content.accessories.BrewingOwnership;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AbstractContainerMenu.class)
public abstract class AccessoryMenuInputMixin {
    @Unique private BrewingStandBlockEntity slavicmyths$stand;
    @Unique private List<ItemStack> slavicmyths$before;
    @Inject(method="clicked",at=@At("HEAD"))
    private void slavicmyths$before(int slot,int button,ClickType type,Player player,CallbackInfo ci){
        slavicmyths$stand=null;slavicmyths$before=null;
        if(player instanceof ServerPlayer&&(Object)this instanceof BrewingStandMenu menu&&menu.getSlot(3).container instanceof BrewingStandBlockEntity stand){slavicmyths$stand=stand;slavicmyths$before=BrewingOwnership.snapshot(stand);}
    }
    @Inject(method="clicked",at=@At("RETURN"))
    private void slavicmyths$after(int slot,int button,ClickType type,Player player,CallbackInfo ci){
        if(player instanceof ServerPlayer p&&slavicmyths$stand!=null&&slavicmyths$before!=null)BrewingOwnership.changed(p,slavicmyths$stand,slavicmyths$before);
        slavicmyths$stand=null;slavicmyths$before=null;
    }
}
