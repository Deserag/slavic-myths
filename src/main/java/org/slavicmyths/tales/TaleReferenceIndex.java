package org.slavicmyths.tales;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.registry.CreativeCatalog;

/** Supplement authored tales with actual installed registry entries. No world scans. */
public final class TaleReferenceIndex {
    static final int PAGE_SIZE=16;
    private static final Map<String,String> REGIONS=Map.ofEntries(
        Map.entry("ice_queen","winter"),
        Map.entry("ice_queen_wolf","winter"),
        Map.entry("ice_queen_bear","winter"),
        Map.entry("ice_queen_owl","winter"),
        Map.entry("ice_queen_wolverine","winter"),
        Map.entry("ice_queen_golem","winter"),
        Map.entry("ice_queen_large_golem","winter"),
        Map.entry("ice_queen_melee_copy","winter"),
        Map.entry("ice_queen_ranged_copy","winter"),
        Map.entry("winter_owl","winter"),
        Map.entry("winter_owl_spirit","winter"),
        Map.entry("auka","winter"),
        Map.entry("auka_bear","winter"),
        Map.entry("auka_white_wolf","winter"),
        Map.entry("northern_wolverine","winter"),
        Map.entry("gluheya","winter"),
        Map.entry("sand_king","desert"),
        Map.entry("ant_queen","desert"),
        Map.entry("desert_ant","desert"),
        Map.entry("flying_desert_ant","desert"),
        Map.entry("storm_idol","desert"),
        Map.entry("lamya","desert"),
        Map.entry("gold_lizard","desert"),
        Map.entry("skarapeya","savanna"),
        Map.entry("div","savanna"),
        Map.entry("polkan","savanna"),
        Map.entry("polkan_tarpan","savanna"),
        Map.entry("steppe_pack_jackal","savanna"),
        Map.entry("black_hyena","savanna"),
        Map.entry("hyena_bodyguard","savanna"),
        Map.entry("hyena_retinue","savanna"),
        Map.entry("jackal","savanna"),
        Map.entry("jayran","savanna"),
        Map.entry("saiga","savanna"),
        Map.entry("steppe_eagle","savanna"),
        Map.entry("tarpan","savanna"),
        Map.entry("persian_leopard","savanna"),
        Map.entry("striped_hyena","savanna"),
        Map.entry("pheasant","savanna"),
        Map.entry("griffon_vulture","badlands"),
        Map.entry("great_griffon_vulture","badlands"),
        Map.entry("clay_ivanushka","badlands"),
        Map.entry("clay_ivanushka_minion","badlands"),
        Map.entry("basilisk","badlands"),
        Map.entry("basilisk_guard","badlands"),
        Map.entry("indrik_zmey","badlands"),
        Map.entry("malachite_guard","badlands"),
        Map.entry("aspid","badlands"),
        Map.entry("copper_mistress","badlands"),
        Map.entry("pharaohka","ocean"),
        Map.entry("pharaohka_leader","ocean"),
        Map.entry("tsar_pike","ocean"),
        Map.entry("deep_sea_serpent","ocean"),
        Map.entry("ocean_zmey","ocean"),
        Map.entry("zhelva","ocean"),
        Map.entry("coal_crawler","nether"),
        Map.entry("ash_spirit","nether"),
        Map.entry("pekelnik","nether"),
        Map.entry("sparkling","nether"),
        Map.entry("zharenitsa","nether"),
        Map.entry("heat_salamander","nether"),
        Map.entry("slag_crab","nether"),
        Map.entry("vent_golem","nether"),
        Map.entry("magma_lord","nether"),
        Map.entry("sheptun","nether"),
        Map.entry("oskolnik","nether"),
        Map.entry("gulokryl","nether"),
        Map.entry("ekhovik","nether"),
        Map.entry("griboshmyg","nether"),
        Map.entry("posten","nether"),
        Map.entry("morova_deva","nether"),
        Map.entry("trizna_prince","nether"),
        Map.entry("nether_retainer","nether"),
        Map.entry("posad_resident","nether"),
        Map.entry("cursed_mytar","nether"),
        Map.entry("bauk","nether"),
        Map.entry("navka","navya"),
        Map.entry("rootling","navya"),
        Map.entry("bone_crawler","navya"),
        Map.entry("navya_wisp","navya"),
        Map.entry("grove_guardian","navya"),
        Map.entry("deadbog_master","deadbog"),
        Map.entry("deadbog_wisp","deadbog"),
        Map.entry("cursed_tree","deadbog"),
        Map.entry("awakened_willow","deadbog"),
        Map.entry("mor_leshy","higher_mor"),
        Map.entry("mor_poludnitsa","higher_mor"),
        Map.entry("mor_kikimora","higher_mor"),
        Map.entry("mor_fire_serpent","higher_mor"),
        Map.entry("mor_likho","higher_mor"),
        Map.entry("mor_ovinnik","higher_mor"),
        Map.entry("morovoy_raven","higher_mor"),
        Map.entry("morovoy_raven_minion","higher_mor"),
        Map.entry("morovoy_fire_zmey","higher_mor"),
        Map.entry("gneteya","higher_mor"),
        Map.entry("tryaseya","higher_mor"),
        Map.entry("tryaseya_fever_spirit","higher_mor"),
        Map.entry("ledeya","higher_mor"),
        Map.entry("agneya","higher_mor"),
        Map.entry("neveya","higher_mor"),
        Map.entry("lomeya","higher_mor"),
        Map.entry("viy","higher_mor"),
        Map.entry("viy_grave_upyr","higher_mor"),
        Map.entry("viy_faceless_nav","higher_mor"),
        Map.entry("viy_kornelap","higher_mor"),
        Map.entry("nine_mor_serpent","higher_mor"),
        Map.entry("ilya_muromets","heroes"),
        Map.entry("dobrynya_nikitich","heroes"),
        Map.entry("alyosha_popovich","heroes"),
        Map.entry("finist","heroes"),
        Map.entry("idolishche_poganoe","heroes"),
        Map.entry("marinka","heroes"),
        Map.entry("marinka_tur_minion","heroes"),
        Map.entry("skim_beast","heroes"),
        Map.entry("kartaus","heroes"),
        Map.entry("kalin_tsar","heroes"),
        Map.entry("kalin_war_horse","heroes"),
        Map.entry("kalin_common_soldier","heroes"),
        Map.entry("kalin_elite_soldier","heroes"),
        Map.entry("pesigolovets_hunter","heroes"),
        Map.entry("pesigolovets_scout","heroes"),
        Map.entry("pesigolovets_leader","heroes")
    );
    public static boolean reference(String id){return id.startsWith("slavicmyths:catalog_")||id.startsWith("slavicmyths:manual_");}
    static String category(String path){
        if(path.equals("raft_2511_test")||path.endsWith("_spawn_egg")||path.endsWith("_preview"))return "";
        if(org.slavicmyths.content.weapons.WeaponDefinitionCatalog.contains(path))return "weapons";
        var meta=CreativeCatalog.entry(path);
        if(meta!=null&&meta.tab().equals("hidden")&&!meta.group().contains("brewing_dedicated"))return "";
        if(path.startsWith("znakhar_"))return "znakharstvo";
        if(org.slavicmyths.brewing.Brewing.INGREDIENTS.contains(path))return "brewing_ingredients";
        if(path.startsWith("raft_")||path.startsWith("ship_")||path.startsWith("shipyard_")||path.equals("reinforced_sailcloth"))return "shipbuilding";
        if(org.slavicmyths.brewing.Brewing.ITEMS.containsKey(path))return "brewing";
        if(meta!=null&&!meta.tab().equals("hidden")&&!meta.tab().equals("mobs"))return meta.tab();
        return meta==null?"other":"";
    }
    static void supplement(Map<String,TaleCatalog.Entry> entries){
        var covered=new HashSet<String>();for(var e:entries.values())covered.addAll(e.subjects());
        for(var id:new TreeSet<>(BuiltInRegistries.ENTITY_TYPE.keySet())){
            if(!id.getNamespace().equals("slavicmyths")||covered.contains("entity/"+id)||id.getPath().endsWith("_preview"))continue;
            var type=BuiltInRegistries.ENTITY_TYPE.get(id);String region=REGIONS.get(id.getPath());
            if(type.getCategory()==MobCategory.MISC&&region==null)continue;
            String key=id.toString();if(entries.containsKey(key))continue;
            var egg=ResourceLocation.fromNamespaceAndPath("slavicmyths",id.getPath()+"_spawn_egg");
            entries.put(key,new TaleCatalog.Entry(key,"creatures",region==null?"bestiary":region,"inhabitants",type.getDescriptionId(),BuiltInRegistries.ITEM.containsKey(egg)?egg.toString():"minecraft:book",1,List.of("entity/"+key),List.of(),List.of()));
        }
        var groups=new TreeMap<String,List<String>>();
        for(var id:new TreeSet<>(BuiltInRegistries.ITEM.keySet()))if(id.getNamespace().equals("slavicmyths")){
            String tab=category(id.getPath());
            if(tab.equals("weapons")||tab.equals("armor")||tab.equals("brewing")||tab.equals("brewing_ingredients")){
                var item=BuiltInRegistries.ITEM.get(id);
                String key="slavicmyths:catalog_item_"+id.getPath();
                entries.putIfAbsent(key,new TaleCatalog.Entry(key,"equipment","catalog_"+tab,"reference",item.getDescriptionId(),id.toString(),1,List.of("reference/"+id),List.of(),TaleRewardSources.links(id.getPath())));
            }else if(!tab.isEmpty())groups.computeIfAbsent(tab,k->new ArrayList<>()).add(id.toString());
        }
        for(var group:groups.entrySet()){
            var ids=group.getValue();for(int i=0;i<ids.size();i+=PAGE_SIZE){
                var page=ids.subList(i,Math.min(ids.size(),i+PAGE_SIZE));String key="slavicmyths:catalog_"+group.getKey()+"_"+String.format(Locale.ROOT,"%03d",i/PAGE_SIZE+1);
                entries.putIfAbsent(key,new TaleCatalog.Entry(key,"equipment","catalog_"+group.getKey(),"reference","tales.catalog.group."+group.getKey(),page.getFirst(),1,page.stream().map(v->"reference/"+v).toList(),List.of(),List.of()));
            }
        }
    }
    private TaleReferenceIndex(){}
}
