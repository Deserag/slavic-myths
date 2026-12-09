package org.slavicmyths.progression;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

/** Regional victory catalogue. Native encounters with a personal ledger call their own completion hook.
 *  Normal boss deaths use the existing bounded contributor ledger. No loot or AI changes. */
@EventBusSubscriber(modid="slavicmyths")
public final class RegionalAdvancements {
    public static final Map<String,String> DIRECT=Map.ofEntries(
        Map.entry("auka","victory_auka"),
        Map.entry("winter_owl","victory_winter_owl"),
        Map.entry("northern_wolverine","victory_northern_wolverine"),
        Map.entry("ship_captain","victory_ship_captain"),
        Map.entry("sand_king","victory_sand_king"),
        Map.entry("hala","victory_hala"),
        Map.entry("indrik_zmey","victory_indrik_zmey"),
        Map.entry("lamya","victory_lamya"),
        Map.entry("ant_queen","victory_ant_queen"),
        Map.entry("storm_idol","victory_storm_idol"),
        Map.entry("skarapeya","victory_skarapeya"),
        Map.entry("div","victory_div"),
        Map.entry("polkan","victory_polkan"),
        Map.entry("great_griffon_vulture","victory_great_griffon_vulture"),
        Map.entry("clay_ivanushka","victory_clay_ivanushka"),
        Map.entry("basilisk","victory_basilisk"),
        Map.entry("aspid","victory_aspid"),
        Map.entry("tsar_pike","victory_tsar_pike"),
        Map.entry("deep_sea_serpent","victory_deep_sea_serpent"),
        Map.entry("zhelva","victory_zhelva"),
        Map.entry("pharaohka_leader","victory_pharaohka_leader"),
        Map.entry("stratim_bird","victory_stratim_bird"),
        Map.entry("ocean_zmey","victory_ocean_zmey"),
        Map.entry("gneteya","victory_gneteya"),
        Map.entry("tryaseya","victory_tryaseya"),
        Map.entry("ledeya","victory_ledeya"),
        Map.entry("agneya","victory_agneya"),
        Map.entry("neveya","victory_neveya"),
        Map.entry("lomeya","victory_lomeya"),
        Map.entry("gluheya","victory_gluheya"),
        Map.entry("viy","victory_viy"),
        Map.entry("morovoy_raven","victory_morovoy_raven"),
        Map.entry("nine_mor_serpent","victory_nine_mor_serpent"),
        Map.entry("deadbog_master","victory_deadbog_master"),
        Map.entry("grove_guardian","victory_grove_guardian"),
        Map.entry("maslenitsa","victory_maslenitsa"),
        Map.entry("kupala","victory_kupala"),
        Map.entry("dozhinnik","victory_dozhinnik"),
        Map.entry("lighthouse_guardian","victory_lighthouse_guardian"),
        Map.entry("stargazer","victory_stargazer")
    );
    public static final Map<String,List<String>> COMPOSITES=Map.ofEntries(
        Map.entry("conquer_winter",List.of("victory_auka","victory_winter_owl","victory_northern_wolverine","victory_ship_captain","victory_ice_queen","endured_frost","endured_last_night")),
        Map.entry("conquer_desert",List.of("victory_sand_king","victory_hala","victory_indrik_zmey","victory_lamya","victory_ant_queen","victory_storm_idol")),
        Map.entry("conquer_savanna",List.of("victory_skarapeya","victory_div","victory_polkan")),
        Map.entry("conquer_badlands",List.of("victory_great_griffon_vulture","victory_clay_ivanushka","victory_basilisk","victory_aspid","copper_mistress_trial")),
        Map.entry("conquer_seas",List.of("victory_tsar_pike","victory_deep_sea_serpent","victory_zhelva","victory_pharaohka_leader","victory_stratim_bird","victory_ocean_zmey")),
        Map.entry("conquer_depths",List.of("victory_kurgan_voevoda","victory_kladovik","victory_large_podzemnik","victory_extinguished_flame_guardian","victory_defiled_spring_keeper","earth_heart","great_poloz_fall")),
        Map.entry("conquer_sisters",List.of("victory_gneteya","victory_tryaseya","victory_ledeya","victory_agneya","victory_neveya","victory_lomeya","victory_gluheya")),
        Map.entry("conquer_calamities",List.of("conquer_sisters","victory_viy")),
        Map.entry("conquer_mor",List.of("conquer_calamities","victory_morovoy_raven","victory_morovoy_fire_zmey","victory_nine_mor_serpent")),
        Map.entry("conquer_bog_nav",List.of("victory_deadbog_master","victory_grove_guardian")),
        Map.entry("conquer_seasons",List.of("victory_maslenitsa","victory_kupala","victory_dozhinnik")),
        Map.entry("defend_native_land",List.of("defeat_leshy","without_ataman","defeat_depth_master","defeat_nightingale","extinguish_the_barn","silver_remedy","fire_in_the_sky","catch_the_wind","name_your_misfortune","steppe_champion","curse_resolved","defeat_gorynych","defeat_idolishche","defeat_marinka","defeat_skim","defeat_kartaus","defeat_kalin")),
        Map.entry("hero_brotherhood",List.of("ilya_friendship","dobrynya_nikitich_friendship","alyosha_popovich_friendship","finist_friendship")),
        Map.entry("friends_of_tales",List.of("friend_domovoy","friend_of_bayun","trusted_by_yaga")),
        Map.entry("wolf_companion",List.of("wolf_trial_passed","grey_wolf_bandits","grey_wolf_kurgan","grey_wolf_likho")),
        Map.entry("conquer_nether",List.of("victory_zharenitsa","victory_magma_lord","victory_posten","victory_morova_deva","victory_trizna_prince","victory_cursed_mytar","victory_bauk")),
        Map.entry("explore_end_biomes",List.of("discover_silent_islands","discover_obsidian_ridges","discover_forgotten_lands","discover_star_wasteland","discover_celestial_grove","discover_celestial_lakes","discover_crimson_archipelago","discover_deep_islands")),
        Map.entry("explore_desert",List.of("discover_desert_trial_dungeon","discover_lost_oasis","discover_sun_temple","discover_four_winds_palace")),
        Map.entry("explore_badlands",List.of("discover_badlands_trial_dungeon","discover_badlands_mountain_mine","discover_basilisk_temple","discover_indrik_lair","discover_malachite_kingdom")),
        Map.entry("explore_bog_nav",List.of("discover_dead_bog","discover_navya_grove","discover_deadbog_root_shrine","discover_deadbog_ruined_gate","discover_navya_heart")),
        Map.entry("explore_nether",List.of("discover_black_cinder","discover_burning_islands","discover_lost_halls","discover_nether_posad","discover_nether_watchpost","discover_broken_nether_bridge","discover_trizna_pyre","discover_zharenitsa_arena")),
        Map.entry("visit_three_dimensions",List.of("visit_dimension_overworld","visit_dimension_the_nether","visit_dimension_the_end")),
        Map.entry("great_explorer",List.of("discover_winter_trial_dungeon","discover_desert_trial_dungeon","discover_lost_oasis","discover_sun_temple","discover_four_winds_palace","discover_savanna_trial_dungeon","discover_badlands_trial_dungeon","discover_badlands_mountain_mine","discover_basilisk_temple","discover_indrik_lair","discover_malachite_kingdom","discover_ancestor_shrine","discover_forgotten_shrine","discover_wayfarer_camp","discover_deadbog_root_shrine","discover_deadbog_ruined_gate","discover_navya_heart","discover_nether_posad","discover_nether_watchpost","discover_broken_nether_bridge","discover_trizna_pyre","discover_zharenitsa_arena","discover_morovoy_raven_arena","discover_morovoy_fire_zmey_arena","discover_great_lighthouse","bog_explorer","explore_chud_city","explore_chud_abandoned","chud_halls","chud_labyrinth","found_two_sanctuaries","find_small_camp","find_medium_camp","find_large_camp","explore_kurgan","explore_gorodishche")),
        Map.entry("master_peaceful_life",List.of("farm_all_crops","full_yard","generous_table","winter_stores","self_brewed_beer","bind_hearth","net_catch")),
        Map.entry("living_legend",List.of("defend_native_land","conquer_winter","conquer_desert","conquer_savanna","conquer_badlands","conquer_seas","conquer_depths","conquer_nether","conquer_bog_nav","conquer_mor","conquer_seasons","victory_lighthouse_guardian")),
        Map.entry("embodiment_of_tales",List.of("hero_brotherhood","friends_of_tales","wolf_companion","mor_story_complete","defeat_idolishche","defeat_marinka","defeat_skim","defeat_kartaus","defeat_kalin")),
        Map.entry("class_mastery",List.of("class_v","learn_twenty_skills")),
        Map.entry("earth_world_bosses",List.of("defeat_gorynych","great_poloz_fall","victory_aspid","victory_deep_sea_serpent")),
        Map.entry("master_brewer",List.of("brew_classic_beers","brew_special_beers")),
        Map.entry("znakhar_master",List.of("znakhar_remedies","znakhar_all_poisons","znakhar_three_staffs","znakhar_reflection")),
        Map.entry("master_shipwright",List.of("raft_built","raft_launched","raft_cargo","ship_built","ship_launched")),
        Map.entry("conquer_end",List.of("victory_lighthouse_guardian","victory_stargazer")),
        Map.entry("conquer_kurgans",List.of("victory_kurgan_voevoda","victory_buried_volkhv","victory_unresting_prince"))
    );
    public static final Map<String,String> DISCOVERIES=Map.ofEntries(
        Map.entry("biome/slavicmyths:dead_bog","discover_dead_bog"),
        Map.entry("biome/slavicmyths:navya_grove","discover_navya_grove"),
        Map.entry("biome/slavicmyths:black_cinder","discover_black_cinder"),
        Map.entry("biome/slavicmyths:burning_islands","discover_burning_islands"),
        Map.entry("biome/slavicmyths:lost_halls","discover_lost_halls"),
        Map.entry("biome/slavicmyths:silent_islands","discover_silent_islands"),
        Map.entry("biome/slavicmyths:obsidian_ridges","discover_obsidian_ridges"),
        Map.entry("biome/slavicmyths:forgotten_lands","discover_forgotten_lands"),
        Map.entry("biome/slavicmyths:star_wasteland","discover_star_wasteland"),
        Map.entry("biome/slavicmyths:celestial_grove","discover_celestial_grove"),
        Map.entry("biome/slavicmyths:celestial_lakes","discover_celestial_lakes"),
        Map.entry("biome/slavicmyths:crimson_archipelago","discover_crimson_archipelago"),
        Map.entry("biome/slavicmyths:deep_islands","discover_deep_islands"),
        Map.entry("structure/slavicmyths:winter_trial_dungeon","discover_winter_trial_dungeon"),
        Map.entry("structure/slavicmyths:desert_trial_dungeon","discover_desert_trial_dungeon"),
        Map.entry("structure/slavicmyths:lost_oasis","discover_lost_oasis"),
        Map.entry("structure/slavicmyths:sun_temple","discover_sun_temple"),
        Map.entry("structure/slavicmyths:four_winds_palace","discover_four_winds_palace"),
        Map.entry("structure/slavicmyths:savanna_trial_dungeon","discover_savanna_trial_dungeon"),
        Map.entry("structure/slavicmyths:badlands_trial_dungeon","discover_badlands_trial_dungeon"),
        Map.entry("structure/slavicmyths:badlands_mountain_mine","discover_badlands_mountain_mine"),
        Map.entry("structure/slavicmyths:basilisk_temple","discover_basilisk_temple"),
        Map.entry("structure/slavicmyths:indrik_lair","discover_indrik_lair"),
        Map.entry("structure/slavicmyths:malachite_kingdom","discover_malachite_kingdom"),
        Map.entry("structure/slavicmyths:ancestor_shrine","discover_ancestor_shrine"),
        Map.entry("structure/slavicmyths:forgotten_shrine","discover_forgotten_shrine"),
        Map.entry("structure/slavicmyths:wayfarer_camp","discover_wayfarer_camp"),
        Map.entry("structure/slavicmyths:deadbog_root_shrine","discover_deadbog_root_shrine"),
        Map.entry("structure/slavicmyths:deadbog_ruined_gate","discover_deadbog_ruined_gate"),
        Map.entry("structure/slavicmyths:navya_heart","discover_navya_heart"),
        Map.entry("structure/slavicmyths:nether_posad","discover_nether_posad"),
        Map.entry("structure/slavicmyths:nether_watchpost","discover_nether_watchpost"),
        Map.entry("structure/slavicmyths:broken_nether_bridge","discover_broken_nether_bridge"),
        Map.entry("structure/slavicmyths:trizna_pyre","discover_trizna_pyre"),
        Map.entry("structure/slavicmyths:zharenitsa_arena","discover_zharenitsa_arena"),
        Map.entry("structure/slavicmyths:morovoy_raven_arena","discover_morovoy_raven_arena"),
        Map.entry("structure/slavicmyths:morovoy_fire_zmey_arena","discover_morovoy_fire_zmey_arena"),
        Map.entry("structure/slavicmyths:great_lighthouse","discover_great_lighthouse"),
        Map.entry("structure/slavicmyths:star_observatory","discover_star_observatory"),
        Map.entry("dimension/minecraft:overworld","visit_dimension_overworld"),
        Map.entry("dimension/minecraft:the_nether","visit_dimension_the_nether"),
        Map.entry("dimension/minecraft:the_end","visit_dimension_the_end")
    );
    public static void discover(ServerPlayer p,String subject){
        String id=DISCOVERIES.get(subject);if(id!=null)AdvancementMilestones.award(p,id);
    }
    private static final Map<String,List<String>> DEPENDENTS=reverse();
    private static Map<String,List<String>> reverse(){
        var out=new HashMap<String,List<String>>();
        COMPOSITES.forEach((id,requirements)->requirements.forEach(r->out.computeIfAbsent(r,k->new ArrayList<>()).add(id)));
        return Map.copyOf(out);
    }
    public static String directId(LivingEntity mob){
        var key=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        return key.getNamespace().equals("slavicmyths")?DIRECT.get(key.getPath()):null;
    }
    public static boolean validTarget(LivingEntity mob){
        return !mob.getPersistentData().getBoolean("RuneSummoned")
            &&!org.slavicmyths.artifact.ArtifactEvents.summoned(mob)
            &&!org.slavicmyths.rpg.classes.MageSummons.owned(mob)
            &&!(mob instanceof org.slavicmyths.entity.creatures.spirits.LandSpiritEntity spirit&&spirit.morClone());
    }
    public static void directDeath(LivingEntity mob,DamageSource source){
        if(!(mob.level() instanceof ServerLevel)||!validTarget(mob))return;
        String id=directId(mob);if(id!=null)EncounterMilestoneCredit.victory(mob,source,id);
    }
    public static void complete(ServerPlayer p,String entity){
        AdvancementMilestones.award(p,"victory_"+entity);
        if(AdvancementMilestones.eligible(p))org.slavicmyths.tales.TaleService.subject(p,"entity/slavicmyths:"+entity,4,true);
    }
    @SubscribeEvent public static void earned(AdvancementEvent.AdvancementEarnEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getAdvancement().id().getNamespace().equals("slavicmyths"))
            onEarned(p,e.getAdvancement().id().getPath());
    }
    public static void onEarned(ServerPlayer p,String id){
        if(!AdvancementMilestones.eligible(p))return;
        for(String target:DEPENDENTS.getOrDefault(id,List.of()))apply(p,target);
    }
    private static void apply(ServerPlayer p,String target){
        var holder=p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("slavicmyths",target));
        if(holder==null)return;
        var progress=p.getAdvancements().getOrStartProgress(holder);
        if(progress.isDone())return;
        boolean changed=false;for(String required:COMPOSITES.get(target))if(Knowledge.knows(p,required))changed|=p.getAdvancements().award(holder,required);
        if(changed&&!progress.isDone())org.slavicmyths.tales.TaleService.advancementPartial(p,target);
    }
    /** Award a single criterion of a real action, never Knowledge.award's all-criteria helper. */
    public static void criterion(ServerPlayer p,String id,String key){
        if(!AdvancementMilestones.eligible(p))return;
        var holder=p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id));
        if(holder!=null&&holder.value().criteria().containsKey(key)&&p.getAdvancements().award(holder,key)&&!p.getAdvancements().getOrStartProgress(holder).isDone())org.slavicmyths.tales.TaleService.advancementPartial(p,id);
    }
    public static void craftedZnakhar(ServerPlayer p,String recipe){
        if(!AdvancementMilestones.eligible(p))return;
        AdvancementMilestones.award(p,"znakhar_first");
        criterion(p,"znakhar_remedies",recipe);
        criterion(p,"znakhar_all_remedies",recipe);
        criterion(p,"znakhar_ritual_mixtures",recipe);
        criterion(p,"znakhar_supreme_vitality",recipe);
        criterion(p,"znakhar_three_staffs",recipe);
        if(recipe.equals("staff_reflection"))AdvancementMilestones.award(p,"znakhar_reflection");
        if(recipe.startsWith("coating_")){
            AdvancementMilestones.award(p,"znakhar_poison");
            if(recipe.endsWith("_3")){AdvancementMilestones.award(p,"znakhar_poison_iii");criterion(p,"znakhar_all_poisons",recipe);}
        }
    }
    /** Result-specific craft credit; a shared recipe ID also produces crossbows, not just armor. */
    public static void craftedDragonArmor(ServerPlayer p,net.minecraft.world.item.ItemStack result){
        var key=BuiltInRegistries.ITEM.getKey(result.getItem());
        if(key.getNamespace().equals("slavicmyths")&&key.getPath().startsWith("dragon_"))criterion(p,"craft_dragon_armor",key.getPath());
    }
    /** Called only after the actual smithing-table interaction has consumed scales and replaced the base. */
    public static void upgradedPolozArmor(ServerPlayer p,net.minecraft.world.item.ItemStack result){
        var key=BuiltInRegistries.ITEM.getKey(result.getItem());
        if(key.getNamespace().equals("slavicmyths")&&key.getPath().startsWith("poloz_"))criterion(p,"craft_poloz_armor",key.getPath());
    }
    /** Reconcile only exact persisted advancement completions; no inventory, statistics or inferred historic wins. */
    public static void reconcileSavedComposites(ServerPlayer p){
        if(!AdvancementMilestones.eligible(p))return;
        for(String target:COMPOSITES.keySet())apply(p,target);
    }
    private RegionalAdvancements(){}
}
