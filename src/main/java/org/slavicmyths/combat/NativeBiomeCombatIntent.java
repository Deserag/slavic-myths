package org.slavicmyths.combat;

/** Entity-local biome role evaluated at the native role-priority stage of targeting. */
public interface NativeBiomeCombatIntent {
    CombatTargeting.Intent biomeCombatIntent();
}
