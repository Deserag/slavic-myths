package org.slavicmyths.badlands.kingdom;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
/** Settlement protector with ordinary iron-golem navigation and defense logic. */
public final class MalachiteGuard extends IronGolem {
    public static final DeferredHolder<EntityType<?>,EntityType<MalachiteGuard>> TYPE=
        ModEntities.ENTITIES.register("malachite_guard",()->EntityType.Builder.of(MalachiteGuard::new,MobCategory.MISC).sized(1.4f,2.7f).clientTrackingRange(10).build("slavicmyths:malachite_guard"));
    public MalachiteGuard(EntityType<? extends IronGolem> type,Level world){super(type,world);setPlayerCreated(true);setCustomName(Component.translatableWithFallback("entity.slavicmyths.malachite_guard","Малахитовый страж"));}
    public static void init(IEventBus bus){bus.addListener((EntityAttributeCreationEvent e)->e.put(TYPE.get(),IronGolem.createAttributes().build()));}
}
