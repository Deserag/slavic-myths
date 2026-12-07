package org.slavicmyths.refactoring;

import org.slavicmyths.content.weapons.steppe.SteppeWeaponState;

/** Legacy saved keys and poison-mode modulo, including malformed negative old values. */
public final class SteppeWeaponStateOffline {
    public static void main(String[] args) {
        if (!SteppeWeaponState.SPLIT_KEY.equals("SteppeSplit")
                || !SteppeWeaponState.POISON_KEY.equals("SteppePoison")
                || !SteppeWeaponState.PROJECTILE_KEY.equals("SteppeProjectile")
                || !SteppeWeaponState.PROJECTILE_POISON_KEY.equals("SteppeProjectilePoison")
                || !SteppeWeaponState.PROJECTILE_CURSE_KEY.equals("SteppeProjectileCurse")
                || !SteppeWeaponState.NEEDLE_KEY.equals("SteppeNeedle")) {
            throw new AssertionError("saved keys changed");
        }
        String[] oldNames = {"Яд","Иссушение","Замедление","Слабость","Ослепление","Окаменение","Чёрная кровь"};
        int checks = 6;
        for (int i = -10000; i <= 10000; i++) {
            if (SteppeWeaponState.normalizePoison(i) != Math.floorMod(i, 7)
                    || !SteppeWeaponState.poisonName(i).equals(oldNames[Math.floorMod(i, 7)])) {
                throw new AssertionError("poison mode " + i);
            }
            checks += 2;
        }
        for (int i : new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            if (SteppeWeaponState.normalizePoison(i) != Math.floorMod(i, 7)
                    || !SteppeWeaponState.poisonName(i).equals(oldNames[Math.floorMod(i, 7)])) {
                throw new AssertionError("poison bound " + i);
            }
            checks += 2;
        }
        System.out.println("Steppe weapon state offline PASS: " + checks + " assertions");
    }
}
