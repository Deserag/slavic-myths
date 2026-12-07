package org.slavicmyths.owl;

import org.slavicmyths.entity.boss.winter.WinterOwl;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class WinterOwlContent {
 public static final DeferredHolder<EntityType<?>,EntityType<WinterOwl>> BOSS=ModEntities.ENTITIES.register("winter_owl",org.slavicmyths.entity.registry.WinterBossEntityRegistry::winterOwl);
 public static final DeferredHolder<EntityType<?>,EntityType<WinterOwl>> SPIRIT=ModEntities.ENTITIES.register("winter_owl_spirit",org.slavicmyths.entity.registry.WinterBossEntityRegistry::winterOwlSpirit);
 public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register("winter_owl_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(BOSS,0x777985,0x42C9ED,new Item.Properties()));
 public static void init(IEventBus bus){bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->{e.put(BOSS.get(),WinterOwl.attributes(false).build());e.put(SPIRIT.get(),WinterOwl.attributes(true).build());});}
 private WinterOwlContent(){}
}