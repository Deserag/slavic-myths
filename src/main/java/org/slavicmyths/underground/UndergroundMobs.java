package org.slavicmyths.underground;

import org.slavicmyths.entity.boss.underground.EncounterMob;
import org.slavicmyths.entity.boss.underground.Kladovik;
import org.slavicmyths.entity.boss.underground.LargePodzemnik;
import org.slavicmyths.entity.boss.underground.Podzemnik;
import org.slavicmyths.entity.boss.underground.StoneSpike;
import org.slavicmyths.entity.boss.underground.ThrownStone;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slavicmyths.registry.*;
public final class UndergroundMobs {
 public static final DeferredHolder<EntityType<?>,EntityType<Podzemnik>> PODZEMNIK=org.slavicmyths.entity.registry.UndergroundEntityRegistry.podzemnik(ModEntities.ENTITIES);
 public static final DeferredHolder<EntityType<?>,EntityType<Kladovik>> KLADOVIK=org.slavicmyths.entity.registry.UndergroundEntityRegistry.kladovik(ModEntities.ENTITIES);
 public static final DeferredHolder<EntityType<?>,EntityType<LargePodzemnik>> LARGE=org.slavicmyths.entity.registry.UndergroundEntityRegistry.large(ModEntities.ENTITIES);
 public static final DeferredHolder<EntityType<?>,EntityType<ThrownStone>> STONE=org.slavicmyths.entity.registry.UndergroundEntityRegistry.stone(ModEntities.ENTITIES);
 public static final DeferredHolder<EntityType<?>,EntityType<StoneSpike>> SPIKE=org.slavicmyths.entity.registry.UndergroundEntityRegistry.spike(ModEntities.ENTITIES);
 public static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,"slavicmyths");
 public static final DeferredHolder<MobEffect,MobEffect> KNOCKDOWN=EFFECTS.register("underground_knockdown",()->new MobEffect(MobEffectCategory.HARMFUL,0x615d57){}.addAttributeModifier(Attributes.MOVEMENT_SPEED,id("knockdown"),-.95,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
 public static final DeferredHolder<Item,Item> RUNE=ModItems.ITEMS.register("rune_ominous_aura",()->new org.slavicmyths.industry.IndustryItem(new Item.Properties(),"rune_ominous_aura"));
 static {egg("podzemnik",PODZEMNIK,0x665f53,0x302d29);egg("kladovik",KLADOVIK,0x402e2e,0xba933d);egg("large_podzemnik",LARGE,0x44454a,0xd87b3a);}
 private static void egg(String n,DeferredHolder<EntityType<?>,? extends EntityType<? extends Mob>> type,int a,int b){ModItems.ITEMS.register(n+"_spawn_egg",()->new net.neoforged.neoforge.common.DeferredSpawnEggItem(type,a,b,new Item.Properties()));}
 public static ResourceLocation id(String n){return ResourceLocation.fromNamespaceAndPath("slavicmyths",n);}
 public static void init(IEventBus bus){EFFECTS.register(bus);org.slavicmyths.content.runes.RuneDefinition.ALL.put("ominous_aura",new org.slavicmyths.content.runes.RuneDefinition("ominous_aura",java.util.Map.of(),java.util.Set.of("sword","dagger","spear","heavy","bow","shield","staff","pickaxe")));}
 @SubscribeEvent public static void attributes(EntityAttributeCreationEvent e){e.put(PODZEMNIK.get(),org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnik().build());e.put(KLADOVIK.get(),org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.kladovik().build());e.put(LARGE.get(),org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.large().build());}
 private UndergroundMobs(){}
}
