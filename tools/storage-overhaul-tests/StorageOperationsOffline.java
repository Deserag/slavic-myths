package org.slavicmyths.systems.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.LoadingModList;

public final class StorageOperationsOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    private static List<ItemStack> snapshot(SimpleContainer container) {
        List<ItemStack> result = new ArrayList<>();
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) result.add(stack.copy());
        }
        return result;
    }
    private static void conserved(List<ItemStack> before, List<ItemStack> after) {
        List<ItemStack> types = new ArrayList<>(before);
        types.addAll(after);
        for (ItemStack type : types) {
            int left = before.stream().filter(s -> ItemStack.isSameItemSameComponents(s, type)).mapToInt(ItemStack::getCount).sum();
            int right = after.stream().filter(s -> ItemStack.isSameItemSameComponents(s, type)).mapToInt(ItemStack::getCount).sum();
            need(left == right, "item/component quantity conserved");
        }
    }
    private static void sorting() {
        Random random = new Random(28121996L);
        for (StorageTier tier : StorageTier.values()) for (int trial = 0; trial < 30; trial++) {
            SimpleContainer container = new SimpleContainer(tier.slots);
            for (int slot = 0; slot < tier.slots; slot++) {
                ItemStack stack = switch (random.nextInt(6)) {
                    case 0 -> new ItemStack(Items.COBBLESTONE, 1 + random.nextInt(64));
                    case 1 -> new ItemStack(Items.APPLE, 1 + random.nextInt(64));
                    case 2 -> new ItemStack(Items.EGG, 1 + random.nextInt(16));
                    case 3 -> new ItemStack(Items.IRON_SWORD);
                    case 4 -> ItemStack.EMPTY;
                    default -> new ItemStack(Items.APPLE, 1 + random.nextInt(64));
                };
                if (!stack.isEmpty() && random.nextBoolean()) stack.set(DataComponents.CUSTOM_NAME, Component.literal("name " + slot % 3));
                if (stack.isDamageableItem()) stack.setDamageValue(random.nextInt(20));
                container.setItem(slot, stack);
            }
            for (StorageOperations.Sort mode : StorageOperations.Sort.values()) {
                List<ItemStack> before = snapshot(container);
                ItemStack pinned = container.getItem(7).copy();
                StorageOperations.sort(container, slot -> slot == 7, mode);
                conserved(before, snapshot(container));
                need(ItemStack.matches(pinned, container.getItem(7)), "pinned slot untouched");
                boolean gap = false;
                for (int slot = 0; slot < tier.slots; slot++) {
                    ItemStack stack = container.getItem(slot);
                    need(stack.isEmpty() || stack.getCount() <= stack.getMaxStackSize(), "vanilla stack bounds");
                    if (slot == 7) continue;
                    if (stack.isEmpty()) gap = true;
                    else need(!gap, "all movable items precede empty slots");
                }
                List<ItemStack> first = snapshot(container);
                StorageOperations.sort(container, slot -> slot == 7, mode);
                conserved(first, snapshot(container));
                for (int i = 0; i < first.size(); i++) need(ItemStack.matches(first.get(i), snapshot(container).get(i)), "sort idempotent");
            }
        }
    }
    private static void transfers() {
        SimpleContainer target = new SimpleContainer(2);
        target.setItem(0, new ItemStack(Items.APPLE, 60));
        ItemStack input = new ItemStack(Items.APPLE, 12);
        need(StorageOperations.insert(target, input, true, slot -> false) == 12, "partial stacks first");
        need(target.getItem(0).getCount() == 64 && target.getItem(1).getCount() == 8 && input.isEmpty(), "exact transfer");
        input = new ItemStack(Items.EGG, 10);
        need(StorageOperations.insert(target, input, true, slot -> false) == 0 && input.getCount() == 10, "matching-only rejects new item");
        target.clearContent();
        target.setItem(0, new ItemStack(Items.EGG, 15));
        need(StorageOperations.insert(target, input, false, slot -> slot == 1) == 1, "excluded empty slot reserved");
        need(input.getCount() == 9 && target.getItem(0).getCount() == 16, "egg stack limit");
        ItemStack named = new ItemStack(Items.EGG, 4);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("unique"));
        need(StorageOperations.insert(target, named, true, slot -> false) == 0, "components define matching");
        SimpleContainer filter = new SimpleContainer(1) {
            @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(Items.APPLE); }
        };
        need(StorageOperations.insert(filter, named, false, slot -> false) == 0 && named.getCount() == 4, "target policy enforced");
        filter.setItem(0, new ItemStack(Items.APPLE, 64));
        ItemStack apples = new ItemStack(Items.APPLE, 5);
        need(StorageOperations.insert(filter, apples, false, slot -> false) == 0 && apples.getCount() == 5, "full inventory conserved");
        need(StorageOperations.matches(apples, "minecraft:apple"), "ID search");
        need(StorageOperations.matches(apples, "@minecraft"), "namespace search");
        need(!StorageOperations.matches(apples, "@slavicmyths"), "namespace exclusion");
        need(StorageOperations.matches(apples, "APPLE"), "case-insensitive name search");
        SimpleContainer legacy = new SimpleContainer(2);
        legacy.setItem(0, new ItemStack(Items.APPLE));
        legacy.getItem(0).setCount(200);
        legacy.setItem(1, new ItemStack(Items.COBBLESTONE));
        legacy.getItem(1).setCount(200);
        List<ItemStack> oversized = snapshot(legacy);
        StorageOperations.sort(legacy, slot -> false, StorageOperations.Sort.NAME);
        conserved(oversized, snapshot(legacy));
        need(legacy.getItem(0).getCount() == 200 && legacy.getItem(1).getCount() == 200,
                "insufficient space never truncates legacy stacks");
        SimpleContainer small = new SimpleContainer(2) {
            @Override public int getMaxStackSize() { return 16; }
        };
        small.setItem(0, new ItemStack(Items.APPLE, 12));
        small.setItem(1, new ItemStack(Items.APPLE, 10));
        StorageOperations.sort(small, slot -> false, StorageOperations.Sort.NAME);
        need(small.getItem(0).getCount() == 16 && small.getItem(1).getCount() == 6,
                "container limits preserved during compaction");
    }
    private static void routing() {
        SimpleContainer empty = new SimpleContainer(1);
        SimpleContainer home = new SimpleContainer(1);
        home.setItem(0, new ItemStack(Items.APPLE, 60));
        ItemStack input = new ItemStack(Items.APPLE, 8);
        StorageRouting.routeStack(List.of(empty, home), input);
        need(home.getItem(0).getCount() == 64 && empty.getItem(0).getCount() == 4 && input.isEmpty(),
                "existing stacks precede nearer empty chests");
        ItemStack eggs = new ItemStack(Items.EGG, 10);
        StorageRouting.routeStack(List.of(empty, home), eggs);
        need(eggs.getCount() == 10, "no capacity leaves the input intact");
        SimpleContainer mixed = new SimpleContainer(2);
        mixed.setItem(0, new ItemStack(Items.APPLE));
        SimpleContainer spare = new SimpleContainer(1);
        StorageRouting.routeStack(List.of(mixed, spare), eggs);
        need(mixed.getItem(1).isEmpty() && spare.getItem(0).getCount() == 10 && eggs.isEmpty(),
                "new item gets an empty chest before mixing");
    }

    public static void main(String[] args) {
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        sorting();
        transfers();
        routing();
        System.out.println("Storage operations PASS: " + checks + " assertions; worlds launched: 0");
    }
}
