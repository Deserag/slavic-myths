package org.slavicmyths.content.runes;

/** Fixed entity ranks, independent of temporary HP and co-op modifiers. */
public final class SoulRules {
    private static final String[] SOULS={"soul","empowered_soul","bound_soul","nether_soul_iv","end_soul_v"};
    private static final String[] FRAGMENTS={"soul_fragment","soul_fragment_ii","soul_fragment_iii","soul_fragment_iv","soul_fragment_v"};
    private static final int[] COST={4,6,8,12,16};
    public static String soul(int tier){return SOULS[tier-1];}
    public static String fragment(int tier){return FRAGMENTS[tier-1];}
    public static int cost(int tier){return COST[tier-1];}
    public static boolean isSoul(String id){return java.util.Arrays.asList(SOULS).contains(id)||java.util.Arrays.asList(FRAGMENTS).contains(id)||id.equals("nether_soul_v")||id.equals("legendary_soul");}
    public static int bossTier(String id){return switch(id){
            case "ataman", "kurgan_druzhinnik", "kurgan_voevoda", "buried_volkhv", "unresting_prince", "nightingale" -> 1;
            case "auka", "elder_vodyanoy", "extinguished_flame_guardian", "defiled_spring_keeper", "cursed_volkolak", "likho_one_eyed", "winter_owl", "northern_wolverine", "black_hyena", "deadbog_master", "kladovik", "large_podzemnik", "pesigolovets_leader" -> 2;
            case "karachun", "morozko", "idolishche_poganoe", "marinka", "skim_beast", "kartaus", "tugarin_zmey", "great_griffon_vulture", "div", "hala", "lamya", "ship_captain", "storm_idol", "ant_queen", "polkan", "skarapeya", "aspid", "cursed_captain", "cursed_navigator", "mor_likho", "mor_ovinnik" -> 3;
            case "great_poloz", "zmey_gorynych", "kalin_tsar", "ice_queen", "sand_king", "indrik_zmey", "basilisk", "copper_mistress", "clay_ivanushka", "maslenitsa", "kupala", "dozhinnik", "grove_guardian", "zharenitsa", "posten", "magma_lord", "morova_deva", "trizna_prince", "tryaseya", "gneteya", "ledeya", "agneya", "neveya", "lomeya", "gluheya", "viy", "nine_mor_serpent", "morovoy_fire_zmey", "morovoy_raven", "mor_abyss_lord", "deep_sea_serpent", "ocean_zmey", "stratim_bird", "tsar_pike", "zhelva", "pharaohka_leader", "cursed_mytar", "bauk" -> 4;
            case "koschei", "lighthouse_guardian", "sirin", "great_sky_whale", "stargazer", "chernorizets", "mother_of_dragons", "academy_magister", "academy_mentor", "academy_bookworm", "academy_archalchemist", "academy_dream_eater", "academy_void_architect", "academy_primordial_mor" -> 5;
            default -> 0;
    };}
    public static int creatureTier(String id){return switch(id){
            case "upyr", "bandit_fighter", "bandit_archer", "bandit_heavy", "bandit_senior", "ovinnik", "bannik", "kikimora", "igosha", "nav", "cursed_drowned", "drowned_skeleton", "deadbog_wisp", "podzemnik", "podzemnik_miner", "rusalka", "polevik", "poludnitsa", "podvey", "fire_serpent" -> 1;
            case "bolotnik", "cursed_tree", "awakened_willow", "volkolak", "pesigolovets", "mor_drowned", "mor_drowned_skeleton", "mor_rusalka", "earth_spirit", "mor_leshy", "mor_poludnitsa", "mor_kikimora", "pesigolovets_hunter", "pesigolovets_scout", "nochnitsa", "pharaohka", "desert_ant", "flying_desert_ant" -> 2;
            case "mor_fire_serpent" -> 3;
            case "navka", "rootling", "bone_crawler", "navya_wisp", "sparkling", "ash_spirit", "coal_crawler", "heat_salamander", "ekhovik", "griboshmyg", "gulokryl", "oskolnik", "sheptun", "slag_crab", "vent_golem", "pekelnik" -> 4;
            case "air_serpent", "rocktooth", "forgotten_wanderer", "crimson_pollinator", "azure_fish", "celestial_deer", "end_family_dragon", "silverwing", "void_angler", "void_ray", "void_spirit", "void_turtle", "sky_whale", "stonewalker", "sirin_guard", "academy_mor_student_spirit", "academy_mor_student_zombie" -> 5;
            default -> 0;
    };}
    /** Mor transforms the existing entity instead of registering a second entity type. */
    public static String rewardId(String id,int morKind,boolean activeMor){
        if(!activeMor)return id;
        return switch(morKind){case 1->"mor_leshy";case 2->"mor_poludnitsa";case 3->"mor_kikimora";case 4->"mor_fire_serpent";case 5->"mor_likho";case 6->"mor_ovinnik";default->id;};
    }
    public static boolean ambientNoReward(String id){return id.equals("navya_wisp")||id.equals("sparkling");}
    public static boolean finalBoss(String id){return switch(id){case "koschei","mother_of_dragons","academy_primordial_mor","nine_mor_serpent","viy","neveya","lomeya" -> true;default -> false;};}
    public static boolean nativeReward(String id){return switch(id){case "karachun","morozko","copper_mistress","mother_of_dragons","idolishche_poganoe","marinka","skim_beast","kartaus","kalin_tsar","morova_deva","trizna_prince","chernorizets","morovoy_raven","grove_guardian","zharenitsa","posten","magma_lord","ice_queen","zmey_gorynych","great_poloz","cursed_mytar","bauk" -> true;default -> false;};}
    public static int fragmentChance(String id,int tier){return id.equals("upyr")?55:tier==5?50:tier==3?75:tier==1?25:40;}
    public static int soulChance(int tier){return tier==1?2:tier==2?5:tier==3?15:0;}
    private SoulRules(){}
}
