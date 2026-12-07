package org.slavicmyths.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.slavicmyths.content.weapons.badlands.BadlandsWeapons;
import org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind;

public final class BadlandsWeaponClient {
    public static void properties(){
        for(Kind k:new Kind[]{Kind.BOW,Kind.GREAT_BOW,Kind.CROSSBOW}){
            Item item=BadlandsWeapons.item(k);boolean cross=item instanceof CrossbowItem;
            ItemProperties.register(item,ResourceLocation.withDefaultNamespace("pulling"),(s,l,e,seed)->e!=null&&e.isUsingItem()&&e.getUseItem()==s&&(!cross||!CrossbowItem.isCharged(s))?1:0);
            ItemProperties.register(item,ResourceLocation.withDefaultNamespace("pull"),(s,l,e,seed)->e==null||!e.isUsingItem()||e.getUseItem()!=s||cross&&CrossbowItem.isCharged(s)?0:Mth.clamp((s.getUseDuration(e)-e.getUseItemRemainingTicks())/(float)(cross?Math.max(1,CrossbowItem.getChargeDuration(s,e)):k==Kind.GREAT_BOW?30:20),0,1));
            if(cross){
                ItemProperties.register(item,ResourceLocation.withDefaultNamespace("charged"),(s,l,e,seed)->CrossbowItem.isCharged(s)?1:0);
                ItemProperties.register(item,ResourceLocation.fromNamespaceAndPath("slavicmyths","winter_charged"),(s,l,e,seed)->CrossbowItem.isCharged(s)?1:0);
            }
        }
    }
    private BadlandsWeaponClient(){}
}
