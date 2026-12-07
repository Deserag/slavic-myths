package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.world.biomes.SettlementClimate;

public final class SettlementClimateOffline {
    private static int assertions;

    private static void verify(float temperature) {
        String actual = SettlementClimate.palette(temperature);
        String oldFloat = temperature < .25F ? "cold" : temperature > 1F ? "warm" : "temperate";
        String oldDouble = temperature < .25 ? "cold" : temperature > 1 ? "warm" : "temperate";
        if (!actual.equals(oldFloat) || !actual.equals(oldDouble)) {
            throw new AssertionError("Palette mismatch at " + temperature + ": " + actual);
        }
        assertions += 2;
    }

    public static void main(String[] args) {
        for (float value : new float[] {Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
            Float.NaN, -0.0F, 0.0F, Math.nextDown(.25F), .25F, Math.nextUp(.25F),
            Math.nextDown(1F), 1F, Math.nextUp(1F), Float.MIN_VALUE, Float.MAX_VALUE}) {
            verify(value);
        }
        Random random = new Random(20261205L);
        for (int i = 0; i < 100_000; i++) {
            verify(Float.intBitsToFloat(random.nextInt()));
        }
        System.out.println("PASS settlement palette baseline: " + assertions + " assertions");
    }

    private SettlementClimateOffline() {}
}
