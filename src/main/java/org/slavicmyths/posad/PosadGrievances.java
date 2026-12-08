package org.slavicmyths.posad;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persisted per-city guilt and one-time citizen slots; independent of chunks and player sessions. */
public final class PosadGrievances extends SavedData {
    public static final long FORGIVENESS_MILLIS = 900_000L;
    record City(Map<UUID,Long> guilty, Set<String> spawned) {}
    private final Map<UUID,City> cities = new HashMap<>();
    public PosadGrievances() { super(); }
    public static PosadGrievances get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(PosadGrievances::new, (tag, registry) -> {
            PosadGrievances result = new PosadGrievances();
            result.load(tag);
            return result;
        }), "slavicmyths_posad_residents");
    }
    private City city(UUID id) { return cities.computeIfAbsent(id, ignored -> new City(new HashMap<>(), new HashSet<>())); }
    public synchronized void attacked(UUID city, UUID player) {
        if (city == null || player == null) return;
        long deadline = Math.addExact(System.currentTimeMillis(), FORGIVENESS_MILLIS);
        city(city).guilty.put(player, deadline);
        setDirty();
    }
    public synchronized boolean hostile(UUID city, UUID player) {
        if (city == null || player == null) return false;
        City record = cities.get(city);
        if (record == null) return false;
        Long until = record.guilty.get(player);
        if (until == null) return false;
        if (System.currentTimeMillis() < until) return true;
        record.guilty.remove(player);
        setDirty();
        return false;
    }
    public synchronized boolean spawned(UUID city, String key) {
        City record = cities.get(city);
        return record != null && record.spawned.contains(key);
    }
    public synchronized boolean populated(UUID city) {
        City record=cities.get(city);
        return record!=null&&PosadPopulationPlan.roster().stream().allMatch(member->record.spawned.contains(member.key()));
    }
    /** Call only after server successfully inserted a real NPC. Deceased residents are not free loot farms. */
    public synchronized void markSpawned(UUID city, String key) {
        if (city(city).spawned.add(key)) setDirty();
    }
    private synchronized void load(CompoundTag root) {
        PosadGrievancePersistence.load(root, cities, this::city);
    }
    @Override public synchronized CompoundTag save(CompoundTag root, net.minecraft.core.HolderLookup.Provider registries) {
        return PosadGrievancePersistence.save(root, cities);
    }
}
