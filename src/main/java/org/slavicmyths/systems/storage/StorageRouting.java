package org.slavicmyths.systems.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.LockCode;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Routes only through already loaded storage, in a bounded batch on the server thread. */
final class StorageRouting {
    private static final int STACKS_PER_BATCH = 4;
    private static final IntPredicate NO_EXCLUSIONS = slot -> false;
    private record Destination(BlockPos pos, Container inventory) {}

    static int tick(ServerLevel level, ImprovedStorageTile source, int start) {
        List<Destination> candidates = nearby(level, source);
        if (candidates.isEmpty()) return start;
        List<Container> targets = candidates.stream().map(Destination::inventory).toList();
        int size = source.getContainerSize();
        int slot = start;
        int attempts = 0;
        for (int scanned = 0; scanned < size && attempts < STACKS_PER_BATCH; scanned++) {
            int current = slot;
            slot = (slot + 1) % size;
            ItemStack stack = source.getItem(current);
            if (source.pinned(current) || stack.isEmpty()) continue;
            attempts++;
            ItemStack remaining = stack.copy();
            routeStack(targets, remaining);
            int moved = stack.getCount() - remaining.getCount();
            if (moved > 0) {
                stack.shrink(moved);
                if (stack.isEmpty()) source.setItem(current, ItemStack.EMPTY);
                else source.setChanged();
            }
        }
        return slot;
    }

    record Stock(ItemStack sample, long count) {}

    static int withdraw(ServerLevel level, ImprovedStorageTile source, ItemStack sample, int amount,
                        net.minecraft.world.entity.player.Inventory inventory) {
        record Removal(Container chest, int slot, int count) {}
        var removals = new ArrayList<Removal>();
        int remaining = amount > 0 ? amount : amount == 0 ? sample.getMaxStackSize()
                : (sample.getMaxStackSize() + 1) / 2;
        int requested = remaining;
        for (Destination destination : nearby(level, source)) {
            Container chest = destination.inventory();
            IntPredicate pinned = excluded(chest);
            for (int slot = 0; slot < chest.getContainerSize() && remaining > 0; slot++) {
                ItemStack stack = chest.getItem(slot);
                if (pinned.test(slot) || !ItemStack.isSameItemSameComponents(sample, stack)) continue;
                int count = Math.min(remaining, stack.getCount());
                removals.add(new Removal(chest, slot, count));
                remaining -= count;
            }
            if (remaining == 0) break;
        }
        int count = requested - remaining;
        if (count == 0 || amount > 0 && remaining > 0) return 0;
        var destination = new net.minecraft.world.SimpleContainer(inventory.items.size());
        for (int i = 0; i < destination.getContainerSize(); i++) destination.setItem(i, inventory.getItem(i).copy());
        if (StorageOperations.insert(destination, sample.copyWithCount(count), false, NO_EXCLUSIONS) != count) return 0;
        for (Removal removal : removals) {
            removal.chest().removeItem(removal.slot(), removal.count());
            removal.chest().setChanged();
        }
        for (int i = 0; i < destination.getContainerSize(); i++) inventory.setItem(i, destination.getItem(i));
        inventory.setChanged();
        return count;
    }

