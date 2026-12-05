package org.slavicmyths.storage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.LoadingModList;

/** Real vanilla ItemStacks and NBT, no world, player, game launch or mod registry bootstrap. */
public final class StoragePersistenceOffline {
    private static int checks;

    private static void need(boolean condition, String label) {
        checks++;
        if (!condition) {
            throw new AssertionError(label);
        }
    }

    private static NonNullList<ItemStack> slots(int count) {
        return NonNullList.withSize(count, ItemStack.EMPTY);
    }

    private static int count(List<ItemStack> stacks) {
        return stacks.stream().mapToInt(ItemStack::getCount).sum();
    }

    private static void sacks(HolderLookup.Provider provider) {
        var items = slots(5);
        items.set(0, new ItemStack(Items.APPLE, 99));
        items.set(1, new ItemStack(Items.APPLE, 99));
        items.set(2, new ItemStack(Items.APPLE, 99));
        items.set(3, new ItemStack(Items.APPLE, 53));
        var overflow = new ArrayList<ItemStack>();
        var legacy = new CompoundTag();
        StoragePersistence.saveSackOverflow(legacy, provider, List.of(new ItemStack(Items.BREAD, 2)));
        StoragePersistence.loadSackOverflow(legacy, provider, items, overflow, ItemStack::getMaxStackSize);
        need(count(items) == 320, "legacy items fill five stacks");
        need(items.stream().allMatch(s -> s.is(Items.APPLE) && s.getCount() == 64), "stack bounds");
        need(overflow.size() == 2 && overflow.get(0).is(Items.BREAD)
                && overflow.get(0).getCount() == 2, "previous overflow preserved first");
        need(overflow.get(1).is(Items.APPLE) && overflow.get(1).getCount() == 30, "new overflow conserved");
        need(count(items) + count(overflow) == 352, "no loss or duplication");
        var migrated = new CompoundTag();
        StoragePersistence.saveSackOverflow(migrated, provider, overflow);
        StoragePersistence.loadSackOverflow(migrated, provider, items, overflow, ItemStack::getMaxStackSize);
        need(count(items) == 320 && count(overflow) == 32 && overflow.size() == 2, "second load idempotent");
        var repeated = new CompoundTag();
        StoragePersistence.saveSackOverflow(repeated, provider, overflow);
        need(migrated.equals(repeated), "overflow NBT round trip");

        var mixed = slots(5);
        var named = new ItemStack(Items.APPLE, 80);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Legacy named apple"));
        mixed.set(0, named);
        mixed.set(1, new ItemStack(Items.APPLE, 70));
        mixed.set(2, new ItemStack(Items.EGG, 17));
        StoragePersistence.loadSackOverflow(new CompoundTag(), provider, mixed, overflow, ItemStack::getMaxStackSize);
        need(count(mixed) + count(overflow) == 167, "component-sensitive migration conserves count");
        need(count(mixed.stream().filter(s -> s.has(DataComponents.CUSTOM_NAME)).toList())
                + count(overflow.stream().filter(s -> s.has(DataComponents.CUSTOM_NAME)).toList()) == 80,
                "named items never merged with unnamed items");
        need(mixed.stream().allMatch(s -> s.isEmpty() || s.getCount() <= s.getMaxStackSize()),
                "per-item maximum respected");
        need(count(mixed.stream().filter(s -> s.is(Items.EGG)).toList())
                + count(overflow.stream().filter(s -> s.is(Items.EGG)).toList()) == 17, "egg count conserved");
    }

    private static void drying(HolderLookup.Provider provider) {
        var items = slots(4);
        items.set(0, new ItemStack(Items.APPLE));
        items.set(1, new ItemStack(Items.CARROT));
        int[] progress = {25, 50, 0, 0};
        int[] time = {100, 200, 0, 0};
        String[] recipes = {"slavicmyths:test_a", "slavicmyths:test_b", "", ""};
        var result = new ItemStack(Items.BREAD);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("Drying result"));
        ItemStack[] results = {result, new ItemStack(Items.CARROT), ItemStack.EMPTY, ItemStack.EMPTY};
        var tag = new CompoundTag();
        StoragePersistence.saveDrying(tag, provider, progress, time, recipes, results);

        int[] readProgress = new int[4], readTime = new int[4];
        String[] readRecipes = new String[4];
        ItemStack[] readResults = new ItemStack[4];
        StoragePersistence.loadDrying(tag, provider, items, readProgress, readTime, readRecipes, readResults);
        need(Arrays.equals(progress, readProgress) && Arrays.equals(time, readTime), "drying time round trip");
        need(Arrays.equals(recipes, readRecipes), "recipe IDs round trip");
        need(ItemStack.isSameItemSameComponents(result, readResults[0]), "result components round trip");
        var savedAgain = new CompoundTag();
        StoragePersistence.saveDrying(savedAgain, provider, readProgress, readTime, readRecipes, readResults);
        need(tag.equals(savedAgain), "drying NBT round trip");

        tag.putIntArray("DryTime", new int[]{Integer.MAX_VALUE, -7, 42});
        tag.putIntArray("DryProgress", new int[]{Integer.MAX_VALUE, 99, 60});
        StoragePersistence.loadDrying(tag, provider, items, readProgress, readTime, readRecipes, readResults);
        need(readTime[0] == 120000 && readProgress[0] == 120000, "duration and progress upper clamp");
        need(readTime[1] == 0 && readProgress[1] == 0, "negative duration clamp");
        need(readTime[2] == 0 && readProgress[2] == 42, "legacy empty slot behavior");
        need(readTime[3] == 0 && readProgress[3] == 0, "short legacy array behavior");
    }

    public static void main(String[] args) throws Exception {
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        sacks(provider);
        drying(provider);
        System.out.println("Storage persistence offline PASS: " + checks + " assertions; worlds launched: 0");
    }
}
