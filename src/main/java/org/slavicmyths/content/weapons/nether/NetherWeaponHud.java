package org.slavicmyths.content.weapons.nether;

import java.util.List;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.MAX_DEADLINE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.MAX_WITH_INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;

/** Presentation slots for the registered infernal definitions. */
public final class NetherWeaponHud {
    public static List<WeaponHudSlot> slots(NetherWeaponSpec definition) {
        return switch (definition) {
            case GREATSWORD -> List.of(slot("ashen_greatsword_blow", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id)));
            case FLAIL -> List.of(slot("volcanic_flail_cast", "R", NATIVE),
                slot("volcanic_heart_strike", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id)));
            case OSTROGA -> List.of(slot("navya_ostroga_lunge", "R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id)));
            case KNIFE -> List.of(slot("shadow_knife_throw", "R", INDEPENDENT, IndependentCooldownState.key(definition.id,false)),
                slot("shadow_throwing_knife_curse", "S+R", MAX_WITH_INDEPENDENT, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id), IndependentCooldownState.key(definition.id,true)));
            case BOW -> List.of(slot("native_bow_draw", "R", NATIVE),
                slot("infernal_bow_flame_arrow", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id)));
            case EMPOWERED_BOW -> List.of(slot("native_bow_draw", "R", NATIVE),
                slot("empowered_infernal_bow_chainfire", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey(definition.id)));
        };
    }

    private NetherWeaponHud() {}
}
