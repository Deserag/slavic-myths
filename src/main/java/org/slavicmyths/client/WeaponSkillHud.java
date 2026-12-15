package org.slavicmyths.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.slavicmyths.combat.abilities.LegendaryAbilityCatalog;
import org.slavicmyths.content.weapons.steppe.SteppeWeaponSpec;
import org.slavicmyths.content.weapons.winter.WinterWeaponSpec;

/** Uses GUI coordinates: an icon is exactly the vanilla inventory item's 16 GUI pixels. */
@EventBusSubscriber(modid="slavicmyths", value=Dist.CLIENT)
public final class WeaponSkillHud {
    private static final long VANILLA=Long.MIN_VALUE;
    private record Skill(String icon, String key, long remaining) {}
    // Approved 2026-11-23 marine-skill art; transparent 32px PNGs rendered at 16 GUI pixels.
    private static final Map<String, ResourceLocation> MARINE_ICONS = Map.of(
        "abyss_staff_shot", skillTexture("abyss_staff_shot"),
        "abyss_staff_bubble", skillTexture("abyss_staff_bubble"),
        "abyss_staff_vortex", skillTexture("abyss_staff_vortex"),
        "storm_anchor_slam", skillTexture("storm_anchor_slam"),
        "pharaohka_trident_wave", skillTexture("pharaohka_trident_wave"),
        "storm_harpoon_tether", skillTexture("storm_harpoon_tether"),
        "seven_seas_heal", skillTexture("seven_seas_heal"),
        "seven_seas_prison", skillTexture("seven_seas_prison"),
        "seven_seas_tide", skillTexture("seven_seas_tide"),
        "seven_seas_aura", skillTexture("seven_seas_aura")
    );
    // Approved group 2 art: four Morozko, two Karachun, two Neveya abilities.
    private static final Map<String, ResourceLocation> GROUP_TWO_ICONS = Map.of(
        "morozko_staff_bolt", skillTexture("morozko_staff_bolt"),
        "morozko_staff_stream", skillTexture("morozko_staff_stream"),
        "morozko_staff_icicles", skillTexture("morozko_staff_icicles"),
        "morozko_staff_wave", skillTexture("morozko_staff_wave"),
        "karachun_scythe_last_breath", skillTexture("karachun_scythe_last_breath"),
        "karachun_scythe_black_harvest", skillTexture("karachun_scythe_black_harvest"),
        "neveya_scythe_reap", skillTexture("neveya_scythe_reap"),
        "neveya_scythe_slash", skillTexture("neveya_scythe_slash")
    );
    // Group 3: approved art for Morovoy Staff, Nine Mor Spear and Nine Mor Axe.
    private static final Map<String, ResourceLocation> GROUP_THREE_ICONS = Map.of(
        "morovoy_staff_shot_mor", skillTexture("morovoy_staff_shot_mor"),
        "morovoy_staff_shot_fire", skillTexture("morovoy_staff_shot_fire"),
        "morovoy_staff_switch", skillTexture("morovoy_staff_switch"),
        "morovoy_staff_flock", skillTexture("morovoy_staff_flock"),
        "morovoy_staff_area", skillTexture("morovoy_staff_area"),
        "nine_mor_spear_spears", skillTexture("nine_mor_spear_spears"),
        "nine_mor_spear_sweep", skillTexture("nine_mor_spear_sweep"),
        "nine_mor_axe_rift", skillTexture("nine_mor_axe_rift"),
        "nine_mor_axe_execution", skillTexture("nine_mor_axe_execution")
    );
    // Group 4: heavy weapons. Two Gneteya resources are staged until abilities exist.
    private static final Map<String, ResourceLocation> GROUP_FOUR_ICONS = Map.of(
        "gneteya_crushing_blow", skillTexture("gneteya_crushing_blow"),
        "gneteya_bone_fracture_radial", skillTexture("gneteya_bone_fracture_radial"),
        "gneteya_sentence", skillTexture("gneteya_sentence"),
        "lomeya_single_wave", skillTexture("lomeya_single_wave"),
        "lomeya_dual_wave", skillTexture("lomeya_dual_wave"),
        "lomeya_dual_fracture", skillTexture("lomeya_dual_fracture"),
        "ashen_greatsword_blow", skillTexture("ashen_greatsword_blow"),
        "volcanic_heart_strike", skillTexture("volcanic_heart_strike")
    );
    // Native 32x32 sprites for groups 5-8, target modes and passive equipment cues.
    private static final Map<String, ResourceLocation> REMAINING_ICONS = Map.ofEntries(
        Map.entry("karachun_scythe_swing", skillTexture("karachun_scythe_swing")),
        Map.entry("sling_basic_shot", skillTexture("sling_basic_shot")),
        Map.entry("critical_strike", skillTexture("critical_strike")),
        Map.entry("split_blade_mode", skillTexture("split_blade_mode")),
        Map.entry("serpent_blade_wave", skillTexture("serpent_blade_wave")),
        Map.entry("skarapeya_needle_shot", skillTexture("skarapeya_needle_shot")),
        Map.entry("shadow_knife_throw", skillTexture("shadow_knife_throw")),
        Map.entry("volcanic_flail_cast", skillTexture("volcanic_flail_cast")),
        Map.entry("navya_ostroga_lunge", skillTexture("navya_ostroga_lunge")),
        Map.entry("shadow_throwing_knife_curse", skillTexture("shadow_throwing_knife_curse")),
        Map.entry("infernal_bow_flame_arrow", skillTexture("infernal_bow_flame_arrow")),
        Map.entry("empowered_infernal_bow_chainfire", skillTexture("empowered_infernal_bow_chainfire")),
        Map.entry("storm_staff_thunder_pulse", skillTexture("storm_staff_thunder_pulse")),
        Map.entry("veles_staff_forest_guardian", skillTexture("veles_staff_forest_guardian")),
        Map.entry("veles_staff_steppe_guardians", skillTexture("veles_staff_steppe_guardians")),
        Map.entry("likho_staff_morok_eye", skillTexture("likho_staff_morok_eye")),
        Map.entry("poloz_whip_spikes", skillTexture("poloz_whip_spikes")),
        Map.entry("poloz_whip_earth_rift", skillTexture("poloz_whip_earth_rift")),
        Map.entry("trophy_kalin_sabre_sweeping_strike", skillTexture("trophy_kalin_sabre_sweeping_strike")),
        Map.entry("kalin_summoned_blades", skillTexture("kalin_summoned_blades")),
        Map.entry("kalin_thrust", skillTexture("kalin_thrust")),
        Map.entry("lomeya_cross_strike", skillTexture("lomeya_cross_strike")),
        Map.entry("neveya_mark_rupture", skillTexture("neveya_mark_rupture")),
        Map.entry("nine_mor_spear_pierce", skillTexture("nine_mor_spear_pierce")),
        Map.entry("nine_mor_axe_bone_guard", skillTexture("nine_mor_axe_bone_guard")),
        Map.entry("poloz_serpent_grasp", skillTexture("poloz_serpent_grasp")),
        Map.entry("karachun_shadow_step", skillTexture("karachun_shadow_step")),
        Map.entry("pharaohka_water_lance", skillTexture("pharaohka_water_lance")),
        Map.entry("storm_anchor_brace", skillTexture("storm_anchor_brace")),
        Map.entry("storm_harpoon_pierce", skillTexture("storm_harpoon_pierce")),
        Map.entry("ashen_ash_arc", skillTexture("ashen_ash_arc")),
        Map.entry("ashen_coal_cut", skillTexture("ashen_coal_cut")),
        Map.entry("tugarin_cross_slash", skillTexture("tugarin_cross_slash")),
        Map.entry("tugarin_serpent_thrust", skillTexture("tugarin_serpent_thrust")),
        Map.entry("polkan_axe_command", skillTexture("polkan_axe_command")),
        Map.entry("pharaohka_trident_throw", skillTexture("pharaohka_trident_throw")),
        Map.entry("storm_anchor_cast", skillTexture("storm_anchor_cast")),
        Map.entry("storm_harpoon_throw", skillTexture("storm_harpoon_throw")),
        Map.entry("nightingale_dagger_wind_gust", skillTexture("nightingale_dagger_wind_gust")),
        Map.entry("pool_spear_underwater_dash", skillTexture("pool_spear_underwater_dash")),
        Map.entry("mytar_shackled_sickle_throw", skillTexture("mytar_shackled_sickle_throw")),
        Map.entry("mytar_shackled_sickle_chain_break", skillTexture("mytar_shackled_sickle_chain_break")),
        Map.entry("nine_mor_shield_soul_dome", skillTexture("nine_mor_shield_soul_dome")),
        Map.entry("three_breath_crossbow_triple_volley", skillTexture("three_breath_crossbow_triple_volley")),
        Map.entry("three_breath_crossbow_mode_switch", skillTexture("three_breath_crossbow_mode_switch")),
        Map.entry("finist_bow_homing_target", skillTexture("finist_bow_homing_target")),
        Map.entry("finist_bow_manual_aim", skillTexture("finist_bow_manual_aim")),
        Map.entry("victor_spear_marked_followup", skillTexture("victor_spear_marked_followup")),
        Map.entry("thunder_axe_passive_lightning", skillTexture("thunder_axe_passive_lightning")),
        Map.entry("thunder_spear_passive_discharge", skillTexture("thunder_spear_passive_discharge")),
        Map.entry("zhelva_shield_perfect_guard", skillTexture("zhelva_shield_perfect_guard")),
        Map.entry("serpent_crossbow_serpent_bolt", skillTexture("serpent_crossbow_serpent_bolt")),
        Map.entry("empowered_infernal_bow_ash_shot", skillTexture("empowered_infernal_bow_ash_shot")),
        Map.entry("infernal_bow_ember_shot", skillTexture("infernal_bow_ember_shot")),
        Map.entry("navya_ostroga_grave_seal", skillTexture("navya_ostroga_grave_seal")),
        Map.entry("navya_ostroga_spectral_sweep", skillTexture("navya_ostroga_spectral_sweep")),
        Map.entry("shadow_knife_veil", skillTexture("shadow_knife_veil")),
        Map.entry("volcanic_heart_lash", skillTexture("volcanic_heart_lash"))
    );
    private static ResourceLocation skillTexture(String name) {
        return ResourceLocation.fromNamespaceAndPath("slavicmyths", "textures/gui/weapon_skills/" + name + ".png");
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.screen!=null||mc.options.hideGui
                ||mc.player.isSpectator()||mc.getCameraEntity()!=mc.player)return;
        var stack=mc.player.getMainHandItem();
        // The offhand shield keeps its own passive cooldown even if the main hand
        // is empty, vanilla, or has a different custom skill bar.
        var offhand=mc.player.getOffhandItem();
        if(offhand.is(org.slavicmyths.content.weapons.marine.ZhelvaShield.ITEM.get())
                && !stack.is(org.slavicmyths.content.weapons.marine.ZhelvaShield.ITEM.get())){
            var shieldTag=offhand.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            var g=event.getGuiGraphics();
            int x=6,y=g.guiHeight()-70;
            drawSlot(g,mc,new Skill("zhelva_shield_perfect_guard","",
                    shieldTag.getLong("MarineGuardReady")-mc.level.getGameTime()),offhand,x,y,0);
        }
        var academy=org.slavicmyths.content.weapons.academy.AcademyRewards.active(mc.player);
        if(academy!=null){
            if(stack.isEmpty())stack=mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            var data=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();long clock=mc.level.getGameTime();var g=event.getGuiGraphics();int x=6,y=g.guiHeight()-44;
            for(var skill:academy.hud()){drawSlot(g,mc,new Skill(skill.icon(),skill.label(),skill.cooldown().remaining(data::getLong,clock,FrostClient::skillRemaining,NightClient::skillRemaining)),stack,x,y,0);x+=22;}
            if(org.slavicmyths.content.weapons.academy.AcademyRewardMode.RING_MODES.contains(academy))drawSlot(g,mc,new Skill("academy/ring_switch",AcademyRewardKeys.SWITCH.getTranslatedKeyMessage().getString(),data.getLong("AcademyRingSwitch")-clock),stack,x,y,0);
            return;
        }
        var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!id.getNamespace().equals("slavicmyths"))return;
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        long now=mc.level.getGameTime();
        List<Skill> skills=new ArrayList<>();
        var steppe = SteppeWeaponSpec.byId(id.getPath());
        var winter = WinterWeaponSpec.byId(id.getPath());
        var flags = new org.slavicmyths.content.weapons.WeaponHudCatalog.Flags(
                winter == WinterWeaponSpec.QUEEN && org.slavicmyths.content.weapons.winter.WinterLegendItem.staffMode(stack,tag),
                steppe == SteppeWeaponSpec.SKARAPEYA_BLADE && org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(stack,tag),
                id.getPath().equals("lomeya_hammer") && stack.is(org.slavicmyths.sisters.SistersContent.LOMEYA_HAMMER.get())
                        && mc.player.getOffhandItem().isEmpty(),
                tag.getInt("MorovoyStaffMode") == 1);
        var definitions = org.slavicmyths.content.weapons.WeaponHudCatalog.slots(id.getPath(), flags);
        if (definitions != null) {
            java.util.function.ToLongFunction<String> saved = tag::getLong;
            for (var definition : definitions) {
                long remaining = definition.cooldown().remaining(saved, now,
                        FrostClient::skillRemaining, NightClient::skillRemaining);
                skills.add(new Skill(definition.icon(), definition.label(), remaining));
            }
        }
        if (definitions == null) {
            if(!WeaponTooltips.isWeapon(id.getPath()))return;
            boolean chargedWeapon=stack.getItem() instanceof org.slavicmyths.combat.FlailItem
                    ||stack.getItem() instanceof org.slavicmyths.combat.ThrowingWeaponItem;
            if(!chargedWeapon&&!mc.player.getCooldowns().isOnCooldown(stack.getItem()))return;
            skills.add(new Skill("native_item_action","",VANILLA));
        }
        if (!stack.isEmpty()) {
            for (var extra : LegendaryAbilityCatalog.forWeapon(id.getNamespace(), id.getPath())) {
                if (extra == LegendaryAbilityCatalog.Skill.LOMEYA && !mc.player.getOffhandItem().isEmpty()) continue;
                skills.add(new Skill(extra.icon, extra.label(), extra.remaining(tag.getLong(extra.key()), now)));
            }
        }
        // Keep all action slots in input order; passive indicators follow active abilities.
        skills.sort(java.util.Comparator.comparingInt(skill -> switch(skill.key()) {
            case "L" -> 0; case "R" -> 1; case "S+L" -> 2; case "S+R" -> 3; default -> 4;
        }));
        var g=event.getGuiGraphics();
        // Keep the panel against the left edge, above the hotbar/offhand even on narrow GUI sizes.
        int x=6,y=g.guiHeight()-44;
        for(var skill:skills){
            float shared=skill.remaining==VANILLA?mc.player.getCooldowns().getCooldownPercent(stack.getItem(),0):0;
            drawSlot(g,mc,skill,stack,x,y,shared);
            if(id.getPath().equals("storm_harpoon"))for(int i=0;i<4;i++)
                g.fill(x+i*4,y+16,x+i*4+3,y+18,i<tag.getInt("MarineHarpoonHits")?0xFF89E1F2:0xFF454955);
            x+=22;
        }
    }
    private static void drawSlot(GuiGraphics g,Minecraft mc,Skill skill,net.minecraft.world.item.ItemStack stack,int x,int y,float shared){
        g.fill(x-1,y-1,x+17,y+17,0xC0181B25);
        if(skill.icon.equals("native_bow_draw")||skill.icon.equals("native_item_action"))g.renderItem(stack,x,y);
        else icon(g,skill.icon,x,y);
        if(shared>0)g.fill(x,y+16-(int)Math.ceil(16*shared),x+16,y+16,0xB0000000);
        if(skill.remaining>0){
            g.fill(x,y,x+16,y+16,0xA0000000);
            String seconds=Long.toString((skill.remaining+19)/20);
            g.drawCenteredString(mc.font,seconds,x+8,y+4,0xFFFFFF);
        }
        if(!skill.key.isEmpty())g.drawCenteredString(mc.font,skill.key,x+8,y-9,0xFFE4F7FF);
    }
    private static final java.util.List<String> WINTER_ICONS=java.util.List.of("winter_captain_throw","winter_captain_crush","winter_captain_vortex","winter_hammer_wave","winter_hammer_crush","winter_silence_wave","winter_silence_seven","winter_silence_execution","winter_blades_throw","winter_blades_behind","winter_claw_dash","winter_claw_flurry","winter_sword_wave","winter_axe_crush","winter_mace_slam","winter_halberd_sweep","winter_halberd_projectile","winter_scythe_harvest","winter_bow_draw","winter_bow_ice","winter_bow_volley","winter_crossbow_load","winter_crossbow_ice","winter_crossbow_shot","winter_queen_switch","winter_queen_dash","winter_queen_sweep","winter_queen_bolt","winter_queen_spikes","winter_queen_golem");
    private static final java.util.List<String> DESERT_ICONS=java.util.List.of("scorpion_double_strike","dagger_throw","sling_shot","glass_dash","hala_beam","hala_burst","dune_wave","dune_smash","mirage_trishot","mirage_pierce","whip_pull","whip_sweep","colony_summon","colony_swarm","colony_command","winds_punch","winds_barrage","winds_crush","lamya_fire","lamya_solar","lamya_vortex","hammer_slam","hammer_quicksand","hammer_pillars","ice_heal_self","ice_heal_area","fire_heal_self","fire_heal_area","mirage_draw");
    private static final java.util.List<String> SEA_RELIC_ICONS=java.util.List.of("sea_relic_parry","sea_relic_boarding","sea_relic_last_order","sea_relic_chain","sea_relic_chain_sweep","sea_relic_grapple","sea_relic_harpoon_throw","sea_relic_harpoon_volley","sea_relic_harpoon_vortex","sea_relic_soul_shot","sea_relic_soul_volley","sea_relic_soul_step","sea_relic_lament","sea_relic_cross_cut","sea_relic_spectral_dash","sea_relic_dead_sea_oath","sea_relic_tentacle_grab","sea_relic_tentacle_eruption","sea_relic_abyss_heart","sea_relic_mor_bolt","sea_relic_abyss_beam","sea_relic_mor_summon","sea_relic_mor_storm","sea_relic_floor_wave","sea_relic_depth_execution","sea_relic_abyss_uprising");
    private static final java.util.List<String> END_ICONS=java.util.List.of("end_kladenets_skill_1","end_kladenets_skill_2","end_kladenets_skill_3","end_watcher_lantern_skill_0","end_watcher_lantern_skill_1","end_watcher_lantern_skill_2","end_watcher_lantern_skill_3","end_dream_grimoire_skill_0","end_dream_grimoire_skill_1","end_dream_grimoire_skill_2","end_dream_grimoire_skill_3","end_primordial_bone_skill_1","end_primordial_bone_skill_2","end_primordial_bone_skill_3","end_whale_resonator_skill_0","end_whale_resonator_skill_1","end_whale_resonator_skill_2","end_whale_resonator_skill_3","end_world_eye_skill_0","end_world_eye_skill_1","end_world_eye_skill_2","end_world_eye_skill_3","end_oblivion_chain_skill_1","end_oblivion_chain_skill_2","end_oblivion_chain_skill_3","end_living_star_chalice_skill_0","end_living_star_chalice_skill_1","end_living_star_chalice_skill_2","end_living_star_chalice_skill_3","end_sphere_choir_skill_0","end_sphere_choir_skill_1","end_sphere_choir_skill_2","end_sphere_choir_skill_3","end_rift_rings_skill_0","end_rift_rings_skill_1","end_rift_rings_skill_2","end_rift_rings_skill_3","end_void_gauntlet_skill_1","end_void_gauntlet_skill_2","end_void_gauntlet_skill_3","end_heaven_wing_skill_1","end_heaven_wing_skill_2","end_heaven_wing_skill_3");
    private static final java.util.List<String> ACADEMY_ICONS=java.util.List.of("alchemy_acid","alchemy_cloud","alchemy_flask","alchemy_mix","archive_books","archive_cage","archive_pages","archive_quill","armor_creator_breath","armor_creator_orb","armor_creator_summon","armor_creator_swarm","armor_devourer_claws","armor_devourer_infection","armor_devourer_maw","armor_devourer_tentacles","armor_switch","dream_lullaby","dream_mirror","dream_moon_bolt","dream_nightmare","mentor_counter","mentor_fist","mentor_rage","mentor_shock","reality_elements","reality_rift","reality_rune_bolt","reality_rune_ring","ring_axe_axe","ring_axe_axe_break","ring_axe_axe_spin","ring_axe_axe_throw","ring_dagger_backstab","ring_dagger_dagger_combo","ring_dagger_dagger_throw","ring_dagger_daggers","ring_hammer_hammer","ring_hammer_hammer_crush","ring_hammer_hammer_lift","ring_hammer_hammer_wave","ring_spear_spear","ring_spear_spear_rush","ring_spear_spear_throw","ring_spear_spear_thrust","ring_staff_staff","ring_staff_staff_beam","ring_staff_staff_rift","ring_staff_staff_trap","ring_sword_parry","ring_sword_sword","ring_sword_sword_sweep","ring_sword_sword_wave");
    private static final Map<String,String> BADLANDS_SHARED_ICONS = Map.of(
        "badlands_sword_0", "winter_sword_wave",
        "badlands_axe_0", "winter_axe_crush",
        "badlands_spear_0", "storm_harpoon_throw",
        "badlands_berdysh_0", "winter_halberd_sweep",
        "badlands_mace_0", "winter_mace_slam",
        "badlands_scythe_0", "winter_scythe_harvest",
        "badlands_bow_0", "winter_bow_draw",
        "badlands_crossbow_0", "winter_crossbow_load"
    );
    private static final Map<String, ResourceLocation> STEPPE_APPROVED_ICONS = Map.ofEntries(
        Map.entry("hyena_knuckles_bleeding_flurry", skillTexture("hyena_knuckles_bleeding_flurry")),
        Map.entry("hyena_knuckles_predator_strike", skillTexture("hyena_knuckles_predator_strike")),
        Map.entry("jackal_daggers_dash", skillTexture("jackal_daggers_dash")),
        Map.entry("jackal_daggers_flurry", skillTexture("jackal_daggers_flurry")),
        Map.entry("skarapeya_blade_dual_throw", skillTexture("skarapeya_blade_dual_throw")),
        Map.entry("skarapeya_blade_flurry", skillTexture("skarapeya_blade_flurry")),
        Map.entry("skarapeya_blade_sweep", skillTexture("skarapeya_blade_sweep")),
        Map.entry("skarapeya_gusli_melody", skillTexture("skarapeya_gusli_melody")),
        Map.entry("skarapeya_gusli_poison_mode", skillTexture("skarapeya_gusli_poison_mode")),
        Map.entry("skarapeya_gusli_venom_zone", skillTexture("skarapeya_gusli_venom_zone")),
        Map.entry("skarapeya_gusli_wave", skillTexture("skarapeya_gusli_wave")),
        Map.entry("skarapeya_needle_triple_shot", skillTexture("skarapeya_needle_triple_shot")),
        Map.entry("skarapeya_needle_venom_thread", skillTexture("skarapeya_needle_venom_thread")),
        Map.entry("skarapeya_whip_strike", skillTexture("skarapeya_whip_strike")),
        Map.entry("skarapeya_whip_sweep", skillTexture("skarapeya_whip_sweep")),
        Map.entry("polkan_spear_return", skillTexture("polkan_spear_return")),
        Map.entry("polkan_spear_sweep", skillTexture("polkan_spear_sweep")),
        Map.entry("polkan_spear_triple_throw", skillTexture("polkan_spear_triple_throw")),
        Map.entry("polkan_bow_triple_volley", skillTexture("polkan_bow_triple_volley")),
        Map.entry("polkan_bow_runic_arrow", skillTexture("polkan_bow_runic_arrow")),
        Map.entry("polkan_axe_prince_dash", skillTexture("polkan_axe_prince_dash")),
        Map.entry("polkan_axe_sweep", skillTexture("polkan_axe_sweep")),
        Map.entry("div_claws_dash", skillTexture("div_claws_dash")),
        Map.entry("div_claws_flurry", skillTexture("div_claws_flurry")),
        Map.entry("div_claws_dive", skillTexture("div_claws_dive")),
        Map.entry("div_staff_cursed_mark", skillTexture("div_staff_cursed_mark")),
        Map.entry("div_staff_curse_fan", skillTexture("div_staff_curse_fan")),
        Map.entry("div_staff_mark_burst", skillTexture("div_staff_mark_burst")),
        Map.entry("div_bow_feather_fan", skillTexture("div_bow_feather_fan")),
        Map.entry("div_bow_piercing_feather", skillTexture("div_bow_piercing_feather"))
    );
    private static final Map<String,ResourceLocation> END_APPROVED_ICONS = Map.ofEntries(
        Map.entry("end_kladenets_skill_1", skillTexture("end_kladenets_skill_1")),
        Map.entry("end_kladenets_skill_2", skillTexture("end_kladenets_skill_2")),
        Map.entry("end_kladenets_skill_3", skillTexture("end_kladenets_skill_3")),
        Map.entry("end_watcher_lantern_skill_0", skillTexture("end_watcher_lantern_skill_0")),
        Map.entry("end_watcher_lantern_skill_1", skillTexture("end_watcher_lantern_skill_1")),
        Map.entry("end_watcher_lantern_skill_2", skillTexture("end_watcher_lantern_skill_2")),
        Map.entry("end_watcher_lantern_skill_3", skillTexture("end_watcher_lantern_skill_3")),
        Map.entry("end_dream_grimoire_skill_0", skillTexture("end_dream_grimoire_skill_0")),
        Map.entry("end_dream_grimoire_skill_1", skillTexture("end_dream_grimoire_skill_1")),
        Map.entry("end_dream_grimoire_skill_2", skillTexture("end_dream_grimoire_skill_2")),
        Map.entry("end_dream_grimoire_skill_3", skillTexture("end_dream_grimoire_skill_3")),
        Map.entry("end_primordial_bone_skill_1", skillTexture("end_primordial_bone_skill_1")),
        Map.entry("end_primordial_bone_skill_2", skillTexture("end_primordial_bone_skill_2")),
        Map.entry("end_primordial_bone_skill_3", skillTexture("end_primordial_bone_skill_3")),
        Map.entry("end_whale_resonator_skill_0", skillTexture("end_whale_resonator_skill_0")),
        Map.entry("end_whale_resonator_skill_1", skillTexture("end_whale_resonator_skill_1")),
        Map.entry("end_whale_resonator_skill_2", skillTexture("end_whale_resonator_skill_2")),
        Map.entry("end_whale_resonator_skill_3", skillTexture("end_whale_resonator_skill_3")),
        Map.entry("end_world_eye_skill_0", skillTexture("end_world_eye_skill_0")),
        Map.entry("end_world_eye_skill_1", skillTexture("end_world_eye_skill_1")),
        Map.entry("end_world_eye_skill_2", skillTexture("end_world_eye_skill_2")),
        Map.entry("end_world_eye_skill_3", skillTexture("end_world_eye_skill_3")),
        Map.entry("end_oblivion_chain_skill_1", skillTexture("end_oblivion_chain_skill_1")),
        Map.entry("end_oblivion_chain_skill_2", skillTexture("end_oblivion_chain_skill_2")),
        Map.entry("end_oblivion_chain_skill_3", skillTexture("end_oblivion_chain_skill_3")),
        Map.entry("end_living_star_chalice_skill_0", skillTexture("end_living_star_chalice_skill_0")),
        Map.entry("end_living_star_chalice_skill_1", skillTexture("end_living_star_chalice_skill_1")),
        Map.entry("end_living_star_chalice_skill_2", skillTexture("end_living_star_chalice_skill_2")),
        Map.entry("end_living_star_chalice_skill_3", skillTexture("end_living_star_chalice_skill_3")),
        Map.entry("end_sphere_choir_skill_0", skillTexture("end_sphere_choir_skill_0")),
        Map.entry("end_sphere_choir_skill_1", skillTexture("end_sphere_choir_skill_1")),
        Map.entry("end_sphere_choir_skill_2", skillTexture("end_sphere_choir_skill_2")),
        Map.entry("end_sphere_choir_skill_3", skillTexture("end_sphere_choir_skill_3")),
        Map.entry("end_rift_rings_skill_0", skillTexture("end_rift_rings_skill_0")),
        Map.entry("end_rift_rings_skill_1", skillTexture("end_rift_rings_skill_1")),
        Map.entry("end_rift_rings_skill_2", skillTexture("end_rift_rings_skill_2")),
        Map.entry("end_rift_rings_skill_3", skillTexture("end_rift_rings_skill_3")),
        Map.entry("end_void_gauntlet_skill_1", skillTexture("end_void_gauntlet_skill_1")),
        Map.entry("end_void_gauntlet_skill_2", skillTexture("end_void_gauntlet_skill_2")),
        Map.entry("end_void_gauntlet_skill_3", skillTexture("end_void_gauntlet_skill_3")),
        Map.entry("end_heaven_wing_skill_1", skillTexture("end_heaven_wing_skill_1")),
        Map.entry("end_heaven_wing_skill_2", skillTexture("end_heaven_wing_skill_2")),
        Map.entry("end_heaven_wing_skill_3", skillTexture("end_heaven_wing_skill_3"))
    );
    private static final Map<String,ResourceLocation> ACADEMY_APPROVED_ICONS = Map.ofEntries(
        Map.entry("academy/dream_moon_bolt", skillTexture("academy_dream_moon_bolt")),
        Map.entry("academy/dream_mirror", skillTexture("academy_dream_mirror")),
        Map.entry("academy/dream_lullaby", skillTexture("academy_dream_lullaby")),
        Map.entry("academy/dream_nightmare", skillTexture("academy_dream_nightmare")),
        Map.entry("academy/reality_rune_bolt", skillTexture("academy_reality_rune_bolt")),
        Map.entry("academy/reality_rune_ring", skillTexture("academy_reality_rune_ring")),
        Map.entry("academy/reality_elements", skillTexture("academy_reality_elements")),
        Map.entry("academy/reality_rift", skillTexture("academy_reality_rift")),
        Map.entry("academy/alchemy_flask", skillTexture("academy_alchemy_flask")),
        Map.entry("academy/alchemy_cloud", skillTexture("academy_alchemy_cloud")),
        Map.entry("academy/alchemy_acid", skillTexture("academy_alchemy_acid")),
        Map.entry("academy/alchemy_mix", skillTexture("academy_alchemy_mix")),
        Map.entry("academy/archive_books", skillTexture("academy_archive_books")),
        Map.entry("academy/archive_cage", skillTexture("academy_archive_cage")),
        Map.entry("academy/archive_pages", skillTexture("academy_archive_pages")),
        Map.entry("academy/archive_quill", skillTexture("academy_archive_quill")),
        Map.entry("academy/mentor_counter", skillTexture("academy_mentor_counter")),
        Map.entry("academy/mentor_fist", skillTexture("academy_mentor_fist")),
        Map.entry("academy/mentor_rage", skillTexture("academy_mentor_rage")),
        Map.entry("academy/mentor_shock", skillTexture("academy_mentor_shock")),
        Map.entry("academy/ring_axe_axe", skillTexture("academy_ring_axe_axe")),
        Map.entry("academy/ring_axe_axe_break", skillTexture("academy_ring_axe_axe_break")),
        Map.entry("academy/ring_axe_axe_spin", skillTexture("academy_ring_axe_axe_spin")),
        Map.entry("academy/ring_axe_axe_throw", skillTexture("academy_ring_axe_axe_throw")),
        Map.entry("academy/ring_dagger_backstab", skillTexture("academy_ring_dagger_backstab")),
        Map.entry("academy/ring_dagger_dagger_combo", skillTexture("academy_ring_dagger_dagger_combo")),
        Map.entry("academy/ring_dagger_dagger_throw", skillTexture("academy_ring_dagger_dagger_throw")),
        Map.entry("academy/ring_dagger_daggers", skillTexture("academy_ring_dagger_daggers")),
        Map.entry("academy/ring_hammer_hammer", skillTexture("academy_ring_hammer_hammer")),
        Map.entry("academy/ring_hammer_hammer_crush", skillTexture("academy_ring_hammer_hammer_crush")),
        Map.entry("academy/ring_hammer_hammer_lift", skillTexture("academy_ring_hammer_hammer_lift")),
        Map.entry("academy/ring_hammer_hammer_wave", skillTexture("academy_ring_hammer_hammer_wave")),
        Map.entry("academy/ring_spear_spear", skillTexture("academy_ring_spear_spear")),
        Map.entry("academy/ring_spear_spear_rush", skillTexture("academy_ring_spear_spear_rush")),
        Map.entry("academy/ring_spear_spear_throw", skillTexture("academy_ring_spear_spear_throw")),
        Map.entry("academy/ring_spear_spear_thrust", skillTexture("academy_ring_spear_spear_thrust")),
        Map.entry("academy/ring_staff_staff", skillTexture("academy_ring_staff_staff")),
        Map.entry("academy/ring_staff_staff_beam", skillTexture("academy_ring_staff_staff_beam")),
        Map.entry("academy/ring_staff_staff_rift", skillTexture("academy_ring_staff_staff_rift")),
        Map.entry("academy/ring_staff_staff_trap", skillTexture("academy_ring_staff_staff_trap")),
        Map.entry("academy/ring_switch", skillTexture("academy_ring_switch")),
        Map.entry("academy/ring_sword_parry", skillTexture("academy_ring_sword_parry")),
        Map.entry("academy/ring_sword_sword", skillTexture("academy_ring_sword_sword")),
        Map.entry("academy/ring_sword_sword_sweep", skillTexture("academy_ring_sword_sword_sweep")),
        Map.entry("academy/ring_sword_sword_wave", skillTexture("academy_ring_sword_sword_wave"))
    );
    private static final Map<String,ResourceLocation> WINTER_REVIEWED_ICONS = Map.ofEntries(
        Map.entry("winter_blades_behind", skillTexture("winter_blades_behind")),
        Map.entry("winter_bow_volley", skillTexture("winter_bow_volley")),
        Map.entry("winter_claw_dash", skillTexture("winter_claw_dash")),
        Map.entry("winter_queen_bolt", skillTexture("winter_queen_bolt")),
        Map.entry("winter_queen_dash", skillTexture("winter_queen_dash")),
        Map.entry("winter_queen_sweep", skillTexture("winter_queen_sweep")),
        Map.entry("winter_queen_switch", skillTexture("winter_queen_switch"))
    );
    private static void icon(GuiGraphics g,String kind,int x,int y){
        kind=BADLANDS_SHARED_ICONS.getOrDefault(kind,kind);
        ResourceLocation steppe = STEPPE_APPROVED_ICONS.get(kind);
        if(steppe != null){g.blit(steppe,x,y,16,16,0.0F,0.0F,32,32,32,32);return;}
        ResourceLocation approvedAcademy = ACADEMY_APPROVED_ICONS.get(kind);
        if(approvedAcademy != null){g.blit(approvedAcademy,x,y,16,16,0.0F,0.0F,32,32,32,32);return;}
        if(kind.startsWith("academy/")){int index=ACADEMY_ICONS.indexOf(kind.substring(8));if(index>=0){g.blit(skillTexture("academy_atlas"),x,y,16,16,(float)(index%8*32),(float)(index/8*32),32,32,256,224);return;}}
        ResourceLocation approvedEnd = END_APPROVED_ICONS.get(kind);
        if(approvedEnd != null){g.blit(approvedEnd,x,y,16,16,0.0F,0.0F,32,32,32,32);return;}
        int end=END_ICONS.indexOf(kind);
        if(end>=0){g.blit(skillTexture("end_relic_atlas"),x,y,(float)(end%8*16),(float)(end/8*16),16,16,128,128);return;}
        int sea=SEA_RELIC_ICONS.indexOf(kind);
        if(sea>=0){g.blit(skillTexture("sea_relic_atlas"),x,y,16,16,(float)(sea%8*32),(float)(sea/8*32),32,32,256,128);return;}
        if(kind.startsWith("badlands_")){g.blit(skillTexture(kind),x,y,16,16,0.0F,0.0F,32,32,32,32);return;}
        int desert=DESERT_ICONS.indexOf(kind);
        if(desert>=0){g.blit(skillTexture("desert_atlas"),x,y,(float)(desert%8*16),(float)(desert/8*16),16,16,128,64);return;}
        ResourceLocation reviewedWinter = WINTER_REVIEWED_ICONS.get(kind);
        if(reviewedWinter != null){g.blit(reviewedWinter,x,y,16,16,0.0F,0.0F,32,32,32,32);return;}
        int winter=WINTER_ICONS.indexOf(kind);
        if(winter>=0){
            g.blit(skillTexture("winter_atlas"),x,y,(float)(winter%8*16),(float)(winter/8*16),16,16,128,64);
            return;
        }
        ResourceLocation texture = MARINE_ICONS.get(kind);
        if (texture == null) texture = GROUP_TWO_ICONS.get(kind);
        if (texture == null) texture = GROUP_THREE_ICONS.get(kind);
        if (texture == null) texture = GROUP_FOUR_ICONS.get(kind);
        if (texture == null) texture = REMAINING_ICONS.get(kind);
        if (texture != null) {
            // UV covers the full image; GUI size remains 16x16 and follows Minecraft GUI scale.
            g.blit(texture, x, y, 0.0F, 0.0F, 16, 16, 16, 16);
            return;
        }
        String[] rows=switch(kind){
            case "healing_cross" -> new String[]{"        ","   ##   ","   ##   "," ###### "," ###### ","   ##   ","   ##   ","        "};
            case "healing_area" -> new String[]{"  ####  "," ##  ## ","#  ##  #","# #### #","# #### #","#  ##  #"," ##  ## ","  ####  "};


            case "summon" -> new String[]{" #   #  "," ##  ## ","  # #   ","   #    ","  # #   "," #   #  ","#     # ","        "};
            case "crit" -> new String[]{"   ##   ","   ##   ","#  ##  #"," ###### ","  ####  "," ###### ","#  ##  #","   ##   "};
            case "shot" -> new String[]{"   ##   ","  ####  ","   ##   ","   ##   ","   ##   "," # ## # ","  ####  ","   ##   "};
            case "bubble" -> new String[]{"  ####  "," #    # ","#  #   #","#      #","#      #","#      #"," #    # ","  ####  "};
            case "vortex" -> new String[]{"  ##### "," ##   ##","## ##  #","# #  # #","# # ## #","#  ### #","##    ##"," #####  "};
            case "ice" -> new String[]{"  #  #  "," ### ## "," ### ## "," ### ## ","  #  #  ","  #  #  ","  #     ","        "};
            case "wave" -> new String[]{"    ### ","   #   #","  ##    ","  #     "," ##     ","##   #  ","########"," ###### "};
            case "chain" -> new String[]{" ##     ","#  #    ","# ##    "," ###    ","   ###  ","   ## # ","    #  #","     ## "};
            case "raven" -> new String[]{"#      #","##    ##","###  ###"," ###### ","  ####  ","   ##   ","  ####  "," #    # "};
            case "fire" -> new String[]{"    #   ","   ##   "," # ###  "," #### # ","####### ","### ### "," ## ##  ","  ###   "};
            case "mode" -> new String[]{"   ##   "," ###### ","#  ##  #","      # "," #      ","#  ##  #"," ###### ","   ##   "};
            case "slash" -> new String[]{"      ##","     ## ","    ##  ","   ##   ","  ##    "," ###    ","## ##   ","#   #   "};
            case "harvest" -> new String[]{" #####  ","#     # ","     ## ","    ##  ","   ##   ","  ##    "," ##     ","##      "};
            case "breath" -> new String[]{"##      "," ### ## ","   ##  #","###     ","   #### ","##     #","  ##### ","        "};
            default -> new String[]{"   ##   ","   ##   ","#  ##  #"," # ## # ","  ####  ","   ##   ","########"," # ## # "};
        };
        int color=switch(kind){case "fire","slam"->0xFFFFAE55;case "raven","harvest","breath"->0xFFC298ED;default->0xFF89E1F2;};
        for(int row=0;row<8;row++)for(int col=0;col<8;col++)if(rows[row].charAt(col)=='#')
            g.fill(x+col*2,y+row*2,x+col*2+2,y+row*2+2,color);
    }
    private WeaponSkillHud(){}
}
