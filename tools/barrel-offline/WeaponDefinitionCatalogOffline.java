package org.slavicmyths.content.weapons;
import java.util.Set;

/** Locks down the old full weapon membership predicate, independently of client classes. */
public final class WeaponDefinitionCatalogOffline {
    private static final Set<String> END_IDS=Set.of("end_kladenets","end_primordial_bone","end_oblivion_chain","end_void_gauntlet","end_heaven_wing","end_watcher_lantern","end_dream_grimoire","end_whale_resonator","end_world_eye","end_living_star_chalice","end_sphere_choir","end_rift_rings","academy_dream_grimoire","academy_reality_tome","academy_mentor_bracers","academy_archive_quill","academy_alchemist_gauntlet","academy_arsenal_ring");
    private static final Set<String> LEGACY_IDS = Set.of("ice_captain_axes","snow_wanderer_hammers","ice_queen_spear_staff","absolute_silence_sword","silence_blades","northern_beast_claws","ice_sword","ice_axe","ice_mace","ice_halberd","ice_scythe","winter_hunt_bow","ice_crossbow","gneteya_great_hammer","abyss_staff","ancient_carolingian_sword","ancient_chekan","ancient_spear","ashen_greatsword","ataman_flail","battle_axe","berdysh","bone_arrow","bone_knife","butchering_knife","carved_staff","chekan","chud_multitool_axe","club","diamond_flail","diamond_spear","diamond_sulitsa","diamond_throwing_knife","empowered_infernal_bow","finist_bow","flail","gift_ilya_shield","gold_flail","gold_spear","gold_sulitsa","gold_throwing_knife","heavy_bow","infernal_bow","iron_spear","iron_sulitsa","iron_throwing_knife","karachun_scythe","likho_staff","lomeya_hammer","lomeya_hammer_offhand","mace","morovoy_staff","morozko_staff","mytar_shackled_sickle","mytar_sickle","navya_ostroga","netherite_flail","netherite_spear","netherite_sulitsa","netherite_throwing_knife","neveya_scythe","nightingale_dagger","nine_mor_axe","nine_mor_shield","nine_mor_spear","noon_sickle","perunite_axe","perunite_flail","perunite_mace","perunite_shield","perunite_spear","perunite_sulitsa","perunite_sword","perunite_throwing_knife","pharaohka_trident","poloz_whip","pool_spear","restored_carolingian_sword","restored_spear","retainer_shield","ritual_knife","serpent_crossbow","shadow_throwing_knife","short_bow","silver_dagger","silver_flail","silver_mace","silver_spear","silver_sulitsa","silver_sword","silver_throwing_knife","spear","stone_flail","stone_mace","stone_sulitsa","stone_throwing_knife","storm_anchor","storm_harpoon","storm_staff","three_breath_crossbow","thunder_axe","thunder_spear","trophy_kalin_sabre","tugarin_sword","veles_staff","victor_spear","volcanic_heart_flail","ward_shield","wooden_mace","zhara_axe","zhara_flail","zhara_spear","zhara_sulitsa","zhara_sword","zhara_throwing_knife","zhelva_shield");
    private static boolean legacy(String id) { return "weapons".equals(java.util.Optional.ofNullable(org.slavicmyths.registry.CreativeCatalog.entry(id)).map(org.slavicmyths.registry.CreativeCatalog.Entry::tab).orElse("")) || END_IDS.contains(id) || LEGACY_IDS.contains(id) || java.util.Arrays.stream(org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.values()).anyMatch(k -> k.id.equals(id)) || java.util.Arrays.stream(org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec.values()).anyMatch(k -> k.id.equals(id)) || id.equals("steppe_veles_staff") || (org.slavicmyths.content.weapons.desert.DesertWeaponSpec.byId(id)!=null) || id.equals("ice_healing_staff") || id.equals("fire_healing_staff"); }
    public static void main(String[] args) {
        for(String id:WeaponHudCatalog.ids())if(!WeaponDefinitionCatalog.contains(id))throw new AssertionError("Orphan weapon HUD definition: "+id);
        var candidates=new java.util.TreeSet<String>();
        candidates.addAll(org.slavicmyths.registry.CreativeCatalog.entries().keySet());
        candidates.addAll(END_IDS);candidates.addAll(LEGACY_IDS);candidates.addAll(WeaponDefinitionCatalog.ids());
        for(int i=0;i<1000;i++)candidates.add("unknown_weapon_"+i);
        long checks=0;
        for(String id:candidates) {
            boolean expected=legacy(id);
            if(WeaponDefinitionCatalog.contains(id)!=expected)throw new AssertionError("Membership changed: "+id);checks++;
            if(expected) {
                var entry=WeaponDefinitionCatalog.find(id);
                if(entry==null||!entry.id().equals(id))throw new AssertionError("Missing entry: "+id);
                if(entry.definition()!=null && (!entry.definition().id().equals(id)
                        || entry.definition().family()!=entry.family()))throw new AssertionError("Definition ownership: "+id);
                checks++;
            }
        }
        try{WeaponDefinitionCatalog.contains(null);throw new AssertionError("null accepted");}catch(NullPointerException expected){}
        String[] marineIds={"storm_anchor","abyss_staff","storm_harpoon","pharaohka_trident","zhelva_shield"};
        float[][] marine={{30,.9F,1200,1},{22,1.3F,1000,1},{26,1.4F,0,32},{28,1.35F,900,1},{0,0,1200,1}};
        var values=org.slavicmyths.content.weapons.marine.MarineWeaponSpec.values();
        for(int i=0;i<values.length;i++) {
            var actual=values[i];var old=marine[i];
            if(!actual.id.equals(marineIds[i])||actual.damage!=old[0]||actual.speed!=old[1]
                    ||actual.durability!=old[2]||actual.maxStack!=old[3])throw new AssertionError("Marine bootstrap values "+actual.id);
            checks++;
        }
        var baseIds=new java.util.HashSet<String>();
        for(String material:java.util.List.of("stone","iron","gold","diamond","netherite","silver","perunite")) {
            for(String form:java.util.List.of("spear","sulitsa","throwing_knife")) {
                String id=form.equals("spear")&&material.equals("stone")?"spear":material+"_"+form;
                var spec=org.slavicmyths.content.weapons.base.BaseWeaponSpec.find(material,form);
                if(spec==null||!spec.id().equals(id)||!baseIds.add(id)||WeaponDefinitionCatalog.find(id).definition()!=spec
                        ||spec.rarity()!=org.slavicmyths.combat.definitions.WeaponDefinition.Rarity.COMMON)
                    throw new AssertionError("Base definition ownership: "+id);
                checks++;
                if(form.equals("spear"))for(float bonus:new float[]{0,1,2,2.5F,3,4,8}) {
                    float expected=material.equals("netherite")?10F:material.equals("perunite")?8.5F:4+bonus;
                    if(Float.floatToIntBits(spec.spearDamage(bonus))!=Float.floatToIntBits(expected))throw new AssertionError("Base spear damage: "+id);
                    checks++;
                }
            }
        }
        String[] flailIds={"stone_flail","flail","gold_flail","diamond_flail","netherite_flail","silver_flail","perunite_flail"};
        float[] flailMultipliers={1F,1F,1F,1.15F,1.3F,1F,1.35F};
        var flails=org.slavicmyths.content.weapons.base.BaseFlailSpec.values();
        for(int i=0;i<flails.length;i++) {
            var spec=flails[i];
            if(!spec.id().equals(flailIds[i])||Float.floatToIntBits(spec.directMultiplier())!=Float.floatToIntBits(flailMultipliers[i])
                    ||WeaponDefinitionCatalog.find(spec.id()).definition()!=spec)throw new AssertionError("Base flail: "+spec.id());
            checks++;
        }
        var shortBow=org.slavicmyths.content.weapons.base.FieldBowSpec.SHORT;
        var heavyBow=org.slavicmyths.content.weapons.base.FieldBowSpec.HEAVY;
        if(!shortBow.id().equals("short_bow")||shortBow.heavy()||shortBow.durability()!=300||shortBow.drawTicks()!=12
                ||shortBow.velocity()!=2.4F||shortBow.inaccuracy()!=1.1F||shortBow.damageMultiplier()!=.8
                ||shortBow.range()!=10||shortBow.pitch()!=1.3F
                ||!heavyBow.id().equals("heavy_bow")||!heavyBow.heavy()||heavyBow.durability()!=500||heavyBow.drawTicks()!=26
                ||heavyBow.velocity()!=3.6F||heavyBow.inaccuracy()!=.7F||heavyBow.damageMultiplier()!=1.55
                ||heavyBow.range()!=24||heavyBow.pitch()!=.8F
                ||WeaponDefinitionCatalog.find(shortBow.id()).definition()!=shortBow
                ||WeaponDefinitionCatalog.find(heavyBow.id()).definition()!=heavyBow)throw new AssertionError("Field bow profiles");
        checks++;
        for(String id:END_IDS){
            var entry=WeaponDefinitionCatalog.find(id);
            if(entry==null||entry.definition()==null||!entry.family().name().equals("END")||entry.definition().rarity()!=org.slavicmyths.combat.definitions.WeaponDefinition.Rarity.EPIC)throw new AssertionError("Integrated End definition ownership: "+id);
            checks++;
        }
        if(baseIds.size()!=21||WeaponDefinitionCatalog.entries().values().stream().filter(e->e.definition()!=null).count()!=172+END_IDS.size())
            throw new AssertionError("Typed definition coverage");
        checks++;
        System.out.println("Weapon definition catalog PASS: "+WeaponDefinitionCatalog.ids().size()+" declared IDs, "+checks+" membership and metadata assertions");
    }
}
