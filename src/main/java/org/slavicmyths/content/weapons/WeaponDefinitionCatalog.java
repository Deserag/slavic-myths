package org.slavicmyths.content.weapons;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.slavicmyths.combat.definitions.WeaponDefinition;
import org.slavicmyths.combat.definitions.WeaponDefinition.Family;
import org.slavicmyths.registry.CreativeCatalog;

/** Canonical logical ID catalogue. Normalized regional definitions remain the parameter owners. */
public final class WeaponDefinitionCatalog {
    public record Entry(String id, Family family, WeaponDefinition definition) {}
    /** Declared weapons absent from the creative weapons tab. */
    private static final Set<String> NON_CREATIVE_IDS = Set.of(
            "butchering_knife", "chud_multitool_axe", "gift_ilya_shield",
            "lomeya_hammer_offhand", "perunite_axe", "perunite_shield",
            "retainer_shield", "ritual_knife", "ward_shield");
    private static final Map<String,Entry> ENTRIES=build();

    private static Map<String,Entry> build() {
        var sorted=new java.util.TreeMap<String,Entry>();
        for(var entry:CreativeCatalog.entries().entrySet())if(entry.getValue().tab().equals("weapons"))
            sorted.put(entry.getKey(),new Entry(entry.getKey(),Family.LEGACY,null));
        for(String id:NON_CREATIVE_IDS)sorted.putIfAbsent(id,new Entry(id,Family.LEGACY,null));
        add(sorted,org.slavicmyths.content.weapons.base.BaseWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.base.BaseFlailSpec.values());
        add(sorted,org.slavicmyths.content.weapons.base.FieldBowSpec.values());
        add(sorted,org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.winter.WinterWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.desert.DesertWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.nether.NetherWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.marine.MarineWeaponSpec.values());
        return Collections.unmodifiableMap(new LinkedHashMap<>(sorted));
    }

    private static void add(Map<String,Entry> entries,WeaponDefinition... definitions) {
        for(var definition:definitions) {
            var previous=entries.get(definition.id());
            if(previous!=null && previous.definition()!=null)throw new IllegalStateException("Duplicate weapon definition: "+definition.id());
            entries.put(definition.id(),new Entry(definition.id(),definition.family(),definition));
        }
    }

    public static boolean contains(String id){return ENTRIES.containsKey(java.util.Objects.requireNonNull(id));}
    public static Entry find(String id){return ENTRIES.get(java.util.Objects.requireNonNull(id));}
    public static Set<String> ids(){return ENTRIES.keySet();}
    public static Map<String,Entry> entries(){return ENTRIES;}
    private WeaponDefinitionCatalog(){}
}
