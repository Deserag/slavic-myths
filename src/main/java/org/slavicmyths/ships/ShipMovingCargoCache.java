package org.slavicmyths.ships;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Transient moving-container views. The current detached body remains authoritative. */
final class ShipMovingCargoCache {
    private final Map<Integer, SimpleContainer> movingCargoSlots = new HashMap<>();
    private final Map<Integer, SimpleContainerData> movingCargoHeat = new HashMap<>();
    private final Set<Integer> loadingMovingCargo = new HashSet<>();
    private final Supplier<ShipMovingContraption> body;
    private final BooleanSupplier removed;
    private final Predicate<Player> aboard;
    private final Supplier<HolderLookup.Provider> registries;

    ShipMovingCargoCache(Supplier<ShipMovingContraption> body, BooleanSupplier removed,
            Predicate<Player> aboard, Supplier<HolderLookup.Provider> registries) {
        this.body = body;
        this.removed = removed;
        this.aboard = aboard;
        this.registries = registries;
    }

    SimpleContainer slots(int index, int type, CompoundTag initial) {
        SimpleContainer existing = movingCargoSlots.get(index);
        if (existing != null) return existing;
        SimpleContainer slots = new SimpleContainer(type == 4 ? 3 : type == 8 ? 5 : 27) {
            @Override public boolean stillValid(Player viewer) {
                return body.get() != null && !removed.getAsBoolean()
                        && aboard.test(viewer);
            }
            @Override public void setChanged() {
                super.setChanged();
                if (loadingMovingCargo.contains(index) || body.get() == null) return;
                CompoundTag entry = body.get().cargoEntry(index);
                if (entry == null) return;
                CompoundTag be = entry.getCompound("BlockEntity").copy();
                ShipCargoPersistence.writeMovingItems(be, this, registries.get());
                body.get().updateCargoEntry(index, be);
            }
        };
        loadingMovingCargo.add(index);
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(
                slots.getContainerSize(), ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(initial, items, registries.get());
        for (int i = 0; i < items.size(); i++) slots.setItem(i, items.get(i));
        loadingMovingCargo.remove(index);
        movingCargoSlots.put(index, slots);
        return slots;
    }

    SimpleContainerData heat(int index, CompoundTag initial) {
        return ShipCargoPersistence.movingCargoHeat(movingCargoHeat, index, initial);
    }

    void clear() {
        movingCargoSlots.clear();
        movingCargoHeat.clear();
        loadingMovingCargo.clear();
    }

}
