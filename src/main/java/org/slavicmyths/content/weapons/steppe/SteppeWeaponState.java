package org.slavicmyths.content.weapons.steppe;

import java.util.List;

/** Existing saved item state and poison mode contract. No item or world dependency. */
public final class SteppeWeaponState {
    public static final String SPLIT_KEY = "SteppeSplit";
    public static final String POISON_KEY = "SteppePoison";
    public static final String PROJECTILE_KEY = "SteppeProjectile";
    public static final String PROJECTILE_POISON_KEY = "SteppeProjectilePoison";
    public static final String PROJECTILE_CURSE_KEY = "SteppeProjectileCurse";
    public static final String NEEDLE_KEY = "SteppeNeedle";

    private static final List<String> POISONS = List.of(
            "Яд", "Иссушение", "Замедление", "Слабость", "Ослепление", "Окаменение", "Чёрная кровь");

    private SteppeWeaponState() {}

    public static int normalizePoison(int value) {
        return Math.floorMod(value, POISONS.size());
    }

    public static String poisonName(int value) {
        return POISONS.get(normalizePoison(value));
    }
}
