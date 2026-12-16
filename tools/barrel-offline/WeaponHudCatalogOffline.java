package org.slavicmyths.content.weapons;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.function.ToLongFunction;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec;
import org.slavicmyths.content.weapons.winter.WinterWeaponSpec;

/** Exact pre-migration slot ordering, labels, modes and cooldown arithmetic, including overflow. */
public final class WeaponHudCatalogOffline {
    private enum BadlandsLegacy {
        SWORD("badlands_sword","Малахитовый меч",0,16,1.6F,1400,"Размах"),
        AXE("badlands_axe","Малахитовый топор",0,22,1F,1400,"Тяжёлый удар"),
        SPEAR("badlands_spear","Малахитовое копьё",0,17,1.3F,1400,"Бросок копья"),
        BERDYSH("badlands_berdysh","Малахитовый бердыш",0,20,1.05F,1400,"Широкий размах"),
        MACE("badlands_mace","Малахитовая булава",0,23,.85F,1400,"Удар по земле"),
        SCYTHE("badlands_scythe","Малахитовая коса",0,18,1.25F,1400,"Жатва"),
        BOW("badlands_bow","Малахитовый лук",0,0,0,1400,"Прицельный выстрел"),
        CROSSBOW("badlands_crossbow","Малахитовый самострел",0,0,0,1400,"Тяжёлый болт"),
        HORN("badlands_wind_horn","Рожок буйных ветров",1,22,1.2F,1800,"Глас ветра","Песнь небес"),
        TONGS("badlands_gold_tongs","Златые кузнечные клещи",1,24,1.05F,1900,"Золотой капкан","Золотая жила"),
        HEART("badlands_clay_heart","Сердце живой глины",2,0,0,2400,"Кулак Иванушки","Глиняное погребение","Живая глина","Воплощение Иванушки"),
        GREAT_BOW("badlands_great_bow","Великий лук гиблой земли",2,0,0,2400,"Каменное копьё","Ядовитое жало","Пронзающая смерть","Проклятие Василиска"),
        FURNACE("badlands_aspid_furnace","Горн Аспида",2,0,0,2400,"Раскалённый самородок","Дыхание Аспида","Медная картечь","Пробуждение горнила"),
        GAUNTLETS("badlands_malachite_gauntlets","Малахитовые рукавицы",2,0,0,2400,"Парящие молоты","Магическая кирка","Власть над водой","Власть над огнём"),
        CROWN("badlands_copper_crown","Медный венец",2,0,0,2400,"Рудный залп","Шипы недр","Магнитное притяжение","Призыв малахитовых големов");
        public final String id,name;public final int rank,durability;public final float damage,speed;public final String[] skills;
        BadlandsLegacy(String id,String name,int rank,float damage,float speed,int durability,String... skills){this.id=id;this.name=name;this.rank=rank;this.damage=damage;this.speed=speed;this.durability=durability;this.skills=skills;}
        public int cooldown(int slot) {
            return switch(this){case SWORD,AXE,BERDYSH,MACE,SCYTHE->100;case SPEAR->80;case BOW,CROSSBOW->0;case HORN->slot==0?160:300;case TONGS->slot==0?180:320;
                case GREAT_BOW->new int[]{40,200,400,700}[slot];case HEART,FURNACE,GAUNTLETS,CROWN->new int[]{100,200,400,700}[slot];};
        }
        public boolean bow(){return this==BOW||this==GREAT_BOW;}
        public int slot(org.slavicmyths.combat.abilities.WeaponActionSpec action){
            int a=action.wireId;
            if(this==GREAT_BOW)return switch(a){case 0->1;case 1->0;case 2->2;case 3->3;default->-1;};
            if(rank==2)return a;
            if(this==CROSSBOW||this==BOW)return a==1?0:-1;
            return a==1?0:a==2&&rank==1?1:-1;
        }
        public String key(int slot){return "BadlandsCD_"+id+"_"+slot;}
        public String icon(int slot){return id+"_"+slot;}
        public String keyLabel(int i){if(this==GREAT_BOW)return new String[]{"R","L","S+L","S+R"}[i];return rank==2?new String[]{"L","R","S+L","S+R"}[i]:i==0?"R":"S+L";}
    }
    // Explicit owner-authorized presentation corrections; inputs and clocks use the frozen oracle.
    private static String approvedIcon(String id,String icon) {
        if(icon.equals("crit"))return "critical_strike";
        if(icon.equals("mode"))return "three_breath_crossbow_mode_switch";
        if(icon.equals("shot")&&id.equals("shadow_throwing_knife"))return "shadow_knife_throw";
        if(icon.equals("shot")&&id.equals("volcanic_heart_flail"))return "volcanic_flail_cast";
        return icon;
    }
    private static final long VANILLA=Long.MIN_VALUE;
    private record Skill(String icon, String label, long remaining) {}
    private static List<Skill> legacy(String id, CompoundTag tag, long now, WeaponHudCatalog.Flags flags,
            ToLongFunction<String> frost, ToLongFunction<String> night) {
        var skills = new ArrayList<Skill>();
        String[] academy = switch(id) {
            case "academy_dream_grimoire" -> new String[]{"dream_moon_bolt","dream_mirror","dream_lullaby","dream_nightmare"};
            case "academy_reality_tome" -> new String[]{"reality_rune_bolt","reality_rune_ring","reality_elements","reality_rift"};
            case "academy_mentor_bracers" -> new String[]{"mentor_fist","mentor_shock","mentor_counter","mentor_rage"};
            case "academy_archive_quill" -> new String[]{"archive_quill","archive_books","archive_cage","archive_pages"};
            case "academy_alchemist_gauntlet" -> new String[]{"alchemy_flask","alchemy_cloud","alchemy_acid","alchemy_mix"};
            case "academy_arsenal_ring" -> new String[]{"ring_dagger_daggers","ring_dagger_dagger_combo","ring_dagger_backstab","ring_dagger_dagger_throw"};
            default -> null;
        };
        if(academy!=null){
            String[] labels={"L","R","S+L","S+R"};
            for(int i=0;i<4;i++)skills.add(new Skill("academy/"+academy[i],labels[i],tag.getLong("AcademyReward_"+academy[i])-now));
            return skills;
        }
        int endSlots=switch(id){
            case "end_primordial_bone","end_oblivion_chain","end_void_gauntlet","end_heaven_wing"->3;
            case "end_kladenets","end_watcher_lantern","end_dream_grimoire","end_whale_resonator","end_world_eye","end_living_star_chalice","end_sphere_choir","end_rift_rings"->4;
            default->0;
        };
        if(endSlots>0){
            String[] labels={"L","R","S+L","S+R"};
            for(int index=endSlots==3?1:0;index<4;index++)skills.add(new Skill(id+"_skill_"+index,labels[index],tag.getLong("EndWeapon_"+id+"_"+index)-now));
            return skills;
        }
        String[] relic = switch(id) {
            case "captain_sabre" -> new String[]{"parry","boarding","last_order"};
            case "dead_crew_hook" -> new String[]{"chain","chain_sweep","grapple"};
            case "lost_soul_harpoon" -> new String[]{"harpoon_throw","harpoon_volley","harpoon_vortex"};
            case "lost_soul_lantern" -> new String[]{"soul_shot","soul_volley","soul_step","lament"};
            case "fallen_oath" -> new String[]{"cross_cut","spectral_dash","dead_sea_oath"};
            case "mor_abyss_hand" -> new String[]{"tentacle_grab","tentacle_eruption","abyss_heart"};
            case "sunken_scepter" -> new String[]{"mor_bolt","abyss_beam","mor_summon","mor_storm"};
            case "depth_devourer" -> new String[]{"floor_wave","depth_execution","abyss_uprising"};
            default -> null;
        };
        if(relic!=null) {
            String[] labels=relic.length==4?new String[]{"L","R","S+L","S+R"}:new String[]{"R","S+L","S+R"};
            for(int i=0;i<relic.length;i++)skills.add(new Skill("sea_relic_"+relic[i],labels[i],tag.getLong("SeaRelic_"+relic[i])-now));
            return skills;
        }
        for(var badlands:BadlandsLegacy.values())if(badlands.id.equals(id)) {
            for(int i=0;i<badlands.skills.length;i++)skills.add(new Skill(badlands.icon(i),badlands.keyLabel(i),
                    badlands==BadlandsLegacy.BOW||badlands==BadlandsLegacy.CROSSBOW?VANILLA:tag.getLong(badlands.key(i))-now));
            return skills;
        }

        var steppe=SteppeWeaponSpec.byId(id);
        if(steppe!=null) {
            boolean split=steppe==SteppeWeaponSpec.SKARAPEYA_BLADE && flags.split();
            for(var slot:steppe.hudSlots()) {
                long remaining=switch(slot.readiness()) {
                    case DEADLINE -> tag.getLong(steppe.cooldownKey(slot.action()))-now;
                    case VANILLA -> VANILLA;
                    case PASSIVE -> 0;
                };
                skills.add(new Skill(slot.icon(split),slot.label(),remaining));
            }
            return skills;
        }
        var winter=WinterWeaponSpec.byId(id);
        if(winter!=null) {
            boolean staff=winter==WinterWeaponSpec.QUEEN && flags.staff();
            for(var slot:winter.hudSlots(staff)) {
                long remaining=slot.deadline()?tag.getLong(winter.cooldownKey(slot.action(),staff))-now:0;
                skills.add(new Skill(slot.icon(),slot.label(),remaining));
            }
            return skills;
        }
switch(id) {
            case "steppe_veles_staff" -> {
                skills.add(new Skill("veles_staff_forest_guardian","R",VANILLA));
                skills.add(new Skill("veles_staff_steppe_guardians","S+L",VANILLA));
            }

            case "scorpion_double_sting" -> {
                skills.add(new Skill("scorpion_double_strike","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("scorpion_double_sting",1))-now));
            }
            case "stinger_dagger" -> {
                skills.add(new Skill("dagger_throw","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("stinger_dagger",1))-now));
            }
            case "sand_sling" -> {
                // Owner-requested missing primary HUD slot; existing deadline arithmetic.
                skills.add(new Skill("sling_basic_shot","L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("sand_sling",0))-now));
                skills.add(new Skill("sling_shot","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("sand_sling",1))-now));
            }
            case "desert_glass_blade" -> {
                skills.add(new Skill("glass_dash","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("desert_glass_blade",1))-now));
            }
            case "hala_solar_staff" -> {
                skills.add(new Skill("hala_beam","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"hala_solar_staff",false,now)));
                skills.add(new Skill("hala_burst","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"hala_solar_staff",true,now)));
            }
            case "dune_mace" -> {
                skills.add(new Skill("dune_wave","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("dune_mace",1))-now));
                skills.add(new Skill("dune_smash","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("dune_mace",2))-now));
            }
            case "mirage_bow" -> {
                skills.add(new Skill("mirage_draw","R",VANILLA));
                skills.add(new Skill("mirage_trishot","S+L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("mirage_bow",1))-now));
                skills.add(new Skill("mirage_pierce","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("mirage_bow",2))-now));
            }
            case "quicksand_whip" -> {
                skills.add(new Skill("whip_pull","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("quicksand_whip",1))-now));
                skills.add(new Skill("whip_sweep","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("quicksand_whip",2))-now));
            }
            case "colony_scepter" -> {
                skills.add(new Skill("colony_summon","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("colony_scepter",1))-now));
                skills.add(new Skill("colony_swarm","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("colony_scepter",2))-now));
                skills.add(new Skill("colony_command","S+L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("colony_scepter",3))-now));
            }
            case "four_winds_fists" -> {
                skills.add(new Skill("winds_punch","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("four_winds_fists",1))-now));
                skills.add(new Skill("winds_barrage","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("four_winds_fists",2))-now));
                skills.add(new Skill("winds_crush","S+L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("four_winds_fists",3))-now));
            }
            case "lamya_weapon" -> {
                skills.add(new Skill("lamya_fire","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("lamya_weapon",1))-now));
                skills.add(new Skill("lamya_solar","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("lamya_weapon",2))-now));
                skills.add(new Skill("lamya_vortex","S+L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("lamya_weapon",3))-now));
            }
            case "buried_hammer" -> {
                skills.add(new Skill("hammer_slam","R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("buried_hammer",1))-now));
                skills.add(new Skill("hammer_quicksand","S+R",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("buried_hammer",2))-now));
                skills.add(new Skill("hammer_pillars","S+L",tag.getLong(org.slavicmyths.content.weapons.desert.DesertWeaponSpec.cooldownKey("buried_hammer",3))-now));
            }
            case "ice_healing_staff", "fire_healing_staff" -> {
                String shared=org.slavicmyths.combat.cooldowns.IndependentCooldownState.HEALING_STAFF;
                skills.add(new Skill(id.equals("ice_healing_staff")?"ice_heal_self":"fire_heal_self","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,shared,false,now)));
                skills.add(new Skill(id.equals("ice_healing_staff")?"ice_heal_area":"fire_heal_area","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,shared,true,now)));
            }
            case "seven_seas_staff" -> {
                String heal=org.slavicmyths.combat.cooldowns.IndependentCooldownState.HEALING_STAFF;
                String control=org.slavicmyths.combat.cooldowns.IndependentCooldownState.SEVEN_SEAS_CONTROL;
                skills.add(new Skill("seven_seas_heal","L",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,heal,false,now)));
                skills.add(new Skill("seven_seas_prison","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,control,false,now)));
                skills.add(new Skill("seven_seas_tide","S+L",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,control,true,now)));
                skills.add(new Skill("seven_seas_aura","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,heal,true,now)));
            }
            case "abyss_staff" -> {
                skills.add(new Skill("abyss_staff_shot","R",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("staffShot"))-now));
                skills.add(new Skill("abyss_staff_bubble","S+L",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("bubble"))-now));
                skills.add(new Skill("abyss_staff_vortex","S+R",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("vortex"))-now));
            }
            case "storm_anchor" -> {
                skills.add(new Skill("storm_anchor_cast","R",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("anchor"))-now));
                skills.add(new Skill("storm_anchor_slam","S+R",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("slam"))-now));
            }
            case "pharaohka_trident" -> {
                skills.add(new Skill("pharaohka_trident_throw","R",VANILLA));
                skills.add(new Skill("pharaohka_trident_wave","S+R",tag.getLong(org.slavicmyths.content.weapons.marine.MarineWeaponState.cooldownKey("wave"))-now));
            }
            case "storm_harpoon" -> {
                skills.add(new Skill("storm_harpoon_throw","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"storm_harpoon",false,now)));
                skills.add(new Skill("storm_harpoon_tether","S+R",Math.max(tag.getLong("MarineHarpoonReady")-now,org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"storm_harpoon",true,now))));
            }
            case "morozko_staff" -> {
                skills.add(new Skill("morozko_staff_bolt","L",frost.applyAsLong("BoltReady")));
                skills.add(new Skill("morozko_staff_stream","R",frost.applyAsLong("StreamReady")));
                skills.add(new Skill("morozko_staff_icicles","S+L",frost.applyAsLong("IcicleReady")));
                skills.add(new Skill("morozko_staff_wave","S+R",frost.applyAsLong("WaveReady")));
            }
            case "karachun_scythe" -> {
                // Owner-requested missing primary HUD slot; existing synchronized ledger.
                skills.add(new Skill("karachun_scythe_swing","L",night.applyAsLong("SwingReady")));
                skills.add(new Skill("karachun_scythe_last_breath","S+L",night.applyAsLong("BreathReady")));
                skills.add(new Skill("karachun_scythe_black_harvest","S+R",night.applyAsLong("HarvestReady")));
            }
            case "morovoy_staff" -> {
                String shotIcon = tag.getInt("MorovoyStaffMode") == 1
                    ? "morovoy_staff_shot_fire" : "morovoy_staff_shot_mor";
                skills.add(new Skill(shotIcon,"L",tag.getLong("MorStaff25_bolt")-now));
                skills.add(new Skill("morovoy_staff_switch","R",0));
                skills.add(new Skill("morovoy_staff_flock","S+L",tag.getLong("MorStaff25_flock")-now));
                skills.add(new Skill("morovoy_staff_area","S+R",tag.getLong("MorStaff25_area")-now));
            }
            case "gneteya_great_hammer" -> {
                skills.add(new Skill("gneteya_crushing_blow", "S+R", tag.getLong("GneteyaSkillSlamReady") - now));
                skills.add(new Skill("gneteya_bone_fracture_radial", "S+L", tag.getLong("GneteyaSkillFractureReady") - now));
                skills.add(new Skill("gneteya_sentence", "R", tag.getLong("GneteyaSkillSentenceReady") - now));
            }
            case "neveya_scythe" -> {
                skills.add(new Skill("neveya_scythe_reap","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.NEVEYA,false,now)));skills.add(new Skill("neveya_scythe_slash","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.NEVEYA,true,now)));
            }
            case "lomeya_hammer", "lomeya_hammer_offhand" -> {
                boolean dual = flags.dual() && id.equals("lomeya_hammer");
                skills.add(new Skill(dual ? "lomeya_dual_wave" : "lomeya_single_wave", "R", org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.LOMEYA,false,now)));
                if (dual) skills.add(new Skill("lomeya_dual_fracture", "S+R", org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.LOMEYA,true,now)));
            }
            case "nine_mor_spear" -> {
                skills.add(new Skill("nine_mor_spear_spears","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.SPEAR,false,now)));
                skills.add(new Skill("nine_mor_spear_sweep","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.SPEAR,true,now)));
            }
            case "nine_mor_axe" -> {
                skills.add(new Skill("nine_mor_axe_rift","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.AXE,false,now)));
                skills.add(new Skill("nine_mor_axe_execution","S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.AXE,true,now)));
            }
            case "ashen_greatsword" ->
                skills.add(new Skill("ashen_greatsword_blow", "S+R", Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("ashen_greatsword")))-now));
            case "volcanic_heart_flail" -> {
                skills.add(new Skill("shot","R",VANILLA));
                skills.add(new Skill("volcanic_heart_strike", "S+R", Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("volcanic_heart_flail")))-now));
            }
            case "navya_ostroga" ->
                skills.add(new Skill("navya_ostroga_lunge", "R",Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("navya_ostroga")))-now));
            case "shadow_throwing_knife" -> {
                skills.add(new Skill("shot","R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"shadow_throwing_knife",false,now)));
                skills.add(new Skill("shadow_throwing_knife_curse", "S+R",Math.max(Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("shadow_throwing_knife")))-now,org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,"shadow_throwing_knife",true,now))));
            }
            case "infernal_bow" -> {
                skills.add(new Skill("native_bow_draw","R",VANILLA));
                skills.add(new Skill("infernal_bow_flame_arrow", "S+R",Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("infernal_bow")))-now));
            }
            case "empowered_infernal_bow" -> {
                skills.add(new Skill("native_bow_draw","R",VANILLA));
                skills.add(new Skill("empowered_infernal_bow_chainfire", "S+R",Math.max(tag.getLong("NetherHudReady"),tag.getLong(org.slavicmyths.content.weapons.nether.NetherWeaponSpec.stackDeadlineKey("empowered_infernal_bow")))-now));
            }
            case "storm_staff" ->
                skills.add(new Skill("storm_staff_thunder_pulse", "R",VANILLA));
            case "veles_staff" ->
                skills.add(new Skill("veles_staff_forest_guardian", "R",VANILLA));
            case "likho_staff" ->
                skills.add(new Skill("likho_staff_morok_eye", "R",VANILLA));
            case "poloz_whip" -> {
                skills.add(new Skill("poloz_whip_spikes", "R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.POLOZ,false,now)));
                skills.add(new Skill("poloz_whip_earth_rift", "S+R",org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.POLOZ,true,now)));
            }
            case "tugarin_sword" -> {} // Both active slots are supplied by LegendaryExtraSkills.
            case "nightingale_dagger" ->
                skills.add(new Skill("nightingale_dagger_wind_gust", "R",VANILLA));
            case "pool_spear" ->
                skills.add(new Skill("pool_spear_underwater_dash", "R",VANILLA));
            case "mytar_shackled_sickle" -> {
                skills.add(new Skill("mytar_shackled_sickle_throw", "R", org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.MYTAR,false,now)));
                skills.add(new Skill("mytar_shackled_sickle_chain_break", "S+R", org.slavicmyths.combat.cooldowns.IndependentCooldownState.remaining(tag,org.slavicmyths.combat.cooldowns.IndependentCooldownState.MYTAR,true,now)));
            }
            case "nine_mor_shield" ->
                skills.add(new Skill("nine_mor_shield_soul_dome", "S+R",tag.getLong("SlavicNineMorDomeReady")-now));
            case "three_breath_crossbow" -> {
                skills.add(new Skill("three_breath_crossbow_triple_volley", "R",0));
                skills.add(new Skill("three_breath_crossbow_mode_switch", "S+R", 0));
                skills.add(new Skill("mode","S+L",0));
            }
            case "serpent_crossbow" ->
                skills.add(new Skill("serpent_crossbow_serpent_bolt", "R",VANILLA));
            case "finist_bow" -> {
                skills.add(new Skill("finist_bow_homing_target", "R",0));
                skills.add(new Skill("finist_bow_manual_aim", "S+R",0));
            }
            case "victor_spear" ->
                skills.add(new Skill("victor_spear_marked_followup", "L",VANILLA));
            case "thunder_axe" ->
                skills.add(new Skill("thunder_axe_passive_lightning", "",VANILLA));
            case "thunder_spear" ->
                skills.add(new Skill("thunder_spear_passive_discharge", "",VANILLA));
            case "zhelva_shield" ->
                skills.add(new Skill("zhelva_shield_perfect_guard", "R",tag.getLong("MarineGuardReady")-now));
            default -> {}
        }
        return skills;
    }

    public static void main(String[] args) {
        for(var old:BadlandsLegacy.values()) {
            var actual=org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.byId(old.id);
            if(actual==null||!actual.name.equals(old.name)||actual.rank!=old.rank||actual.durability!=old.durability
                    ||actual.damage!=old.damage||actual.speed!=old.speed||actual.bow()!=old.bow()
                    ||!actual.skills.equals(java.util.Arrays.asList(old.skills)))throw new AssertionError("Badlands metadata "+old.id);
            for(int slot=0;slot<old.skills.length;slot++) {
                // Owner-authorized primary LMB correction; preserve the historical oracle above.
                boolean primary=slot==0&&java.util.Set.of(BadlandsLegacy.HEART,BadlandsLegacy.FURNACE,BadlandsLegacy.GAUNTLETS,BadlandsLegacy.CROWN).contains(old);
                if(actual.cooldownTicks(slot)!=(primary?50:old.cooldown(slot)))throw new AssertionError("Badlands cooldown "+old.id+":"+slot);
            }
            for(var action:org.slavicmyths.combat.abilities.WeaponActionSpec.values())
                if(actual.slot(action)!=old.slot(action))throw new AssertionError("Badlands input "+old.id);
            for(int slot=-3;slot<7;slot++)if(!actual.key(slot).equals(old.key(slot))||!actual.icon(slot).equals(old.icon(slot)))throw new AssertionError("Badlands saved key "+old.id);
        }
        var keys=new HashSet<String>();
        for(String id:WeaponHudCatalog.ids()) {
            for(int mode=0;mode<16;mode++) {
                var flags=new WeaponHudCatalog.Flags((mode&1)!=0,(mode&2)!=0,(mode&4)!=0,(mode&8)!=0);
                for(var slot:WeaponHudCatalog.slots(id,flags))keys.addAll(slot.cooldown().keys());
            }
        }
        long[] edges={Long.MIN_VALUE,Long.MAX_VALUE,0,1,-1,1000,1001};
        var random=new Random(20261205L);long checks=0;
        for(int sample=0;sample<64;sample++) {
            var tag=new CompoundTag();
            for(String key:keys)if(sample!=0)tag.putLong(key,sample<edges.length?edges[sample]:random.nextLong());
            long now=sample<edges.length?edges[sample]:random.nextLong();
            final long seed=sample;
            ToLongFunction<String> frost=key->seed+key.hashCode();
            ToLongFunction<String> night=key->seed-key.hashCode();
            for(String id:WeaponHudCatalog.ids())for(int mode=0;mode<16;mode++) {
                var flags=new WeaponHudCatalog.Flags((mode&1)!=0,(mode&2)!=0,(mode&4)!=0,(mode&8)!=0);
                tag.putInt("MorovoyStaffMode",flags.fire()?1:0);
                var expected=legacy(id,tag,now,flags,frost,night);
                var actual=WeaponHudCatalog.slots(id,flags);
                if(expected.size()!=actual.size())throw new AssertionError(id+" slot count");checks++;
                for(int i=0;i<actual.size();i++) {
                    var a=actual.get(i);var e=expected.get(i);
                    long remaining=a.cooldown().remaining(tag::getLong,now,frost,night);
                    if(!a.icon().equals(approvedIcon(id,e.icon()))||!a.label().equals(e.label())||remaining!=e.remaining()) {
                        throw new AssertionError(id+" mode="+mode+" slot="+i+" expected="+e+" actual="+a+" remaining="+remaining);
                    }
                    checks++;
                }
            }
        }
        if(WeaponHudCatalog.slots("unknown",new WeaponHudCatalog.Flags(false,false,false,false))!=null)throw new AssertionError("fallback");
        System.out.println("Weapon HUD catalog PASS: "+WeaponHudCatalog.ids().size()+" IDs, "+checks+" differential assertions");
    }
}
