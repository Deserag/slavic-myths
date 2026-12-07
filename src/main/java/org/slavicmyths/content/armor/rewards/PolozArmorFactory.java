package org.slavicmyths.content.armor.rewards;
import org.slavicmyths.content.armor.ArmorDefinitions;
import org.slavicmyths.poloz.PolozContent;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModItems;
import static org.slavicmyths.poloz.PolozRewards.*;

/** Owned armor construction behind the unchanged encounter reward registration facade. */
public final class PolozArmorFactory {
    public static ArmorMaterial material() { return new ArmorMaterial(
  Map.of(ArmorItem.Type.HELMET,ArmorDefinitions.POLOZ.defense(0),ArmorItem.Type.CHESTPLATE,ArmorDefinitions.POLOZ.defense(1),ArmorItem.Type.LEGGINGS,ArmorDefinitions.POLOZ.defense(2),ArmorItem.Type.BOOTS,ArmorDefinitions.POLOZ.defense(3)),
  ArmorDefinitions.POLOZ.enchantment(),net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_NETHERITE,()->net.minecraft.world.item.crafting.Ingredient.of(Items.NETHERITE_INGOT),
  List.of(new ArmorMaterial.Layer(PolozContent.id(ArmorDefinitions.POLOZ.materialId()))),ArmorDefinitions.POLOZ.toughness(),ArmorDefinitions.POLOZ.knockback()); }
    public static ArmorItem piece(ArmorItem.Type type) { return new ArmorItem(MATERIAL,type,new Item.Properties().durability(type.getDurability(37)).fireResistant().rarity(Rarity.EPIC)){
   @Override public ResourceLocation getArmorTexture(ItemStack s,Entity e,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){return PolozContent.id("textures/models/armor/poloz.png");}
   @Override public void appendHoverText(ItemStack s,Item.TooltipContext c,List<Component> l,TooltipFlag f){l.add(Component.translatable(getDescriptionId()+".desc"));l.add(Component.translatable("poloz.full_set"));}
  }; }
    private PolozArmorFactory() { }
}
