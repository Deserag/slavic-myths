package org.slavicmyths.refactoring;

import org.slavicmyths.combat.abilities.LegendaryAbilityTuning;

/** Independent baseline of effective values, from the pre-refactor executor and native bow. */
public final class LegendaryAbilityTuningOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    private static void line(LegendaryAbilityTuning.LineStrike strike, double range, int count, float damage) {
        need(strike.range() == range && strike.targets() == count && strike.damage() == damage, "line " + strike);
    }
    private static void cone(LegendaryAbilityTuning.ConeStrike strike, double radius, double dot, int count, float damage) {
        need(strike.radius() == radius && strike.dot() == dot && strike.targets() == count && strike.damage() == damage,
                "cone " + strike);
    }
    private static void effect(LegendaryAbilityTuning.TimedEffect effect, int ticks, int amplifier) {
        need(effect.ticks() == ticks && effect.amplifier() == amplifier, "effect " + effect);
    }
    public static void main(String[] args) {
        cone(LegendaryAbilityTuning.LOMEYA_STRIKE, 4.5, .4, 4, 42);
        need(LegendaryAbilityTuning.LOMEYA_KNOCKBACK == 1.1, "Lomeya knockback");
        line(LegendaryAbilityTuning.NEVEYA_STRIKE, 6, 1, 30);
        need(LegendaryAbilityTuning.NEVEYA_MARKED_DAMAGE == 50, "Neveya own mark");
        line(LegendaryAbilityTuning.SPEAR_STRIKE, 8, 3, 42);
        line(LegendaryAbilityTuning.HARPOON_STRIKE, 5, 2, 34);
        effect(LegendaryAbilityTuning.AXE_ABSORPTION, 120, 1);
        line(LegendaryAbilityTuning.POLOZ_STRIKE, 8, 1, 32);
        need(LegendaryAbilityTuning.POLOZ_PULL.horizontal() == .9
                && LegendaryAbilityTuning.POLOZ_PULL.vertical() == .12, "Poloz pull");
        effect(LegendaryAbilityTuning.KARACHUN_SPEED, 80, 1);
        effect(LegendaryAbilityTuning.KARACHUN_RESISTANCE, 40, 0);
        line(LegendaryAbilityTuning.PHARAOHKA_STRIKE, 8, 1, 30);
        effect(LegendaryAbilityTuning.PHARAOHKA_SLOW, 40, 1);
        effect(LegendaryAbilityTuning.ANCHOR_RESISTANCE, 60, 1);
        effect(LegendaryAbilityTuning.ANCHOR_SLOW, 60, 0);
        cone(LegendaryAbilityTuning.ASHEN_ARC_STRIKE, 4.5, .4, 3, 38);
        need(LegendaryAbilityTuning.ASHEN_ARC_FIRE_TICKS == 40, "ash arc fire");
        line(LegendaryAbilityTuning.ASHEN_CUT_STRIKE, 6, 1, 42);
        need(LegendaryAbilityTuning.ASHEN_CUT_FIRE_TICKS == 80, "ash cut fire");
        cone(LegendaryAbilityTuning.TUGARIN_CROSS_STRIKE, 4, .35, 3, 12);
        line(LegendaryAbilityTuning.TUGARIN_THRUST_STRIKE, 5, 1, 16);
        need(LegendaryAbilityTuning.TUGARIN_BLEED_LEVEL == 2, "Tugarin bleed");
        effect(LegendaryAbilityTuning.TUGARIN_THRUST_SLOW, 40, 0);
        cone(LegendaryAbilityTuning.OSTROGA_SWEEP_STRIKE, 4.5, .4, 3, 28);
        need(LegendaryAbilityTuning.OSTROGA_SWEEP_KNOCKBACK == .65, "Ostroga knockback");
        line(LegendaryAbilityTuning.OSTROGA_SEAL_STRIKE, 7, 1, 34);
        effect(LegendaryAbilityTuning.OSTROGA_SEAL_WITHER, 60, 0);
        effect(LegendaryAbilityTuning.OSTROGA_SEAL_SLOW, 40, 0);
        effect(LegendaryAbilityTuning.SHADOW_VEIL_INVISIBILITY, 60, 0);
        effect(LegendaryAbilityTuning.SHADOW_VEIL_SPEED, 60, 0);
        line(LegendaryAbilityTuning.VOLCANIC_LASH_STRIKE, 6, 1, 36);
        need(LegendaryAbilityTuning.VOLCANIC_LASH_FIRE_TICKS == 60, "volcanic fire");
        need(LegendaryAbilityTuning.VOLCANIC_LASH_KNOCKBACK == .8, "volcanic knockback");
        need(LegendaryAbilityTuning.infernalQuickDamage(false) == 20, "infernal quick");
        need(LegendaryAbilityTuning.infernalQuickDamage(true) == 26, "empowered quick");
        System.out.println("Legendary ability tuning offline PASS: " + checks + " assertions");
    }
}
