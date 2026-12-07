package org.slavicmyths.ships;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Legacy module payload and moving inventory/heat encoding. Commit and quarantine remain native. */
final class ShipCargoPersistence {
    private static final int CELLS = ShipModuleGrid.CELLS;
    private ShipCargoPersistence() {}

    record DecodedModules(Map<Integer, SimpleContainer> loaded, Map<Integer, Integer> types,
                          Map<Integer, SimpleContainerData> heatMap) {}

    static ListTag storeModules(HolderLookup.Provider registries, Map<Integer, Integer> kind,
            Map<Integer, SimpleContainer> inventory, Map<Integer, SimpleContainerData> furnaces) {
        ListTag list = new ListTag();
        for (var entry : kind.entrySet()) {
            int tile = entry.getKey(), type = entry.getValue();
            SimpleContainer slots = inventory.get(tile);
            if (slots == null) continue;
            CompoundTag data = new CompoundTag();
            data.putInt("Cell", tile);
            data.putInt("Kind", type);
            data.put("Items", slots.createTag(registries));
            SimpleContainerData heat = furnaces.get(tile);
            if (heat != null) data.putIntArray("Heat", new int[]{heat.get(0), heat.get(1), heat.get(2), heat.get(3)});
            list.add(data);
        }
        return list;
    }

    static DecodedModules decodeModules(CompoundTag pack, Supplier<HolderLookup.Provider> registries) {
        ListTag list = pack.getList("Modules", Tag.TAG_COMPOUND);
        if (list.size() > CELLS * 2) return null;
        Map<Integer, SimpleContainer> loaded = new HashMap<>();
        Map<Integer, Integer> types = new HashMap<>();
        Map<Integer, SimpleContainerData> heatMap = new HashMap<>();
        Set<Integer> seen = new HashSet<>();
        try {
            for (int i = 0; i < list.size(); i++) {
                CompoundTag value = list.getCompound(i);
                int tile = value.getInt("Cell"), type = value.getInt("Kind");
                if (tile < 0 || tile >= CELLS * 2 || type < 1 || type > 4 || !seen.add(tile)
                        || !value.contains("Items", Tag.TAG_LIST)) return null;
                int x = tile % FirstShipHull.WIDTH, z = (tile % CELLS) / FirstShipHull.WIDTH;
                double localX = x + .5D - FirstShipHull.WIDTH / 2D;
                double localZ = z + .5D - FirstShipHull.LENGTH / 2D;
                if (ShipModuleGrid.tileAt(localX, localZ, tile / CELLS) != tile) return null;
                ListTag stored = value.getList("Items", Tag.TAG_COMPOUND);
                if (stored.size() > (type == 4 ? 3 : 27)) return null;
                SimpleContainer slots = new SimpleContainer(type == 4 ? 3 : 27);
                slots.fromTag(stored, registries.get());
                if (!stored.equals(slots.createTag(registries.get()))) return null;
                loaded.put(tile, slots);
                types.put(tile, type);
                if (type == 4) {
                    SimpleContainerData heat = new SimpleContainerData(4);
                    int[] ticks = value.getIntArray("Heat");
                    for (int n = 0; n < Math.min(4, ticks.length); n++) heat.set(n, Math.max(0, ticks[n]));
                    heatMap.put(tile, heat);
                }
            }
        } catch (RuntimeException malformed) { return null; }
        return new DecodedModules(loaded, types, heatMap);
    }

    static void writeMovingItems(CompoundTag be, SimpleContainer slots, Supplier<HolderLookup.Provider> registries) {
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(
                slots.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) items.set(i, slots.getItem(i).copy());
        net.minecraft.world.ContainerHelper.saveAllItems(be, items, registries.get());
    }

    static SimpleContainerData movingCargoHeat(Map<Integer, SimpleContainerData> movingCargoHeat, int index, CompoundTag initial) {
        return movingCargoHeat.computeIfAbsent(index, ignored -> {
            SimpleContainerData data = new SimpleContainerData(4);
            int[] values = initial.getIntArray("FirstShipHeat");
            if (values.length == 0) values = new int[]{
                    initial.getShort("BurnTime"), initial.getShort("BurnTime"),
                    initial.getShort("CookTime"), initial.getShort("CookTimeTotal")};
            for (int i = 0; i < Math.min(4, values.length); i++) data.set(i, values[i]);
            return data;
        });
    }
}
