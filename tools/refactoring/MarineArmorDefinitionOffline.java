package org.slavicmyths.refactoring;

import org.slavicmyths.content.armor.marine.MarineArmorDefinition;

public final class MarineArmorDefinitionOffline {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        String[] names = {"HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS"};
        String[] ids = {"tide_helmet", "abyss_chestplate", "storm_leggings", "waterwalk_boots"};
        int[] defense = {3,9,7,3};
        int[] durability = {407,592,555,481};
        var pieces = MarineArmorDefinition.values();
        check(pieces.length == 4, "Four registered pieces");
        for (int i = 0; i < 4; i++) {
            check(pieces[i].name().equals(names[i]), "Piece order");
            check(pieces[i].itemId().equals(ids[i]), "Registry ID");
            check(pieces[i].defense() == defense[i], "Defense");
            check(pieces[i].durability() == durability[i], "Durability");
        }
        check(MarineArmorDefinition.MATERIAL_ID.equals("marine_armor"), "Material and layer ID");
        check(MarineArmorDefinition.ENCHANTMENT_VALUE == 18, "Enchantability");
        check(Float.floatToIntBits(MarineArmorDefinition.TOUGHNESS) == Float.floatToIntBits(3F), "Toughness");
        check(Float.floatToIntBits(MarineArmorDefinition.KNOCKBACK_RESISTANCE) == Float.floatToIntBits(.05F), "Knockback");
        pieces[0] = null;
        check(MarineArmorDefinition.values()[0] == MarineArmorDefinition.HELMET, "Immutable order");
        System.out.println("Marine armor bootstrap PASS: " + checks + " independent baseline checks");
    }
}
