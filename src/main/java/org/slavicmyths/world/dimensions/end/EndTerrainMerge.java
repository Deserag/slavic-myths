package org.slavicmyths.world.dimensions.end;

/** Pure ownership of a voxel. A planning cell alone never owns vanilla terrain. */
public final class EndTerrainMerge {
    public enum Action { KEEP_NATIVE, CUSTOM_SOLID, CARVE_INTERIOR, LAKE_WATER, CASCADE_IF_AIR }
    public static Action action(EndTerrainProfile.Column column,int y) {
        if(column==null) return Action.KEEP_NATIVE;
        if(column instanceof CelestialLakesProfile.Column lake && lake.waterAt(y))
            return lake.cascade()?Action.CASCADE_IF_AIR:Action.LAKE_WATER;
        if(column.solid(y)) return Action.CUSTOM_SOLID;
        // Only explicit interior openings of the actual island may carve native rock.
        if(y>=column.bottomY()&&y<=column.topY()) return Action.CARVE_INTERIOR;
        return Action.KEEP_NATIVE;
    }
    public static int highest(EndTerrainProfile.Column column) {
        return column instanceof CelestialLakesProfile.Column lake?Math.max(lake.topY(),lake.lakeLevel()):column.topY();
    }
    private EndTerrainMerge() {}
}
