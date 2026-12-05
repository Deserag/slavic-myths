package org.slavicmyths.depths;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** The existing Ancient Depths NBT format. Does not own world state or lifecycle. */
final class DepthsPersistence {
    static final String DATA_ID = "slavicmyths_ancient_depths";
    private static final int VERSION = 1;

    private DepthsPersistence() {
    }

    static CompoundTag writeEntry(DepthsSavedData.Entry entry) {
        DepthsPlan plan = entry.plan;
        CompoundTag tag = new CompoundTag();
        tag.putUUID("InstanceId", plan.id());
        tag.putUUID("StartedBy", entry.player);
        tag.putString("Status", entry.status);
        tag.putString("Phase", entry.phase);
        tag.putString("Source", entry.source);
        tag.putString("Dimension", "minecraft:overworld");
        tag.putIntArray("Origin", point(plan.origin()));
        tag.putIntArray("PlayerStart", point(plan.start()));
        tag.putInt("Direction", plan.direction());
        tag.putLong("GenerationSeed", plan.seed());
        tag.putString("TopVariant", plan.skylight() ? "SKYLIGHT" : "CLOSED");
        tag.putInt("SkyTop", plan.skyTop());
        tag.putIntArray("Bounds", bounds(plan.bounds()));
        tag.putIntArray("BossAnchor", point(plan.bossAnchor()));
        tag.putIntArray("BossArea", bounds(plan.bossArea()));
        tag.putInt("Cursor", entry.cursor);
        tag.putInt("MobBits", entry.mobs);
        tag.putInt("ChestBits", entry.chests);
        tag.putBoolean("MobsInitialized", entry.mobs == 4095);
        tag.putBoolean("LootInitialized", entry.chests == 3);
        tag.putInt("MapId", entry.mapId);
        tag.putBoolean("RewardDelivered", entry.rewardDelivered);
        return tag;
    }

    static DepthsSavedData.Entry readEntry(CompoundTag tag) {
        DepthsPlan plan = new DepthsPlan(
                tag.getUUID("InstanceId"),
                point(tag.getIntArray("PlayerStart")),
                point(tag.getIntArray("Origin")),
                tag.getInt("Direction"),
                tag.getLong("GenerationSeed"),
                tag.getString("TopVariant").equals("SKYLIGHT"),
                tag.getInt("SkyTop"));
        DepthsSavedData.Entry entry = new DepthsSavedData.Entry(
                plan, tag.getUUID("StartedBy"), tag.getString("Source"));
        entry.status = tag.getString("Status");
        entry.phase = tag.getString("Phase");
        entry.cursor = tag.getInt("Cursor");
        entry.mobs = tag.getInt("MobBits");
        entry.chests = tag.getInt("ChestBits");
        entry.mapId = tag.contains("MapId") ? tag.getInt("MapId") : -1;
        entry.rewardDelivered = tag.getBoolean("RewardDelivered");
        return entry;
    }

    static void readInstances(CompoundTag tag, DepthsSavedData data) {
        for (Tag instance : tag.getList("Instances", Tag.TAG_COMPOUND)) {
            DepthsSavedData.Entry entry = DepthsSavedData.Entry.load((CompoundTag) instance);
            data.entries.put(entry.plan.id(), entry);
        }
    }

    static CompoundTag writeInstances(CompoundTag tag, DepthsSavedData data) {
        tag.putInt("Version", VERSION);
        ListTag list = new ListTag();
        data.entries.values().forEach(entry -> list.add(entry.save()));
        tag.put("Instances", list);
        return tag;
    }

    private static int[] point(DepthsPlan.Point point) {
        return new int[]{point.x(), point.y(), point.z()};
    }

    private static DepthsPlan.Point point(int[] coordinates) {
        if (coordinates.length != 3) {
            throw new IllegalArgumentException("depths coordinate");
        }
        return new DepthsPlan.Point(coordinates[0], coordinates[1], coordinates[2]);
    }

    private static int[] bounds(DepthsPlan.Box box) {
        return new int[]{box.x0(), box.y0(), box.z0(), box.x1(), box.y1(), box.z1()};
    }
}
