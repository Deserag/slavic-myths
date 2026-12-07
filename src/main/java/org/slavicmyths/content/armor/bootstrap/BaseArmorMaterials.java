package org.slavicmyths.content.armor.bootstrap;
import org.slavicmyths.content.armor.ArmorDefinitions;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slavicmyths.registry.ModItems;
/** Sole owner of the existing base armor DeferredRegister; ModGear retains compatibility aliases. */
public final class BaseArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, "slavicmyths");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PERUNITE_ARMOR = ARMOR_MATERIALS.register(ArmorDefinitions.BASE_PERUNITE.materialId(), () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.BOOTS, ArmorDefinitions.BASE_PERUNITE.defense(3), ArmorItem.Type.LEGGINGS, ArmorDefinitions.BASE_PERUNITE.defense(2), ArmorItem.Type.CHESTPLATE, ArmorDefinitions.BASE_PERUNITE.defense(1), ArmorItem.Type.HELMET, ArmorDefinitions.BASE_PERUNITE.defense(0)),
            ArmorDefinitions.BASE_PERUNITE.enchantment(), SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.PERUNITE.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("slavicmyths", ArmorDefinitions.BASE_PERUNITE.materialId()))), ArmorDefinitions.BASE_PERUNITE.toughness(), ArmorDefinitions.BASE_PERUNITE.knockback()));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GAMBESON = armor(ArmorDefinitions.BASE_GAMBESON, false);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PLATE = armor(ArmorDefinitions.BASE_PLATE, true);
    private static DeferredHolder<ArmorMaterial, ArmorMaterial> armor(ArmorDefinitions.MaterialDefinition definition, boolean plate) {
        return ARMOR_MATERIALS.register(definition.materialId(), () -> new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, definition.defense(0), ArmorItem.Type.CHESTPLATE, definition.defense(1), ArmorItem.Type.LEGGINGS, definition.defense(2), ArmorItem.Type.BOOTS, definition.defense(3)),
                definition.enchantment(), plate ? SoundEvents.ARMOR_EQUIP_IRON : SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(plate ? Items.IRON_INGOT : Items.LEATHER),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("slavicmyths", definition.materialId()))), definition.toughness(), definition.knockback()));
    }
    private BaseArmorMaterials() { }
}
