package org.slavicmyths.client;

/** Input arbitration shared with the offline regression; no Minecraft dependencies. */
public final class ClassInputRules {
    private ClassInputRules() {}

    /** Prefer a matching chord over a plain key; resolve duplicates deterministically. */
    public static int activeSlot(boolean fixedSlots, int matching, int modified) {
        int allowed=matching & (fixedSlots ? 0b011 : 0b111);
        if(allowed==0)return -1;
        int chords=allowed & modified;
        return Integer.numberOfTrailingZeros(chords!=0?chords:allowed);
    }

    /** Plain hotbar keys coexist with chords; holding sneak/sprint is not a competing action. */
    public static boolean conflict(boolean sameKey,boolean sameModifier,boolean modifierOverlap,boolean vanillaHold) {
        return sameKey&&sameModifier || modifierOverlap&&!vanillaHold;
    }
}