    static List<Stock> stock(ServerLevel level, ImprovedStorageTile source) {
        // The key compares item and components, ignoring stack count.
        var grouped = new it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenCustomHashMap<ItemStack>(
                ItemStackLinkedStrategy.INSTANCE);
        for (Destination destination : nearby(level, source)) {
            Container inventory = destination.inventory();
            IntPredicate pinned = excluded(inventory);
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && !pinned.test(i)) grouped.addTo(stack.copyWithCount(1), stack.getCount());
            }
        }
        return grouped.object2LongEntrySet().stream().map(e -> new Stock(e.getKey(), e.getLongValue()))
                .sorted(Comparator.comparing(s -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.sample().getItem())))
                .toList();
    }

    private enum ItemStackLinkedStrategy implements it.unimi.dsi.fastutil.Hash.Strategy<ItemStack> {
        INSTANCE;
        public int hashCode(ItemStack stack) { return stack == null ? 0 : ItemStack.hashItemAndComponents(stack); }
        public boolean equals(ItemStack a, ItemStack b) { return a == b || a != null && b != null && ItemStack.isSameItemSameComponents(a, b); }
    }

    static void routeStack(List<Container> targets, ItemStack remaining) {
        // Establish the item's home before considering any empty or mixed overflow chest.
        for (Container target : targets) {
            if (remaining.isEmpty()) return;
            StorageOperations.insert(target, remaining, true, excluded(target));
        }
        for (Container target : targets) {
            if (remaining.isEmpty()) return;
            if (target.isEmpty()) StorageOperations.insert(target, remaining, false, excluded(target));
        }
        for (Container target : targets) {
            if (remaining.isEmpty()) return;
            StorageOperations.insert(target, remaining, false, excluded(target));
        }
    }

    private static IntPredicate excluded(Container target) {
        return target instanceof ImprovedStorageTile tile ? tile::pinned : NO_EXCLUSIONS;
    }

    private static List<Destination> nearby(ServerLevel level, ImprovedStorageTile source) {
        BlockPos origin = source.getBlockPos();
        int radius = source.tier.routingRadius();
        List<Destination> targets = new ArrayList<>();
        for (int x = (origin.getX() - radius) >> 4; x <= (origin.getX() + radius) >> 4; x++) {
            for (int z = (origin.getZ() - radius) >> 4; z <= (origin.getZ() + radius) >> 4; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity candidate : chunk.getBlockEntities().values()) {
                    BlockPos pos = candidate.getBlockPos();
                    if (candidate == source || candidate.isRemoved()
                            || origin.distSqr(pos) > (double) radius * radius) continue;
                    Container inventory = destination(level, candidate, origin, radius);
                    if (inventory != null) targets.add(new Destination(pos, inventory));
                }
            }
        }
        targets.sort(Comparator.comparingDouble((Destination d) -> origin.distSqr(d.pos()))
                .thenComparingLong(d -> d.pos().asLong()));
        return targets;
    }

    private static Container destination(ServerLevel level, BlockEntity entity, BlockPos origin, int radius) {
        if (entity instanceof ImprovedStorageTile tile)
            return !tile.routing && !tile.hasViewers() && unlocked(tile) ? tile : null;
        if (!(entity instanceof ChestBlockEntity chest) || !available(level, chest)) return null;
        var state = chest.getBlockState();
        var half = state.getValue(ChestBlock.TYPE);
        if (half == ChestType.SINGLE) return chest;
        BlockPos otherPos = chest.getBlockPos().relative(ChestBlock.getConnectedDirection(state));
        var otherChunk = level.getChunkSource().getChunkNow(otherPos.getX() >> 4, otherPos.getZ() >> 4);
        if (otherChunk == null || !(otherChunk.getBlockEntities().get(otherPos) instanceof ChestBlockEntity other)
                || !available(level, other)) return null;
        var otherState = other.getBlockState();
        if (otherState.getBlock() != state.getBlock() || otherState.getValue(ChestBlock.TYPE) == ChestType.SINGLE
                || otherState.getValue(ChestBlock.TYPE) == half
                || !otherPos.relative(ChestBlock.getConnectedDirection(otherState)).equals(chest.getBlockPos())) return null;
        double distance = origin.distSqr(chest.getBlockPos());
        double otherDistance = origin.distSqr(otherPos);
        if (otherDistance <= (double) radius * radius
                && (otherDistance < distance || otherDistance == distance && half == ChestType.RIGHT)) return null;
        return new CompoundContainer(chest, other);
    }

    private static boolean available(ServerLevel level, ChestBlockEntity chest) {
        return !chest.isRemoved() && chest.getLootTable() == null && unlocked(chest)
                && ChestBlockEntity.getOpenCount(level, chest.getBlockPos()) == 0;
    }

    static boolean unlocked(BlockEntity entity) {
        return LockCode.NO_LOCK.equals(entity.collectComponents().getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK));
    }

    private StorageRouting() {}
}
