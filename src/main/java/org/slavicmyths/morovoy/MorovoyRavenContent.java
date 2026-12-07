package org.slavicmyths.morovoy;

import org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven;
import org.slavicmyths.entity.boss.mor.morovoy.RavenBlightBolt;
import org.slavicmyths.entity.boss.mor.morovoy.RavenMiasma;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

/** Runtime content only. Arena ownership/worldgen belongs to its separate implementation. */
public final class MorovoyRavenContent {
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("slavicmyths", path); }
    public static final DeferredHolder<EntityType<?>, EntityType<MorovoyRaven>> BOSS = ModEntities.ENTITIES.register("morovoy_raven", () -> org.slavicmyths.entity.registry.MorovoyEntityRegistry.raven());
    public static final DeferredHolder<EntityType<?>, EntityType<MorovoyRaven>> MINION = ModEntities.ENTITIES.register("morovoy_raven_minion", () -> org.slavicmyths.entity.registry.MorovoyEntityRegistry.ravenMinion());
    public static final DeferredHolder<EntityType<?>, EntityType<RavenBlightBolt>> BOLT = ModEntities.ENTITIES.register("morovoy_raven_blight", () -> org.slavicmyths.entity.registry.MorovoyEntityRegistry.ravenBolt());
    public static final DeferredHolder<EntityType<?>, EntityType<RavenMiasma>> MIASMA = ModEntities.ENTITIES.register("morovoy_raven_miasma", () -> org.slavicmyths.entity.registry.MorovoyEntityRegistry.ravenMiasma());
    public static final DeferredHolder<Item, Item> FEATHER = ModItems.ITEMS.register("morovoy_raven_feather", () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredHolder<Item, Item> CORE = ModItems.ITEMS.register("mor_core", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> SPAWN_EGG = ModItems.ITEMS.register("morovoy_raven_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(BOSS, 0x24272A, 0x62B538, new Item.Properties()));
    public static void init(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> {
            event.put(BOSS.get(), MorovoyRaven.attributes(false).build());
            event.put(MINION.get(), MorovoyRaven.attributes(true).build());
        });
    }
    private MorovoyRavenContent() {}
}
