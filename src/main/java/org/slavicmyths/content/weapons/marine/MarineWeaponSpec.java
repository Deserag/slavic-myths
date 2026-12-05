package org.slavicmyths.content.weapons.marine;

import org.slavicmyths.combat.definitions.WeaponDefinition;

/** Existing bootstrap properties. Zero durability denotes the existing stackable harpoon. */
public enum MarineWeaponSpec implements WeaponDefinition {
    ANCHOR("storm_anchor",30F,.9F,1200,1),
    STAFF("abyss_staff",22F,1.3F,1000,1),
    HARPOON("storm_harpoon",26F,1.4F,0,32),
    TRIDENT("pharaohka_trident",28F,1.35F,900,1),
    SHIELD("zhelva_shield",0,0,1200,1);

    public static final String LEGACY_HARPOON_ID="storm_harpoon_ammo";

    public final String id;
    public final float damage;
    public final float speed;
    public final int durability;
    public final int maxStack;

    MarineWeaponSpec(String id,float damage,float speed,int durability,int maxStack) {
        this.id=id;this.damage=damage;this.speed=speed;this.durability=durability;this.maxStack=maxStack;
    }
    @Override public String id(){return id;}
    @Override public Family family(){return Family.MARINE;}
    @Override public Rarity rarity(){return Rarity.EPIC;}
}
