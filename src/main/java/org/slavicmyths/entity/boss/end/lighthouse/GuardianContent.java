package org.slavicmyths.entity.boss.end.lighthouse;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;

public final class GuardianContent {
    public static final String ID="lighthouse_guardian";
    public static final DeferredHolder<EntityType<?>,EntityType<LighthouseGuardian>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(LighthouseGuardian::new,MobCategory.MONSTER).sized(1.65F,4.6F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0x49306c,0xe5d4b0,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),LighthouseGuardian.attributes().build());}
    private GuardianContent(){}
}
