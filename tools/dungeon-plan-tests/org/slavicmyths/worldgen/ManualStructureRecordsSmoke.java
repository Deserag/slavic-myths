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
        System.out.println("PASS manual records: " + assertions + " index/NBT assertions");
    }
}
