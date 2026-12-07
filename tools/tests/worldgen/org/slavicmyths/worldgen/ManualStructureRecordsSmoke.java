package org.slavicmyths.worldgen;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Actual saved-data payload and index fixtures, without world or game bootstrap. */
public final class ManualStructureRecordsSmoke {
    private static int assertions;

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual))
            throw new AssertionError(expected + " != " + actual);
        assertions++;
    }

    private static List<UUID> ids(List<ManualStructureRecords.Entry> entries) {
        return entries.stream().map(ManualStructureRecords.Entry::id).toList();
    }

    private static List<Integer> coords(BoundingBox b) {
        return List.of(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ());
    }

    private static CompoundTag legacy(UUID id, String family, int tier, BlockPos arrival) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("Family", family);
        tag.putInt("Tier", tier);
        tag.putLong("Arrival", arrival.asLong());
        return tag;
    }

    private static void checkSearch() {
        var data = new ManualStructureRecords();
        var origin = new BlockPos(0, 64, 0);
        UUID first = new UUID(1, 1), tie = new UUID(1, 2), outside = new UUID(1, 3);
        UUID wrongFamily = new UUID(1, 4), wrongTier = new UUID(1, 5), vertical = new UUID(1, 6);
        // Deliberately separate arrival from bounds: the generic selector must not impose native validation.
        var bounds = new BoundingBox(0, 64, 0, 0, 64, 0);
        data.add(first, "kurgan", 1, new BlockPos(-1024, 64, 0), bounds);
        data.add(tie, "kurgan", 1, new BlockPos(1024, 64, 0), bounds);
        data.add(outside, "kurgan", 1, new BlockPos(1025, 64, 0), bounds);
        data.add(wrongFamily, "construction", 1, origin, bounds);
        data.add(wrongTier, "kurgan", 2, origin, bounds);
        data.add(vertical, "kurgan", 1, new BlockPos(0, 1089, 0), bounds);
        equal(first, SavedSiteSearch.nearestTier(data.entries(), origin, "kurgan", 1).orElseThrow().id());
        equal(wrongTier, SavedSiteSearch.nearestFamily(data.entries(), origin, "kurgan").orElseThrow().id());
        var visited = new java.util.ArrayList<UUID>();
        var result = SavedSiteSearch.nearest(data.entries(), origin, 1024,
                e -> e.family().equals("kurgan") && e.tier() == 1,
                e -> { visited.add(e.id()); return !e.id().equals(first); });
        equal(tie, result.orElseThrow().id());
        equal(List.of(first, tie), visited);
        equal(true, SavedSiteSearch.nearest(data.entries(), origin, 1023,
                e -> e.family().equals("kurgan") && e.tier() == 1, e -> true).isEmpty());
        equal(true, SavedSiteSearch.nearestFamily(data.entries(), origin, "missing").isEmpty());
    }

    private static void checkPriority() {
        var ids = List.of("chud_city", "chud_abandoned", "serpent_hill", "desert_trial_dungeon",
                "badlands_trial_dungeon", "badlands_mountain_mine", "basilisk_temple",
                "malachite_kingdom", "morovoy_raven_arena", "morovoy_fire_zmey_arena",
                "posad", "bandit_camp", "kurgan", "morovoy_raven_arena_extra");
        for (String namespace : List.of("slavicmyths", "minecraft", "other")) {
            for (int i = 0; i < ids.size(); i++) {
                var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace, ids.get(i));
                equal(namespace.equals("slavicmyths") && i == 7, StructureNeighborPolicy.excludesSimple(id));
                equal(namespace.equals("slavicmyths") && i < 10, StructureNeighborPolicy.excludesAccepted(id));
            }
        }
        equal(false, StructureNeighborPolicy.excludesSimple(null));
        equal(false, StructureNeighborPolicy.excludesAccepted(null));
    }

    private static void checkLoadedPlan() {
        var origin = new BlockPos(-8, 70, -8);
        var candidates = new java.util.ArrayList<LoadedSiteSearchPlan.Candidate>();
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                candidates.add(new LoadedSiteSearchPlan.Candidate(null, new net.minecraft.world.level.ChunkPos(x, z)));
            }
        }
        var original = List.copyOf(candidates);
        var legacy = new java.util.ArrayList<>(candidates);
        legacy.sort(java.util.Comparator.comparingDouble(c -> {
            var pos = c.chunk().getMiddleBlockPosition(origin.getY());
            double x = (double) origin.getX() - pos.getX(), z = (double) origin.getZ() - pos.getZ();
            return x*x + z*z;
        }));
        equal(legacy.subList(0, 32), LoadedSiteSearchPlan.ordered(candidates, origin));
        equal(original, candidates);
        equal(List.of(), LoadedSiteSearchPlan.ordered(List.of(), origin));
        equal(original.subList(0, 1), LoadedSiteSearchPlan.ordered(original.subList(0, 1), origin));
        equal(30_000_000_000L, LoadedSiteSearchPlan.TIMEOUT_NANOS);
    }

    public static void main(String[] args) {
        UUID a = new UUID(0, 1), b = new UUID(0, 2), c = new UUID(0, 3);
        var data = new ManualStructureRecords();
        var overlap = new BoundingBox(-2, 60, -1, -1, 70, 0);
        data.add(a, "kurgan", 0, new BlockPos(-16, 64, 0), new BoundingBox(-17, 60, -1, -1, 70, 15));
        data.add(b, "bandit_camp", 1, new BlockPos(0, 64, 0), new BoundingBox(-2, 60, -1, 16, 70, 16));
        data.add(c, "construction", 0, new BlockPos(32, 64, 0), new BoundingBox(31, 60, -1, 48, 70, 15));
        equal(List.of(a,b,c), ids(data.entries()));
        equal(List.of(a,b), ids(data.overlapping(overlap)));
        equal(List.of(), ids(data.overlapping(new BoundingBox(-2, 71, -1, -1, 75, 0))));
        var old = data.entries();
        data.replace(a, "kurgan", 2, new BlockPos(-64, 64, -64), new BoundingBox(-80, 60, -80, -48, 70, -48));
        equal(List.of(a,b,c), ids(data.entries()));
        equal(0, old.getFirst().tier());
        equal(2, data.entries().getFirst().tier());
        equal(List.of(b), ids(data.overlapping(overlap)));
        equal(List.of(a), ids(data.overlapping(new BoundingBox(-65, 60, -65, -64, 70, -64))));
        CompoundTag saved = data.save(new CompoundTag(), null);
        var loaded = ManualStructureRecords.load(saved);
        equal(saved, loaded.save(new CompoundTag(), null));
        equal(List.of(a,b,c), ids(loaded.entries()));
        equal(List.of(b), ids(loaded.overlapping(overlap)));
        loaded.remove(b);
        equal(List.of(a,c), ids(loaded.entries()));
        equal(List.of(), ids(loaded.overlapping(overlap)));
        loaded.remove(new UUID(0,99));
        equal(List.of(a,c), ids(loaded.entries()));

        CompoundTag legacyRoot = new CompoundTag();
        ListTag list = new ListTag();
        BlockPos at = new BlockPos(100, 64, -100);
        list.add(legacy(a, "kurgan", 1, at));
        list.add(legacy(b, "bandit_camp", 2, at));
        list.add(legacy(c, "nether_posad", 3, at));
        list.add(legacy(new UUID(0,4), "unknown", 0, at));
        list.add(legacy(new UUID(0,5), "bandit_camp", 3, at));
        legacyRoot.put("Structures", list);
        var migrated = ManualStructureRecords.load(legacyRoot);
        equal(List.of(a,b,c), ids(migrated.entries()));
        equal(List.of(-28,-64,-356,228,96,-36), coords(migrated.entries().get(0).bounds()));
        equal(List.of(61,58,-102,145,96,-18), coords(migrated.entries().get(1).bounds()));
        var modern = migrated.save(new CompoundTag(), null);
        equal(modern, ManualStructureRecords.load(modern).save(new CompoundTag(), null));
        checkSearch();
        checkPriority();
        checkLoadedPlan();
        System.out.println("PASS manual records: " + assertions + " index/NBT assertions");
    }
}
