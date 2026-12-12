package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class ArchalchemistContent {
    public static final String ID="academy_archalchemist";
    public static final DeferredHolder<EntityType<?>,EntityType<Archalchemist>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(Archalchemist::new,MobCategory.MONSTER).sized(1.7F,3.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x54283e,0xb65df1,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Archalchemist.attributes().build());}
    private ArchalchemistContent(){}
}
