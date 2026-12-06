package org.slavicmyths.content.runes;

/** Existing trial rarity bands and loot weights; callers own the original random draw sequence. */
public final class TrialRuneDefinitions {
    public static int rank(String id) {
        int n=RuneFamilyDefinitions.TRIALRUNES_IDS.indexOf(id);return n<5?0:n<12?1:n<21?2:3;
    }
    public static int[][] rewardWeights() { return new int[][]{{65,30,4,1},{30,50,17,3},{10,35,40,15}}; }
    public static double[] rewardChances() { return new double[]{.35,.65,1}; }
    private TrialRuneDefinitions() {}
}
