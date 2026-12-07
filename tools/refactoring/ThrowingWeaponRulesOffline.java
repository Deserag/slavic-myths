package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.combat.throwing.ThrowingWeaponRules;

/** Independent expressions frozen from ThrowingWeaponItem at 94271dce2. No game bootstrap. */
public final class ThrowingWeaponRulesOffline {
    private static long checks;
    private static void same(float expected, float actual) {
        checks++;
        if (Float.floatToIntBits(expected) != Float.floatToIntBits(actual))
            throw new AssertionError("Float mismatch: " + expected + " / " + actual);
    }
    private static void same(double expected, double actual) {
        checks++;
        if (Double.doubleToLongBits(expected) != Double.doubleToLongBits(actual))
            throw new AssertionError("Double mismatch: " + expected + " / " + actual);
    }
    private static void damage(float bonus, float multiplier) {
        for (boolean knife : new boolean[]{false, true}) {
            same((knife ? 1 : 2) + bonus, ThrowingWeaponRules.meleeDamageBonus(bonus, knife));
            same((knife ? 2 + bonus * .35F : 5 + bonus) * multiplier,
                    ThrowingWeaponRules.thrownDamage(bonus, knife, multiplier));
        }
    }
    public static void main(String[] args) {
        float[] edges = {0, -0.0F, 1, 2, 3, 4, 5, 6, 8.5F, 10, 1.15F, -1,
                Float.MIN_VALUE, Float.MIN_NORMAL, Float.MAX_VALUE,
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NaN};
        for (float bonus : edges) for (float multiplier : edges) damage(bonus, multiplier);
        Random random = new Random(94271);
        for (int i = 0; i < 25000; i++)
            damage(Float.intBitsToFloat(random.nextInt()), Float.intBitsToFloat(random.nextInt()));
        for (int held = -100; held <= 72000; held++)
            same(1.9F + Math.min(held, 10) / 10F * .6F, ThrowingWeaponRules.releaseVelocity(held));
        for (int held : new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE})
            same(1.9F + Math.min(held, 10) / 10F * .6F, ThrowingWeaponRules.releaseVelocity(held));
        for (boolean knife : new boolean[]{false, true}) {
            same(knife ? -1.7 : -2.5, ThrowingWeaponRules.attackSpeed(knife));
            same(knife ? 0 : .5, ThrowingWeaponRules.reachBonus(knife));
            checks++;
            if (ThrowingWeaponRules.cooldownTicks(knife) != (knife ? 8 : 16))
                throw new AssertionError("Cooldown mismatch");
        }
        System.out.println("PASS: throwing rules " + checks + " independent differential assertions; GAME_STARTS=0");
    }
    private ThrowingWeaponRulesOffline() {}
}
