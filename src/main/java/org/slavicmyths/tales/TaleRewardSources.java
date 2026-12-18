package org.slavicmyths.tales;

import java.util.List;
import java.util.Map;

/** Authored links to explicitly implemented native boss reward paths. Percentages are the current code audit, not a generic loot guarantee. */
public final class TaleRewardSources {
    /** chance is the repeat chance; -1 denotes a conditional pool. */
    public record Source(String boss,int chance){
        public int firstChance(){return chance<0?-1:100;}
    }
    private static final Map<String,Source> SOURCES=Map.ofEntries(
        Map.entry("end_kladenets",new Source("slavicmyths:koschei",100)),
        Map.entry("end_watcher_lantern",new Source("slavicmyths:lighthouse_guardian",35)),
        Map.entry("end_dream_grimoire",new Source("slavicmyths:sirin",35)),
        Map.entry("end_primordial_bone",new Source("slavicmyths:mother_of_dragons",40)),
        Map.entry("end_whale_resonator",new Source("slavicmyths:great_sky_whale",30)),
        Map.entry("end_world_eye",new Source("slavicmyths:stargazer",35)),
        Map.entry("end_oblivion_chain",new Source("slavicmyths:chernorizets",30)),
        Map.entry("academy_dream_grimoire",new Source("slavicmyths:academy_dream_eater",100)),
        Map.entry("academy_reality_tome",new Source("slavicmyths:academy_magister",100)),
        Map.entry("academy_mentor_bracers",new Source("slavicmyths:academy_mentor",100)),
        Map.entry("academy_archive_quill",new Source("slavicmyths:academy_bookworm",100)),
        Map.entry("academy_alchemist_gauntlet",new Source("slavicmyths:academy_archalchemist",100)),
        Map.entry("academy_arsenal_ring",new Source("slavicmyths:academy_void_architect",100)),
        Map.entry("academy_primordial_helmet",new Source("slavicmyths:academy_primordial_mor",100)),
        Map.entry("academy_primordial_chestplate",new Source("slavicmyths:academy_primordial_mor",100)),
        Map.entry("academy_primordial_leggings",new Source("slavicmyths:academy_primordial_mor",100)),
        Map.entry("academy_primordial_boots",new Source("slavicmyths:academy_primordial_mor",100)),
        Map.entry("mor_abyss_hand",new Source("slavicmyths:mor_abyss_lord",-1)),
        Map.entry("sunken_scepter",new Source("slavicmyths:mor_abyss_lord",-1))
    );
    public static Source find(String id){return SOURCES.get(id);}
    public static List<String> links(String id){var source=find(id);return source==null?List.of():List.of(source.boss());}
    private TaleRewardSources(){}
}
