package org.slavicmyths.ships;

import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Existing three-slot vessel smelting. Both raft and ship retain their native scheduling. */
final class VesselFurnaceRuntime {
    private VesselFurnaceRuntime() {}

    private static int fuelTicks(ItemStack fuel, boolean infernal) {
        if (infernal) return org.slavicmyths.infernalfurnace.InfernalFurnace.fuel(fuel)
                ? org.slavicmyths.infernalfurnace.InfernalFurnace.FUEL_INTERNAL_TICKS : 0;
        if (fuel.is(Items.COAL) || fuel.is(Items.CHARCOAL)) return 1600;
        if (fuel.is(Items.BLAZE_ROD)) return 2400;
        if (fuel.is(net.minecraft.tags.ItemTags.LOGS)
                || fuel.is(net.minecraft.tags.ItemTags.PLANKS)) return 300;
        if (fuel.is(Items.STICK)) return 100;
        return 0; // no untested container fuel, no disappearing buckets
    }

    static void tick(SimpleContainer slots, SimpleContainerData heat, boolean infernal,
            Supplier<Level> level, Supplier<HolderLookup.Provider> registries) {
        int lit = Math.max(0, heat.get(0) - 1);
        heat.set(0, lit);
        ItemStack source = slots.getItem(0), fuel = slots.getItem(1), output = slots.getItem(2);
        if (source.isEmpty()) { heat.set(2, 0); return; }
        var match = level.get().getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(source), level.get());
        if (match.isEmpty()) { heat.set(2, 0); return; }
        net.minecraft.world.item.crafting.SmeltingRecipe recipe = match.get().value();
        ItemStack result = recipe.assemble(
                new net.minecraft.world.item.crafting.SingleRecipeInput(source), registries.get());
        if (result.isEmpty() || (!output.isEmpty()
                && (!ItemStack.isSameItemSameComponents(output, result)
                || output.getCount() + result.getCount() > output.getMaxStackSize()))) {
            heat.set(2, 0);
            return;
        }
        if (lit == 0 && !fuel.isEmpty()) {
            int burn = fuelTicks(fuel, infernal);
            if (burn > 0) {
                fuel.shrink(1);
                heat.set(0, burn);
                heat.set(1, burn);
                lit = burn;
            }
        }
        if (lit > 0) {
            int progress = heat.get(2) + 1;
            int required = Math.max(1, recipe.getCookingTime());
            heat.set(3, required);
            if (progress >= required) {
                source.shrink(1);
                if (output.isEmpty()) slots.setItem(2, result.copy());
                else output.grow(result.getCount());
                heat.set(2, 0);
                slots.setChanged();
            } else heat.set(2, progress);
        } else heat.set(2, 0);
    }

}
