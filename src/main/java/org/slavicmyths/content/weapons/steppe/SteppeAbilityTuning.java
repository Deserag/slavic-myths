package org.slavicmyths.content.weapons.steppe;

/** Effective values of existing active steppe abilities; HP, blocks and ticks. */
public final class SteppeAbilityTuning {
    private SteppeAbilityTuning() {}

    public record Cost(int ticks, int wear) {}
    public record Wave(double range, float damage, int pierce) {}
    public record Area(double radius, double angle, float damage) {}
    public record Effect(int ticks, int amplifier) {}

    public static final Cost POISON_SWITCH_COST = new Cost(8, 0);
    public static final Cost BLADE_SWITCH_COST = new Cost(10, 0);
    public static final Cost NEEDLE_THREAD_COST = new Cost(100, 2);
    public static final Wave NEEDLE_THREAD_WAVE = new Wave(12, 30, 3);
    public static final int NEEDLE_FAN_COUNT = 3;
    public static final float NEEDLE_DAMAGE = 24;
    public static final float NEEDLE_SPREAD = 3;
    public static final int NEEDLE_SINGLE_TICKS = 8;
    public static final int NEEDLE_FAN_TICKS = 60;
    public static final int BOW_FAN_COUNT = 3;
    public static final float DIV_BOW_FAN_DAMAGE = 23;
    public static final float DIV_BOW_PIERCE_DAMAGE = 38;
    public static final float BOW_FAN_SPREAD = 8;
    public static final int BOW_PIERCE_LEVEL = 3;
    public static final float POLKAN_BOW_FAN_DAMAGE = 20;
    public static final float POLKAN_BOW_PIERCE_DAMAGE = 34;
    public static final Cost BOW_FAN_COST = new Cost(100, 1);
    public static final Cost BOW_PIERCE_COST = new Cost(160, 1);
    public static final Cost POLKAN_SWEEP_COST = new Cost(100, 1);
    public static final Area POLKAN_SWEEP_AREA = new Area(5, 100, 25);
    public static final int POLKAN_TRIPLE_COUNT = 3;
    public static final int POLKAN_TRIPLE_INTERVAL = 14;
    public static final float STEPPE_SPEAR_DAMAGE = 20;
    public static final float POLKAN_SPEAR_DAMAGE = 34;
    public static final Cost POLKAN_TRIPLE_COST = new Cost(400, 1);
    public static final Cost SPEAR_THROW_COST = new Cost(80, 1);
    public static final Cost GUSLI_ZONE_COST = new Cost(260, 3);
    public static final Cost GUSLI_MELODY_COST = new Cost(220, 3);
    public static final Cost GUSLI_PRIMARY_COST = new Cost(12, 1);
    public static final Wave GUSLI_MELODY_WAVE = new Wave(20, 24, 4);
    public static final Wave GUSLI_PRIMARY_WAVE = new Wave(16, 27, 2);
    public static final Area GUSLI_ZONE_AREA = new Area(4, 180, 16);
    public static final int GUSLI_MELODY_COUNT = 5;
    public static final int GUSLI_MELODY_INTERVAL = 12;
    public static final double GUSLI_ZONE_AIM = 24;
    public static final double GUSLI_ZONE_FALLBACK = 8;
    public static final int GUSLI_ZONE_COUNT = 5;
    public static final int GUSLI_ZONE_INTERVAL = 20;
    public static final Cost DIV_STAFF_MARK_COST = new Cost(20, 1);
    public static final Cost DIV_STAFF_FAN_COST = new Cost(120, 1);
    public static final Cost DIV_STAFF_DOOM_COST = new Cost(120, 1);
    public static final Wave DIV_STAFF_MARK_WAVE = new Wave(24, 26, 1);
    public static final Area DIV_STAFF_FAN_AREA = new Area(7, 65, 26);
    public static final double DIV_STAFF_DOOM_AIM = 24;
    public static final int DIV_STAFF_DOOM_MARKS = 4;
    public static final Cost BLADE_CIRCLE_COST = new Cost(160, 1);
    public static final Cost BLADE_WAVE_COST = new Cost(120, 1);
    public static final Cost BLADE_SERIES_COST = new Cost(150, 2);
    public static final Cost BLADE_THROW_COST = new Cost(120, 2);
    public static final Wave BLADE_WAVE = new Wave(18, 36, 5);
    public static final Area BLADE_CIRCLE_AREA = new Area(5.5, 180, 34);
    public static final int BLADE_SERIES_COUNT = 3;
    public static final int BLADE_SERIES_INTERVAL = 10;
    public static final double BLADE_SERIES_AIM = 5;
    public static final float BLADE_SERIES_DAMAGE = 19;
    public static final float BLADE_THROW_DAMAGE = 23;
    public static final float BLADE_THROW_SPREAD = 5;
    public static final Cost WHIP_ATTACK_COST = new Cost(100, 1);
    public static final Wave WHIP_WAVE = new Wave(12, 34, 3);
    public static final Area WHIP_CIRCLE_AREA = new Area(5, 180, 28);
    public static final Cost PAIR_DASH_COST = new Cost(100, 1);
    public static final Cost DIV_CLAWS_DIVE_COST = new Cost(220, 2);
    public static final Cost PAIR_SERIES_COST = new Cost(180, 2);
    public static final Area DIV_CLAWS_DIVE_AREA = new Area(3, 180, 24);
    public static final double PAIR_AIM = 7;
    public static final int DIV_CLAWS_SERIES_COUNT = 4;
    public static final int PAIR_SERIES_INTERVAL = 10;
    public static final float DIV_CLAWS_SERIES_DAMAGE = 18;
    public static final double DIV_CLAWS_LIFT = .65;
    public static final int DIV_CLAWS_DIVE_DELAY = 14;
    public static final double DIV_CLAWS_DIVE_DISTANCE = 6;
    public static final double PAIR_DASH_DISTANCE = 5;
    public static final double PAIR_SERIES_RANGE_SQ = 25;
    public static final int PAIR_SERIES_COUNT = 3;
    public static final float PAIR_SERIES_DAMAGE = 9;
    public static final float HYENA_WOUNDED_DAMAGE = 24;
    public static final float DIV_CLAWS_DASH_DAMAGE = 28;
    public static final float PAIR_DASH_DAMAGE = 18;
    public static final Cost POLKAN_COMMAND_COST = new Cost(240, 2);
    public static final double POLKAN_COMMAND_RADIUS = 5;
    public static final double POLKAN_COMMAND_RADIUS_SQ = 25;
    public static final Effect POLKAN_COMMAND_RESISTANCE = new Effect(60, 0);
    public static final Effect POLKAN_COMMAND_WEAKNESS = new Effect(80, 1);
    public static final Cost POLKAN_AXE_DASH_COST = new Cost(140, 1);
    public static final double POLKAN_AXE_AIM = 7;
    public static final double POLKAN_AXE_DASH = 5;
    public static final float POLKAN_AXE_DASH_DAMAGE = 32;
    public static final Cost STANDARD_ATTACK_COST = new Cost(100, 1);
    public static final Wave STANDARD_HALBERD_WAVE = new Wave(7, 18, 2);
    public static final double STANDARD_AXE_AIM = 4.5;
    public static final float STANDARD_AXE_DAMAGE = 22;
    public static final double STANDARD_SWORD_RADIUS = 4;
    public static final double STANDARD_AREA_RADIUS = 4.5;
    public static final double STANDARD_SWORD_ANGLE = 65;
    public static final double STANDARD_AREA_ANGLE = 180;
    public static final float POLKAN_AXE_SWEEP_DAMAGE = 25;
    public static final float STANDARD_AREA_BONUS = 2;

