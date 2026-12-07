package org.slavicmyths.blackcinder;

import org.slavicmyths.entity.boss.nether.cinder.CinderMob;

import java.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class CinderContent {
 public enum Kind { COAL_CRAWLER,ASH_SPIRIT,PEKELNIK,SPARKLING,ZHARENITSA }
 public static final Map<Kind,DeferredHolder<EntityType<?>,EntityType<CinderMob>>> TYPES=new EnumMap<>(Kind.class);
 public static String id(Kind k){return k.name().toLowerCase(Locale.ROOT);}
 static {for(Kind k:Kind.values()){
  var type=ModEntities.ENTITIES.register(id(k),()->org.slavicmyths.entity.registry.NetherEntityRegistry.cinder(k,id(k)));
  TYPES.put(k,type);ModItems.ITEMS.register(id(k)+"_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(type,0x242122,k==Kind.ASH_SPIRIT?0x9b9993:0xe46b23,new Item.Properties()));
 }}
 public static final DeferredHolder<Item,Item> RUNE=ModItems.ITEMS.register("rune_ash_mantle",CinderMantle::new);
 public static void init(net.neoforged.bus.api.IEventBus bus){bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e)->TYPES.forEach((k,t)->e.put(t.get(),CinderMob.attributes(k).build())));}
 private CinderContent(){}
}
