package org.slavicmyths.combat;

/** Native encounter role, evaluated after explicit owner override and before proxy handling. */
public interface NativeEncounterCombatIntent {
    CombatTargeting.Intent encounterCombatIntent();
}
