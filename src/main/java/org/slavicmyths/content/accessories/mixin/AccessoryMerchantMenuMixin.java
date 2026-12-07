package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.slavicmyths.content.accessories.TradeDiscountSession;
import org.slavicmyths.content.accessories.mixin.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.*;
import org.slavicmyths.content.accessories.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantMenu.class)
public abstract class AccessoryMerchantMenuMixin implements TradeDiscountSession {
    @Unique private int slavicmyths$discount;
    @Unique private final Map<MerchantOffer,Integer> slavicmyths$applied=new IdentityHashMap<>();
    @Override public int accessoryDiscount(){return slavicmyths$discount;}
    @Inject(method="<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/trading/Merchant;)V",at=@At("TAIL"))
    private void slavicmyths$apply(int id,Inventory inv,Merchant merchant,CallbackInfo ci){
        if(!(inv.player instanceof ServerPlayer p))return;
        slavicmyths$discount=PeacefulAccessories.discount(p);
        if(slavicmyths$discount==0)return;
        for(var offer:merchant.getOffers()){
            if(!PeacefulAccessories.currency(offer.getBaseCostA())||PeacefulAccessories.currency(offer.getResult()))continue;
            int price=offer.getCostA().getCount(),target=PeacefulAccessories.discounted(price,slavicmyths$discount);
            if(target>=price)continue;
            int base=offer.getBaseCostA().getCount(),raw=base+Math.max(0,net.minecraft.util.Mth.floor(base*offer.getDemand()*offer.getPriceMultiplier()))+offer.getSpecialPriceDiff();
            int delta=target-raw;
            offer.addToSpecialPriceDiff(delta);slavicmyths$applied.put(offer,delta);
        }
    }
    @Inject(method="removed",at=@At("HEAD"))
    private void slavicmyths$restore(Player p,CallbackInfo ci){
        if(!(p instanceof ServerPlayer))return;
        slavicmyths$applied.forEach((offer,delta)->offer.addToSpecialPriceDiff(-delta));
        slavicmyths$applied.clear();slavicmyths$discount=0;
    }
}
