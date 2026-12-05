package org.slavicmyths.desert;

/** Server skill tuning in ticks, HP and blocks; visual sampling stays with execution. */
final class DesertAbilityTuning {
    private DesertAbilityTuning() {}
    static final int SCORPION_DELAY = 4;
    static final int STINGER_POISON_TICKS = 120;
    static final int SCORPION_POISON_TICKS = 100;
    static final int WHIP_SLOW_TICKS = 120;
    static final int LAMYA_BURN_TICKS = 100;
    static final int HAMMER_SLOW_TICKS = 80;
    static final int HAMMER_SLOW_AMPLIFIER = 6;
    static final int DAMAGE_PULSE_INTERVAL = 20;
    static final int DAMAGE_PULSE_COUNT = 3;
    static final int WIND_PULSE_INTERVAL = 5;
    static final int GLASS_PULSE_DAMAGE = 2;
    static final int PENDING_RANGE_SQUARED = 1024;
    static final int ANT_COMMAND_RANGE = 48;
    static final int DASH_RANGE = 3;
    static final int DASH_TARGET_RANGE_SQUARED = 25;
    static final int BASIC_SHOT_COOLDOWN = 12;
    static final int MIRAGE_PIERCE = 4;
    static final int IMPACT_RADIUS = 5;
    static final int WIND_IMPACT_RADIUS = 4;
    static final int WHIP_RADIUS = 6;
    static final int LAMYA_VORTEX_RADIUS = 6;
    static final float PROJECTILE_SPEED = 2.1F;
    static double duneRadius(int slot) { return slot == 1 ? 5 : 4; }
}
