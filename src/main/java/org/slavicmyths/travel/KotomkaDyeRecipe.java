package org.slavicmyths.travel;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Exact replacement color, not leather-style blending; the complete original stack is copied. */
public final class KotomkaDyeRecipe extends CustomRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "slavicmyths");
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<KotomkaDyeRecipe>> SERIALIZER =
            SERIALIZERS.register("kotomka_dye", () -> new SimpleCraftingRecipeSerializer<>(KotomkaDyeRecipe::new));

    public KotomkaDyeRecipe(CraftingBookCategory category) { super(category); }

    private static ItemStack result(CraftingInput input) {
        ItemStack bag = ItemStack.EMPTY;
        DyeItem dye = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof KotomkaItem && bag.isEmpty() && stack.getCount() == 1) bag = stack;
            else if (stack.getItem() instanceof DyeItem item && dye == null) dye = item;
            else return ItemStack.EMPTY;
        }
        if (bag.isEmpty() || dye == null) return ItemStack.EMPTY;
        return KotomkaItem.recolor(bag, dye.getDyeColor());
    }

    @Override public boolean matches(CraftingInput input, Level level) { return !result(input).isEmpty(); }
    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider lookup) { return result(input); }
    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 2; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }
}
