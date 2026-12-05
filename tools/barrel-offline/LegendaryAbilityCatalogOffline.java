package org.slavicmyths.combat.abilities;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.combat.LegendaryExtraSkills;
import org.slavicmyths.combat.WeaponInputHandler;

/** Snapshot of the pre-refactor 19 definitions and legacy Java API. No world or game launch. */
public final class LegendaryAbilityCatalogOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        List<String> rows = Files.readAllLines(Path.of("tools/refactoring/fixtures/legendary-extra-baseline.tsv"),
                StandardCharsets.UTF_8);
        var definitions = LegendaryAbilityCatalog.Skill.values();
        var legacy = LegendaryExtraSkills.Skill.values();
        need(rows.size() == 19 && definitions.length == rows.size() && legacy.length == rows.size(), "catalog size");
        var weapons = new HashSet<String>();
        var icons = new HashSet<String>();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i).split("\\t", -1);
            need(row.length == 7, "baseline row");
            var definition = definitions[i];
            var old = legacy[i];
            String name = row[0], weapon = row[1], icon = row[2], action = row[3];
            int cooldown = Integer.parseInt(row[4]), wear = Integer.parseInt(row[5]);
            String description = row[6];
            weapons.add(weapon);
            need(icons.add(icon), "unique icon");
            need(definition.name().equals(name) && old.name().equals(name), "stable enum order " + name);
            need(definition.weapon.equals(weapon) && old.weapon.equals(weapon), "registry path");
            need(definition.icon.equals(icon) && old.icon.equals(icon), "icon");
            need(definition.input.name().equals(action) && old.action.name().equals(action), "action");
            need(definition.input.wireId == old.action.id(), "wire action ID");
            need(definition.cooldown == cooldown && old.cooldown == cooldown, "cooldown");
            need(definition.wear == wear && old.wear == wear, "wear");
            need(definition.description.equals(description) && old.description.equals(description), "description");
            String expectedKey = "LegendaryExtraReady_" + icon;
            need(definition.key().equals(expectedKey) && old.key().equals(expectedKey), "save key");
            need(definition.translationKey().equals("tooltip.slavicmyths.legendary." + icon), "translation key");
            String label = switch (action) {
                case "LEFT_CLICK" -> "L"; case "RIGHT_CLICK" -> "R";
                case "SHIFT_LEFT_CLICK" -> "S+L"; default -> "S+R";
            };
            String tooltipLabel = switch (action) {
                case "LEFT_CLICK" -> "ЛКМ"; case "RIGHT_CLICK" -> "ПКМ";
                case "SHIFT_LEFT_CLICK" -> "Shift+ЛКМ"; default -> "Shift+ПКМ";
            };
            need(definition.label().equals(label) && old.label().equals(label), "HUD label");
            need(definition.tooltipFallback().equals(tooltipLabel + " — " + description), "tooltip fallback");
            need(LegendaryAbilityCatalog.forWeapon("slavicmyths", weapon).contains(definition), "weapon grouping");
            need(LegendaryAbilityCatalog.skill("slavicmyths", weapon, definition.input) == definition, "slot lookup");
            var tag = new CompoundTag();
            tag.putLong(expectedKey, 200);
            for (long now : new long[]{0, 199, 200, 201, 1000}) {
                long expected = Math.max(0L, 200 - now);
                need(definition.remaining(200, now) == expected, "shared remaining");
                need(LegendaryExtraSkills.remaining(tag, old, now) == expected, "legacy remaining");
            }
        }
        need(weapons.size() == 16, "weapon count");
        for (var weapon : weapons) {
            var group = LegendaryAbilityCatalog.forWeapon("slavicmyths", weapon);
            var expected = rows.stream().map(row -> row.split("\\t", -1))
                    .filter(row -> row[1].equals(weapon)).map(row -> row[0]).toList();
            need(group.stream().map(Enum::name).toList().equals(expected), "group order " + weapon);
            try {
                group.clear();
                throw new AssertionError("mutable catalog list");
            } catch (UnsupportedOperationException expectedFailure) {
                checks++;
            }
            for (var input : WeaponActionSpec.values()) {
                var found = LegendaryAbilityCatalog.skill("slavicmyths", weapon, input);
                need(found == group.stream().filter(skill -> skill.input == input).findFirst().orElse(null), "slot match");
            }
        }
        for (var input : WeaponActionSpec.values()) {
            var wire = WeaponInputHandler.Action.fromId(input.wireId);
            need(wire != null && wire.name().equals(input.name()), "network contract");
            need(wire.spec() == input && wire.id() == input.wireId, "shared action");
            need(wire.shifted() == (input.wireId == 2 || input.wireId == 3), "shift modifier");
            need(WeaponActionSpec.fromId(input.wireId) == input, "shared wire decode");
        }
        need(WeaponInputHandler.Action.fromId(-1) == null && WeaponInputHandler.Action.fromId(4) == null,
                "invalid action IDs");
        need(WeaponActionSpec.fromId(Integer.MIN_VALUE) == null && WeaponActionSpec.fromId(Integer.MAX_VALUE) == null,
                "invalid shared wire IDs");
        need(LegendaryAbilityCatalog.forWeapon("minecraft", "lomeya_hammer").isEmpty(), "foreign namespace");
        need(LegendaryAbilityCatalog.forWeapon("slavicmyths", "unknown").isEmpty(), "unknown weapon");
        need(LegendaryAbilityCatalog.forWeapon(null, null).isEmpty(), "null lookup");
        System.out.println("Legendary ability catalog offline PASS: " + checks + " assertions");
    }
}
