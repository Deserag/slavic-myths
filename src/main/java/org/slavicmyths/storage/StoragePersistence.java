package org.slavicmyths.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

/**
 * Household storage NBT codec and legacy migration.
 * The tile owns state, lifecycle, dirty marking and world effects.
 * Existing NBT keys and migration order are intentionally preserved.
 */
final class StoragePersistence {
    private StoragePersistence() {}

    static void saveSackOverflow(CompoundTag tag, HolderLookup.Provider provider, List<ItemStack> overflow) {
        if (overflow.isEmpty()) {
            return;
        }
        var encoded = new ListTag();
        for (var stack : overflow) {
            encoded.add(stack.save(provider));
        }
        tag.put("SackOverflow", encoded);
    }

    static void loadSackOverflow(CompoundTag tag, HolderLookup.Provider provider,
                                 NonNullList<ItemStack> items, List<ItemStack> overflow,
                                 ToIntFunction<ItemStack> stackLimit) {
        overflow.clear();
        for (var entry : tag.getList("SackOverflow", 10)) {
            overflow.add(ItemStack.parseOptional(provider, (CompoundTag) entry));
        }
        if (items.stream().noneMatch(stack -> stack.getCount() > stackLimit.applyAsInt(stack))) {
            return;
        }
        var legacy = new ArrayList<ItemStack>();
        for (var stack : items) {
            if (!stack.isEmpty()) {
                legacy.add(stack.copy());
            }
        }
        items.clear();
        for (var stack : legacy) {
            for (int i = 0; i < items.size() && !stack.isEmpty(); i++) {
                var old = items.get(i);
                if (!old.isEmpty() && !ItemStack.isSameItemSameComponents(old, stack)) {
                    continue;
                }
                int take = Math.min(stack.getCount(), stackLimit.applyAsInt(stack) - old.getCount());
                if (take > 0) {
                    if (old.isEmpty()) {
                        items.set(i, stack.copyWithCount(take));
                    } else {
                        old.grow(take);
                    }
                    stack.shrink(take);
                }
            }
            if (!stack.isEmpty()) {
                overflow.add(stack.copy());
            }
        }
    }

    static void saveDrying(CompoundTag tag, HolderLookup.Provider provider,
                           int[] progress, int[] time, String[] recipes, ItemStack[] results) {
        tag.putIntArray("DryProgress", progress);
        tag.putIntArray("DryTime", time);
        for (int i = 0; i < DryingRules.SLOT_COUNT; i++) {
            tag.putString("DryRecipe" + i, recipes[i]);
            if (!results[i].isEmpty()) {
                tag.put("DryResult" + i, results[i].save(provider));
            }
        }
    }

    static void loadDrying(CompoundTag tag, HolderLookup.Provider provider, NonNullList<ItemStack> items,
                           int[] progress, int[] time, String[] recipes, ItemStack[] results) {
        int[] savedProgress = tag.getIntArray("DryProgress");
        int[] savedTime = tag.getIntArray("DryTime");
        for (int i = 0; i < DryingRules.SLOT_COUNT; i++) {
            time[i] = i < savedTime.length ? DryingRules.savedDuration(savedTime[i]) : 0;
            progress[i] = i < savedProgress.length ? DryingRules.savedProgress(savedProgress[i], time[i]) : 0;
            results[i] = ItemStack.parseOptional(provider, tag.getCompound("DryResult" + i));
            recipes[i] = tag.getString("DryRecipe" + i);
            if (items.get(i).isEmpty() || results[i].isEmpty()) {
                time[i] = 0;
            }
        }
    }
}
