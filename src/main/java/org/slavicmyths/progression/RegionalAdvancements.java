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
        Map.entry("lighthouse_guardian","victory_lighthouse_guardian")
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
        Map.entry("wolf_companion",List.of("wolf_trial_passed","grey_wolf_bandits","grey_wolf_kurgan","grey_wolf_likho"))
    );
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
        for(String required:COMPOSITES.get(target))if(Knowledge.knows(p,required))
            p.getAdvancements().award(holder,required);
    }
    private RegionalAdvancements(){}
}
