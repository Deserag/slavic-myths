package org.slavicmyths.content.weapons.badlands;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;

/** HUD projection for the badlands weapon definitions. */
public final class BadlandsWeaponHud {
    public static List<WeaponHudSlot> slots(BadlandsWeaponSpec definition) {
        var slots = new ArrayList<WeaponHudSlot>();
        for (int i = 0; i < definition.skills.size(); i++) {
            boolean nativeShot = definition == BadlandsWeaponSpec.BOW
                    || definition == BadlandsWeaponSpec.CROSSBOW;
            slots.add(nativeShot ? slot(definition.icon(i), definition.keyLabel(i), NATIVE)
                    : slot(definition.icon(i), definition.keyLabel(i), KEY, definition.key(i)));
        }
        return List.copyOf(slots);
    }

    private BadlandsWeaponHud() {}
}
