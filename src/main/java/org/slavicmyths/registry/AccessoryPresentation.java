package org.slavicmyths.registry;

import net.minecraft.world.item.Rarity;
import java.util.Map;
import java.util.Set;

/** Four presentation ranks shared by the accessory tab and tooltip. */
public final class AccessoryPresentation {
    private static final Map<String,String> SLOT_OVERRIDES = Map.ofEntries(
        Map.entry("gneteya_amulet","necklace"), Map.entry("bauk_cloak","charm"),
        Map.entry("morova_silence_pendant","necklace"), Map.entry("fallen_druzhina_horn","belt"),
        Map.entry("viy_eye","head"), Map.entry("viy_ring","ring"), Map.entry("nine_mor_amulet","necklace"),
        Map.entry("sisters_ring","ring"), Map.entry("sisters_necklace","necklace"),
        Map.entry("sisters_belt","belt"), Map.entry("sisters_crown","head"), Map.entry("sisters_brooch","charm"),
        Map.entry("tide_ring","ring"), Map.entry("abyss_necklace","necklace"), Map.entry("storm_bracelet","charm"),
        Map.entry("tailwind_feather","charm"), Map.entry("tsar_pike_belt","belt"), Map.entry("zhelva_amulet","charm"),
        Map.entry("frost_permafrost_ring","ring"), Map.entry("winter_owl_feather","charm"),
        Map.entry("northern_wolverine_fang","necklace"), Map.entry("ice_captain_belt","belt"),
        Map.entry("snow_queen_heart","necklace"), Map.entry("silence_ring","ring"), Map.entry("ice_crown","head"),
        Map.entry("steppe_prince_cloak","charm"), Map.entry("badlands_copper_crown","charm"),
        Map.entry("nether_aura_amulet","necklace"));
    // Manual activation (including key-bound equipped items), not automatic reactive effects.
    private static final Set<String> ACTIVE = Set.of("hunter_charm", "obereg_ohotnika",
        "amulet_two_winters", "badlands_copper_crown", "tailwind_feather",
        "viy_ring", "ring_of_grey_pack", "elusive_shadow_charm", "unbreakable_mountain_heart");
    public static boolean isActive(String id) { return ACTIVE.contains(id)||id.equals("navigator_compass"); }
    public static boolean isAccessory(String id) {
        var entry = CreativeCatalog.entry(id);
        return entry != null && entry.tab().equals("accessories");
    }
    public static int rank(Rarity rarity) {
        if (rarity == Rarity.EPIC) return 3;
        if (rarity == Rarity.RARE) return 2;
        if (rarity == Rarity.UNCOMMON) return 1;
        return 0;
    }
    public static int color(Rarity rarity) {
        return switch (rank(rarity)) {
            case 3 -> 0xFFAA00;
            case 2 -> 0xAA55FF;
            case 1 -> 0x5555FF;
            default -> 0xFFFFFF;
        };
    }
    public static int slotOrder(String id) {
        var entry = CreativeCatalog.entry(id);
        String slot = SLOT_OVERRIDES.getOrDefault(id, entry == null ? "" : entry.group());
        if (slot.equals("offhand")) slot = "charm";
        return switch (slot) {
            case "ring" -> 0;
            case "necklace" -> 1;
            case "charm" -> 2;
            case "belt" -> 3;
            case "head" -> 4;
            default -> 5;
        };
    }
    private AccessoryPresentation() {}
}
