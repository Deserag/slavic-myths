package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class PrimordialMorContent {
    public static final String ID="academy_primordial_mor";
    public static final DeferredHolder<EntityType<?>,EntityType<PrimordialMor>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(PrimordialMor::new,MobCategory.MONSTER).sized(8F,6F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x211421,0x9b32cf,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),PrimordialMor.attributes().build());}
    private PrimordialMorContent(){}
}
