package org.slavicmyths.entity.creatures.end.dragon;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

public final class EndDragonContent {
    public static final String ID="end_family_dragon";
    public static final DeferredHolder<EntityType<?>,EntityType<EndFamilyDragon>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(EndFamilyDragon::new,MobCategory.MONSTER).sized(1.7F,1.5F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0x211c29,0xa84dec,new Item.Properties()));
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),EndFamilyDragon.attributes().build());}
    public static void init(){}
    private EndDragonContent(){}
}
