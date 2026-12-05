package org.slavicmyths.dungeon;

import net.minecraft.nbt.CompoundTag;

/** Shared plan payload used by the saved piece and level SavedData.
 * Legacy saves without PlanVersion use v1; without TrialRegion use BadlandsRoster.
 * Origin, palette, well height, fights, completion and rewards are separate owners.
 */
final class DungeonPlanPersistence {
    static DungeonPlan read(CompoundTag tag) {
        long seed = tag.getLong("Seed");
        int floors = tag.getInt("Floors");
        int version = tag.contains("PlanVersion") ? tag.getInt("PlanVersion") : 1;
        String region = tag.contains("TrialRegion") ? tag.getString("TrialRegion")
            : tag.getBoolean("BadlandsRoster") ? "badlands" : "desert";
        return DungeonPlan.create(seed, floors, version, region);
    }

    static void write(CompoundTag tag, DungeonPlan plan, long seed, int floors) {
        tag.putString("TrialRegion", plan.region);
        tag.putLong("Seed", seed);
        tag.putInt("Floors", floors);
        tag.putInt("PlanVersion", plan.version);
        tag.putBoolean("BadlandsRoster", plan.badlandsRoster);
    }

    private DungeonPlanPersistence() {}
}
