package org.slavicmyths.sisters;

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
    public static final DeferredHolder<EntityType<?>,EntityType<GluheyaBoss>> GLUHEYA = ModEntities.ENTITIES.register("gluheya", () -> EntityType.Builder.of(GluheyaBoss::new, MobCategory.MONSTER).sized(1.1F,3.75F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:gluheya"));
    public static final DeferredHolder<EntityType<?>,EntityType<LedeyaBoss>> LEDEYA = ModEntities.ENTITIES.register("ledeya", () -> EntityType.Builder.of(LedeyaBoss::new, MobCategory.MONSTER).sized(1.75F,4.65F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:ledeya"));
    public static final DeferredHolder<EntityType<?>,EntityType<NeveyaBoss>> NEVEYA = ModEntities.ENTITIES.register("neveya", () -> EntityType.Builder.of(NeveyaBoss::new, MobCategory.MONSTER).sized(1.45F,7.25F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:neveya"));
    public static final DeferredHolder<EntityType<?>,EntityType<NeveyaBolt>> NEVEYA_BOLT = ModEntities.ENTITIES.register("neveya_death_bolt", () -> EntityType.Builder.<NeveyaBolt>of(NeveyaBolt::new, MobCategory.MISC).sized(.42F,.42F).clientTrackingRange(20).updateInterval(1).build("slavicmyths:neveya_death_bolt"));
    public static final DeferredHolder<EntityType<?>,EntityType<LomeyaBoss>> LOMEYA = ModEntities.ENTITIES.register("lomeya", () -> EntityType.Builder.of(LomeyaBoss::new, MobCategory.MONSTER).sized(1.55F,6.75F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:lomeya"));
    public static final DeferredHolder<EntityType<?>,EntityType<AgneyaBoss>> AGNEYA = ModEntities.ENTITIES.register("agneya", () -> EntityType.Builder.of(AgneyaBoss::new, MobCategory.MONSTER).sized(1.75F,5.10F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:agneya"));
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBoss>> GNETEYA = ModEntities.ENTITIES.register("gneteya", () -> EntityType.Builder.of(SisterBoss::new, MobCategory.MONSTER).sized(2.2F,5.5F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:gneteya"));
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBoss>> TRYASEYA = ModEntities.ENTITIES.register("tryaseya", () -> EntityType.Builder.of(SisterBoss::new, MobCategory.MONSTER).sized(1.15F,3.5F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:tryaseya"));
    public static final DeferredHolder<EntityType<?>,EntityType<FeverSpirit>> SPIRIT = ModEntities.ENTITIES.register("tryaseya_fever_spirit", () -> EntityType.Builder.of(FeverSpirit::new, MobCategory.MONSTER).sized(.7F,1.1F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:tryaseya_fever_spirit"));
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBolt>> BOLT = ModEntities.ENTITIES.register("tryaseya_fever_bolt", () -> EntityType.Builder.<SisterBolt>of(SisterBolt::new, MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:tryaseya_fever_bolt"));
    public static final DeferredHolder<EntityType<?>,EntityType<SisterBolt>> FROST_BOLT = ModEntities.ENTITIES.register("ledeya_frost_bolt", () -> EntityType.Builder.<SisterBolt>of(SisterBolt::new, MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(24).updateInterval(1).build("slavicmyths:ledeya_frost_bolt"));
    public static final DeferredHolder<EntityType<?>,EntityType<BoneBarrier>> BARRIER = ModEntities.ENTITIES.register("gneteya_bone_barrier", () -> EntityType.Builder.<BoneBarrier>of(BoneBarrier::new, MobCategory.MISC).sized(.95F,2.8F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:gneteya_bone_barrier"));
    public static final DeferredHolder<EntityType<?>,EntityType<SistersZone>> ZONE = ModEntities.ENTITIES.register("tryaseya_trembling_zone", () -> EntityType.Builder.<SistersZone>of(SistersZone::new, MobCategory.MISC).sized(.2F,.2F).clientTrackingRange(12).updateInterval(10).build("slavicmyths:tryaseya_trembling_zone"));
    public static final DeferredHolder<Item,Item> TRYASEYA_INGOT = ModItems.ITEMS.register("tryaseya_ingot", () -> named("Слиток Трясеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> GNETEYA_INGOT = ModItems.ITEMS.register("gneteya_ingot", () -> named("Слиток Гнетеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> LEDEYA_INGOT = ModItems.ITEMS.register("ledeya_ingot", () -> named("Слиток Ледеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> AGNEYA_INGOT = ModItems.ITEMS.register("agneya_ingot", () -> named("Слиток Агнеи",net.minecraft.world.item.Rarity.RARE,64));
    public static final DeferredHolder<Item,Item> NEVEYA_INGOT = ModItems.ITEMS.register("neveya_ingot", () -> named("Слиток Невеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> LOMEYA_INGOT = ModItems.ITEMS.register("lomeya_ingot", () -> named("Слиток Ломеи",net.minecraft.world.item.Rarity.EPIC,64));
    public static final DeferredHolder<Item,Item> NETHER_SOUL_IV = ModItems.ITEMS.register("nether_soul_iv", () -> named("Адская душа IV",net.minecraft.world.item.Rarity.EPIC,16));
    public static final DeferredHolder<Item,Item> NETHER_SOUL_V = ModItems.ITEMS.register("nether_soul_v", () -> named("Адская душа V",net.minecraft.world.item.Rarity.EPIC,16));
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
    public static boolean spawnPair(ServerLevel world,BlockPos anchor) {
        if (!world.hasChunkAt(anchor) || !world.hasChunkAt(anchor.offset(3,0,0))) return false;
        SisterBoss g = GNETEYA.get().create(world);
        SisterBoss t = TRYASEYA.get().create(world);
        if (g == null || t == null) return false;
        g.setPos(anchor.getX()+.5,anchor.getY()+1,anchor.getZ()+.5);
        t.setPos(anchor.getX()+3.5,anchor.getY()+1,anchor.getZ()+.5);
        if (!world.noCollision(g) || !world.noCollision(t)) return false;
        UUID encounter = UUID.randomUUID();
        g.link(encounter,t.getUUID());
        t.link(encounter,g.getUUID());
        if (!world.addFreshEntity(g)) return false;
        if (!world.addFreshEntity(t)) { g.discard(); return false; }
        return true;
    }
    private SistersContent() {}
}
