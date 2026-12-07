package org.slavicmyths.content.weapons.steppe;

import java.util.List;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.READY;

/** HUD projection for the steppe weapon definitions. */
public final class SteppeWeaponHud {
    public static List<WeaponHudSlot> slots(SteppeWeaponSpec definition, boolean split) {
        return definition.hudSlots().stream().map(row -> switch(row.readiness()) {
            case DEADLINE -> slot(row.icon(split), row.label(), KEY, definition.cooldownKey(row.action()));
            case VANILLA -> slot(row.icon(split), row.label(), NATIVE);
            case PASSIVE -> slot(row.icon(split), row.label(), READY);
        }).toList();
    }

    private SteppeWeaponHud() {}
}
