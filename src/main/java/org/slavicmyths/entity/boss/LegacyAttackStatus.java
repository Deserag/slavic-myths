package org.slavicmyths.entity.boss;

/** Distinguishes an idle native boss from a mob outside the adapter's family. */
public enum LegacyAttackStatus {
    UNHANDLED, IDLE, ATTACKING;

    public static LegacyAttackStatus of(boolean attacking) {
        return attacking ? ATTACKING : IDLE;
    }
}
