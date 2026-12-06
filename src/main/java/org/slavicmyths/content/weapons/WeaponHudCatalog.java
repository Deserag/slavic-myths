package org.slavicmyths.content.weapons;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slavicmyths.desert.DesertWeaponSpec;
import org.slavicmyths.marine.MarineWeaponState;
import org.slavicmyths.nethersmithing.NetherWeaponSpec;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;
import org.slavicmyths.savanna.SteppeWeaponSpec;
import org.slavicmyths.winter.WinterWeaponSpec;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.READY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.MAX_DEADLINE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.MAX_WITH_INDEPENDENT;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.FROST;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NIGHT;

/** Logical skill-display catalog. Definitions are immutable; rendering and client clocks are external. */
public final class WeaponHudCatalog {
    public record Flags(boolean staff, boolean split, boolean dual, boolean fire) {}
    private enum Mode { NONE, STAFF, SPLIT, DUAL, FIRE }
    private record Entry(Mode mode, List<WeaponHudSlot> normal, List<WeaponHudSlot> alternate) {
        List<WeaponHudSlot> slots(Flags flags) {
            boolean alternateMode = switch(mode) {
                case NONE -> false;
                case STAFF -> flags.staff();
                case SPLIT -> flags.split();
                case DUAL -> flags.dual();
                case FIRE -> flags.fire();
            };
            return alternateMode ? alternate : normal;
        }
    }
    private static final Map<String, Entry> ENTRIES = build();

    /** Null identifies the existing native-item fallback, while an empty list is an explicit no-slot definition. */
    public static List<WeaponHudSlot> slots(String id, Flags flags) {
        var entry = ENTRIES.get(id);
        return entry == null ? null : entry.slots(flags);
    }

    public static Set<String> ids() { return ENTRIES.keySet(); }

    private static void add(Map<String, Entry> result, String id, List<WeaponHudSlot> slots) {
        add(result, id, Mode.NONE, slots, slots);
    }

    private static void add(Map<String, Entry> result, String id, Mode mode,
            List<WeaponHudSlot> normal, List<WeaponHudSlot> alternate) {
        if(result.putIfAbsent(id,new Entry(mode,List.copyOf(normal),List.copyOf(alternate)))!=null) {
            throw new IllegalStateException("Duplicate weapon HUD definition: "+id);
        }
    }

