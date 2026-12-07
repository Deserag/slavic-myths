package org.slavicmyths.world.dimensions.end;

import java.util.Optional;

/** Pure shared shape contract; each region supplies its own immutable terrain profile. */
public interface EndTerrainProfile {
    EndRegionLayout.Region region();

    Optional<? extends Column> columnAt(int x, int z);

    interface Column {
        int bottomY();
        int topY();

        default boolean solid(int y) {
            return y >= bottomY() && y <= topY();
        }
    }
}
