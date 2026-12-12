package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class VoidArchitectContent {
    public static final String ID="academy_void_architect";
    public static final DeferredHolder<EntityType<?>,EntityType<VoidArchitect>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(VoidArchitect::new,MobCategory.MONSTER).sized(.6F,1.8F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x21172e,0xbb92e8,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),VoidArchitect.attributes().build());}
    private VoidArchitectContent(){}
}
