package org.slavicmyths.content.weapons.winter;

import java.util.List;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.READY;

/** HUD projection for the winter weapon definitions. */
public final class WinterWeaponHud {
    public static List<WeaponHudSlot> slots(WinterWeaponSpec definition, boolean staff) {
        return definition.hudSlots(staff).stream().map(row -> row.deadline()
                ? slot(row.icon(), row.label(), KEY, definition.cooldownKey(row.action(), staff))
                : slot(row.icon(), row.label(), READY)).toList();
    }

    private WinterWeaponHud() {}
}
