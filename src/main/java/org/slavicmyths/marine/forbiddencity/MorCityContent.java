package org.slavicmyths.marine.forbiddencity;

import net.minecraft.world.entity.*;
import org.slavicmyths.entity.creatures.water.MorRusalkaEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

public final class MorCityContent {
    public static final DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.marine.abyss.AbyssLord>> LORD=
        ModEntities.ENTITIES.register("mor_abyss_lord",()->EntityType.Builder.of(org.slavicmyths.entity.boss.marine.abyss.AbyssLord::new,MobCategory.MONSTER).sized(4.4F,7.7F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:mor_abyss_lord"));
    public static final DeferredHolder<Item,Item> LORD_EGG=ModItems.ITEMS.register("mor_abyss_lord_spawn_egg",()->new DeferredSpawnEggItem(LORD,0x19555b,0x9b1838,new Item.Properties()));
    public static final DeferredHolder<EntityType<?>,EntityType<MorDrowned>> DROWNED=
        ModEntities.ENTITIES.register("mor_drowned",()->EntityType.Builder.of(MorDrowned::new,MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(8).build("slavicmyths:mor_drowned"));
    public static final DeferredHolder<EntityType<?>,EntityType<MorDrownedSkeleton>> SKELETON=
        ModEntities.ENTITIES.register("mor_drowned_skeleton",()->EntityType.Builder.of(MorDrownedSkeleton::new,MobCategory.MONSTER).sized(.6F,1.99F).clientTrackingRange(8).build("slavicmyths:mor_drowned_skeleton"));
    public static final DeferredHolder<EntityType<?>,EntityType<MorRusalkaEntity>> RUSALKA=
        ModEntities.ENTITIES.register("mor_rusalka",()->EntityType.Builder.of(MorRusalkaEntity::new,MobCategory.MONSTER).sized(.55F,1.85F).clientTrackingRange(10).build("slavicmyths:mor_rusalka"));
    public static final DeferredHolder<Item,Item> RUSALKA_EGG=ModItems.ITEMS.register("mor_rusalka_spawn_egg",()->new DeferredSpawnEggItem(RUSALKA,0x29605c,0xa7273b,new Item.Properties()));
    public static final DeferredHolder<Item,Item> DROWNED_EGG=ModItems.ITEMS.register("mor_drowned_spawn_egg",()->new DeferredSpawnEggItem(DROWNED,0x211c23,0xb52a38,new Item.Properties()));
    public static final DeferredHolder<Item,Item> SKELETON_EGG=ModItems.ITEMS.register("mor_drowned_skeleton_spawn_egg",()->new DeferredSpawnEggItem(SKELETON,0x4b424b,0xb52a38,new Item.Properties()));
    public static void init(IEventBus bus){bus.addListener(MorCityContent::attributes);bus.addListener(MorCityContent::creative);}
    private static void attributes(EntityAttributeCreationEvent e){
        e.put(LORD.get(),org.slavicmyths.entity.boss.marine.abyss.AbyssLord.attributes().build());
        e.put(RUSALKA.get(),MorRusalkaEntity.morAttributes().build());
        e.put(DROWNED.get(),MorDrowned.createAttributes().add(Attributes.MAX_HEALTH,64).add(Attributes.ARMOR,5).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.FOLLOW_RANGE,36).build());
        e.put(SKELETON.get(),MorDrownedSkeleton.createAttributes().add(Attributes.MAX_HEALTH,48).add(Attributes.ARMOR,3).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.FOLLOW_RANGE,36).build());
    }
    private static void creative(BuildCreativeModeTabContentsEvent e){if(e.getTabKey()==CreativeModeTabs.SPAWN_EGGS){e.accept(DROWNED_EGG.get());e.accept(SKELETON_EGG.get());e.accept(RUSALKA_EGG.get());e.accept(LORD_EGG.get());}}
    private MorCityContent(){}
}
