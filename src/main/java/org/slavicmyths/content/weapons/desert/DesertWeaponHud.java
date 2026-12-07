package org.slavicmyths.content.weapons.desert;

import java.util.List;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;
import org.slavicmyths.content.weapons.WeaponHudSlot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;

/** Presentation slots for the registered desert definitions. */
public final class DesertWeaponHud {
    public static List<WeaponHudSlot> slots(DesertWeaponSpec definition) {
        return switch (definition) {
            case SCORPION_DOUBLE -> List.of(slot("scorpion_double_strike", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)));
            case STINGER_DAGGER -> List.of(slot("dagger_throw", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)));
            case SAND_SLING -> List.of(slot("sling_basic_shot", "L", KEY, DesertWeaponSpec.cooldownKey(definition.id,0)),
                slot("sling_shot", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)));
            case GLASS_BLADE -> List.of(slot("glass_dash", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)));
            case HALA_STAFF -> List.of(slot("hala_beam", "R", INDEPENDENT, IndependentCooldownState.key(definition.id,false)),
                slot("hala_burst", "S+R", INDEPENDENT, IndependentCooldownState.key(definition.id,true)));
            case DUNE_MACE -> List.of(slot("dune_wave", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("dune_smash", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)));
            case MIRAGE_BOW -> List.of(slot("mirage_draw", "R", NATIVE),
                slot("mirage_trishot", "S+L", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("mirage_pierce", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)));
            case QUICKSAND_WHIP -> List.of(slot("whip_pull", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("whip_sweep", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)));
            case COLONY_SCEPTER -> List.of(slot("colony_summon", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("colony_swarm", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)),
                slot("colony_command", "S+L", KEY, DesertWeaponSpec.cooldownKey(definition.id,3)));
            case FOUR_WINDS -> List.of(slot("winds_punch", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("winds_barrage", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)),
                slot("winds_crush", "S+L", KEY, DesertWeaponSpec.cooldownKey(definition.id,3)));
            case LAMYA_WEAPON -> List.of(slot("lamya_fire", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("lamya_solar", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)),
                slot("lamya_vortex", "S+L", KEY, DesertWeaponSpec.cooldownKey(definition.id,3)));
            case BURIED_HAMMER -> List.of(slot("hammer_slam", "R", KEY, DesertWeaponSpec.cooldownKey(definition.id,1)),
                slot("hammer_quicksand", "S+R", KEY, DesertWeaponSpec.cooldownKey(definition.id,2)),
                slot("hammer_pillars", "S+L", KEY, DesertWeaponSpec.cooldownKey(definition.id,3)));
        };
    }

    private DesertWeaponHud() {}
}
