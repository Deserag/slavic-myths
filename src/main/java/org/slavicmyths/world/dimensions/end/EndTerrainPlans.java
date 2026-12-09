package org.slavicmyths.world.dimensions.end;

/** Pure profile factory shared by worldgen and regression tests. */
public final class EndTerrainPlans {
    public static EndTerrainProfile create(EndRegionLayout.Region region) {
        return switch(region.kind()) {
            case SILENT_ISLANDS -> SilentIslandProfile.create(region);
            case OBSIDIAN_RIDGES -> ObsidianRidgeProfile.create(region);
            case FORGOTTEN_LANDS -> ForgottenLandProfile.create(region);
            case STAR_WASTELAND -> StarWastelandProfile.create(region);
            case CELESTIAL_GROVE -> CelestialGroveProfile.create(region);
            case CELESTIAL_LAKES -> CelestialLakesProfile.create(region);
            case CRIMSON_ARCHIPELAGO -> CrimsonArchipelagoProfile.create(region);
            case DEEP_ISLANDS -> DeepIslandProfile.create(region);
            default -> throw new IllegalArgumentException("No terrain profile: "+region.kind());
        };
    }
    public static boolean hasBiome(EndTerrainProfile plan,int x,int z) {
        if(plan.columnAt(x,z).isPresent()) return true;
        if(plan instanceof CelestialGroveProfile.Plan grove)
            for(var bridge:grove.bridges()) for(var step:bridge.steps())
                if(Math.abs((long)x-step.x())<=4&&Math.abs((long)z-step.z())<=4) return true;
        return false;
    }
    private EndTerrainPlans() {}
}
