package org.slavicmyths.content.runes.end;

import java.util.List;

/** Stable V-tier identity and server-side numerical policy. No registry or world access. */
public final class EndRuneRules {
    public static final List<String> IDS=List.of("rift_v", "displacement_v", "phase_trail_v", "stolen_soul_v", "eternal_light_v", "sky_resonance_v", "dragon_heritage_v", "eternal_sleep_v", "constellations_v", "oblivion_v", "primordial_mor_v", "pursuing_star_v", "clarity_v", "distortion_v", "weightlessness_v", "miner_v", "excavator_v", "farmer_v", "lumberjack_v");
    public static boolean tool(String id){return List.of("miner_v","excavator_v","farmer_v","lumberjack_v").contains(id);}
    public static boolean v(String id){return IDS.contains(id);}
    public static boolean trophy(String id){return List.of("stolen_soul_v","eternal_light_v","sky_resonance_v","dragon_heritage_v","eternal_sleep_v","constellations_v","oblivion_v","primordial_mor_v").contains(id);}
    public static boolean conflict(List<String> installed,String id){
        return v(id)&&installed.stream().anyMatch(x->v(x)||x.endsWith("_iv"))
            ||id.endsWith("_iv")&&installed.stream().anyMatch(EndRuneRules::v);
    }
    public static int threshold(String id){return switch(id){case "displacement_v"->10;case "pursuing_star_v","rift_v","sky_resonance_v","eternal_sleep_v","primordial_mor_v"->3;case "stolen_soul_v","dragon_heritage_v","oblivion_v"->5;default->0;};}
    public static final int TELEPORT_HEIGHT=100, TELEPORT_CD=600, PHASE_CD=300, PHASE_TIME=80, LIGHT_CD=300, RIFT_DELAY=40;
    public static final int SOUL_DROP=30, LIGHT_DROP=40, RESONANCE_DROP=35;
    public static final int DRAGON_DROP=40, SLEEP_DROP=35, STAR_DROP=35, OBLIVION_DROP=30, MOR_DROP=45;
    public static float leech(float damage){return Math.min(4F,Math.max(0,damage)*.05F);}
    private EndRuneRules(){}
}
