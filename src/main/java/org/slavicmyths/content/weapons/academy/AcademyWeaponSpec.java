package org.slavicmyths.content.weapons.academy;
import org.slavicmyths.combat.definitions.WeaponDefinition;
public enum AcademyWeaponSpec implements WeaponDefinition {
 DREAM(AcademyRewardMode.DREAM,22,2200), REALITY(AcademyRewardMode.REALITY,26,2400),
 MENTOR(AcademyRewardMode.MENTOR,34,2600), ARCHIVE(AcademyRewardMode.ARCHIVE,24,2200),
 ALCHEMY(AcademyRewardMode.ALCHEMY,20,2400), RING(AcademyRewardMode.DAGGER,32,2800);
 public final AcademyRewardMode initial; public final int damage,durability;
 AcademyWeaponSpec(AcademyRewardMode mode,int damage,int durability){initial=mode;this.damage=damage;this.durability=durability;}
 public String id(){return initial.itemId();}
 public Family family(){return Family.END;}
 public Rarity rarity(){return Rarity.EPIC;}
}
