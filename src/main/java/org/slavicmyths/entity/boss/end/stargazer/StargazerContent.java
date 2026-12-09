package org.slavicmyths.entity.boss.end.stargazer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class StargazerContent {
    public static final String ID="stargazer";
    public static final DeferredHolder<EntityType<?>,EntityType<Stargazer>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(Stargazer::new,MobCategory.MONSTER).sized(2.2F,5.6F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x43216e,0xcfa358,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Stargazer.attributes().build());}
    private StargazerContent(){}
}
