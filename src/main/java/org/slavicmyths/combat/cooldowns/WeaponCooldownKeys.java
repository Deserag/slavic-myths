package org.slavicmyths.combat.cooldowns;

/** Persisted native weapon deadline keys shared by execution and HUD presentation. */
public final class WeaponCooldownKeys {
    public static final String FROST_BOLT = "BoltReady";
    public static final String FROST_STREAM = "StreamReady";
    public static final String FROST_ICICLE = "IcicleReady";
    public static final String FROST_WAVE = "WaveReady";
    public static final String NIGHT_SWING = "SwingReady";
    public static final String NIGHT_BREATH = "BreathReady";
    public static final String NIGHT_HARVEST = "HarvestReady";
    public static final String GNETEYA_SLAM = "GneteyaSkillSlamReady";
    public static final String GNETEYA_FRACTURE = "GneteyaSkillFractureReady";
    public static final String GNETEYA_SENTENCE = "GneteyaSkillSentenceReady";
    public static final String NINE_MOR_DOME = "SlavicNineMorDomeReady";

    public static String morovoy(String skill) { return "MorStaff25_" + skill; }
    private WeaponCooldownKeys() {}
}
