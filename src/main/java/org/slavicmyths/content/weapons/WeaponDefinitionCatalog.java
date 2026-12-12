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
    public enum Role { WEAPON, AMMUNITION, SHIELD, PAIRED, TOOL }
    public record Entry(String id, Family family, Role role, WeaponDefinition definition) {}
    /** Declared weapons absent from the creative weapons tab. */
    private static final Set<String> NON_CREATIVE_IDS = Set.of(
            "butchering_knife", "chud_multitool_axe", "gift_ilya_shield",
            "lomeya_hammer_offhand", "perunite_axe", "perunite_shield",
            "retainer_shield", "ritual_knife", "ward_shield");
    /** These entries belong in the 172-ID discovery catalogue, but are not ordinary weapons. */
    private static final Map<String,Role> SPECIAL_ROLES = Map.of(
            "basilisk_spear_arrow", Role.AMMUNITION,
            "bone_arrow", Role.AMMUNITION,
            "gift_ilya_shield", Role.SHIELD,
            "nine_mor_shield", Role.SHIELD,
            "perunite_shield", Role.SHIELD,
            "retainer_shield", Role.SHIELD,
            "ward_shield", Role.SHIELD,
            "zhelva_shield", Role.SHIELD,
            "lomeya_hammer_offhand", Role.PAIRED,
            "chud_multitool_axe", Role.TOOL);
    private static final Map<String,Entry> ENTRIES=build();

    private static Map<String,Entry> build() {
        var sorted=new java.util.TreeMap<String,Entry>();
        for(var entry:CreativeCatalog.entries().entrySet())if(entry.getValue().tab().equals("weapons"))
            sorted.put(entry.getKey(),new Entry(entry.getKey(),Family.LEGACY,role(entry.getKey()),null));
        for(String id:NON_CREATIVE_IDS)sorted.putIfAbsent(id,new Entry(id,Family.LEGACY,role(id),null));
        add(sorted,org.slavicmyths.content.weapons.base.BaseWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.base.BaseFlailSpec.values());
        add(sorted,org.slavicmyths.content.weapons.base.FieldBowSpec.values());
        add(sorted,org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.winter.WinterWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.desert.DesertWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.nether.NetherWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.marine.MarineWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.marine.SeaRelicSpec.values());
        add(sorted,org.slavicmyths.content.weapons.marine.MarineSupportSpec.values());
        add(sorted,NativeWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.end.EndWeaponSpec.values());
        add(sorted,org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.values());
        long unclassified=sorted.values().stream().filter(entry->entry.definition()==null && entry.role()==Role.WEAPON).count();
        if(unclassified!=0)throw new IllegalStateException("Unclassified weapon entries: "+unclassified);
        return Collections.unmodifiableMap(new LinkedHashMap<>(sorted));
    }

    private static Role role(String id) { return SPECIAL_ROLES.getOrDefault(id,Role.WEAPON); }

    private static void add(Map<String,Entry> entries,WeaponDefinition... definitions) {
        for(var definition:definitions) {
            var previous=entries.get(definition.id());
            if(previous!=null && previous.definition()!=null)throw new IllegalStateException("Duplicate weapon definition: "+definition.id());
            entries.put(definition.id(),new Entry(definition.id(),definition.family(),role(definition.id()),definition));
        }
    }

    public static boolean contains(String id){return ENTRIES.containsKey(java.util.Objects.requireNonNull(id));}
    public static Entry find(String id){return ENTRIES.get(java.util.Objects.requireNonNull(id));}
    public static Set<String> ids(){return ENTRIES.keySet();}
    public static Map<String,Entry> entries(){return ENTRIES;}
    private WeaponDefinitionCatalog(){}
}
