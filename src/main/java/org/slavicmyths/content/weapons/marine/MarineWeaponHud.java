package org.slavicmyths.content.weapons.marine;

import java.util.List;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.MAX_WITH_INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;

/** Presentation slots for the registered marine definitions. */
public final class MarineWeaponHud {
    public static List<WeaponHudSlot> slots(MarineWeaponSpec definition) {
        return switch (definition) {
            case STAFF -> List.of(slot("abyss_staff_shot", "R", KEY, MarineWeaponState.cooldownKey("staffShot")),
                slot("abyss_staff_bubble", "S+L", KEY, MarineWeaponState.cooldownKey("bubble")),
                slot("abyss_staff_vortex", "S+R", KEY, MarineWeaponState.cooldownKey("vortex")));
            case ANCHOR -> List.of(slot("storm_anchor_cast", "R", KEY, MarineWeaponState.cooldownKey("anchor")),
                slot("storm_anchor_slam", "S+R", KEY, MarineWeaponState.cooldownKey("slam")));
            case TRIDENT -> List.of(slot("pharaohka_trident_throw", "R", NATIVE),
                slot("pharaohka_trident_wave", "S+R", KEY, MarineWeaponState.cooldownKey("wave")));
            case HARPOON -> List.of(slot("storm_harpoon_throw", "R", INDEPENDENT, IndependentCooldownState.key(definition.id,false)),
                slot("storm_harpoon_tether", "S+R", MAX_WITH_INDEPENDENT, "MarineHarpoonReady", IndependentCooldownState.key(definition.id,true)));
            case SHIELD -> List.of(slot("zhelva_shield_perfect_guard", "R", KEY, "MarineGuardReady"));
        };
    }

    private MarineWeaponHud() {}
}
