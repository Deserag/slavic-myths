package org.slavicmyths.systems.storage.traveler;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class TravelerBagDye extends CustomRecipe {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "slavicmyths");
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<TravelerBagDye>> SERIALIZER =
            SERIALIZERS.register("traveler_bag_dye", () -> new SimpleCraftingRecipeSerializer<>(TravelerBagDye::new));
    public static void register(IEventBus bus) { SERIALIZERS.register(bus); }
    public TravelerBagDye(CraftingBookCategory category) { super(category); }

    private static ItemStack result(CraftingInput input) {
        if (input.ingredientCount() != 2) return ItemStack.EMPTY;
        ItemStack bag = ItemStack.EMPTY;
        DyeItem dye = null;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) continue;
            if (TravelerBag.isBag(stack) && bag.isEmpty()) bag = stack;
            else if (stack.getItem() instanceof DyeItem item && dye == null) dye = item;
            else return ItemStack.EMPTY;
        }
        return bag.isEmpty() || dye == null ? ItemStack.EMPTY : TravelerBag.recolor(bag, dye.getDyeColor());
    }

    @Override public boolean matches(CraftingInput input, Level level) { return !result(input).isEmpty(); }
    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider lookup) { return result(input); }
    @Override public boolean canCraftInDimensions(int width, int height) { return width * height >= 2; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }
}
