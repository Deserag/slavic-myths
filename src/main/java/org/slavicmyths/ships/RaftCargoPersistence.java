package org.slavicmyths.ships;

import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;

/** Legacy raft-specific cargo schema; distinct from the FirstShip module format. */
final class RaftCargoPersistence {
    private RaftCargoPersistence() {}

    static ListTag modulesForSaving(Map<Integer, SimpleContainer> inventories, Map<Integer, Integer> kinds,
            Map<Integer, SimpleContainerData> smelting, Supplier<HolderLookup.Provider> registries) {
        ListTag modules = new ListTag();
        HolderLookup.Provider provider = registries.get();
        for (var entry : inventories.entrySet()) {
            CompoundTag module = new CompoundTag();
            module.putInt("Tile", entry.getKey());
            module.putInt("Kind", kinds.getOrDefault(entry.getKey(), 0));
            module.put("Items", entry.getValue().createTag(provider));
            if (smelting.containsKey(entry.getKey())) {
                SimpleContainerData data = smelting.get(entry.getKey());
                module.putIntArray("FurnaceTicks", new int[]{data.get(0), data.get(1), data.get(2), data.get(3)});
            }
            modules.add(module);
        }
        return modules;
    }

    static void unpackModules(CompoundTag tag, Map<Integer, SimpleContainer> inventories,
            Map<Integer, Integer> kinds, Map<Integer, SimpleContainerData> smelting,
            IntSupplier width, IntSupplier length, Supplier<HolderLookup.Provider> registries) {
        inventories.clear();
        kinds.clear();
        smelting.clear();
        ListTag modules = tag.getList("Raft2511Modules", Tag.TAG_COMPOUND);
        for (int i = 0; i < modules.size() && i < width.getAsInt() * length.getAsInt(); i++) {
            CompoundTag module = modules.getCompound(i);
            int tile = module.getInt("Tile"), kind = module.getInt("Kind");
            if (tile < 0 || tile >= width.getAsInt() * length.getAsInt() || (kind < 1 || kind > 4) || kinds.containsKey(tile)) continue;
            SimpleContainer inventory = new SimpleContainer(kind == 4 ? 3 : 27);
            inventory.fromTag(module.getList("Items", Tag.TAG_COMPOUND), registries.get());
            kinds.put(tile, kind);
            inventories.put(tile, inventory);
            if (kind == 4) {
                SimpleContainerData data = new SimpleContainerData(4);
                int[] ticks = module.getIntArray("FurnaceTicks");
                for (int j = 0; j < Math.min(4, ticks.length); j++) data.set(j, Math.max(0, ticks[j]));
                smelting.put(tile, data);
            }
        }
    }

    static boolean validatePacked(CompoundTag packed, IntSupplier width, IntSupplier length,
            Supplier<HolderLookup.Provider> registries) {
        ListTag modules = packed.getList("Raft2511Modules", Tag.TAG_COMPOUND);
        if (modules.size() > width.getAsInt() * length.getAsInt()) return false;
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (int i = 0; i < modules.size(); i++) {
            CompoundTag module = modules.getCompound(i);
            int tile = module.getInt("Tile"), kind = module.getInt("Kind");
            if (tile < 0 || tile >= width.getAsInt() * length.getAsInt() || (kind < 1 || kind > 4) || !seen.add(tile) ||
                    !module.contains("Items", Tag.TAG_LIST) ||
                    module.getList("Items", Tag.TAG_COMPOUND).size() > (kind == 4 ? 3 : 27)) return false;
            // Never silently convert corrupted or unsupported ItemStack data to EMPTY
            // during placement. Round-trip each container before we spawn the vessel.
            try {
                ListTag stored = module.getList("Items", Tag.TAG_COMPOUND);
                SimpleContainer check = new SimpleContainer(kind == 4 ? 3 : 27);
                check.fromTag(stored, registries.get());
                if (!stored.equals(check.createTag(registries.get()))) return false;
            } catch (RuntimeException invalidCargo) {
                return false;
            }
        }
        return true;
    }
}
