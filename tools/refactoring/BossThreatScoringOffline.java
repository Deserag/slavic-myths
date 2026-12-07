package org.slavicmyths.entity.boss.targeting;

import java.util.Random;

public final class BossThreatScoringOffline {
    private static long assertions;

    public static void main(String[] args) {
        double[] scores = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY,
                -0D, 0D, 2D, 4D, 12D, 100000D, Math.nextDown(100000D), Math.nextUp(100000D)};
        long[] times = {Long.MIN_VALUE, -160, -1, 0, 1, 159, 160, 161, 400, Long.MAX_VALUE};
        float[] damage = {Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
                -0F, 0F, .1F, 1F, 100000F};
        for (double score : scores) {
            for (long now : times) for (long last : times) checkDecay(score, now, last);
            for (float hit : damage) checkDamage(score, hit);
            for (double other : scores) checkSwitch(score, other);
            for (double threshold : new double[]{Math.max(4, score * 1.3 + 2), Math.max(12, score * 1.3 + 5)}) {
                checkSwitch(score, Math.nextDown(threshold));
                checkSwitch(score, threshold);
                checkSwitch(score, Math.nextUp(threshold));
            }
        }
        Random random = new Random(0xB055);
        for (int i = 0; i < 100000; i++) {
            double score = Double.longBitsToDouble(random.nextLong());
            double other = Double.longBitsToDouble(random.nextLong());
            checkDecay(score, random.nextLong(), random.nextLong());
            checkDamage(score, Float.intBitsToFloat(random.nextInt()));
            checkSwitch(score, other);
        }
        System.out.println("PASS boss threat scoring: " + assertions + " differential assertions");
    }

    private static void checkDecay(double score, long now, long last) {
        equal(score * Math.pow(.5, Math.max(0, now - last) / 160D), BossThreatScoring.decay(score, now, last));
    }

    private static void checkDamage(double score, float damage) {
        equal(Math.min(100000, score + damage), BossThreatScoring.credit(score, damage));
        equal(Math.min(100000, score + 2), BossThreatScoring.credit(score, 2));
        equal(Math.min(100000, score + 5), BossThreatScoring.credit(score, 5));
        for (boolean projectile : new boolean[]{false, true}) {
            equal(Math.min(100000, score + damage * (projectile ? 1.5 : 1)),
                    BossThreatScoring.livingDamage(score, damage, projectile));
        }
    }

    private static void checkSwitch(double baseline, double highest) {
        equal(highest > Math.max(4, baseline * 1.3 + 2), BossThreatScoring.exceedsLivingSwitch(highest, baseline));
        equal(highest > Math.max(12, baseline * 1.3 + 5), BossThreatScoring.exceedsPlayerSwitch(highest, baseline));
    }

    private static void equal(double expected, double actual) {
        if (Double.doubleToLongBits(expected) != Double.doubleToLongBits(actual)) {
            throw new AssertionError(expected + " != " + actual);
        }
        assertions++;
    }

    private static void equal(boolean expected, boolean actual) {
        if (expected != actual) throw new AssertionError(expected + " != " + actual);
        assertions++;
    }
}
