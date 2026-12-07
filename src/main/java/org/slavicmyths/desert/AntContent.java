package org.slavicmyths.desert;

import org.slavicmyths.entity.registry.DesertEntityRegistry;

import org.slavicmyths.entity.boss.desert.AntMinionEntity;
import org.slavicmyths.entity.boss.desert.AntQueenEntity;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class AntContent {
 public static final DeferredHolder<EntityType<?>,EntityType<AntQueenEntity>> QUEEN=DesertEntityRegistry.Ant.QUEEN;
 public static final DeferredHolder<EntityType<?>,EntityType<AntMinionEntity>> WORKER=DesertEntityRegistry.Ant.WORKER;
 public static final DeferredHolder<EntityType<?>,EntityType<AntMinionEntity>> FLYING=DesertEntityRegistry.Ant.FLYING;
 public static final DeferredHolder<Item,Item> QUEEN_EGG=ModItems.ITEMS.register("ant_queen_spawn_egg",()->new DeferredSpawnEggItem(QUEEN,0x38252c,0xa53639,new Item.Properties()));
 public static final DeferredHolder<Item,Item> WORKER_EGG=ModItems.ITEMS.register("desert_ant_spawn_egg",()->new DeferredSpawnEggItem(WORKER,0x632b31,0xd7ad79,new Item.Properties()));
 public static final DeferredHolder<Item,Item> FLYING_EGG=ModItems.ITEMS.register("flying_desert_ant_spawn_egg",()->new DeferredSpawnEggItem(FLYING,0x632b31,0xc9d9d5,new Item.Properties()));
 public static void init(IEventBus bus){AntSounds.init();bus.addListener(AntContent::attributes);bus.addListener(AntContent::creative);}
 private static void attributes(EntityAttributeCreationEvent e){DesertEntityRegistry.Ant.attributes(e);}
 private static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.SPAWN_EGGS){e.accept(QUEEN_EGG.get());e.accept(WORKER_EGG.get());e.accept(FLYING_EGG.get());}}
 private AntContent(){}
}
