package org.slavicmyths.refactoring;

import java.util.HashSet;
import org.slavicmyths.content.weapons.desert.DesertWeaponSpec;

/** Locks down production IDs, legacy key strings and the existing desert balance. */
public final class DesertWeaponContractOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        String[] ids = {"scorpion_double_sting", "stinger_dagger", "sand_sling", "desert_glass_blade",
                "hala_solar_staff", "dune_mace", "mirage_bow", "quicksand_whip",
                "colony_scepter", "four_winds_fists", "lamya_weapon", "buried_hammer"};
        int[][] damage = {{18,26,0,0},{16,24,0,0},{16,28,0,0},{20,28,0,0},
                {24,36,46,0},{28,38,48,0},{26,36,44,0},{22,30,42,0},
                {32,12,60,72},{28,48,60,72},{34,48,60,72},{36,48,60,72}};
        float[] speeds={2.2F,2.2F,1.4F,1.4F,1.4F,.85F,1.4F,1.4F,1.4F,1.7F,1.4F,.85F};
        int speedIndex=0;
        for(var definition:DesertWeaponSpec.values())need(definition.attackSpeed()==speeds[speedIndex++],definition.id+" attack speed");
        var values = DesertWeaponSpec.values();
        need(values.length == ids.length, "definition count");
        var seen = new HashSet<String>();
        for (int i = 0; i < ids.length; i++) {
            var definition = values[i];
            need(definition.id.equals(ids[i]) && seen.add(ids[i]), "canonical ID/order");
            need(DesertWeaponSpec.byId(ids[i]) == definition, "indexed lookup");
            need(definition.baseDamage == damage[i][0] && definition.rightDamage == damage[i][1]
                    && definition.shiftRightDamage == damage[i][2] && definition.shiftLeftDamage == damage[i][3],
                    "damage unchanged " + ids[i]);
            var rank = DesertWeaponSpec.Rank.values()[i / 4];
            need(definition.rank == rank, "rarity unchanged");
            need(definition.cooldownTicks(false,false) == new int[]{100,160,200}[i/4], "normal cooldown");
            need(definition.cooldownTicks(true,false) == new int[]{0,300,400}[i/4], "shift right cooldown");
            need(definition.cooldownTicks(false,true) == new int[]{0,0,700}[i/4], "shift left cooldown");
            need(definition.cooldownTicks(true,true) == 0, "combined invalid input");
            for (int slot = -1; slot <= 4; slot++) {
                String expected = "CD_desert_" + ids[i] + "_" + slot;
                need(DesertWeaponSpec.cooldownKey(ids[i],slot).equals(expected), "legacy key");
            }
        }
        for (String id : new String[]{null, "", "MIRAGE_BOW", "unknown"}) {
            need(DesertWeaponSpec.byId(id) == null, "unknown ID");
            need(DesertWeaponSpec.cooldownKey(id, 1).equals("CD_desert_" + id + "_1"), "fallback key");
        }
        need(DesertWeaponSpec.MIRAGE_BOW.baseDamage == 26, "native bow base");
        need(DesertWeaponSpec.MIRAGE_ARROW == 12, "volley projectile");
        need(DesertWeaponSpec.MIRAGE_BOW.shiftRightDamage == 44, "pierce projectile");
        need(DesertWeaponSpec.MIRAGE_VOLLEY_COOLDOWN_TICKS == 160, "volley cooldown");
        need(DesertWeaponSpec.MIRAGE_PIERCE_COOLDOWN_TICKS == 300, "pierce cooldown");
        System.out.println("Desert weapon contract offline PASS: " + checks + " assertions");
    }
}
