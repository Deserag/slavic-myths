package org.slavicmyths.content.armor;

import java.util.List;
import java.util.Map;

/** Immutable bootstrap values; piece order is helmet/chestplate/leggings/boots. */
public final class ArmorDefinitions {
    public record Piece(String itemId, int defense, int durability, int health) { }
    public record SetDefinition(String materialId, int enchantment, float toughness, float knockback, List<Piece> pieces) {
        public SetDefinition { pieces = List.copyOf(pieces); }
        public Piece piece(int index) { return pieces.get(index); }
    }
    public static final SetDefinition SNOW = new SetDefinition("snow_armor", 18, 4F, .10F, List.of(
        new Piece("snow_helmet", 4, 500, 3),
        new Piece("snow_chestplate", 9, 750, 6),
        new Piece("snow_leggings", 7, 700, 5),
        new Piece("snow_boots", 4, 600, 2)
    ));

    public static final SetDefinition SISTERS = new SetDefinition("sisters_25", 20, 2F, .10F, List.of(
        new Piece("ledeya_helmet", 5, 820, 4),
        new Piece("gneteya_chestplate", 10, 1100, 8),
        new Piece("agneya_leggings", 7, 1000, 4),
        new Piece("tryaseya_boots", 5, 850, 4)
    ));

    public static final SetDefinition STEPPE = new SetDefinition("steppe_armor", 18, 0F, 0F, List.of(
        new Piece("steppe_helmet", 3, 180, 2),
        new Piece("steppe_chestplate", 6, 260, 2),
        new Piece("steppe_leggings", 5, 240, 2),
        new Piece("steppe_boots", 3, 200, 0)
    ));

    public static final SetDefinition ZHARA = new SetDefinition("zhara", 18, 3F, .05F, List.of(
        new Piece("zhara_helmet", 3, 418, 2),
        new Piece("zhara_chestplate", 9, 608, 3),
        new Piece("zhara_leggings", 7, 570, 3),
        new Piece("zhara_boots", 3, 494, 2)
    ));

    public static final SetDefinition KING = new SetDefinition("infernal_king", 18, 4F, 0F, List.of(
        new Piece("infernal_crown_helmet", 4, 545, 3),
        new Piece("infernal_king_cuirass", 10, 792, 6),
        new Piece("infernal_king_leggings", 8, 743, 4),
        new Piece("infernal_king_boots", 4, 644, 2)
    ));
    public static final Map<String, SetDefinition> SETS = Map.of("SNOW",SNOW,"SISTERS",SISTERS,"STEPPE",STEPPE,"ZHARA",ZHARA,"KING",KING);
    public static final double STEPPE_BOOTS_SPEED = .10D;
    public static final double STEPPE_SPEED = .05D;
    public static final double STEPPE_HELMET_DAMAGE = .03D;
    public static final double STEPPE_CHEST_DAMAGE = .07D;
    public static final double STEPPE_LEGS_DAMAGE = .05D;
    public record MaterialDefinition(String materialId, List<Integer> defenses, int enchantment, float toughness, float knockback) {
        public MaterialDefinition { defenses = List.copyOf(defenses); }
        public int defense(int index) { return defenses.get(index); }
    }

    public static final MaterialDefinition BASE_PERUNITE = new MaterialDefinition("perunite", List.of(3,7,6,2), 13, 1.5F, 0F);
    public static final MaterialDefinition BASE_GAMBESON = new MaterialDefinition("gambeson", List.of(4,4,4,4), 9, 0F, 0F);
    public static final MaterialDefinition BASE_PLATE = new MaterialDefinition("plate", List.of(7,7,7,7), 9, 1F, .05F);
    public static final MaterialDefinition UNIQUE_WIND = new MaterialDefinition("unique_wind", List.of(2,2,2,2), 15, 0F, 0F);
    public static final MaterialDefinition UNIQUE_BOGATYR = new MaterialDefinition("unique_bogatyr", List.of(8,8,8,8), 15, 3F, .20F);
    public static final MaterialDefinition UNIQUE_SIGHT = new MaterialDefinition("unique_clear_sight", List.of(3,3,3,3), 15, 1F, 0F);
    public static final MaterialDefinition UNIQUE_LEGS = new MaterialDefinition("unique_indomitability", List.of(6,6,6,6), 15, 2F, .10F);
    public static final MaterialDefinition DRAGON = new MaterialDefinition("dragon", List.of(4,9,8,4), 18, 3F, .1F);
    public static final MaterialDefinition POLOZ = new MaterialDefinition("poloz_armor", List.of(4,9,7,4), 15, 3.5F, .10F);
    public static final Map<String, MaterialDefinition> MATERIALS = Map.ofEntries(Map.entry("BASE_PERUNITE",BASE_PERUNITE),Map.entry("BASE_GAMBESON",BASE_GAMBESON),Map.entry("BASE_PLATE",BASE_PLATE),Map.entry("UNIQUE_WIND",UNIQUE_WIND),Map.entry("UNIQUE_BOGATYR",UNIQUE_BOGATYR),Map.entry("UNIQUE_SIGHT",UNIQUE_SIGHT),Map.entry("UNIQUE_LEGS",UNIQUE_LEGS),Map.entry("DRAGON",DRAGON),Map.entry("POLOZ",POLOZ));
    private ArmorDefinitions() { }
}
