package org.slavicmyths.flight;

import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Native nine-slot flying mortar cargo copy and bounded restore. No item or registry ownership. */
final class FlightCargoPersistence {
    private FlightCargoPersistence() {}

    static NonNullList<ItemStack> copy(SimpleContainer cargo) {
        var items = NonNullList.withSize(9, ItemStack.EMPTY);
        for (int i = 0; i < 9; i++) items.set(i, cargo.getItem(i).copy());
        return items;
    }

    static void restore(SimpleContainer cargo, NonNullList<ItemStack> items) {
        for (int i = 0; i < 9; i++) {
            ItemStack item = items.get(i);
            if (!item.isEmpty()) item.setCount(Math.min(item.getCount(), item.getMaxStackSize()));
            cargo.setItem(i, item);
        }
    }
}
