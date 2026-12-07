package org.slavicmyths.item;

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

/** Original tool/armor values, using target registries and incorrect-drop tags. */
public final class ModGear {
    public static final Tier PERUNITE = tier(850, 7, 2.5F, BlockTags.INCORRECT_FOR_IRON_TOOL, 13, () -> Ingredient.of(ModItems.PERUNITE.get()));
    public static final Tier SILVER = tier(220, 6, 2, BlockTags.INCORRECT_FOR_IRON_TOOL, 18, () -> Ingredient.of(ModItems.SILVER_INGOT.get()));
    public static final Tier BONE = tier(75, 4, 0, BlockTags.INCORRECT_FOR_WOODEN_TOOL, 5, () -> Ingredient.of(Items.BONE));
    private static Tier tier(int uses, float speed, float attack, TagKey<Block> incorrect, int enchantment, Supplier<Ingredient> repair) {
        return new Tier() {
            public int getUses() { return uses; }
            public float getSpeed() { return speed; }
            public float getAttackDamageBonus() { return attack; }
            public TagKey<Block> getIncorrectBlocksForDrops() { return incorrect; }
            public int getEnchantmentValue() { return enchantment; }
            public Ingredient getRepairIngredient() { return repair.get(); }
        };
    }
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = org.slavicmyths.content.armor.bootstrap.BaseArmorMaterials.ARMOR_MATERIALS;
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PERUNITE_ARMOR = org.slavicmyths.content.armor.bootstrap.BaseArmorMaterials.PERUNITE_ARMOR;
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GAMBESON = org.slavicmyths.content.armor.bootstrap.BaseArmorMaterials.GAMBESON;
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PLATE = org.slavicmyths.content.armor.bootstrap.BaseArmorMaterials.PLATE;
    private ModGear() { }
}
