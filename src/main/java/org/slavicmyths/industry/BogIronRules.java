package org.slavicmyths.industry;

/** Geometry and sampling contract for surface-relative bog iron patches. */
public final class BogIronRules {
    public static final float CHUNK_CHANCE = .45F;
    public static final float SECOND_VEIN_CHANCE = .05F;
    public static final int CENTER_OFFSET = 3;
    public static final int CENTER_RANGE = 10;
    public static final int MIN_SURFACE = 49;
    public static final int DEPTH_RANGE = 5;
    public static final int MIN_SIZE = 2;
    public static final int SIZE_RANGE = 5;

    public static int offsetX(int index) {
        return index % 3 - 1;
    }

    public static int offsetY(int index) {
        return -(index / 3);
    }

    public static int offsetZ(int index) {
        return (index / 3) & 1;
    }

    private BogIronRules() {}
}
