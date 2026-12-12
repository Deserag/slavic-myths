package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class DreamEaterContent {
    public static final String ID="academy_dream_eater";
    public static final DeferredHolder<EntityType<?>,EntityType<DreamEater>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(DreamEater::new,MobCategory.MONSTER).sized(2.7F,7.7F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<DreamMirror>> MIRROR=ModEntities.ENTITIES.register("academy_dream_mirror",()->EntityType.Builder.of(DreamMirror::new,MobCategory.MONSTER).sized(1.45F,1.9F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:academy_dream_mirror"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x21172e,0xbb92e8,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),DreamEater.attributes().build());e.put(MIRROR.get(),DreamMirror.attributes().build());}
    private DreamEaterContent(){}
}
