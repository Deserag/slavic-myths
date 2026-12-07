package org.slavicmyths.content.armor.rewards;
import org.slavicmyths.content.armor.ArmorDefinitions;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.sounds.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.registry.*;
import static org.slavicmyths.gorynych.GorynychContent.*;

/** Owned armor construction behind the unchanged encounter reward registration facade. */
public final class DragonArmorFactory {
    public static ArmorMaterial material() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET,ArmorDefinitions.DRAGON.defense(0),ArmorItem.Type.CHESTPLATE,ArmorDefinitions.DRAGON.defense(1),ArmorItem.Type.LEGGINGS,ArmorDefinitions.DRAGON.defense(2),ArmorItem.Type.BOOTS,ArmorDefinitions.DRAGON.defense(3)),ArmorDefinitions.DRAGON.enchantment(),SoundEvents.ARMOR_EQUIP_NETHERITE,()->net.minecraft.world.item.crafting.Ingredient.of(ModItems.PERUNITE.get()),List.of(new ArmorMaterial.Layer(id(ArmorDefinitions.DRAGON.materialId()))),ArmorDefinitions.DRAGON.toughness(),ArmorDefinitions.DRAGON.knockback()); }
    public static ArmorItem piece(ArmorItem.Type type) { return new ArmorItem(MATERIAL,type,new Item.Properties().durability(type.getDurability(38)).fireResistant().rarity(Rarity.EPIC)){
   @Override public ResourceLocation getArmorTexture(ItemStack s,Entity e,EquipmentSlot slot,ArmorMaterial.Layer layer,boolean inner){return id("textures/models/armor/dragon.png");}
   @Override public void appendHoverText(ItemStack s,TooltipContext c,List<net.minecraft.network.chat.Component> l,TooltipFlag f){l.add(net.minecraft.network.chat.Component.translatable(getDescriptionId()+".desc"));}
  }; }
    private DragonArmorFactory() { }
}
