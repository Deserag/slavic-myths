package org.slavicmyths.marinka;
import org.slavicmyths.entity.boss.bogatyr.marinka.WitchRune;

import org.slavicmyths.entity.boss.bogatyr.marinka.DobrynyaEntity;
import org.slavicmyths.entity.boss.bogatyr.marinka.HexAnchor;
import org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity;
import org.slavicmyths.entity.boss.bogatyr.marinka.TurMinion;
import org.slavicmyths.entity.boss.bogatyr.marinka.WitchBolt;
import org.slavicmyths.entity.boss.bogatyr.marinka.WitchRune;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class MarinkaContent {
 public static final DeferredHolder<EntityType<?>,EntityType<DobrynyaEntity>> DOBRYNYA=ModEntities.ENTITIES.register("dobrynya_nikitich",org.slavicmyths.entity.registry.BogatyrEntityRegistry::dobrynyaNikitich);
 public static final DeferredHolder<EntityType<?>,EntityType<MarinkaEntity>> MARINKA=ModEntities.ENTITIES.register("marinka",org.slavicmyths.entity.registry.BogatyrEntityRegistry::marinka);
 public static final DeferredHolder<EntityType<?>,EntityType<HexAnchor>> ANCHOR=ModEntities.ENTITIES.register("marinka_hex_focus",org.slavicmyths.entity.registry.BogatyrEntityRegistry::marinkaHexFocus);
 public static final DeferredHolder<EntityType<?>,EntityType<TurMinion>> TUR=ModEntities.ENTITIES.register("marinka_tur_minion",org.slavicmyths.entity.registry.BogatyrEntityRegistry::marinkaTurMinion);
 public static final DeferredHolder<EntityType<?>,EntityType<WitchBolt>> BOLT=ModEntities.ENTITIES.register("marinka_bolt",org.slavicmyths.entity.registry.BogatyrEntityRegistry::marinkaBolt);
 public static final DeferredHolder<EntityType<?>,EntityType<WitchRune>> RUNE=ModEntities.ENTITIES.register("marinka_rune",org.slavicmyths.entity.registry.BogatyrEntityRegistry::marinkaRune);
 public static final DeferredHolder<net.minecraft.world.level.block.Block,WitchSeal> SEAL=ModBlocks.BLOCKS.register("witch_yard_altar",WitchSeal::new);
 public static final List<String> CUES=List.of("dobrynya.breath_idle_01","dobrynya.armor_step_01","dobrynya.spear_parry_01","dobrynya.shield_ward_01","dobrynya.magic_deflect_01","dobrynya.spear_swing_01","dobrynya.spear_impact_01","dobrynya.spear_sweep_01","dobrynya.unravel_hex_01","dobrynya.grunt_hurt_01","dobrynya.aurochs_transform_01","dobrynya.aurochs_charge_01","dobrynya.elixir_drink_01","dobrynya.hero_return_01","dobrynya.spear_swing_02","dobrynya.armor_step_02","marinka.witch_whisper_01","marinka.cloth_step_01","marinka.trace_hex_01","marinka.fire_charge_01","marinka.fire_release_01","marinka.shadow_dissolve_01","marinka.shadow_clone_break_01","marinka.barrier_raise_01","marinka.barrier_break_01","marinka.witch_blink_01","marinka.magpie_change_01","marinka.magpie_wings_01","marinka.aurochs_hex_01","marinka.enchanted_herd_01","marinka.witch_hurt_01","marinka.witch_rage_01","marinka.witch_defeat_01","marinka.witch_whisper_02","marinka.magpie_wings_02","arena.yard_wind_01","arena.ritual_circle_pulse_01","arena.hatch_open_01","arena.basement_ambience_01");
 private static final Map<String,DeferredHolder<SoundEvent,SoundEvent>> SOUNDS=new HashMap<>();
 static {for(String key:CUES)SOUNDS.put(key,ModSounds.SOUNDS.register(key,()->SoundEvent.createVariableRangeEvent(id(key))));ModItems.ITEMS.register("witch_yard_altar",()->new net.minecraft.world.item.BlockItem(SEAL.get(),new net.minecraft.world.item.Item.Properties()));}
 public static ResourceLocation id(String p){return ResourceLocation.fromNamespaceAndPath("slavicmyths",p);}public static SoundEvent sound(String key){return SOUNDS.get(key).get();}public static void init(){}
 @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){
 e.put(DOBRYNYA.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.marinka_dobrynya().build());
 e.put(MARINKA.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.marinka_marinka().build());
 e.put(ANCHOR.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.marinka_anchor().build());
 e.put(TUR.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.marinka_tur().build());}
 private MarinkaContent(){}
}
