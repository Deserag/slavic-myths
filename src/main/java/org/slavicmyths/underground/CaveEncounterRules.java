package org.slavicmyths.underground;

import java.util.Random;

/** One deterministic encounter roll per 64x32x64 exploration cell, not per tick or login. */
public final class CaveEncounterRules {
    public static final int MAX_Y = 32, ORDINARY_CAP = 8, BOSS_RADIUS = 128;
    private CaveEncounterRules() {}
    public static String cell(String dimension, int x, int y, int z) {
        return dimension + ":cave:v1:" + Math.floorDiv(x, 64) + ":" + Math.floorDiv(y, 32) + ":" + Math.floorDiv(z, 64);
    }
    public static long seed(long worldSeed, int x, int y, int z) {
        return worldSeed ^ Math.floorDiv(x, 64) * 341873128712L
            ^ Math.floorDiv(y, 32) * 42317861L ^ Math.floorDiv(z, 64) * 132897987541L;
    }
    public static String kind(int roll) {
        if (roll < 0 || roll >= 100) throw new IllegalArgumentException("Cave roll outside 0..99");
        return roll < 2 ? "large_podzemnik" : roll < 8 ? "kladovik" : roll < 26 ? "podzemnik"
            : roll < 44 ? "shubin" : roll < 60 ? "zlyden" : roll < 70 ? "skarbnik" : "none";
    }
    public static boolean boss(String kind){return kind.equals("kladovik")||kind.equals("large_podzemnik");}
    public static boolean pack(String kind){return kind.equals("podzemnik")||kind.equals("zlyden");}
    public static int group(String kind,long seed){return kind.equals("zlyden")?2+new Random(seed^7391).nextInt(2):kind.equals("podzemnik")?1+new Random(seed^7391).nextInt(3):1;}
    public static String pick(long seed) { return kind(new Random(seed).nextInt(100)); }
    public static boolean eligibleDepth(int y, int minimumHeight) { return y >= minimumHeight + 4 && y <= MAX_Y; }
    public static boolean playerDistance(double squared) { return squared >= 24 * 24 && squared <= 64 * 64; }
}