    // Item modes, native projectiles and weapon-specific passive values.
    public static final float SPLIT_BLADE_DAMAGE = 24;
    public static final float SPLIT_BLADE_SPEED = 2.0F;
    public static final double NATIVE_CROSSBOW_BONUS = 3;
    public static final double NATIVE_DIV_BOW_BONUS = 7.0;
    public static final double NATIVE_POLKAN_BOW_BONUS = 5.5;
    public static final double NATIVE_STEPPE_BOW_BONUS = 3.0;
    public static final Effect WEAPON_POISON_POISON = new Effect(100, 0);
    public static final Effect WEAPON_POISON_WITHER = new Effect(80, 0);
    public static final Effect WEAPON_POISON_MOVEMENT_SLOWDOWN = new Effect(60, 1);
    public static final Effect WEAPON_POISON_WEAKNESS = new Effect(100, 0);
    public static final Effect WEAPON_POISON_BLINDNESS = new Effect(40, 0);
    public static final double DIV_DOOM_RADIUS = 2.5;
    public static final double DIV_DOOM_RADIUS_SQ = 6.25;
    public static final int DIV_DOOM_DELAY = 20;
    public static final float DIV_DOOM_DAMAGE = 36;
    public static final float HYENA_PASSIVE_THRESHOLD = .5F;
    public static final float HYENA_PASSIVE_MULTIPLIER = 1.20F;
    public static final int HYENA_BLEED_DURATION = 80;
    public static final int HYENA_BLEED_COUNT = 4;
    public static final int HYENA_BLEED_INTERVAL = 20;
    public static final double HYENA_BLEED_RANGE_SQ = 256;
    public static final float HYENA_BLEED_DAMAGE = 2;
    public static final float RETURNING_PROJECTILE_SPEED = 2.3F;
    public static final float NEEDLE_PROJECTILE_SPEED = 2.5F;
    public static final float SPECIAL_BOW_SPEED = 3.2F;
    public static final float SPECIAL_OTHER_PROJECTILE_SPEED = 2.5F;
}
