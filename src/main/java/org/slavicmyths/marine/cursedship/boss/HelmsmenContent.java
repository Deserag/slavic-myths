package org.slavicmyths.marine.cursedship.boss;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import org.slavicmyths.registry.*;

public final class HelmsmenContent {
    public static final DeferredHolder<EntityType<?>,EntityType<Helmsman>> CAPTAIN=ModEntities.ENTITIES.register("cursed_captain",
        ()->EntityType.Builder.<Helmsman>of((type,level)->new Helmsman(type,level,false),MobCategory.MONSTER).sized(.85F,2.3F).clientTrackingRange(12).build("slavicmyths:cursed_captain"));
    public static final DeferredHolder<EntityType<?>,EntityType<Helmsman>> NAVIGATOR=ModEntities.ENTITIES.register("cursed_navigator",
        ()->EntityType.Builder.<Helmsman>of((type,level)->new Helmsman(type,level,true),MobCategory.MONSTER).sized(.72F,1.95F).clientTrackingRange(12).build("slavicmyths:cursed_navigator"));
    public static final DeferredHolder<Item,Item> CAPTAIN_EGG=ModItems.ITEMS.register("cursed_captain_spawn_egg",
        ()->new DeferredSpawnEggItem(CAPTAIN,0x203c33,0x9b8754,new Item.Properties()));
    public static final DeferredHolder<Item,Item> NAVIGATOR_EGG=ModItems.ITEMS.register("cursed_navigator_spawn_egg",
        ()->new DeferredSpawnEggItem(NAVIGATOR,0x415b48,0xbec5ba,new Item.Properties()));
    public static void init(IEventBus bus){bus.addListener(HelmsmenContent::attributes);bus.addListener(HelmsmenContent::creative);}
    private static void attributes(EntityAttributeCreationEvent e){
        e.put(CAPTAIN.get(),Helmsman.attributes(false).build());e.put(NAVIGATOR.get(),Helmsman.attributes(true).build());
    }
    private static void creative(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey()==CreativeModeTabs.SPAWN_EGGS){e.accept(CAPTAIN_EGG.get());e.accept(NAVIGATOR_EGG.get());}
    }
    private HelmsmenContent(){}
}
