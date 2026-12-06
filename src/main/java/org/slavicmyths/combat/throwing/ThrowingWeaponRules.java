package org.slavicmyths.combat.throwing;

/** Existing native throw calculations; tier lookup and server execution stay in the item adapter.
 * Damage is HP, reach is blocks, cooldown is ticks, velocity is blocks per tick.
 * The release caller rejects negative held ticks; this method preserves the original arithmetic.
 */
public final class ThrowingWeaponRules {
    public static float meleeDamageBonus(float tierBonus, boolean knife) {
        return (knife ? 1 : 2) + tierBonus;
    }

    public static double attackSpeed(boolean knife) {
        return knife ? -1.7 : -2.5;
    }

    public static double reachBonus(boolean knife) {
        return knife ? 0 : .5;
    }

    public static float thrownDamage(float tierBonus, boolean knife, float multiplier) {
        return (knife ? 2 + tierBonus * .35F : 5 + tierBonus) * multiplier;
    }

    public static float releaseVelocity(int heldTicks) {
        return 1.9F + Math.min(heldTicks, 10) / 10F * .6F;
    }

    public static int cooldownTicks(boolean knife) {
        return knife ? 8 : 16;
    }

    private ThrowingWeaponRules() {}
}
