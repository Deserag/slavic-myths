package org.slavicmyths.commands;

import java.util.Map;
import java.util.Set;

/** Stable command spelling, compatibility folds and source-context policy. */
final class CommandPathPolicy {
    /** Deterministic migration; only confirmed equivalent handlers are folded together. */
    static String canonical(String old) {
        String p=old.trim();
        // Creative-only prince action is explicitly gated by its handler, not operator permission.
        if(p.equals("slavicmyths buyan")||p.equals("slavicmyths buyan submit_orders"))return p;
        if(p.equals("netherboss")||p.startsWith("netherboss "))return "slavicmyths dev nether boss"+p.substring("netherboss".length());
        if(p.equals("slavicmyths_ores_count"))return "slavicmyths dev nether ores count";
        if(p.equals("sisters_artifact")||p.startsWith("sisters_artifact "))return "slavicmyths dev artifact sisters"+p.substring("sisters_artifact".length());
        if(p.equals("smclass")||p.startsWith("smclass "))p="slavicmyths dev class"+p.substring(7);
        else if(p.startsWith("locate structure slavicmyths:chud_"))
            p=p.endsWith("chud_city")?"slavicmyths dev city search":"slavicmyths dev abandoned search";
        else if(p.startsWith("locate structure slavicmyths:"))p="slavicmyths dev site locate "+p.substring("locate structure slavicmyths:".length());
        else {
            if(p.equals("sm")||p.startsWith("sm "))p="slavicmyths"+p.substring(2);
            String[] parts=p.split(" ",3);
            if(parts.length>1&&!Set.of("dev","hero","navigation","kalin","kartaus","wolf_decision","auka_decision").contains(parts[1]))
                p="slavicmyths dev "+p.substring(12);
        }
        p=p.replace("slavicmyths wolf_decision","slavicmyths wolf decision")
            .replace("slavicmyths dev debug_171","slavicmyths dev bogatyr")
            .replace("slavicmyths dev navigation clear-owned","slavicmyths dev navigation clear_owned")
            .replace("slavicmyths dev navigation searcharea create-test","slavicmyths dev navigation searcharea create_test")
            .replace("slavicmyths dev locate kurgan","slavicmyths dev kurgan locate")
            .replace("slavicmyths dev generate kurgan","slavicmyths dev kurgan generate")
            .replace("slavicmyths dev generate bandit_camp medium","slavicmyths dev generate bandit_camp fortified")
            .replace("slavicmyths dev city debug_plan","slavicmyths dev city info")
            .replace("slavicmyths dev abandoned inspect","slavicmyths dev abandoned info")
            .replace("slavicmyths dev abandoned debug","slavicmyths dev abandoned validate");
        if(p.startsWith("slavicmyths dev growtree ")&&p.endsWith(" random"))p=p.substring(0,p.length()-7);
        return generationPath(p);
    }

