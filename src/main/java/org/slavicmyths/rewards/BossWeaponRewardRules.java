package org.slavicmyths.rewards;

/** First eligible victory and two-item collection policy. No world or registry access. */
public final class BossWeaponRewardRules {
    public static boolean drops(boolean alreadyRewarded, int repeatChance, int roll) {
        return !alreadyRewarded || roll < repeatChance;
    }
    /** 0 = first item, 1 = second item. Bits record previously issued loot, not possession. */
    public static int chooseTwo(int issuedMask, int firstWeight, int roll) {
        return switch (issuedMask & 3) {
            case 1 -> 1;
            case 2 -> 0;
            default -> roll < firstWeight ? 0 : 1;
        };
    }
    public static int record(int issuedMask, int choice) {
        if (choice != 0 && choice != 1) throw new IllegalArgumentException("Invalid pool choice");
        return (issuedMask & 3) | (1 << choice);
    }
    private BossWeaponRewardRules() {}
}
