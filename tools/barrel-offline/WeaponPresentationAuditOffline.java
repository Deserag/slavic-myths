package org.slavicmyths.content.weapons;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import com.google.gson.GsonBuilder;
import org.slavicmyths.combat.abilities.LegendaryAbilityCatalog;

/** Export every weapon, every HUD mode and additional action without starting a world or server. */
public final class WeaponPresentationAuditOffline {
    public static void main(String[] args) throws Exception {
        var rows=new ArrayList<Map<String,Object>>();
        for(var entry:WeaponDefinitionCatalog.entries().values()) {
            var slots=new java.util.TreeSet<String>();
            for(int flags=0;flags<16;flags++) {
                var definitions=WeaponHudCatalog.slots(entry.id(),new WeaponHudCatalog.Flags(
                        (flags&1)!=0,(flags&2)!=0,(flags&4)!=0,(flags&8)!=0));
                if(definitions!=null)for(var slot:definitions)slots.add(slot.icon()+"|"+slot.label());
            }
            for(var extra:LegendaryAbilityCatalog.forWeapon("slavicmyths",entry.id()))
                slots.add(extra.icon+"|"+extra.label());
            var row=new LinkedHashMap<String,Object>();
            row.put("id",entry.id());row.put("typed",entry.definition()!=null);row.put("slots",slots);
            rows.add(row);
        }
        Path output=Path.of("build/reports/refactoring/weapon-presentation.json");
        Files.createDirectories(output.getParent());
        Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(rows));
        System.out.println("Exported all "+rows.size()+" logical weapons and 16 HUD modes; GAME_STARTS=0");
    }
    private WeaponPresentationAuditOffline() {}
}
