package org.slavicmyths.dungeon;

import java.util.Objects;
import net.minecraft.nbt.CompoundTag;

/** Actual Minecraft NBT, no game/world bootstrap. Legacy fixtures match the previous reader. */
public final class DungeonPersistenceSmoke {
    private static int assertions;

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
        assertions++;
    }

    private static void samePlan(DungeonPlan expected, DungeonPlan actual) {
        equal(expected.seed, actual.seed);
        equal(expected.region, actual.region);
        equal(expected.version, actual.version);
        equal(expected.badlandsRoster, actual.badlandsRoster);
        equal(expected.doubled, actual.doubled);
        equal(expected.floors, actual.floors);
        equal(expected.boxes, actual.boxes);
        for (int i = 0; i < expected.floors.size(); i++) {
            equal(expected.encounters(expected.floors.get(i)), actual.encounters(actual.floors.get(i)));
        }
    }

    private static CompoundTag oldPayload(DungeonPlan plan) {
        CompoundTag tag = new CompoundTag();
        tag.putString("TrialRegion", plan.region);
        tag.putLong("Seed", plan.seed);
        tag.putInt("PlanVersion", plan.version);
        tag.putInt("Floors", plan.floors.size());
        tag.putBoolean("BadlandsRoster", plan.badlandsRoster);
        return tag;
    }

    private static DungeonPlan oldRead(CompoundTag tag) {
        return DungeonPlan.create(tag.getLong("Seed"), tag.getInt("Floors"),
            tag.contains("PlanVersion") ? tag.getInt("PlanVersion") : 1,
            tag.contains("TrialRegion") ? tag.getString("TrialRegion")
                : tag.getBoolean("BadlandsRoster") ? "badlands" : "desert");
    }

    public static void main(String[] args) {
        int fixtures = 0;
        for (String region : new String[] {"desert", "badlands", "winter", "savanna"}) {
            for (int version = 1; version <= 3; version++) {
                for (int floors = 3; floors <= 5; floors++) {
                    for (long seed : new long[] {0, 1, -1, Long.MIN_VALUE, Long.MAX_VALUE}) {
                        DungeonPlan plan = DungeonPlan.create(seed, floors, version, region);
                        CompoundTag old = oldPayload(plan);
                        // Piece- and site-specific fields are not owned by the shared plan payload.
                        old.putLong("Origin", 1234567L);
                        old.putInt("WellY", 30);
                        old.putBoolean("BadlandsPalette", !plan.badlandsRoster);
                        old.putBoolean("Complete", true);
                        CompoundTag actual = old.copy();
                        for (String key : oldPayload(plan).getAllKeys()) actual.remove(key);
                        DungeonPlanPersistence.write(actual, plan, seed, floors);
                        equal(old, actual);
                        samePlan(plan, DungeonPlanPersistence.read(actual));
                        samePlan(oldRead(actual), DungeonPlanPersistence.read(actual));
                        // Explicit region wins even if old boolean is contradictory.
                        actual.putBoolean("BadlandsRoster", !plan.badlandsRoster);
                        samePlan(oldRead(actual), DungeonPlanPersistence.read(actual));
                        actual.remove("TrialRegion");
                        samePlan(oldRead(actual), DungeonPlanPersistence.read(actual));
                        actual.remove("PlanVersion");
                        samePlan(oldRead(actual), DungeonPlanPersistence.read(actual));
                        actual.remove("BadlandsRoster");
                        samePlan(oldRead(actual), DungeonPlanPersistence.read(actual));
                        fixtures++;
                    }
                }
            }
        }
        System.out.println("PASS actual dungeon NBT: " + fixtures + " fixtures, " + assertions + " assertions");
    }
}
