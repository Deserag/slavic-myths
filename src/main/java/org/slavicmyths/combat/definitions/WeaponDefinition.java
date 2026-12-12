package org.slavicmyths.combat.definitions;

/** Common metadata boundary, independent of items, registration, worlds and rendering. */
public interface WeaponDefinition {
    enum Family { LEGACY, STEPPE, WINTER, MARINE, DESERT, NETHER, BADLANDS, BASE, NATIVE, END }
    enum Rarity { COMMON, UNCOMMON, RARE, EPIC }
    String id();
    Family family();
    Rarity rarity();
}
