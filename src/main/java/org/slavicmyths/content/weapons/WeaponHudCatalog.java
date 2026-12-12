package org.slavicmyths.content.weapons;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slavicmyths.content.weapons.badlands.BadlandsWeaponSpec;
import org.slavicmyths.content.weapons.badlands.BadlandsWeaponHud;
import org.slavicmyths.content.weapons.desert.DesertWeaponSpec;
import org.slavicmyths.content.weapons.desert.DesertWeaponHud;
import org.slavicmyths.content.weapons.marine.MarineWeaponSpec;
import org.slavicmyths.content.weapons.marine.MarineWeaponHud;
import org.slavicmyths.content.weapons.nether.NetherWeaponSpec;
import org.slavicmyths.content.weapons.nether.NetherWeaponHud;
import org.slavicmyths.combat.cooldowns.IndependentCooldownState;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponHud;
import org.slavicmyths.content.weapons.winter.WinterWeaponSpec;
import org.slavicmyths.content.weapons.winter.WinterWeaponHud;
import static org.slavicmyths.content.weapons.WeaponHudSlot.slot;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.READY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.NATIVE;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY;
import static org.slavicmyths.content.weapons.WeaponHudSlot.Kind.INDEPENDENT;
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
        for(var spec:org.slavicmyths.content.weapons.end.EndWeaponSpec.values())add(result,spec.id(),spec.hud());
        for(var spec:org.slavicmyths.content.weapons.academy.AcademyWeaponSpec.values())add(result,spec.id(),spec.initial.hud());
        for (var definition : BadlandsWeaponSpec.values()) {
            add(result, definition.id, BadlandsWeaponHud.slots(definition));
        }

        for (var definition : SteppeWeaponSpec.values()) {
            var normal = SteppeWeaponHud.slots(definition, false);
            add(result, definition.id, definition == SteppeWeaponSpec.SKARAPEYA_BLADE ? Mode.SPLIT : Mode.NONE, normal, SteppeWeaponHud.slots(definition, true));
        }
        for (var definition : WinterWeaponSpec.values()) {
            add(result, definition.id, definition == WinterWeaponSpec.QUEEN ? Mode.STAFF : Mode.NONE, WinterWeaponHud.slots(definition, false), WinterWeaponHud.slots(definition, true));
        }
        add(result, NativeWeaponSpec.STEPPE_VELES_STAFF.id(), List.of(
                slot("veles_staff_forest_guardian", "R", NATIVE),
                slot("veles_staff_steppe_guardians", "S+L", NATIVE)));
        for (var definition : DesertWeaponSpec.values()) {
            add(result, definition.id, DesertWeaponHud.slots(definition));
        }
        add(result, NativeWeaponSpec.ICE_HEALING_STAFF.id(), List.of(slot("ice_heal_self", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,false)),
                slot("ice_heal_area", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,true))));
        add(result, NativeWeaponSpec.FIRE_HEALING_STAFF.id(), List.of(slot("fire_heal_self", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,false)),
                slot("fire_heal_area", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,true))));
        for (var definition : List.of(MarineWeaponSpec.STAFF, MarineWeaponSpec.ANCHOR,
                MarineWeaponSpec.TRIDENT, MarineWeaponSpec.HARPOON, MarineWeaponSpec.SHIELD)) {
            add(result, definition.id, MarineWeaponHud.slots(definition));
        }
        add(result,org.slavicmyths.content.weapons.marine.MarineSupportSpec.SEVEN_SEAS.id(),List.of(
                slot("seven_seas_heal","L",INDEPENDENT,IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,false)),
                slot("seven_seas_prison","R",INDEPENDENT,IndependentCooldownState.key(IndependentCooldownState.SEVEN_SEAS_CONTROL,false)),
                slot("seven_seas_tide","S+L",INDEPENDENT,IndependentCooldownState.key(IndependentCooldownState.SEVEN_SEAS_CONTROL,true)),
                slot("seven_seas_aura","S+R",INDEPENDENT,IndependentCooldownState.key(IndependentCooldownState.HEALING_STAFF,true))));
        for(var spec:org.slavicmyths.content.weapons.marine.SeaRelicSpec.values())add(result,spec.id,org.slavicmyths.content.weapons.marine.SeaRelicAbility.hud(spec));
        add(result, NativeWeaponSpec.MOROZKO_STAFF.id(), List.of(slot("morozko_staff_bolt", "L", FROST, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.FROST_BOLT),
                slot("morozko_staff_stream", "R", FROST, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.FROST_STREAM),
                slot("morozko_staff_icicles", "S+L", FROST, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.FROST_ICICLE),
                slot("morozko_staff_wave", "S+R", FROST, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.FROST_WAVE)));
        add(result, NativeWeaponSpec.KARACHUN_SCYTHE.id(), List.of(slot("karachun_scythe_swing", "L", NIGHT, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.NIGHT_SWING),
                slot("karachun_scythe_last_breath", "S+L", NIGHT, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.NIGHT_BREATH),
                slot("karachun_scythe_black_harvest", "S+R", NIGHT, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.NIGHT_HARVEST)));
        add(result, NativeWeaponSpec.MOROVOY_STAFF.id(), Mode.FIRE, List.of(slot("morovoy_staff_shot_mor", "L", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("bolt")),
                slot("morovoy_staff_switch", "R", READY),
                slot("morovoy_staff_flock", "S+L", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("flock")),
                slot("morovoy_staff_area", "S+R", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("area"))), List.of(slot("morovoy_staff_shot_fire", "L", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("bolt")),
                slot("morovoy_staff_switch", "R", READY),
                slot("morovoy_staff_flock", "S+L", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("flock")),
                slot("morovoy_staff_area", "S+R", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.morovoy("area"))));
        add(result, NativeWeaponSpec.GNETEYA_GREAT_HAMMER.id(), List.of(slot("gneteya_crushing_blow", "S+R", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.GNETEYA_SLAM),
                slot("gneteya_bone_fracture_radial", "S+L", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.GNETEYA_FRACTURE),
                slot("gneteya_sentence", "R", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.GNETEYA_SENTENCE)));
        add(result, NativeWeaponSpec.NEVEYA_SCYTHE.id(), List.of(slot("neveya_scythe_reap", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.NEVEYA,false)),
                slot("neveya_scythe_slash", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.NEVEYA,true))));
        var lomeyaSingle = List.of(slot("lomeya_single_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false)));
        var lomeyaDual = List.of(slot("lomeya_dual_wave", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,false)),
                slot("lomeya_dual_fracture", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.LOMEYA,true)));
        add(result, NativeWeaponSpec.LOMEYA_HAMMER.id(), Mode.DUAL, lomeyaSingle, lomeyaDual);
        add(result, "lomeya_hammer_offhand", Mode.NONE, lomeyaSingle, lomeyaDual);
        add(result, NativeWeaponSpec.NINE_MOR_SPEAR.id(), List.of(slot("nine_mor_spear_spears", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.SPEAR,false)),
                slot("nine_mor_spear_sweep", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.SPEAR,true))));
        add(result, NativeWeaponSpec.NINE_MOR_AXE.id(), List.of(slot("nine_mor_axe_rift", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.AXE,false)),
                slot("nine_mor_axe_execution", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.AXE,true))));
        for (var definition : List.of(NetherWeaponSpec.GREATSWORD, NetherWeaponSpec.FLAIL,
                NetherWeaponSpec.OSTROGA, NetherWeaponSpec.KNIFE, NetherWeaponSpec.BOW,
                NetherWeaponSpec.EMPOWERED_BOW)) {
            add(result, definition.id, NetherWeaponHud.slots(definition));
        }
        add(result, NativeWeaponSpec.STORM_STAFF.id(), List.of(slot("storm_staff_thunder_pulse", "R", NATIVE)));
        add(result, NativeWeaponSpec.VELES_STAFF.id(), List.of(slot("veles_staff_forest_guardian", "R", NATIVE)));
        add(result, NativeWeaponSpec.LIKHO_STAFF.id(), List.of(slot("likho_staff_morok_eye", "R", NATIVE)));
        add(result, NativeWeaponSpec.POLOZ_WHIP.id(), List.of(slot("poloz_whip_spikes", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.POLOZ,false)),
                slot("poloz_whip_earth_rift", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.POLOZ,true))));
        add(result, NativeWeaponSpec.TUGARIN_SWORD.id(), List.of());
        add(result, NativeWeaponSpec.NIGHTINGALE_DAGGER.id(), List.of(slot("nightingale_dagger_wind_gust", "R", NATIVE)));
        add(result, NativeWeaponSpec.POOL_SPEAR.id(), List.of(slot("pool_spear_underwater_dash", "R", NATIVE)));
        add(result, NativeWeaponSpec.MYTAR_SHACKLED_SICKLE.id(), List.of(slot("mytar_shackled_sickle_throw", "R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.MYTAR,false)),
                slot("mytar_shackled_sickle_chain_break", "S+R", INDEPENDENT, IndependentCooldownState.key(IndependentCooldownState.MYTAR,true))));
        add(result, "nine_mor_shield", List.of(slot("nine_mor_shield_soul_dome", "S+R", KEY, org.slavicmyths.combat.cooldowns.WeaponCooldownKeys.NINE_MOR_DOME)));
        add(result, NativeWeaponSpec.THREE_BREATH_CROSSBOW.id(), List.of(slot("three_breath_crossbow_triple_volley", "R", READY),
                slot("three_breath_crossbow_mode_switch", "S+R", READY),
                slot("three_breath_crossbow_mode_switch", "S+L", READY)));
        add(result, NativeWeaponSpec.SERPENT_CROSSBOW.id(), List.of(slot("serpent_crossbow_serpent_bolt", "R", NATIVE)));
        add(result, NativeWeaponSpec.FINIST_BOW.id(), List.of(slot("finist_bow_homing_target", "R", READY),
                slot("finist_bow_manual_aim", "S+R", READY)));
        add(result, NativeWeaponSpec.VICTOR_SPEAR.id(), List.of(slot("victor_spear_marked_followup", "L", NATIVE)));
        add(result, NativeWeaponSpec.THUNDER_AXE.id(), List.of(slot("thunder_axe_passive_lightning", "", NATIVE)));
        add(result, NativeWeaponSpec.THUNDER_SPEAR.id(), List.of(slot("thunder_spear_passive_discharge", "", NATIVE)));
        return java.util.Collections.unmodifiableMap(result);
    }





    private WeaponHudCatalog() {}
}
