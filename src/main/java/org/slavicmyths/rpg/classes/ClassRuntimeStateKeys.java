package org.slavicmyths.rpg.classes;

/** Persisted transient RPG keys shared by skill execution and event consumers. */
public final class ClassRuntimeStateKeys {
    public static final String AIRBORNE = "ClassAirborne";
    public static final String AIR_HIT = "ClassAirHit";
    public static final String AIR_UNTIL = "ClassAirUntil";
    public static final String ATTACK_BONUS = "ClassAttackBonus";
    public static final String FLURRY_UNTIL = "ClassFlurryUntil";
    public static final String WARD_POOL = "ClassWardPool";
    public static final String WARD_UNTIL = "ClassWardUntil";
    public static final String DIRTY_PREFIX = "ClassDirty:";
    public static final String HEAL_CREDIT_DIMENSION = "ClassHealCreditDimension";
    public static final String HEAL_CREDIT_ENEMY = "ClassHealCreditEnemy";
    public static final String HEAL_CREDIT_UNTIL = "ClassHealCreditUntil";
    private static final String ARMED_PREFIX = "ClassArmed_";

    public static String armed(String skillId) { return ARMED_PREFIX + skillId; }

    private ClassRuntimeStateKeys() {}
}
