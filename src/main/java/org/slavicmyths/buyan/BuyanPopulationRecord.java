package org.slavicmyths.buyan;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persisted occupied resident slots; a completed slot remains consumed even if the NPC dies. */
final class BuyanPopulationRecord extends SavedData {
        private static final String DATA_NAME = "slavicmyths_buyan_population_v1";
        private final Map<Long, Long> occupied = new HashMap<>();

        static BuyanPopulationRecord get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(BuyanPopulationRecord::new, BuyanPopulationRecord::load), DATA_NAME);
        }

        private static BuyanPopulationRecord load(CompoundTag tag, HolderLookup.Provider registries) {
            BuyanPopulationRecord result = new BuyanPopulationRecord();
            ListTag sites = tag.getList("Sites", Tag.TAG_COMPOUND);
            for (int i = 0; i < sites.size(); ++i) {
                CompoundTag site = sites.getCompound(i);
                result.occupied.put(site.getLong("Key"), site.getLong("Mask"));
            }
            return result;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag sites = new ListTag();
            for (var entry : occupied.entrySet()) {
                CompoundTag site = new CompoundTag();
                site.putLong("Key", entry.getKey());
                site.putLong("Mask", entry.getValue());
                sites.add(site);
            }
            tag.put("Sites", sites);
            return tag;
        }

        boolean contains(long site, int slot) {
            return (occupied.getOrDefault(site, 0L) & (1L << slot)) != 0;
        }

        void mark(long site, int slot) {
            occupied.merge(site, 1L << slot, (a, b) -> a | b);
            setDirty();
        }
    }

