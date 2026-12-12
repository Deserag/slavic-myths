package org.slavicmyths.entity.boss.end.academy;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.registry.ModItems;
public final class MentorContent {
    public static final String ID="academy_mentor";
    public static final DeferredHolder<EntityType<?>,EntityType<Mentor>> TYPE=ModEntities.ENTITIES.register(ID,()->EntityType.Builder.of(Mentor::new,MobCategory.MONSTER).sized(1.95F,4.55F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:"+ID));
    public static final DeferredHolder<EntityType<?>,EntityType<MentorSupport>> STUDENT=ModEntities.ENTITIES.register("academy_mentor_student",()->EntityType.Builder.of(MentorSupport::new,MobCategory.MONSTER).sized(.9F,2.4F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:academy_mentor_student"));
    public static final DeferredHolder<EntityType<?>,EntityType<MentorSupport>> ROOT=ModEntities.ENTITIES.register("academy_mentor_root",()->EntityType.Builder.of(MentorSupport::new,MobCategory.MONSTER).sized(1.1F,1.8F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:academy_mentor_root"));
    public static final DeferredHolder<EntityType<?>,EntityType<MentorSupport>> CORE=ModEntities.ENTITIES.register("academy_mentor_core",()->EntityType.Builder.of(MentorSupport::new,MobCategory.MONSTER).sized(1.25F,1.25F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:academy_mentor_core"));
    public static final DeferredHolder<Item,Item> EGG=ModItems.ITEMS.register(ID+"_spawn_egg",()->new DeferredSpawnEggItem(TYPE,0x68263f,0xdc57fa,new Item.Properties()));
    public static void init(){}
    public static void attributes(EntityAttributeCreationEvent e){e.put(TYPE.get(),Mentor.attributes().build());e.put(STUDENT.get(),MentorSupport.attributes().build());e.put(ROOT.get(),MentorSupport.attributes().build());e.put(CORE.get(),MentorSupport.attributes().build());}
    private MentorContent(){}
}
