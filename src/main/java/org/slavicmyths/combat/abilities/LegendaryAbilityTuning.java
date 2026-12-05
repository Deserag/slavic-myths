package org.slavicmyths.combat.abilities;

/**
 * Effective numerical parameters of the existing additional legendary attacks.
 * Damage is raw HP, distances are blocks, duration is ticks, amplifier is zero-based.
 * This catalog deliberately excludes ordinary/other native attacks and presentation effects.
 * Target selection, damage provenance and effect application remain in the executor.
 */
public final class LegendaryAbilityTuning {
    private LegendaryAbilityTuning() {}

    public record LineStrike(double range, int targets, float damage) {}
    public record ConeStrike(double radius, double dot, int targets, float damage) {}
    public record TimedEffect(int ticks, int amplifier) {}
    public record Pull(double horizontal, double vertical) {}

    public static final ConeStrike LOMEYA_STRIKE = new ConeStrike(4.5, .4, 4, 42);
    public static final double LOMEYA_KNOCKBACK = 1.1;

    public static final LineStrike NEVEYA_STRIKE = new LineStrike(6, 1, 30);
    public static final float NEVEYA_MARKED_DAMAGE = 50;

    public static final LineStrike SPEAR_STRIKE = new LineStrike(8, 3, 42);
    public static final LineStrike HARPOON_STRIKE = new LineStrike(5, 2, 34);

    public static final TimedEffect AXE_ABSORPTION = new TimedEffect(120, 1);

    public static final LineStrike POLOZ_STRIKE = new LineStrike(8, 1, 32);
    public static final Pull POLOZ_PULL = new Pull(.9, .12);

    public static final TimedEffect KARACHUN_SPEED = new TimedEffect(80, 1);
    public static final TimedEffect KARACHUN_RESISTANCE = new TimedEffect(40, 0);

    public static final LineStrike PHARAOHKA_STRIKE = new LineStrike(8, 1, 30);
    public static final TimedEffect PHARAOHKA_SLOW = new TimedEffect(40, 1);

    public static final TimedEffect ANCHOR_RESISTANCE = new TimedEffect(60, 1);
    public static final TimedEffect ANCHOR_SLOW = new TimedEffect(60, 0);

    public static final ConeStrike ASHEN_ARC_STRIKE = new ConeStrike(4.5, .4, 3, 38);
    public static final int ASHEN_ARC_FIRE_TICKS = 40;
    public static final LineStrike ASHEN_CUT_STRIKE = new LineStrike(6, 1, 42);
    public static final int ASHEN_CUT_FIRE_TICKS = 80;

    public static final ConeStrike TUGARIN_CROSS_STRIKE = new ConeStrike(4, .35, 3, 12);
    public static final LineStrike TUGARIN_THRUST_STRIKE = new LineStrike(5, 1, 16);
    public static final int TUGARIN_BLEED_LEVEL = 2;
    public static final TimedEffect TUGARIN_THRUST_SLOW = new TimedEffect(40, 0);

    public static final ConeStrike OSTROGA_SWEEP_STRIKE = new ConeStrike(4.5, .4, 3, 28);
    public static final double OSTROGA_SWEEP_KNOCKBACK = .65;
    public static final LineStrike OSTROGA_SEAL_STRIKE = new LineStrike(7, 1, 34);
    public static final TimedEffect OSTROGA_SEAL_WITHER = new TimedEffect(60, 0);
    public static final TimedEffect OSTROGA_SEAL_SLOW = new TimedEffect(40, 0);

    public static final TimedEffect SHADOW_VEIL_INVISIBILITY = new TimedEffect(60, 0);
    public static final TimedEffect SHADOW_VEIL_SPEED = new TimedEffect(60, 0);

    public static final LineStrike VOLCANIC_LASH_STRIKE = new LineStrike(6, 1, 36);
    public static final int VOLCANIC_LASH_FIRE_TICKS = 60;
    public static final double VOLCANIC_LASH_KNOCKBACK = .8;

    public static final float INFERNAL_QUICK_DAMAGE = 20;
    public static final float EMPOWERED_QUICK_DAMAGE = 26;

    public static float infernalQuickDamage(boolean empowered) {
        return empowered ? EMPOWERED_QUICK_DAMAGE : INFERNAL_QUICK_DAMAGE;
    }
}
