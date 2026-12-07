package org.slavicmyths.content.armor.regional;

import java.util.List;

/** Pure bootstrap values in helmet/chestplate/leggings/boots order. */
public record RegionalArmorDefinition(String key, List<Piece> pieces, float toughness, float knockback) {
    public record Piece(int armor, int health, int durability, double speed) { }

    public RegionalArmorDefinition {
        pieces = List.copyOf(pieces);
        if (pieces.size() != 4) throw new IllegalArgumentException("Four armor pieces required");
    }

    public static final RegionalArmorDefinition DESERT = new RegionalArmorDefinition("desert", List.of(
        new Piece(5, 3, 550, .03), new Piece(9, 6, 800, .04),
        new Piece(7, 5, 750, .04), new Piece(4, 2, 650, .04)), 2.5F, 0F);
    public static final RegionalArmorDefinition MALACHITE = new RegionalArmorDefinition("malachite", List.of(
        new Piece(4, 4, 650, 0), new Piece(9, 6, 900, 0),
        new Piece(8, 5, 850, 0), new Piece(4, 3, 750, 0)), 3.5F, .125F);
    public static final RegionalArmorDefinition EARTH_WORLD = new RegionalArmorDefinition("earth_world", List.of(
        new Piece(6, 5, 1050, 0), new Piece(12, 9, 1300, 0),
        new Piece(10, 7, 1250, 0), new Piece(6, 5, 1150, .25)), 4.5F, .175F);
    public static final RegionalArmorDefinition ROGUE = new RegionalArmorDefinition("rogue", List.of(
        new Piece(4, 2, 550, 0), new Piece(7, 4, 800, 0),
        new Piece(6, 4, 750, 0), new Piece(3, 2, 650, .25)), 2F, .025F);
    public static final RegionalArmorDefinition VEDUN = new RegionalArmorDefinition("vedun", List.of(
        new Piece(3, 3, 550, 0), new Piece(7, 5, 800, 0),
        new Piece(5, 4, 750, 0), new Piece(3, 2, 650, 0)), 1.5F, .05F);

    public int armor(int index) { return pieces.get(index).armor(); }
    public int health(int index) { return pieces.get(index).health(); }
    public int durability(int index) { return pieces.get(index).durability(); }
    public double speed(int index) { return pieces.get(index).speed(); }
}
