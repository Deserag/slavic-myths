package org.slavicmyths.poloz;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;

/** Final boss rewards; the existing core ID remains the heart for saved worlds. */
public final class PolozRewards {
 public static final DeferredHolder<ArmorMaterial,ArmorMaterial> MATERIAL=org.slavicmyths.item.ModGear.ARMOR_MATERIALS.register("poloz_armor",()->org.slavicmyths.content.armor.rewards.PolozArmorFactory.material());
 public static final Map<EquipmentSlot,DeferredHolder<Item,Item>> ARMOR=new EnumMap<>(EquipmentSlot.class);
 public static final DeferredHolder<Item,Item> RUNE=ModItems.ITEMS.register("rune_earth_lord_iv",()->new PolozRelic("rune_earth_lord_iv",new Item.Properties().rarity(Rarity.EPIC)));
 public static final DeferredHolder<Item,Item> WHIP=ModItems.ITEMS.register("poloz_whip",PolozWhip::new);
 static {for(var type:new ArmorItem.Type[]{ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS}){
  ARMOR.put(type.getSlot(),ModItems.ITEMS.register("poloz_"+type.getName(),()->org.slavicmyths.content.armor.rewards.PolozArmorFactory.piece(type)));
 }}
 public static boolean wears(LivingEntity e,EquipmentSlot slot){return org.slavicmyths.content.armor.rewards.PolozArmorRules.wears(e,slot);}
 public static boolean full(LivingEntity e){return org.slavicmyths.content.armor.rewards.PolozArmorRules.full(e);}
 public static double reduction(LivingEntity e){return org.slavicmyths.content.armor.rewards.PolozArmorRules.reduction(e);}
 public static double knockback(LivingEntity e){return org.slavicmyths.content.armor.rewards.PolozArmorRules.knockback(e);}
 public static Item upgrade(ItemStack s){return org.slavicmyths.content.armor.rewards.PolozArmorRules.upgrade(s);}
 public static ItemStack upgradeCopy(ItemStack s){return org.slavicmyths.content.armor.rewards.PolozArmorRules.upgradeCopy(s);}
 public static void init(){}
 private PolozRewards(){}
}
