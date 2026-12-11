package org.slavicmyths.content.weapons.marine;
import java.util.Arrays;
import java.util.List;
import org.slavicmyths.combat.abilities.WeaponActionSpec;
import org.slavicmyths.content.weapons.WeaponHudSlot;
public enum SeaRelicAbility {
 PARRY(SeaRelicSpec.CAPTAIN_SABRE,WeaponActionSpec.RIGHT_CLICK,"parry",160),
 BOARDING(SeaRelicSpec.CAPTAIN_SABRE,WeaponActionSpec.SHIFT_LEFT_CLICK,"boarding",240),
 LAST_ORDER(SeaRelicSpec.CAPTAIN_SABRE,WeaponActionSpec.SHIFT_RIGHT_CLICK,"last_order",900),
 CHAIN(SeaRelicSpec.DEAD_CREW_HOOK,WeaponActionSpec.RIGHT_CLICK,"chain",160),
 CHAIN_SWEEP(SeaRelicSpec.DEAD_CREW_HOOK,WeaponActionSpec.SHIFT_LEFT_CLICK,"chain_sweep",220),
 GRAPPLE(SeaRelicSpec.DEAD_CREW_HOOK,WeaponActionSpec.SHIFT_RIGHT_CLICK,"grapple",240),
 HARPOON_THROW(SeaRelicSpec.LOST_SOUL_HARPOON,WeaponActionSpec.RIGHT_CLICK,"harpoon_throw",100),
 HARPOON_VOLLEY(SeaRelicSpec.LOST_SOUL_HARPOON,WeaponActionSpec.SHIFT_LEFT_CLICK,"harpoon_volley",240),
 HARPOON_VORTEX(SeaRelicSpec.LOST_SOUL_HARPOON,WeaponActionSpec.SHIFT_RIGHT_CLICK,"harpoon_vortex",360),
 SOUL_SHOT(SeaRelicSpec.LOST_SOUL_LANTERN,WeaponActionSpec.LEFT_CLICK,"soul_shot",14),
 SOUL_VOLLEY(SeaRelicSpec.LOST_SOUL_LANTERN,WeaponActionSpec.RIGHT_CLICK,"soul_volley",120),
 SOUL_STEP(SeaRelicSpec.LOST_SOUL_LANTERN,WeaponActionSpec.SHIFT_LEFT_CLICK,"soul_step",220),
 LAMENT(SeaRelicSpec.LOST_SOUL_LANTERN,WeaponActionSpec.SHIFT_RIGHT_CLICK,"lament",480),
 CROSS_CUT(SeaRelicSpec.FALLEN_OATH,WeaponActionSpec.RIGHT_CLICK,"cross_cut",150),
 SPECTRAL_DASH(SeaRelicSpec.FALLEN_OATH,WeaponActionSpec.SHIFT_LEFT_CLICK,"spectral_dash",240),
 DEAD_SEA_OATH(SeaRelicSpec.FALLEN_OATH,WeaponActionSpec.SHIFT_RIGHT_CLICK,"dead_sea_oath",480),
 TENTACLE_GRAB(SeaRelicSpec.ABYSS_HAND,WeaponActionSpec.RIGHT_CLICK,"tentacle_grab",150),
 TENTACLE_ERUPTION(SeaRelicSpec.ABYSS_HAND,WeaponActionSpec.SHIFT_LEFT_CLICK,"tentacle_eruption",260),
 ABYSS_HEART(SeaRelicSpec.ABYSS_HAND,WeaponActionSpec.SHIFT_RIGHT_CLICK,"abyss_heart",500),
 MOR_BOLT(SeaRelicSpec.SUNKEN_SCEPTER,WeaponActionSpec.LEFT_CLICK,"mor_bolt",18),
 ABYSS_BEAM(SeaRelicSpec.SUNKEN_SCEPTER,WeaponActionSpec.RIGHT_CLICK,"abyss_beam",150),
 MOR_SUMMON(SeaRelicSpec.SUNKEN_SCEPTER,WeaponActionSpec.SHIFT_LEFT_CLICK,"mor_summon",620),
 MOR_STORM(SeaRelicSpec.SUNKEN_SCEPTER,WeaponActionSpec.SHIFT_RIGHT_CLICK,"mor_storm",520),
 FLOOR_WAVE(SeaRelicSpec.DEPTH_DEVOURER,WeaponActionSpec.RIGHT_CLICK,"floor_wave",180),
 DEPTH_EXECUTION(SeaRelicSpec.DEPTH_DEVOURER,WeaponActionSpec.SHIFT_LEFT_CLICK,"depth_execution",240),
 ABYSS_UPRISING(SeaRelicSpec.DEPTH_DEVOURER,WeaponActionSpec.SHIFT_RIGHT_CLICK,"abyss_uprising",520);
 public final SeaRelicSpec weapon;
 public final WeaponActionSpec action;
 public final String id;
 public final int cooldown;
 SeaRelicAbility(SeaRelicSpec weapon,WeaponActionSpec action,String id,int cooldown){this.weapon=weapon;this.action=action;this.id=id;this.cooldown=cooldown;}
 public String key(){return "SeaRelic_"+id;}
 public String icon(){return "sea_relic_"+id;}
 public String translation(){return "sea_relic.skill."+id;}
 public static SeaRelicAbility find(SeaRelicSpec spec,WeaponActionSpec action){for(var s:values())if(s.weapon==spec&&s.action==action)return s;return null;}
 public static List<SeaRelicAbility> forWeapon(SeaRelicSpec spec){return Arrays.stream(values()).filter(s->s.weapon==spec).toList();}
 public static List<WeaponHudSlot> hud(SeaRelicSpec spec){return forWeapon(spec).stream().map(s->WeaponHudSlot.slot(s.icon(),s.action.label,WeaponHudSlot.Kind.KEY,s.key())).toList();}
}
