package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;

public final class CursedCrewContent {
    public static final DeferredHolder<EntityType<?>,EntityType<CursedDrowned>> DROWNED =
        ModEntities.ENTITIES.register("cursed_drowned",()->EntityType.Builder.of(CursedDrowned::new,MobCategory.MONSTER)
            .sized(.6F,1.95F).clientTrackingRange(8).build("slavicmyths:cursed_drowned"));
    public static final DeferredHolder<EntityType<?>,EntityType<DrownedSkeleton>> SKELETON =
        ModEntities.ENTITIES.register("drowned_skeleton",()->EntityType.Builder.of(DrownedSkeleton::new,MobCategory.MONSTER)
            .sized(.6F,1.99F).clientTrackingRange(8).build("slavicmyths:drowned_skeleton"));
    public static void init(IEventBus bus){bus.addListener(CursedCrewContent::attributes);}
    private static void attributes(EntityAttributeCreationEvent event){
        event.put(DROWNED.get(),CursedDrowned.createAttributes().add(Attributes.MAX_HEALTH,32).add(Attributes.FOLLOW_RANGE,32).build());
        event.put(SKELETON.get(),DrownedSkeleton.createAttributes().add(Attributes.MAX_HEALTH,26).add(Attributes.ATTACK_DAMAGE,3).add(Attributes.FOLLOW_RANGE,32).build());
    }
    private CursedCrewContent(){}
}
