package org.slavicmyths.depths;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/** Actual Minecraft NBT: parity with the pre-extraction Ancient Depths format. */
public final class DepthsPersistenceSmoke {
    private static int assertions;

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(expected + " != " + actual);
        }
        assertions++;
    }

    private static int[] point(DepthsPlan.Point p) {
        return new int[]{p.x(), p.y(), p.z()};
    }

    private static CompoundTag legacy(DepthsSavedData.Entry e) {
        DepthsPlan plan = e.plan;
        CompoundTag n = new CompoundTag();
        n.putUUID("InstanceId", plan.id());
        n.putUUID("StartedBy", e.player);
        n.putString("Status", e.status);
        n.putString("Phase", e.phase);
        n.putString("Source", e.source);
        n.putString("Dimension", "minecraft:overworld");
        n.putIntArray("Origin", point(plan.origin()));
        n.putIntArray("PlayerStart", point(plan.start()));
        n.putInt("Direction", plan.direction());
        n.putLong("GenerationSeed", plan.seed());
        n.putString("TopVariant", plan.skylight() ? "SKYLIGHT" : "CLOSED");
        n.putInt("SkyTop", plan.skyTop());
        var b = plan.bounds();
        n.putIntArray("Bounds", new int[]{b.x0(), b.y0(), b.z0(), b.x1(), b.y1(), b.z1()});
        n.putIntArray("BossAnchor", point(plan.bossAnchor()));
        var area = plan.bossArea();
        n.putIntArray("BossArea", new int[]{area.x0(), area.y0(), area.z0(), area.x1(), area.y1(), area.z1()});
        n.putInt("Cursor", e.cursor);
        n.putInt("MobBits", e.mobs);
        n.putInt("ChestBits", e.chests);
        n.putBoolean("MobsInitialized", e.mobs == 4095);
        n.putBoolean("LootInitialized", e.chests == 3);
        n.putInt("MapId", e.mapId);
        n.putBoolean("RewardDelivered", e.rewardDelivered);
        return n;
    }

    public static void main(String[] args) {
        int fixtures = 0;
        DepthsSavedData data = new DepthsSavedData();
        ListTag expectedInstances = new ListTag();
        for (int direction = 0; direction < 4; direction++) {
            for (boolean skylight : new boolean[]{false, true}) {
                for (long seed : new long[]{0, -1, Long.MIN_VALUE, Long.MAX_VALUE}) {
                    DepthsPlan plan = new DepthsPlan(new UUID(0, ++fixtures),
                            new DepthsPlan.Point(-17, 64, 15),
                            new DepthsPlan.Point(-1825, 96, 1300),
                            direction, seed, skylight, 37);
                    DepthsSavedData.Entry entry = new DepthsSavedData.Entry(plan, new UUID(9, 8), "COMMAND");
                    entry.status = skylight ? "COMPLETE" : "PENDING";
                    entry.phase = skylight ? "MOBS" : "BLOCKS";
                    entry.cursor = fixtures;
                    entry.mobs = skylight ? 4095 : 17;
                    entry.chests = skylight ? 3 : 1;
                    entry.mapId = fixtures;
                    entry.rewardDelivered = skylight;
                    CompoundTag old = legacy(entry);
                    equal(old, entry.save());
                    equal(plan, DepthsSavedData.Entry.load(old).plan);
                    equal(old, DepthsSavedData.Entry.load(old).save());
                    CompoundTag missingMap = old.copy();
                    missingMap.remove("MapId");
                    equal(-1, DepthsSavedData.Entry.load(missingMap).mapId);
                    // Derived geometry and flags are recomputed, not trusted as input.
                    CompoundTag altered = old.copy();
                    altered.putIntArray("Bounds", new int[]{0});
                    altered.putBoolean("MobsInitialized", !skylight);
                    equal(old, DepthsSavedData.Entry.load(altered).save());
                    data.entries.put(plan.id(), entry);
                    expectedInstances.add(old);
                }
            }
        }
        CompoundTag expected = new CompoundTag();
        expected.putInt("Version", 1);
        expected.put("Instances", expectedInstances);
        equal(expected, data.save(new CompoundTag(), null));
        DepthsSavedData reloaded = new DepthsSavedData();
        DepthsPersistence.readInstances(expected, reloaded);
        equal(List.copyOf(data.entries.keySet()), List.copyOf(reloaded.entries.keySet()));
        equal(expected, reloaded.save(new CompoundTag(), null));
        CompoundTag malformed = legacy(data.entries.values().iterator().next());
        malformed.putIntArray("Origin", new int[]{0, 1});
        try {
            DepthsSavedData.Entry.load(malformed);
            throw new AssertionError("Malformed origin unexpectedly accepted");
        } catch (IllegalArgumentException ex) {
            equal("depths coordinate", ex.getMessage());
        }
        System.out.println("PASS Ancient Depths NBT: " + fixtures + " fixtures, " + assertions + " assertions");
    }
}
