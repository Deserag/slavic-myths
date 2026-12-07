package org.slavicmyths.refactoring;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import org.slavicmyths.content.accessories.AccessoryDefinitions;
import org.slavicmyths.content.armor.ArmorDefinitions;
import org.slavicmyths.content.accessories.znakharstvo.JewelryDefinition;
import org.slavicmyths.content.accessories.sisters.SisterArtifactDefinitions;
import org.slavicmyths.content.accessories.industry.IndustryAccessoryDefinition;

/** Independent literal snapshots: bootstrap identities, ordering, values and immutable ownership. */
public final class EquipmentDefinitionsOffline {
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static float scalar(String text) { return Float.parseFloat(text.replace("F", "")); }
    public static void main(String[] args) throws Exception {
        Path fixtures = Path.of(args.length == 0 ? "tools/refactoring/fixtures" : args[0]);
        var indices = new HashMap<String, Integer>();
        var ids = new HashSet<String>();
        for (String line : Files.readAllLines(fixtures.resolve("accessory-families-baseline.tsv"))) {
            String[] row = line.split("\t", -1);
            int index = indices.getOrDefault(row[0], 0);
            var definitions = AccessoryDefinitions.FAMILIES.get(row[0]);
            check(definitions != null, "Family exists");
            var definition = definitions.get(index);
            check(definition.id().equals(row[1]), "Accessory ID/order");
            check(definition.slot().equals(row[2]), "Curios slot");
            check(definition.rarity().name().equals(row[3]), "Rarity");
            check(ids.add(definition.id()), "Unique registered ID");
            indices.put(row[0], index + 1);
        }
        check(ids.size() == 125 && indices.size() == 9, "Accessory baseline scope");
        for (var entry : indices.entrySet()) {
            var definitions = AccessoryDefinitions.FAMILIES.get(entry.getKey());
            check(definitions.size() == entry.getValue(), "No missing/extra definitions");
            try { definitions.clear(); throw new AssertionError("Mutable family"); }
            catch (UnsupportedOperationException expected) { checks++; }
        }
        for (String line : Files.readAllLines(fixtures.resolve("armor-families-baseline.tsv"))) {
            String[] row = line.split("\t", -1);
            var definition = ArmorDefinitions.SETS.get(row[0]);
            int index = Integer.parseInt(row[1]);
            var piece = definition.piece(index);
            check(definition.materialId().equals(row[2]), "Armor material ID");
            check(definition.enchantment() == Integer.parseInt(row[3]), "Enchantability");
            check(Float.floatToIntBits(definition.toughness()) == Float.floatToIntBits(scalar(row[4])), "Toughness bits");
            check(Float.floatToIntBits(definition.knockback()) == Float.floatToIntBits(scalar(row[5])), "Knockback bits");
            check(piece.itemId().equals(row[6]), "Armor item ID/order");
            check(piece.defense() == Integer.parseInt(row[7]), "Armor defense");
            check(piece.durability() == Integer.parseInt(row[8]), "Durability");
            check(piece.health() == Integer.parseInt(row[9]), "Health");
            if (row[0].equals("ZHARA") || row[0].equals("KING")) {
                int base = new int[]{363,528,495,429}[index];
                check(piece.durability() == (int)Math.ceil(base * (row[0].equals("KING") ? 1.5 : 1.15)), "Original nether formula");
            }
        }
        for (String line : Files.readAllLines(fixtures.resolve("armor-material-baseline.tsv"))) {
            String[] row = line.split("\t", -1);
            var material = ArmorDefinitions.MATERIALS.get(row[0]);
            check(material.materialId().equals(row[1]), "Material key");
            String[] defense = row[2].split(",");
            for (int i = 0; i < 4; i++) check(material.defense(i) == Integer.parseInt(defense[i]), "Material piece defense");
            check(material.enchantment() == Integer.parseInt(row[3]), "Material enchantability");
            check(Float.floatToIntBits(material.toughness()) == Float.floatToIntBits(scalar(row[4])), "Material toughness");
            check(Float.floatToIntBits(material.knockback()) == Float.floatToIntBits(scalar(row[5])), "Material knockback");
            try { material.defenses().clear(); throw new AssertionError("Mutable material"); }
            catch (UnsupportedOperationException expected) { checks++; }
        }
        for (var definition : ArmorDefinitions.SETS.values()) {
            var input = new ArrayList<>(definition.pieces());
            var copy = new ArmorDefinitions.SetDefinition(definition.materialId(), definition.enchantment(), definition.toughness(), definition.knockback(), input);
            input.clear();
            check(copy.pieces().size() == 4, "Defensive piece copy");
            try { definition.pieces().clear(); throw new AssertionError("Mutable pieces"); }
            catch (UnsupportedOperationException expected) { checks++; }
        }
        int jewelry = 0;
        for (String line : Files.readAllLines(fixtures.resolve("jewelry-baseline.tsv"))) {
            String[] row = line.split("\t", -1);
            var definition = JewelryDefinition.values()[jewelry++];
            check(definition.name().equals(row[0]), "Jewelry order");
            check(definition.id().equals(row[1]), "Jewelry stored key");
            check(definition.displayName().equals(row[2]), "Jewelry label");
            check(definition.description().equals(row[3]), "Jewelry description");
        }
        check(jewelry == 6, "Jewelry count");
        check(SisterArtifactDefinitions.IDS.equals(List.of("tryaseya","gneteya","ledeya","agneya","neveya","lomeya")), "Artifact powers/order");
        check(SisterArtifactDefinitions.TYPES.equals(List.of("sisters_ring","sisters_necklace","sisters_belt","sisters_crown","sisters_brooch")), "Artifact bases/order");
        check(SisterArtifactDefinitions.SLOTS.equals(List.of("ring","necklace","belt","head","charm")), "Artifact slots");
        check(SisterArtifactDefinitions.MAX_POWERS == 3, "Artifact component capacity");
        String[] industryIds = {"miners_goggles","prospectors_ring","stone_path_amulet","underground_guard_belt"};
        String[] industrySlots = {"head","ring","necklace","belt"};
        for (int i = 0; i < 4; i++) {
            check(IndustryAccessoryDefinition.values()[i].id().equals(industryIds[i]), "Industry ID/order");
            check(IndustryAccessoryDefinition.values()[i].slot().equals(industrySlots[i]), "Industry slot");
        }
        System.out.println("Equipment metadata baseline PASS: " + checks + " assertions");
    }
}
