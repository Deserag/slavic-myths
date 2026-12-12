package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class MorStudentContent {
    public static final String SPIRIT_ID="academy_mor_student_spirit",ZOMBIE_ID="academy_mor_student_zombie";
    public static final DeferredHolder<EntityType<?>,EntityType<MorStudent>> SPIRIT=ModEntities.ENTITIES.register(SPIRIT_ID,()->EntityType.Builder.of(MorStudent::new,MobCategory.MONSTER).sized(.6F,1.8F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:"+SPIRIT_ID));
    public static final DeferredHolder<EntityType<?>,EntityType<MorStudent>> ZOMBIE=ModEntities.ENTITIES.register(ZOMBIE_ID,()->EntityType.Builder.of(MorStudent::new,MobCategory.MONSTER).sized(.6F,1.8F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:"+ZOMBIE_ID));
    public static final DeferredHolder<Item,Item> SPIRIT_EGG=ModItems.ITEMS.register(SPIRIT_ID+"_spawn_egg",()->new DeferredSpawnEggItem(SPIRIT,0x513568,0xd78bfa,new Item.Properties()));
    public static final DeferredHolder<Item,Item> ZOMBIE_EGG=ModItems.ITEMS.register(ZOMBIE_ID+"_spawn_egg",()->new DeferredSpawnEggItem(ZOMBIE,0x39243e,0x9a36b7,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(SPIRIT.get(),MorStudent.attributes(true).build());e.put(ZOMBIE.get(),MorStudent.attributes(false).build());}
    private MorStudentContent(){}
}
