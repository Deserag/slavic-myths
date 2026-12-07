package org.slavicmyths.finist;

import org.slavicmyths.entity.boss.bogatyr.finist.BannerEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.FinistEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity;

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
public final class FinistContent {
 public static final DeferredHolder<EntityType<?>,EntityType<FinistEntity>> FINIST=ModEntities.ENTITIES.register("finist",org.slavicmyths.entity.registry.BogatyrEntityRegistry::finist);
 public static final DeferredHolder<EntityType<?>,EntityType<KartausEntity>> KARTAUS=ModEntities.ENTITIES.register("kartaus",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kartaus);
 public static final DeferredHolder<EntityType<?>,EntityType<BannerEntity>> BANNER=ModEntities.ENTITIES.register("kartaus_banner",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kartausBanner);
 public static final DeferredHolder<EntityType<?>,EntityType<BannerEntity>> ANCHOR=ModEntities.ENTITIES.register("kartaus_curse_anchor",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kartausCurseAnchor);
 public static final List<String> CUES=List.of("entity.finist.summon_chime","entity.finist.mark_cast","entity.finist.wing_dash","entity.finist.inspire","entity.finist.transform","entity.finist.banner_break","entity.finist.hurt_1","entity.finist.hurt_2","entity.finist.hurt_3","entity.finist.retreat","entity.finist.tonic","entity.finist.victory","entity.finist.sword_swing_1","entity.finist.sword_swing_2","entity.finist.sword_contact","entity.finist.run_step_1","entity.finist.run_step_2","entity.falcon.scout_call","entity.falcon.wing_flap_1","entity.falcon.wing_flap_2","entity.falcon.dive_start","entity.falcon.dive_impact","entity.falcon.intercept","entity.falcon.chained","entity.falcon.chain_break","entity.falcon.perch","entity.falcon.morph_flight","entity.falcon.ambient_call","entity.kartaus.intro","entity.kartaus.banner_raise","entity.kartaus.summon_guard","entity.kartaus.staff_wave","entity.kartaus.staff_melee","entity.kartaus.chain_bind","entity.kartaus.black_eye_charge","entity.kartaus.black_eye_impact","entity.kartaus.curse_falcon","entity.kartaus.barrier_break","entity.kartaus.rage","entity.kartaus.hurt_1","entity.kartaus.hurt_2","entity.kartaus.hurt_3","entity.kartaus.death","entity.kartaus.heavy_step_1","entity.kartaus.heavy_step_2","entity.kartaus.staff_ground","item.items.finist_call","item.items.kartaus_seal","item.items.kartaus_egg","event.encounter.runic_emerge","event.encounter.black_banner_die","event.encounter.curse_anchor_die","event.encounter.victory_clear","event.encounter.ambient_wind");
 private static final Map<String,DeferredHolder<SoundEvent,SoundEvent>> SOUNDS=new HashMap<>();
 static{for(var k:CUES)SOUNDS.put(k,ModSounds.SOUNDS.register(k,()->SoundEvent.createVariableRangeEvent(id(k))));
 ModItems.ITEMS.register("finist_call_feather",()->new FalconCallItem(false));ModItems.ITEMS.register("kartaus_black_seal",()->new FalconCallItem(true));
 ModItems.ITEMS.register("kartaus_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(KARTAUS,0x242127,0xC65B31,new net.minecraft.world.item.Item.Properties()));}
 public static ResourceLocation id(String s){return ResourceLocation.fromNamespaceAndPath("slavicmyths",s);}public static SoundEvent sound(String s){return SOUNDS.get(s).get();}public static void init(){}
 @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){
 e.put(FINIST.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.finist_finist().build());
 e.put(KARTAUS.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.finist_kartaus().build());
 e.put(BANNER.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.finist_banner().build());
 e.put(ANCHOR.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.finist_anchor().build());}
}
