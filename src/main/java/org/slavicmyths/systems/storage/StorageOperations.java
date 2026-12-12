package org.slavicmyths.systems.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.IntPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public final class StorageOperations {
    public enum Sort { NAME, COUNT, CATEGORY, RARITY }

    public static boolean matches(ItemStack stack, String query) {
        if (stack.isEmpty()) return false;
        String text = query.strip().toLowerCase(Locale.ROOT);
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (text.startsWith("@")) return id.getNamespace().contains(text.substring(1));
        if (text.startsWith("#")) return stack.getTags().anyMatch(tag ->
                tag.location().toString().contains(text.substring(1)));
        return text.isEmpty() || id.toString().contains(text)
                || stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(text);
    }

    public static void sort(Container inventory, IntPredicate pinned, Sort mode) {
        List<ItemStack> merged = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (pinned.test(slot)) continue;
            ItemStack remaining = inventory.getItem(slot).copy();
            for (ItemStack existing : merged) {
                if (!ItemStack.isSameItemSameComponents(existing, remaining)) continue;
                int moved = Math.min(remaining.getCount(), Math.min(existing.getMaxStackSize(),
                        inventory.getMaxStackSize()) - existing.getCount());
                existing.grow(moved);
                remaining.shrink(moved);
                if (remaining.isEmpty()) break;
            }
            while (!remaining.isEmpty()) {
                int moved = Math.min(remaining.getCount(), Math.min(remaining.getMaxStackSize(), inventory.getMaxStackSize()));
                if (moved <= 0) return;
                merged.add(remaining.copyWithCount(moved));
                remaining.shrink(moved);
            }
        }
        Comparator<ItemStack> name = Comparator.comparing(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        Comparator<ItemStack> order = switch (mode) {
            case NAME -> Comparator.comparing((ItemStack stack) -> stack.getHoverName().getString(),
                    String.CASE_INSENSITIVE_ORDER).thenComparing(name);
            case COUNT -> Comparator.comparingInt(ItemStack::getCount).reversed().thenComparing(name);
            case CATEGORY -> Comparator.comparing(StorageOperations::category).thenComparing(name);
            case RARITY -> Comparator.comparingInt((ItemStack stack) -> stack.getRarity().ordinal()).reversed().thenComparing(name);
        };
        merged.sort(order);
        int available = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) if (!pinned.test(slot)) available++;
        if (merged.size() > available) return;
        int next = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (!pinned.test(slot)) inventory.setItem(slot, next < merged.size() ? merged.get(next++) : ItemStack.EMPTY);
        }
        inventory.setChanged();
    }

    private static String category(ItemStack stack) {
        var item = stack.getItem();
        if (item instanceof net.minecraft.world.item.BlockItem) return "0_blocks";
        if (stack.has(net.minecraft.core.component.DataComponents.FOOD)) return "1_food";
        if (item instanceof net.minecraft.world.item.ArmorItem) return "2_armor";
        if (item instanceof net.minecraft.world.item.SwordItem || item instanceof net.minecraft.world.item.TridentItem
                || item instanceof net.minecraft.world.item.ProjectileWeaponItem
                || item instanceof net.minecraft.world.item.ShieldItem) return "3_weapons";
        if (item instanceof net.minecraft.world.item.DiggerItem || item instanceof net.minecraft.world.item.ShearsItem
                || item instanceof net.minecraft.world.item.HoeItem) return "4_tools";
        if (item instanceof net.minecraft.world.item.PotionItem) return "5_potions";
        return "6_other";
    }

    public static int insert(Container target, ItemStack source, boolean existingOnly, IntPredicate excluded) {
        if (source.isEmpty()) return 0;
        if (existingOnly) {
            boolean present = false;
            for (int i = 0; i < target.getContainerSize(); i++) {
                if (ItemStack.isSameItemSameComponents(target.getItem(i), source)) { present = true; break; }
            }
            if (!present) return 0;
        }
        int before = source.getCount();
        for (int pass = 0; pass < 2; pass++) {
            for (int slot = 0; slot < target.getContainerSize() && !source.isEmpty(); slot++) {
                if (excluded.test(slot) || !target.canPlaceItem(slot, source)) continue;
                ItemStack old = target.getItem(slot);
                if (pass == 0 ? old.isEmpty() : !old.isEmpty()) continue;
                if (!old.isEmpty() && !ItemStack.isSameItemSameComponents(old, source)) continue;
                int moved = Math.min(source.getCount(), Math.min(source.getMaxStackSize(), target.getMaxStackSize())
                        - old.getCount());
                if (moved <= 0) continue;
                target.setItem(slot, old.isEmpty() ? source.copyWithCount(moved) : old.copyWithCount(old.getCount() + moved));
                source.shrink(moved);
            }
        }
        return before - source.getCount();
    }

    private StorageOperations() {}
}
