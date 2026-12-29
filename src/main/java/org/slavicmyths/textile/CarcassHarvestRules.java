package org.slavicmyths.textile;

/** Ordinary resources gain 50%, rounded up, when a carcass is opened with a knife. */
public final class CarcassHarvestRules {
    private CarcassHarvestRules() {}
    public static int knifeYield(int count) { return count <= 0 ? 0 : count + (count + 1) / 2; }
}
