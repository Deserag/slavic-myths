package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.entity.boss.underground.*;

/** Entity factories called in original mixed-content initialization order. */
public final class UndergroundEntityRegistry {
 private UndergroundEntityRegistry(){}
 public static DeferredHolder<EntityType<?>,EntityType<Podzemnik>> podzemnik(DeferredRegister<EntityType<?>> entities){return entities.register("podzemnik",()->EntityType.Builder.of(Podzemnik::new,MobCategory.MONSTER).sized(.68F,1.68F).clientTrackingRange(10).build("slavicmyths:podzemnik"));}
 public static DeferredHolder<EntityType<?>,EntityType<Kladovik>> kladovik(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik",()->EntityType.Builder.of(Kladovik::new,MobCategory.MONSTER).sized(.82F,1.4F).clientTrackingRange(12).build("slavicmyths:kladovik"));}
 public static DeferredHolder<EntityType<?>,EntityType<LargePodzemnik>> large(DeferredRegister<EntityType<?>> entities){return entities.register("large_podzemnik",()->EntityType.Builder.of(LargePodzemnik::new,MobCategory.MONSTER).sized(1.45F,2.8F).clientTrackingRange(14).build("slavicmyths:large_podzemnik"));}
 public static DeferredHolder<EntityType<?>,EntityType<ThrownStone>> stone(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik_stone",()->EntityType.Builder.<ThrownStone>of(ThrownStone::new,MobCategory.MISC).sized(.35F,.35F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:kladovik_stone"));}
 public static DeferredHolder<EntityType<?>,EntityType<StoneSpike>> spike(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik_spike",()->EntityType.Builder.<StoneSpike>of(StoneSpike::new,MobCategory.MISC).sized(.5F,1.1F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:kladovik_spike"));}
}
