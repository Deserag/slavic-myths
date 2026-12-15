package org.slavicmyths.sisters;

import org.slavicmyths.entity.registry.SistersEntityRegistry;
import org.slavicmyths.entity.boss.sisters.encounter.SisterPairEncounter;

import org.slavicmyths.entity.boss.sisters.AgneyaBoss;
import org.slavicmyths.entity.boss.sisters.BoneBarrier;
import org.slavicmyths.entity.boss.sisters.FeverSpirit;
import org.slavicmyths.entity.boss.sisters.GluheyaBoss;
import org.slavicmyths.entity.boss.sisters.LedeyaBoss;
import org.slavicmyths.entity.boss.sisters.LomeyaBoss;
import org.slavicmyths.entity.boss.sisters.NeveyaBolt;
import org.slavicmyths.entity.boss.sisters.NeveyaBoss;
import org.slavicmyths.entity.boss.sisters.SisterBolt;
import org.slavicmyths.entity.boss.sisters.SisterBoss;
import org.slavicmyths.entity.boss.sisters.SistersZone;


import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

/** Dedicated 3.3 content registration. No unapproved natural-spawn or worldgen rules. */
public final class SistersContent {
    public static final DeferredHolder<EntityType<?>,EntityType<GluheyaBoss>> GLUHEYA = SistersEntityRegistry.gluheya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<LedeyaBoss>> LEDEYA = SistersEntityRegistry.ledeya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<NeveyaBoss>> NEVEYA = SistersEntityRegistry.neveya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<NeveyaBolt>> NEVEYA_BOLT = SistersEntityRegistry.neveya_bolt(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<LomeyaBoss>> LOMEYA = SistersEntityRegistry.lomeya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<AgneyaBoss>> AGNEYA = SistersEntityRegistry.agneya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBoss>> GNETEYA = SistersEntityRegistry.gneteya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBoss>> TRYASEYA = SistersEntityRegistry.tryaseya(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<FeverSpirit>> SPIRIT = SistersEntityRegistry.spirit(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBolt>> BOLT = SistersEntityRegistry.bolt(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBolt>> FROST_BOLT = SistersEntityRegistry.frost_bolt(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<BoneBarrier>> BARRIER = SistersEntityRegistry.barrier(ModEntities.ENTITIES);
    public static final DeferredHolder<EntityType<?>,EntityType<SistersZone>> ZONE = SistersEntityRegistry.zone(ModEntities.ENTITIES);
    public static final DeferredHolder<Item,Item> TRYASEYA_INGOT = ModItems.ITEMS.register("tryaseya_ingot", () -> named("Слиток Трясеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> GNETEYA_INGOT = ModItems.ITEMS.register("gneteya_ingot", () -> named("Слиток Гнетеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> LEDEYA_INGOT = ModItems.ITEMS.register("ledeya_ingot", () -> named("Слиток Ледеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> AGNEYA_INGOT = ModItems.ITEMS.register("agneya_ingot", () -> named("Слиток Агнеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> NEVEYA_INGOT = ModItems.ITEMS.register("neveya_ingot", () -> named("Слиток Невеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> LOMEYA_INGOT = ModItems.ITEMS.register("lomeya_ingot", () -> named("Слиток Ломеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> NETHER_SOUL_IV = ModItems.ITEMS.register("nether_soul_iv", () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(16)){@Override public void appendHoverText(net.minecraft.world.item.ItemStack stack,Item.TooltipContext context,java.util.List<net.minecraft.network.chat.Component> lines,net.minecraft.world.item.TooltipFlag flag){lines.add(net.minecraft.network.chat.Component.translatable("rune_foundation.slavicmyths.info.nether_soul_iv"));}});
    public static final DeferredHolder<Item,Item> NETHER_SOUL_V = ModItems.ITEMS.register("nether_soul_v", () -> new Item(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).stacksTo(16)));
    public static final DeferredHolder<Item,Item> GNETEYA_GREAT_HAMMER=ModItems.ITEMS.register("gneteya_great_hammer",GneteyaGreatHammer::new);
    public static final DeferredHolder<Item,Item> NEVEYA_SCYTHE = ModItems.ITEMS.register("neveya_scythe", () -> new BossRewardWeapons.Weapon(true));
    public static final DeferredHolder<Item,Item> LOMEYA_HAMMER = ModItems.ITEMS.register("lomeya_hammer", () -> new BossRewardWeapons.Weapon(false));
    public static final DeferredHolder<Item,Item> LOMEYA_HAMMER_OFFHAND = ModItems.ITEMS.register("lomeya_hammer_offhand", () -> new BossRewardWeapons.Weapon(false));
    public static final DeferredHolder<Item,Item> HUNTER_BOW_CORE = ModItems.ITEMS.register("hunter_bow_core", () -> named("Сердечник охотницы",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> TRYASEYA_SHARD = ModItems.ITEMS.register("tryaseya_shard", () -> named("Осколок Трясеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> GNETEYA_SHARD = ModItems.ITEMS.register("gneteya_shard", () -> named("Осколок Гнетеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> LEDEYA_SHARD = ModItems.ITEMS.register("ledeya_shard", () -> named("Осколок Ледеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> AGNEYA_SHARD = ModItems.ITEMS.register("agneya_shard", () -> named("Осколок Агнеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> NEVEYA_SHARD = ModItems.ITEMS.register("neveya_shard", () -> named("Осколок Невеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> LOMEYA_SHARD = ModItems.ITEMS.register("lomeya_shard", () -> named("Осколок Ломеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> SISTERS_RITUAL_CORE = ModItems.ITEMS.register("sisters_ritual_core", () -> named("Сердце шести сестёр",net.minecraft.world.item.Rarity.EPIC,16));
    public static final DeferredHolder<Item,Item> GLUHEYA_EGG = ModItems.ITEMS.register("gluheya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(GLUHEYA,0x29324B,0x78E6F2,new Item.Properties()));
    public static final DeferredHolder<Item,Item> LEDEYA_EGG = ModItems.ITEMS.register("ledeya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(LEDEYA,0xD7DFE8,0x2856A4,new Item.Properties()));
    public static final DeferredHolder<Item,Item> NEVEYA_EGG = ModItems.ITEMS.register("neveya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(NEVEYA,0x141824,0x698AC6,new Item.Properties()));
    public static final DeferredHolder<Item,Item> LOMEYA_EGG = ModItems.ITEMS.register("lomeya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(LOMEYA,0xCCC9C5,0x4C4251,new Item.Properties()));
    public static final DeferredHolder<Item,Item> AGNEYA_EGG = ModItems.ITEMS.register("agneya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(AGNEYA,0x5A2430,0xE6AE3B,new Item.Properties()));
    public static final DeferredHolder<Item,Item> GNETEYA_EGG = ModItems.ITEMS.register("gneteya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(GNETEYA,0x48232D,0xD4C7AA,new Item.Properties()));
    public static final DeferredHolder<Item,Item> TRYASEYA_EGG = ModItems.ITEMS.register("tryaseya_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(TRYASEYA,0x292336,0xA86AD8,new Item.Properties()));

    private static Item named(String name,net.minecraft.world.item.Rarity rarity,int stackSize){
        return new Item(new Item.Properties().rarity(rarity).stacksTo(stackSize)){
            @Override public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack){return net.minecraft.network.chat.Component.literal(name);}
        };
    }

    public static void init(IEventBus bus) {
        TryaseyaSounds.init(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> {
            event.put(GLUHEYA.get(),GluheyaBoss.attributes().build());
            event.put(LEDEYA.get(),LedeyaBoss.attributes().build());
            event.put(NEVEYA.get(),NeveyaBoss.attributes().build());
            event.put(LOMEYA.get(),LomeyaBoss.attributes().build());
            event.put(AGNEYA.get(),AgneyaBoss.attributes().build());
            event.put(GNETEYA.get(),SisterBoss.attributes(false).build());
            event.put(TRYASEYA.get(),SisterBoss.attributes(true).build());
            event.put(SPIRIT.get(),FeverSpirit.attributes().build());
        });
    }

    /** Integration hook for future approved arena; never invoked by individual Creative eggs. */
    public static boolean spawnPair(ServerLevel world,BlockPos anchor) {return SisterPairEncounter.spawnPair(world,anchor);}
    private SistersContent() {}
}
