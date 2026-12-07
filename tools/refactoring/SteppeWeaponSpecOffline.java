package org.slavicmyths.refactoring;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import org.slavicmyths.combat.abilities.WeaponActionSpec;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec;

/** Source snapshot from the old Kind enum, intercept predicates, tooltips and HUD switch. */
public final class SteppeWeaponSpecOffline {
    private static String approvedIcon(String id,String old) {
        return switch(old) {
            case "crit" -> "critical_strike";
            case "shot" -> "skarapeya_needle_shot";
            case "wave" -> "serpent_blade_wave";
            case "mode" -> id.equals("skarapeya_blade")?"split_blade_mode":"skarapeya_gusli_poison_mode";
            default -> old;
        };
    }
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        var rows = Files.readAllLines(Path.of("tools/refactoring/fixtures/steppe-weapon-baseline.tsv"),
                StandardCharsets.UTF_8);
        var values = SteppeWeaponSpec.values();
        need(rows.size() == 20 && values.length == rows.size(), "weapon count");
        var ids = new HashSet<String>();
        int slots = 0;
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i).split("\t", -1);
            need(row.length == 15, "baseline columns");
            var spec = values[i];
            need(spec.name().equals(row[0]), "enum order");
            need(spec.id.equals(row[1]) && ids.add(spec.id), "registry ID");
            need(SteppeWeaponSpec.byId(spec.id) == spec, "indexed lookup");
            need(spec.name.equals(row[2]) && spec.tip.equals(row[6]), "display metadata");
            need(Float.floatToIntBits(spec.damage) == Float.floatToIntBits(Float.parseFloat(row[3])), "base damage");
            need(Float.floatToIntBits(spec.speed) == Float.floatToIntBits(Float.parseFloat(row[4])), "attack speed");
            need(spec.durability == Integer.parseInt(row[5]), "durability");
            need(spec.rank.name().equals(row[7]), "rarity");
            need(spec.bow == Boolean.parseBoolean(row[8]), "native bow");
            need(spec.pair == Boolean.parseBoolean(row[9]), "pair");
            need(spec.serpent == Boolean.parseBoolean(row[10]), "serpent");
            need(Float.floatToIntBits(spec.reach) == Float.floatToIntBits(Float.parseFloat(row[11])), "reach");
            need(spec.standard() == spec.id.startsWith("steppe_"), "standard");
            int mask = Integer.parseInt(row[12]);
            for (var action : WeaponActionSpec.values()) {
                need(spec.intercepts(action) == ((mask & (1 << action.wireId)) != 0), "input " + spec.id);
                String key = "SteppeCD_" + spec.id + "_" + action.wireId;
                need(spec.cooldownKey(action).equals(key), "persistent key");
                need(spec.cooldownKeys().get(action.wireId).equals(key), "mirror key/order");
            }
            need(spec.descriptions().equals(List.of(row[13].split(Pattern.quote("|||"), -1))), "tooltip text");
            var expectedSlots = row[14].split(";", -1);
            need(spec.hudSlots().size() == expectedSlots.length, "HUD count");
            slots += expectedSlots.length;
            for (int j = 0; j < expectedSlots.length; j++) {
                var old = expectedSlots[j].split(Pattern.quote("|"), -1);
                var slot = spec.hudSlots().get(j);
                need(slot.icon(false).equals(approvedIcon(spec.id,old[0])) && slot.icon(true).equals(approvedIcon(spec.id,old[1])), "mode icon");
                need(slot.label().equals(old[2]), "HUD label");
                need(slot.readiness().name().equals(old[3]), "readiness");
                if (!old[4].isEmpty()) need(slot.action().wireId == Integer.parseInt(old[4]), "deadline slot");
            }
            try {
                spec.hudSlots().clear();
                throw new AssertionError("mutable HUD");
            } catch (UnsupportedOperationException expected) { checks++; }
        }
        need(SteppeWeaponSpec.byId(null) == null && SteppeWeaponSpec.byId("steppe_veles_staff") == null, "external weapon");
        System.out.println("Steppe weapon spec offline PASS: " + checks + " assertions; " + slots + " HUD slots");
    }
}
