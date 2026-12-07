package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.boss.serpent.poloz.PolozGlob;
import org.slavicmyths.entity.boss.serpent.poloz.PolozStoneSpike;
import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozEntityAttributes;

/** Entity-only registration, called at original mixed-content initialization sites. */
public final class PolozEntityRegistry {
    private PolozEntityRegistry() {}
    public static DeferredHolder<EntityType<?>,EntityType<GreatPoloz>> boss(DeferredRegister<EntityType<?>> entities){return entities.register("great_poloz",()->EntityType.Builder.<GreatPoloz>of(GreatPoloz::new,MobCategory.MONSTER).sized(3.5F,3).fireImmune().clientTrackingRange(16).updateInterval(4).build("slavicmyths:great_poloz"));}
    public static DeferredHolder<EntityType<?>,EntityType<PolozGlob>> glob(DeferredRegister<EntityType<?>> entities){return entities.register("poloz_glob",()->EntityType.Builder.<PolozGlob>of(PolozGlob::new,MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(8).updateInterval(4).build("slavicmyths:poloz_glob"));}
    public static DeferredHolder<EntityType<?>,EntityType<PolozStoneSpike>> spike(DeferredRegister<EntityType<?>> entities){return entities.register("poloz_stone_spike",()->EntityType.Builder.<PolozStoneSpike>of(PolozStoneSpike::new,MobCategory.MISC).sized(.7F,2).clientTrackingRange(8).updateInterval(1).build("slavicmyths:poloz_stone_spike"));}
    public static void attributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<GreatPoloz>> holder){event.put(holder.get(),PolozEntityAttributes.greatPoloz().build());}
}
