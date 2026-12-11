package org.slavicmyths.content.weapons.marine;
import org.slavicmyths.combat.definitions.WeaponDefinition;
/** Separate identity and provisional combat attributes for the approved relic models. */
public enum SeaRelicSpec implements WeaponDefinition {
 CAPTAIN_SABRE("captain_sabre",34F,1.6F,1800,"sword",3),
 DEAD_CREW_HOOK("dead_crew_hook",29F,1.15F,1800,"heavy",3),
 LOST_SOUL_HARPOON("lost_soul_harpoon",28F,1.3F,1800,"spear",3),
 LOST_SOUL_LANTERN("lost_soul_lantern",25F,1.1F,1600,"staff",3),
 FALLEN_OATH("fallen_oath",38F,1.5F,2200,"sword",4),
 ABYSS_HAND("mor_abyss_hand",40F,1.2F,2400,"whip",4),
 SUNKEN_SCEPTER("sunken_scepter",32F,1F,2200,"staff",4),
 DEPTH_DEVOURER("depth_devourer",46F,0.85F,2600,"heavy",4);
 public final String id,category;
 public final float damage,speed;
 public final int durability,sockets;
 SeaRelicSpec(String id,float damage,float speed,int durability,String category,int sockets){
  this.id=id;this.damage=damage;this.speed=speed;this.durability=durability;this.category=category;this.sockets=sockets;
 }
 public String id(){return id;}
 public Family family(){return Family.MARINE;}
 public Rarity rarity(){return Rarity.EPIC;}
}
