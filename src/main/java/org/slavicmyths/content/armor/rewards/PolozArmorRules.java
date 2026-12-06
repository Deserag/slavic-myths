package org.slavicmyths.content.armor.rewards;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import static org.slavicmyths.poloz.PolozRewards.*;
public final class PolozArmorRules {
public static boolean wears(LivingEntity e,EquipmentSlot slot){return e.getItemBySlot(slot).is(ARMOR.get(slot).get());}
public static boolean full(LivingEntity e){return ARMOR.keySet().stream().allMatch(s->wears(e,s));}
public static double reduction(LivingEntity e){double n=0;for(var s:ARMOR.keySet())if(wears(e,s))n+=switch(s){case HEAD,FEET->.04;case CHEST->.08;default->.06;};return n;}
public static double knockback(LivingEntity e){double n=0;for(var s:ARMOR.keySet())if(wears(e,s))n+=switch(s){case HEAD,FEET->.10;case CHEST->.20;default->.15;};return n;}
public static Item upgrade(ItemStack s){return s.is(Items.NETHERITE_HELMET)?ARMOR.get(EquipmentSlot.HEAD).get():s.is(Items.NETHERITE_CHESTPLATE)?ARMOR.get(EquipmentSlot.CHEST).get():s.is(Items.NETHERITE_LEGGINGS)?ARMOR.get(EquipmentSlot.LEGS).get():s.is(Items.NETHERITE_BOOTS)?ARMOR.get(EquipmentSlot.FEET).get():null;}
public static ItemStack upgradeCopy(ItemStack s){var item=upgrade(s);return item==null?ItemStack.EMPTY:s.transmuteCopy(item,1);}
 private PolozArmorRules(){}
}
