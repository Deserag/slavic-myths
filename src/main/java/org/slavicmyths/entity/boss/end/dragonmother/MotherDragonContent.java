package org.slavicmyths.entity.boss.end.dragonmother;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.*;
public final class MotherDragonContent {
    public static final String ID="mother_of_dragons";
    public static final DeferredHolder<EntityType<?>,EntityType<MotherDragon>> TYPE=ModEntities.ENTITIES.register(ID,
        ()->EntityType.Builder.of(MotherDragon::new,MobCategory.MONSTER).sized(1.05F,3.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<MotherBoneConstruct>> BONE=ModEntities.ENTITIES.register("mother_bone_construct",
        ()->EntityType.Builder.<MotherBoneConstruct>of(MotherBoneConstruct::new,MobCategory.MISC).sized(1.4F,3.2F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:mother_bone_construct"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",
        ()->new DeferredSpawnEggItem(TYPE,0x21172c,0xdac6a0,new Item.Properties()));
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),MotherDragon.attributes().build());}
    public static void init(){}
    private MotherDragonContent(){}
}
