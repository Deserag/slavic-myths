package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
public final class TrialRegionalLoot {
 // Enabled after the owner-authorized four-region native gameplay and build checks.
 // A server can explicitly disable caskets with -Dslavicmyths.trialCaskets=false.
 public static final boolean ENABLED=Boolean.parseBoolean(System.getProperty("slavicmyths.trialCaskets","true"));
 private static TrialRewardRules.Reward r(String id,int rank,int source){return new TrialRewardRules.Reward(id,TrialRewardRules.Rank.values()[rank],TrialRewardRules.Source.values()[source]);}
 public static final List<TrialRewardRules.Reward> WINTER=List.of(r("northern_traveler_headband",0,0),r("winter_hunter_charm",0,0),r("polar_vision_headband",1,0),r("ice_shatter_ring",2,0),r("eternal_winter_necklace",2,0),r("auka_crown",1,1),r("gluheya_charm",1,1),r("northern_beast_ring",1,1),r("ice_captain_charm",1,1),r("absolute_zero_belt",2,1),r("snow_tracker_belt",0,2),r("ice_crystal_necklace",0,2),r("frost_permafrost_ring",0,1),r("silence_ring",1,1),r("winter_owl_feather",1,1),r("northern_wolverine_fang",1,1),r("ice_captain_belt",1,1),r("snow_queen_heart",2,1),r("ice_crown",2,1),r("frost_mirror",2,1),r("black_wing_amulet",2,1));
 public static final List<TrialRewardRules.Reward> DESERT=List.of(r("desert_traveler_headband",0,0),r("solar_eye_headband",1,0),r("sandstorm_belt",1,0),r("solar_burn_necklace",1,0),r("venom_lord_crown",2,0),r("scorpion_sting_ring",1,1),r("serpent_venom_necklace",1,1),r("ant_queen_charm",1,1),r("sand_king_diadem",2,1),r("royal_swarm_charm",2,1),r("dune_belt",0,2),r("chitin_necklace",0,2),r("scorching_sand_charm",0,2),r("venom_blood_ring",0,2),r("infected_wound_ring",2,2),r("scorching_sun_necklace",2,2));
 public static final List<TrialRewardRules.Reward> SAVANNA=List.of(r("steppe_wind_headband",0,0),r("saiga_belt",0,2),r("swift_strike_ring",0,2),r("steppe_eagle_feather",0,2),r("predator_necklace",0,2),r("persian_leopard_ring",1,0),r("polkan_belt",1,1),r("black_hyena_necklace",1,1),r("recklessness_headband",1,0),r("broken_chains_charm",1,1),r("reckless_warrior_crown",2,1),r("thousand_strikes_ring",2,0),r("fragile_might_necklace",2,2),r("elusive_shadow_charm",2,1));
 public static final List<TrialRewardRules.Reward> BADLANDS=List.of(r("malachite_signet",0,2),r("jasper_necklace",0,2),r("stone_step_belt",0,2),r("agate_headband",0,0),r("mountain_wanderer_charm",0,2),r("great_griffon_feather",1,1),r("golden_scale_necklace",1,1),r("living_clay_charm",1,1),r("basilisk_signet",1,1),r("mountain_giant_belt",1,0),r("jasper_crusher_headband",1,2),r("aspid_heart_signet",2,1),r("malachite_mistress_necklace",2,1),r("unbreakable_titan_belt",2,0),r("petrification_crown",2,1),r("unbreakable_mountain_heart",2,2));
 public static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
 public static List<TrialRewardRules.Reward> registered(String region){return (region.equals("winter")?WINTER:region.equals("desert")?DESERT:region.equals("savanna")?SAVANNA:region.equals("badlands")?BADLANDS:List.<TrialRewardRules.Reward>of()).stream().filter(r->item(r.id())!=Items.AIR).toList();}
 public static boolean ready(String region){return ENABLED&&catalogReady(region);}
 public static boolean catalogReady(String region){return region.equals("winter")?registered(region).size()==WINTER.size():region.equals("desert")?registered(region).size()==DESERT.size():region.equals("savanna")?registered(region).size()==SAVANNA.size():region.equals("badlands")&&registered(region).size()==BADLANDS.size();}
 /** Modest winter reward premium; never changes the eligible item pools or boss exclusions. */
 public static double rewardLuck(String region,double playerLuck){return playerLuck+(region.equals("winter")?.5:0);}
 private TrialRegionalLoot(){}
}
