package org.slavicmyths.kalin;

import org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity;
import org.slavicmyths.entity.boss.bogatyr.kalin.KalinSoldier;
import org.slavicmyths.entity.boss.bogatyr.kalin.WarHorse;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class KalinContent {
 public static final DeferredHolder<EntityType<?>,EntityType<KalinEntity>> KALIN=ModEntities.ENTITIES.register("kalin_tsar",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinTsar);
 public static final DeferredHolder<EntityType<?>,EntityType<WarHorse>> HORSE=ModEntities.ENTITIES.register("kalin_war_horse",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinWarHorse);
 public static final DeferredHolder<EntityType<?>,EntityType<KalinSoldier>> COMMON=ModEntities.ENTITIES.register("kalin_common_soldier",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinCommonSoldier);
 public static final DeferredHolder<EntityType<?>,EntityType<KalinSoldier>> ELITE=ModEntities.ENTITIES.register("kalin_elite_soldier",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinEliteSoldier);
 public static final DeferredHolder<EntityType<?>,EntityType<KalinSoldier>> ARCHER=ModEntities.ENTITIES.register("kalin_archer",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinArcher);
 public static final DeferredHolder<EntityType<?>,EntityType<KalinSoldier>> SPEARMAN=ModEntities.ENTITIES.register("kalin_spearman",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinSpearman);
 public static final DeferredHolder<EntityType<?>,EntityType<KalinSoldier>> SHIELD_BEARER=ModEntities.ENTITIES.register("kalin_shield_bearer",org.slavicmyths.entity.registry.BogatyrEntityRegistry::kalinShieldBearer);
 public static final List<String> CUES=List.of("banner_flap","battle_seal_use","camp_fire_loop_short","encounter_start_fx","horse_gallop_loop","horse_rear","horse_snort","horse_step_01","horse_step_02","horse_stomp","kalin_command_shout_fx","kalin_kneel_surrender","kalin_parry","kalin_rage_burst","kalin_sabre_heavy","kalin_sabre_light","kalin_spin_attack","kalin_step_heavy_01","kalin_step_heavy_02","kalin_war_horn","soldier_spawn_common","soldier_spawn_elite","ui_select_two_heroes");
 private static final Map<String,DeferredHolder<SoundEvent,SoundEvent>> sounds=new HashMap<>();
 static {for(var k:CUES)sounds.put(k,ModSounds.SOUNDS.register("kalin."+k,()->SoundEvent.createVariableRangeEvent(id("kalin."+k))));
 ModItems.ITEMS.register("kalin_battle_seal",KalinSeal::new);
 ModItems.ITEMS.register("kalin_tsar_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(KALIN,0x222326,0x9B2833,new Item.Properties()));
 ModItems.ITEMS.register("kalin_war_horse_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(HORSE,0x302326,0xB59852,new Item.Properties()));}
 public static ResourceLocation id(String k){return ResourceLocation.fromNamespaceAndPath("slavicmyths",k);}public static SoundEvent sound(String k){return sounds.get(k).get();}public static void init(){}
 @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){
 e.put(KALIN.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_kalin().build());
 e.put(HORSE.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_horse().build());
 e.put(COMMON.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_common().build());
 e.put(ELITE.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_elite().build());
 e.put(ARCHER.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_archer().build());
 e.put(SPEARMAN.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_spearman().build());
 e.put(SHIELD_BEARER.get(),org.slavicmyths.entity.boss.bogatyr.shared.BogatyrAttributes.kalin_shield_bearer().build());}
}