    private static final Map<String,String> GENERATION=Map.ofEntries(
        Map.entry("bayun generate","bayun"),Map.entry("yaga generate","yaga"),
        Map.entry("city generate","city"),Map.entry("abandoned generate","abandoned"),
        Map.entry("depths generate","depths"),Map.entry("kurgan generate","kurgan"),
        Map.entry("generate_fire_sanctuary","fire_sanctuary"),Map.entry("generate_pure_spring","pure_spring"),
        Map.entry("generate_serpent_hill","serpent_hill"),Map.entry("witch_yard place","witch_yard"),
        Map.entry("skim_valley place","skim_valley"),Map.entry("place barracks","barracks"),
        Map.entry("place village","village"),
        Map.entry("test village_showcase","village_showcase"),Map.entry("test gorodishche_showcase","gorodishche_showcase"),
        Map.entry("encounter courtyard","courtyard"),Map.entry("bogatyr courtyard","courtyard_debug"),
        Map.entry("basilisk_temple generate","basilisk_temple"),Map.entry("lost_oasis generate","lost_oasis"),
        Map.entry("sun_temple generate","sun_temple"),Map.entry("four_winds_palace generate","four_winds_palace"),
        Map.entry("indrik_lair generate","indrik_lair"),Map.entry("malachite_kingdom generate","malachite_kingdom"),
        Map.entry("ivan_workshop generate","ivan_workshop"),
        Map.entry("ivan_workshop_prototype generate","ivan_workshop_prototype"),
        Map.entry("dungeon generate desert","desert_trial_dungeon"),
        Map.entry("dungeon generate badlands","badlands_trial_dungeon"),
        Map.entry("dungeon generate mountain_mine","mountain_mine"));
    private static String generationPath(String p) {
        String root="slavicmyths dev ";if(!p.startsWith(root))return p;
        String rest=p.substring(root.length());
        for(var e:GENERATION.entrySet())if(rest.equals(e.getKey())||rest.startsWith(e.getKey()+" "))
            return root+"generate "+e.getValue()+rest.substring(e.getKey().length());
        return p;
    }
    private static String generationOrigin(String p) {
        String root="slavicmyths dev generate ";if(!p.startsWith(root))return p;
        String rest=p.substring(root.length());
        for(var e:GENERATION.entrySet())if(rest.equals(e.getValue())||rest.startsWith(e.getValue()+" "))
            return "slavicmyths dev "+e.getKey()+rest.substring(e.getValue().length());
        return p;
    }

    static boolean explicitFold(String path) {
        return path.startsWith("locate structure slavicmyths:chud_")
            ||path.startsWith("slavicmyths locate kurgan ")||path.startsWith("slavicmyths generate kurgan ")
            ||path.startsWith("slavicmyths generate bandit_camp medium")
            ||path.startsWith("slavicmyths city debug_plan")||path.startsWith("slavicmyths abandoned inspect")
            ||path.startsWith("slavicmyths abandoned debug")||path.startsWith("slavicmyths dev growtree ")&&path.endsWith(" random");
    }

    /** Context gates only reject sources that the original handlers could not serve. */
    static boolean playerOnly(String p) {
        p=generationOrigin(p);
        return p.startsWith("slavicmyths dev artifact sisters ")||p.startsWith("slavicmyths hero")||p.startsWith("slavicmyths wolf ")
            ||p.startsWith("slavicmyths auka_decision ")||p.startsWith("slavicmyths kalin")||p.startsWith("slavicmyths kartaus")
            ||p.equals("slavicmyths navigation")
            ||p.startsWith("slavicmyths dev navigation ")&&!p.endsWith(" stats")
            ||p.startsWith("slavicmyths dev boss ")||p.startsWith("slavicmyths dev hunt ")
            ||p.startsWith("slavicmyths dev tp_")||p.startsWith("slavicmyths dev spawn_nightingale")
            ||p.startsWith("slavicmyths dev growtree ")||p.startsWith("slavicmyths dev rusalka_preview ")
            ||p.startsWith("slavicmyths dev bogatyr ")||p.startsWith("slavicmyths dev encounter ")
            ||p.startsWith("slavicmyths dev witch_yard ")||p.startsWith("slavicmyths dev skim_valley ")
            ||p.startsWith("slavicmyths dev sivka ")||p.startsWith("slavicmyths dev test grey_wolf")
            ||p.startsWith("slavicmyths dev test mor_block ")||p.startsWith("slavicmyths dev debug military_quests")
            ||p.startsWith("slavicmyths dev city tp ")||p.startsWith("slavicmyths dev abandoned tp ")
            ||p.startsWith("slavicmyths dev depths ")&&!p.endsWith(" status")
            ||p.equals("slavicmyths dev yaga generate")||p.equals("slavicmyths dev yaga status")
            ||p.equals("slavicmyths dev swamp")
            ||p.equals("slavicmyths dev clear_kurgan_curse");
    }

    private CommandPathPolicy() {}
}
