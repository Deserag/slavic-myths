package org.slavicmyths.content.weapons.desert;

/** Server skill tuning in ticks, HP and blocks; visual sampling stays with execution. */
public final class DesertAbilityTuning {
    private DesertAbilityTuning() {}
    public static final int SCORPION_DELAY = 4;
    public static final int STINGER_POISON_TICKS = 120;
    public static final int SCORPION_POISON_TICKS = 100;
    public static final int WHIP_SLOW_TICKS = 120;
    public static final int LAMYA_BURN_TICKS = 100;
    public static final int HAMMER_SLOW_TICKS = 80;
    public static final int HAMMER_SLOW_AMPLIFIER = 6;
    public static final int DAMAGE_PULSE_INTERVAL = 20;
    public static final int DAMAGE_PULSE_COUNT = 3;
    public static final int WIND_PULSE_INTERVAL = 5;
    public static final int GLASS_PULSE_DAMAGE = 2;
    public static final int PENDING_RANGE_SQUARED = 1024;
    public static final int ANT_COMMAND_RANGE = 48;
    public static final int DASH_RANGE = 3;
    public static final int DASH_TARGET_RANGE_SQUARED = 25;
    public static final int BASIC_SHOT_COOLDOWN = 12;
    public static final int MIRAGE_PIERCE = 4;
    public static final int IMPACT_RADIUS = 5;
    public static final int WIND_IMPACT_RADIUS = 4;
    public static final int WHIP_RADIUS = 6;
    public static final int LAMYA_VORTEX_RADIUS = 6;
    public static final float PROJECTILE_SPEED = 2.1F;
    public static double duneRadius(int slot) { return slot == 1 ? 5 : 4; }
}
