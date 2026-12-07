package org.slavicmyths.content.runes;

import java.util.List;
import java.util.Set;

/** Immutable bootstrap family membership. Existing effect/rank policies retain their owners. */
public final class RuneFamilyDefinitions {
    public static final List<String> ADVANCEDRUNERULES_IDS = List.of(RuneKey.COUNTERSTRIKE_III.id(), RuneKey.HUNTER_III.id(), RuneKey.LAST_STAND_III.id(), RuneKey.DEPTHS_III.id(), RuneKey.VELES_OATH_IV.id(), RuneKey.UNBREAKABLE_IV.id(), RuneKey.PERUN_RAGE_IV.id(), RuneKey.FOREST_SPIRIT_IV.id(), RuneKey.MASTERY_IV.id());
    public static final Set<String> CRAFTRUNERULES_IDS = Set.of(RuneKey.UNBREAKABLE_IV.id(), RuneKey.PERUN_RAGE_IV.id(), RuneKey.FOREST_SPIRIT_IV.id(), RuneKey.MASTERY_IV.id());
    public static final Set<String> MININGRUNES_IDS = Set.of(RuneKey.MINING_1.id(), RuneKey.MINING_2.id(), RuneKey.FORTUNE_1.id());
    public static final List<String> RARERUNERULES_IDS = List.of(RuneKey.FLOATING_WEAPON.id(), RuneKey.FLIGHT.id(), RuneKey.RARE_PROTECTION.id(), RuneKey.DEATH.id(), RuneKey.BERSERKER.id(), RuneKey.SACRIFICE.id());
    public static final List<String> RARERUNERULES_ACTIVE = List.of(RuneKey.FLOATING_WEAPON.id(), RuneKey.FLIGHT.id(), RuneKey.SACRIFICE.id());
    public static final List<String> RITUALRUNES_IDS = List.of(RuneKey.ETERNAL_FLAME.id(), RuneKey.ELEMENTAL_UNION.id(), RuneKey.UNYIELDING.id());
    public static final Set<String> RITUALRUNES_MELEE = Set.of("sword", "dagger", "spear", "heavy", "whip");
    public static final Set<String> SISTERRUNES_MELEE = Set.of("sword", "dagger", "spear", "heavy", "whip");
    public static final List<String> TOOLRUNERULES_IDS = List.of(RuneKey.MINER_III.id(), RuneKey.EXCAVATOR_III.id(), RuneKey.FARMER_III.id(), RuneKey.LUMBERJACK_III.id(), RuneKey.MINER_IV.id(), RuneKey.EXCAVATOR_IV.id(), RuneKey.FARMER_IV.id(), RuneKey.LUMBERJACK_IV.id());
    public static final List<String> TRIALRUNES_IDS = List.of(RuneKey.TRIAL_HEALTH.id(), RuneKey.TRIAL_GUARD.id(), RuneKey.TRIAL_MIGHT.id(), RuneKey.TRIAL_RECOVERY.id(), RuneKey.TRIAL_TEMPERING.id(), RuneKey.TRIAL_VITALITY.id(), RuneKey.TRIAL_BLOOD.id(), RuneKey.TRIAL_FIRE.id(), RuneKey.TRIAL_ICE.id(), RuneKey.TRIAL_TOXIN.id(), RuneKey.TRIAL_MOR.id(), RuneKey.TRIAL_FOCUS.id(), RuneKey.TRIAL_LACERATION.id(), RuneKey.TRIAL_FROSTBITE.id(), RuneKey.TRIAL_POISON.id(), RuneKey.TRIAL_STAGGER.id(), RuneKey.TRIAL_THUNDER.id(), RuneKey.TRIAL_IGNITION.id(), RuneKey.TRIAL_MASTERY.id(), RuneKey.TRIAL_FORTRESS.id(), RuneKey.TRIAL_STEEL.id(), RuneKey.TRIAL_ECHO.id(), RuneKey.TRIAL_TITAN.id(), RuneKey.TRIAL_BASTION.id(), RuneKey.TRIAL_ELEMENTS.id(), RuneKey.TRIAL_TIME.id(), RuneKey.TRIAL_DOOM.id(), RuneKey.TRIAL_IMMORTAL.id());
    public static final Set<String> TRIALRUNES_ARMOR = Set.of(RuneKey.TRIAL_HEALTH.id(), RuneKey.TRIAL_GUARD.id(), RuneKey.TRIAL_TEMPERING.id(), RuneKey.TRIAL_VITALITY.id(), RuneKey.TRIAL_FORTRESS.id(), RuneKey.TRIAL_STEEL.id(), RuneKey.TRIAL_TITAN.id(), RuneKey.TRIAL_BASTION.id(), RuneKey.TRIAL_IMMORTAL.id());
    public static final Set<String> TRIALRUNES_WEAPON = Set.of("sword", "dagger", "spear", "heavy", "whip", "bow", "staff");
    public static final List<String> SISTERRUNES_IDS = List.of(RuneKey.CRUSHING_PRESSURE.id(), RuneKey.ICY_FEVER.id(), RuneKey.FIERY_RETRIBUTION.id(), RuneKey.SILENCE.id(), RuneKey.FRACTURE.id(), RuneKey.DEADLY_HARVEST.id(), RuneKey.CURSED_GAZE.id());
    private RuneFamilyDefinitions() {}
}
