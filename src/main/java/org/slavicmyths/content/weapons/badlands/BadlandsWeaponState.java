package org.slavicmyths.content.weapons.badlands;

/** Stable weapon-owned saved keys. Shared basilisk status keys remain with their existing owner. */
public final class BadlandsWeaponState {
    public static final String SPEAR_SHOT = "BadlandsSpear";
    public static final String HEAT = "BadlandsHeat";
    public static final String OVERHEATED = "BadlandsOverheated";
    public static final String WARD = "BadlandsWard";
    public static final String BOW_MODE = "BadlandsBowMode";
    public static final String WEAPON_SHOT = "BadlandsWeaponShot";
    public static final String PLAYER_OWNER = "BadlandsPlayerOwner";
    public static final String ARMOR_STACKS = "BadlandsArmorStacks";
    public static final String ARMOR_END = "BadlandsArmorEnd";

    public static String deadline(String id, int slot) { return "BadlandsCD_"+id+"_"+slot; }
    private BadlandsWeaponState() {}
}