    private static Map<String, Entry> build() {
        var result = new LinkedHashMap<String, Entry>();
        for(var definition:org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.values()) {
            var slots=new java.util.ArrayList<WeaponHudSlot>();
            for(int i=0;i<definition.skills.size();i++) {
                boolean nativeShot=definition==org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.BOW
                        ||definition==org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec.CROSSBOW;
                slots.add(nativeShot?slot(definition.icon(i),definition.keyLabel(i),NATIVE)
                        :slot(definition.icon(i),definition.keyLabel(i),KEY,definition.key(i)));
            }
            add(result,definition.id,slots);
        }

        for (var definition : SteppeWeaponSpec.values()) {
            var normal = steppe(definition, false);
            add(result, definition.id, definition == SteppeWeaponSpec.SKARAPEYA_BLADE ? Mode.SPLIT : Mode.NONE, normal, steppe(definition, true));
        }
        for (var definition : WinterWeaponSpec.values()) {
            add(result, definition.id, definition == WinterWeaponSpec.QUEEN ? Mode.STAFF : Mode.NONE, winter(definition, false), winter(definition, true));
        }
        add(result, "steppe_veles_staff", List.of(slot("veles_staff_forest_guardian", "R", NATIVE)));
        add(result, "scorpion_double_sting", List.of(slot("scorpion_double_strike", "R", KEY, DesertWeaponSpec.cooldownKey("scorpion_double_sting",1))));
        add(result, "stinger_dagger", List.of(slot("dagger_throw", "R", KEY, DesertWeaponSpec.cooldownKey("stinger_dagger",1))));
        add(result, "sand_sling", List.of(slot("sling_basic_shot", "L", KEY, DesertWeaponSpec.cooldownKey("sand_sling",0)),
                slot("sling_shot", "R", KEY, DesertWeaponSpec.cooldownKey("sand_sling",1))));
        add(result, "desert_glass_blade", List.of(slot("glass_dash", "R", KEY, DesertWeaponSpec.cooldownKey("desert_glass_blade",1))));
        add(result, "hala_solar_staff", List.of(slot("hala_beam", "R", INDEPENDENT, IndependentCooldownState.key("hala_solar_staff",false)),
                slot("hala_burst", "S+R", INDEPENDENT, IndependentCooldownState.key("hala_solar_staff",true))));
        add(result, "dune_mace", List.of(slot("dune_wave", "R", KEY, DesertWeaponSpec.cooldownKey("dune_mace",1)),
                slot("dune_smash", "S+R", KEY, DesertWeaponSpec.cooldownKey("dune_mace",2))));
        add(result, "mirage_bow", List.of(slot("mirage_draw", "R", NATIVE),
                slot("mirage_trishot", "S+L", KEY, DesertWeaponSpec.cooldownKey("mirage_bow",1)),
                slot("mirage_pierce", "S+R", KEY, DesertWeaponSpec.cooldownKey("mirage_bow",2))));
        add(result, "quicksand_whip", List.of(slot("whip_pull", "R", KEY, DesertWeaponSpec.cooldownKey("quicksand_whip",1)),
                slot("whip_sweep", "S+R", KEY, DesertWeaponSpec.cooldownKey("quicksand_whip",2))));
        add(result, "colony_scepter", List.of(slot("colony_summon", "R", KEY, DesertWeaponSpec.cooldownKey("colony_scepter",1)),
                slot("colony_swarm", "S+R", KEY, DesertWeaponSpec.cooldownKey("colony_scepter",2)),
                slot("colony_command", "S+L", KEY, DesertWeaponSpec.cooldownKey("colony_scepter",3))));
        add(result, "four_winds_fists", List.of(slot("winds_punch", "R", KEY, DesertWeaponSpec.cooldownKey("four_winds_fists",1)),
                slot("winds_barrage", "S+R", KEY, DesertWeaponSpec.cooldownKey("four_winds_fists",2)),
                slot("winds_crush", "S+L", KEY, DesertWeaponSpec.cooldownKey("four_winds_fists",3))));
        add(result, "lamya_weapon", List.of(slot("lamya_fire", "R", KEY, DesertWeaponSpec.cooldownKey("lamya_weapon",1)),
                slot("lamya_solar", "S+R", KEY, DesertWeaponSpec.cooldownKey("lamya_weapon",2)),
                slot("lamya_vortex", "S+L", KEY, DesertWeaponSpec.cooldownKey("lamya_weapon",3))));
        add(result, "buried_hammer", List.of(slot("hammer_slam", "R", KEY, DesertWeaponSpec.cooldownKey("buried_hammer",1)),
                slot("hammer_quicksand", "S+R", KEY, DesertWeaponSpec.cooldownKey("buried_hammer",2)),
                slot("hammer_pillars", "S+L", KEY, DesertWeaponSpec.cooldownKey("buried_hammer",3))));
        add(result, "ice_healing_staff", List.of(slot("ice_heal_self", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,false)),
                slot("ice_heal_area", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,true))));
        add(result, "fire_healing_staff", List.of(slot("fire_heal_self", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,false)),
                slot("fire_heal_area", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,true))));
        add(result, "abyss_staff", List.of(slot("abyss_staff_shot", "R", KEY, MarineWeaponState.cooldownKey("staffShot")),
                slot("abyss_staff_bubble", "S+L", KEY, MarineWeaponState.cooldownKey("bubble")),
                slot("abyss_staff_vortex", "S+R", KEY, MarineWeaponState.cooldownKey("vortex"))));
        add(result, "storm_anchor", List.of(slot("storm_anchor_cast", "R", KEY, MarineWeaponState.cooldownKey("anchor")),
                slot("storm_anchor_slam", "S+R", KEY, MarineWeaponState.cooldownKey("slam"))));
        add(result, "pharaohka_trident", List.of(slot("pharaohka_trident_throw", "R", NATIVE),
                slot("pharaohka_trident_wave", "S+R", KEY, MarineWeaponState.cooldownKey("wave"))));
        add(result, "storm_harpoon", List.of(slot("storm_harpoon_throw", "R", INDEPENDENT, IndependentCooldownState.key("storm_harpoon",false)),
                slot("storm_harpoon_tether", "S+R", MAX_WITH_INDEPENDENT, "MarineHarpoonReady", IndependentCooldownState.key("storm_harpoon",true))));
        add(result, "morozko_staff", List.of(slot("morozko_staff_bolt", "L", FROST, "BoltReady"),
                slot("morozko_staff_stream", "R", FROST, "StreamReady"),
                slot("morozko_staff_icicles", "S+L", FROST, "IcicleReady"),
                slot("morozko_staff_wave", "S+R", FROST, "WaveReady")));
        add(result, "karachun_scythe", List.of(slot("karachun_scythe_swing", "L", NIGHT, "SwingReady"),
                slot("karachun_scythe_last_breath", "S+L", NIGHT, "BreathReady"),
                slot("karachun_scythe_black_harvest", "S+R", NIGHT, "HarvestReady")));
        add(result, "morovoy_staff", Mode.FIRE, List.of(slot("morovoy_staff_shot_mor", "L", KEY, "MorStaff25_bolt"),
                slot("morovoy_staff_switch", "R", READY),
                slot("morovoy_staff_flock", "S+L", KEY, "MorStaff25_flock"),
                slot("morovoy_staff_area", "S+R", KEY, "MorStaff25_area")), List.of(slot("morovoy_staff_shot_fire", "L", KEY, "MorStaff25_bolt"),
                slot("morovoy_staff_switch", "R", READY),
                slot("morovoy_staff_flock", "S+L", KEY, "MorStaff25_flock"),
                slot("morovoy_staff_area", "S+R", KEY, "MorStaff25_area")));
        add(result, "gneteya_great_hammer", List.of(slot("gneteya_crushing_blow", "S+R", KEY, "GneteyaSkillSlamReady"),
                slot("gneteya_bone_fracture_radial", "S+L", KEY, "GneteyaSkillFractureReady"),
                slot("gneteya_sentence", "R", KEY, "GneteyaSkillSentenceReady")));
        add(result, "neveya_scythe", List.of(slot("neveya_scythe_reap", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.NEVEYA,false)),
                slot("neveya_scythe_slash", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.NEVEYA,true))));
        add(result, "lomeya_hammer", Mode.DUAL, List.of(slot("lomeya_single_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false))), List.of(slot("lomeya_dual_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false)),
                slot("lomeya_dual_fracture", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,true))));
        add(result, "lomeya_hammer_offhand", Mode.NONE, List.of(slot("lomeya_single_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false))), List.of(slot("lomeya_dual_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false)),
                slot("lomeya_dual_fracture", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,true))));
        add(result, "nine_mor_spear", List.of(slot("nine_mor_spear_spears", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.SPEAR,false)),
                slot("nine_mor_spear_sweep", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.SPEAR,true))));
        add(result, "nine_mor_axe", List.of(slot("nine_mor_axe_rift", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.AXE,false)),
                slot("nine_mor_axe_execution", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.AXE,true))));
        add(result, "ashen_greatsword", List.of(slot("ashen_greatsword_blow", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("ashen_greatsword"))));
        add(result, "volcanic_heart_flail", List.of(slot("volcanic_flail_cast", "R", NATIVE),
                slot("volcanic_heart_strike", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("volcanic_heart_flail"))));
        add(result, "navya_ostroga", List.of(slot("navya_ostroga_lunge", "R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("navya_ostroga"))));
        add(result, "shadow_throwing_knife", List.of(slot("shadow_knife_throw", "R", INDEPENDENT, IndependentCooldownState.key("shadow_throwing_knife",false)),
                slot("shadow_throwing_knife_curse", "S+R", MAX_WITH_INDEPENDENT, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("shadow_throwing_knife"), IndependentCooldownState.key("shadow_throwing_knife",true))));
        add(result, "infernal_bow", List.of(slot("native_bow_draw", "R", NATIVE),
                slot("infernal_bow_flame_arrow", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("infernal_bow"))));
        add(result, "empowered_infernal_bow", List.of(slot("native_bow_draw", "R", NATIVE),
                slot("empowered_infernal_bow_chainfire", "S+R", MAX_DEADLINE, NetherWeaponSpec.HUD_READY, NetherWeaponSpec.stackDeadlineKey("empowered_infernal_bow"))));
        add(result, "storm_staff", List.of(slot("storm_staff_thunder_pulse", "R", NATIVE)));
        add(result, "veles_staff", List.of(slot("veles_staff_forest_guardian", "R", NATIVE)));
        add(result, "likho_staff", List.of(slot("likho_staff_morok_eye", "R", NATIVE)));
        add(result, "poloz_whip", List.of(slot("poloz_whip_spikes", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.POLOZ,false)),
                slot("poloz_whip_earth_rift", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.POLOZ,true))));
        add(result, "tugarin_sword", List.of());
        add(result, "nightingale_dagger", List.of(slot("nightingale_dagger_wind_gust", "R", NATIVE)));
        add(result, "pool_spear", List.of(slot("pool_spear_underwater_dash", "R", NATIVE)));
        add(result, "mytar_shackled_sickle", List.of(slot("mytar_shackled_sickle_throw", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.MYTAR,false)),
                slot("mytar_shackled_sickle_chain_break", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.MYTAR,true))));
        add(result, "nine_mor_shield", List.of(slot("nine_mor_shield_soul_dome", "S+R", KEY, "SlavicNineMorDomeReady")));
        add(result, "three_breath_crossbow", List.of(slot("three_breath_crossbow_triple_volley", "R", READY),
                slot("three_breath_crossbow_mode_switch", "S+R", READY),
                slot("three_breath_crossbow_mode_switch", "S+L", READY)));
        add(result, "serpent_crossbow", List.of(slot("serpent_crossbow_serpent_bolt", "R", NATIVE)));
        add(result, "finist_bow", List.of(slot("finist_bow_homing_target", "R", READY),
                slot("finist_bow_manual_aim", "S+R", READY)));
        add(result, "victor_spear", List.of(slot("victor_spear_marked_followup", "L", NATIVE)));
        add(result, "thunder_axe", List.of(slot("thunder_axe_passive_lightning", "", NATIVE)));
        add(result, "thunder_spear", List.of(slot("thunder_spear_passive_discharge", "", NATIVE)));
        add(result, "zhelva_shield", List.of(slot("zhelva_shield_perfect_guard", "R", KEY, "MarineGuardReady")));
        return java.util.Collections.unmodifiableMap(result);
    }

    private static List<WeaponHudSlot> steppe(SteppeWeaponSpec definition, boolean split) {
        return definition.hudSlots().stream().map(row -> switch(row.readiness()) {
            case DEADLINE -> slot(row.icon(split), row.label(), KEY, definition.cooldownKey(row.action()));
            case VANILLA -> slot(row.icon(split), row.label(), NATIVE);
            case PASSIVE -> slot(row.icon(split), row.label(), READY);
        }).toList();
    }

    private static List<WeaponHudSlot> winter(WinterWeaponSpec definition, boolean staff) {
        return definition.hudSlots(staff).stream().map(row -> row.deadline()
                ? slot(row.icon(), row.label(), KEY, definition.cooldownKey(row.action(), staff))
                : slot(row.icon(), row.label(), READY)).toList();
    }

    private WeaponHudCatalog() {}
}
