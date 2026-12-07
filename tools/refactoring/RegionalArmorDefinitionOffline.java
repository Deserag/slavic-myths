package org.slavicmyths.refactoring;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.content.armor.regional.RegionalArmorDefinition;

/** Independent literal baseline from the five original SetKind definitions. */
public final class RegionalArmorDefinitionOffline {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var definitions = List.of(RegionalArmorDefinition.DESERT, RegionalArmorDefinition.MALACHITE,
            RegionalArmorDefinition.EARTH_WORLD, RegionalArmorDefinition.ROGUE, RegionalArmorDefinition.VEDUN);
        String[] keys = {"desert", "malachite", "earth_world", "rogue", "vedun"};
        int[][] armor = {{5,9,7,4},{4,9,8,4},{6,12,10,6},{4,7,6,3},{3,7,5,3}};
        int[][] health = {{3,6,5,2},{4,6,5,3},{5,9,7,5},{2,4,4,2},{3,5,4,2}};
        int[] durability = {550,800,750,650};
        float[] toughness = {2.5F,3.5F,4.5F,2F,1.5F};
        float[] knockback = {0F,.125F,.175F,.025F,.05F};
        for (int set = 0; set < 5; set++) {
            var definition = definitions.get(set);
            check(definition.key().equals(keys[set]), "Registry key");
            check(Float.floatToIntBits(definition.toughness()) == Float.floatToIntBits(toughness[set]), "Toughness");
            check(Float.floatToIntBits(definition.knockback()) == Float.floatToIntBits(knockback[set]), "Knockback");
            for (int piece = 0; piece < 4; piece++) {
                check(definition.armor(piece) == armor[set][piece], "Defense");
                check(definition.health(piece) == health[set][piece], "Health");
                check(definition.durability(piece) == durability[piece] + (set == 2 ? 500 : set == 1 ? 100 : 0), "Durability");
                double speed = set == 0 ? new double[]{.03,.04,.04,.04}[piece] : ((set == 2 || set == 3) && piece == 3 ? .25 : 0);
                check(Double.doubleToLongBits(definition.speed(piece)) == Double.doubleToLongBits(speed), "Speed");
            }
            var input = new ArrayList<>(definition.pieces());
            var copy = new RegionalArmorDefinition(definition.key(), input, definition.toughness(), definition.knockback());
            input.clear();
            check(copy.pieces().size() == 4, "Defensive copy");
            try {
                definition.pieces().clear();
                throw new AssertionError("Mutable armor pieces");
            } catch (UnsupportedOperationException expected) { checks++; }
        }
        try {
            new RegionalArmorDefinition("invalid", List.of(), 0, 0);
            throw new AssertionError("Invalid piece count");
        } catch (IllegalArgumentException expected) { checks++; }
        System.out.println("Regional armor definitions PASS: " + checks + " checks, 5 sets / 20 pieces");
    }
}
