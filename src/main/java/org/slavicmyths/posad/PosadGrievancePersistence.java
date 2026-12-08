package org.slavicmyths.posad;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.slavicmyths.posad.PosadGrievances.City;

/** Per-city guilt and resident roster schema. The SavedData owner retains synchronization. */
final class PosadGrievancePersistence {
    private PosadGrievancePersistence() {}

    static void load(CompoundTag root, Map<UUID, City> cities, Function<UUID, City> city) {
        cities.clear();
        for (Tag raw : root.getList("Cities", 10)) {
            CompoundTag tag = (CompoundTag) raw;
            if (!tag.hasUUID("Id")) continue;
            City record = city.apply(tag.getUUID("Id"));
            for (Tag item : tag.getList("Aggressors", 10)) {
                CompoundTag p = (CompoundTag) item;
                if (p.hasUUID("Player")) record.guilty().put(p.getUUID("Player"), p.getLong("Until"));
            }
            for (Tag key : tag.getList("Spawned", 8)) record.spawned().add(key.getAsString());
        }
    }

    static CompoundTag save(CompoundTag root, Map<UUID, City> cities) {
        ListTag list = new ListTag();
        for (var entry : cities.entrySet()) {
            CompoundTag city = new CompoundTag();
            city.putUUID("Id", entry.getKey());
            ListTag players = new ListTag();
            for (var p : entry.getValue().guilty().entrySet()) {
                CompoundTag aggressor = new CompoundTag();
                aggressor.putUUID("Player", p.getKey());
                aggressor.putLong("Until", p.getValue());
                players.add(aggressor);
            }
            city.put("Aggressors", players);
            ListTag spawned = new ListTag();
            for (String key : entry.getValue().spawned()) spawned.add(StringTag.valueOf(key));
            city.put("Spawned", spawned);
            list.add(city);
        }
        root.put("Cities", list);
        return root;
    }
}
