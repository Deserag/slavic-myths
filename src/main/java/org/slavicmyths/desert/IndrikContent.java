package org.slavicmyths.desert;

import org.slavicmyths.entity.registry.DesertEntityRegistry;

import org.slavicmyths.entity.boss.desert.IndrikEntity;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class IndrikContent {
 public static final DeferredHolder<EntityType<?>,EntityType<IndrikEntity>> BOSS=DesertEntityRegistry.Indrik.BOSS;
 public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register("indrik_zmey_spawn_egg",()->new DeferredSpawnEggItem(BOSS,0x514b3e,0x42bdb5,new Item.Properties()));
 public static void init(IEventBus bus){bus.addListener(IndrikContent::attributes);bus.addListener(IndrikContent::creative);}
 private static void attributes(EntityAttributeCreationEvent e){DesertEntityRegistry.Indrik.attributes(e);}
 private static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.SPAWN_EGGS)e.accept(EGG.get());}
 private IndrikContent(){}
}
