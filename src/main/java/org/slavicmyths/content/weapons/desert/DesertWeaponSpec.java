package org.slavicmyths.content.weapons.desert;

import org.slavicmyths.combat.definitions.WeaponDefinition;

import java.util.HashMap;
import java.util.Map;

/** Combat design values (HP and ticks), independent of rendering and registration. */
public enum DesertWeaponSpec implements WeaponDefinition {
    SCORPION_DOUBLE("scorpion_double_sting",Rank.COMMON,18,26,0,0),
    STINGER_DAGGER("stinger_dagger",Rank.COMMON,16,24,0,0),
    SAND_SLING("sand_sling",Rank.COMMON,16,28,0,0),
    GLASS_BLADE("desert_glass_blade",Rank.COMMON,20,28,0,0),
    HALA_STAFF("hala_solar_staff",Rank.RARE,24,36,46,0),
    DUNE_MACE("dune_mace",Rank.RARE,28,38,48,0),
    MIRAGE_BOW("mirage_bow",Rank.RARE,26,36,44,0),
    QUICKSAND_WHIP("quicksand_whip",Rank.RARE,22,30,42,0),
    COLONY_SCEPTER("colony_scepter",Rank.LEGENDARY,32,12,60,72),
    FOUR_WINDS("four_winds_fists",Rank.LEGENDARY,28,48,60,72),
    LAMYA_WEAPON("lamya_weapon",Rank.LEGENDARY,34,48,60,72),
    BURIED_HAMMER("buried_hammer",Rank.LEGENDARY,36,48,60,72);
    public enum Rank { COMMON, RARE, LEGENDARY }
    public final String id;
    public final Rank rank;
    public final int baseDamage,rightDamage,shiftRightDamage,shiftLeftDamage;
    private final String[] cooldownKeys;
    private static final Map<String, DesertWeaponSpec> BY_ID = index();

    private static Map<String, DesertWeaponSpec> index() {
        var byId = new HashMap<String, DesertWeaponSpec>();
        for (var definition : values()) {
            if (byId.put(definition.id, definition) != null) {
                throw new IllegalStateException("Duplicate desert weapon ID: " + definition.id);
            }
        }
        return Map.copyOf(byId);
    }

    /** Registry path lookup; preserves the previous case-sensitive membership test. */
    public static DesertWeaponSpec byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /** Existing persistent/HUD protocol; do not rename keys or reinterpret slot numbers. */
    public static String cooldownKey(String id, int slot) {
        var definition = byId(id);
        if (definition != null && slot >= 0 && slot < definition.cooldownKeys.length) {
            return definition.cooldownKeys[slot];
        }
        return legacyKey(id, slot);
    }

    private static String legacyKey(String id, int slot) {
        return "CD_desert_" + id + "_" + slot;
    }

    DesertWeaponSpec(String id,Rank rank,int base,int right,int shiftRight,int shiftLeft){
        this.id=id;this.rank=rank;baseDamage=base;rightDamage=right;
        shiftRightDamage=shiftRight;shiftLeftDamage=shiftLeft;
        cooldownKeys = new String[4];
        for (int slot = 0; slot < cooldownKeys.length; slot++) {
            cooldownKeys[slot] = legacyKey(id, slot);
        }
    }
    public int cooldownTicks(boolean shiftRight,boolean shiftLeft){
        if(shiftRight&&shiftLeft)return 0;
        if(shiftLeft)return rank==Rank.LEGENDARY?700:0;
        if(shiftRight)return switch(rank){case COMMON->0;case RARE->300;case LEGENDARY->400;};
        return switch(rank){case COMMON->100;case RARE->160;case LEGENDARY->200;};
    }
    // The native bow has a legacy slot protocol: 1 = Shift+LMB volley, 2 = Shift+RMB pierce.
    public static final int MIRAGE_VOLLEY_COOLDOWN_TICKS = 160;
    public static final int MIRAGE_PIERCE_COOLDOWN_TICKS = 300;

    public static final int SCORPION_HIT=13,GLASS_DIRECT=22,GLASS_BLEED=6,
        MIRAGE_ARROW=12,WIND_HIT=15,COLONY_WARRIORS=4;
    @Override public String id() { return id; }
    @Override public Family family() { return Family.DESERT; }
    @Override public Rarity rarity() { return switch(rank){case COMMON->Rarity.COMMON;case RARE->Rarity.RARE;case LEGENDARY->Rarity.EPIC;}; }
    public int traceRange() { return this==SCORPION_DOUBLE?4:this==GLASS_BLADE?6:this==QUICKSAND_WHIP?9:24; }
    public float attackSpeed() {
        return switch(this){case SCORPION_DOUBLE,STINGER_DAGGER->2.2F;case FOUR_WINDS->1.7F;
            case DUNE_MACE,BURIED_HAMMER->.85F;default->1.4F;};
    }

}
