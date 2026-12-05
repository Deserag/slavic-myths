package org.slavicmyths.world.biomes;

/** Existing settlement palette policy, independent of world access and structure geometry. */
public final class SettlementClimate {
    public static final float COLD_BELOW = .25F;
    public static final float WARM_ABOVE = 1F;

    public static String palette(float temperature) {
        if (temperature < COLD_BELOW) {
            return "cold";
        }
        if (temperature > WARM_ABOVE) {
            return "warm";
        }
        return "temperate";
    }

    private SettlementClimate() {}
}
