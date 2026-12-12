package org.slavicmyths.content.weapons.marine;
import org.slavicmyths.combat.definitions.WeaponDefinition;

public enum MarineSupportSpec implements WeaponDefinition {
    SEVEN_SEAS("seven_seas_staff");
    private final String id;
    MarineSupportSpec(String id){this.id=id;}
    public String id(){return id;}
    public Family family(){return Family.MARINE;}
    public Rarity rarity(){return Rarity.EPIC;}
}
