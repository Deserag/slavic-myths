package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.entity.boss.underground.*;
import org.slavicmyths.entity.creatures.underground.*;

/** Entity factories called in original mixed-content initialization order. */
public final class UndergroundEntityRegistry {
 private UndergroundEntityRegistry(){}
 public static DeferredHolder<EntityType<?>,EntityType<Shubin>> shubin(DeferredRegister<EntityType<?>> entities){return entities.register("shubin",()->EntityType.Builder.of(Shubin::new,MobCategory.MONSTER).sized(.75F,1.9F).clientTrackingRange(10).build("slavicmyths:shubin"));}
 public static DeferredHolder<EntityType<?>,EntityType<Zlyden>> zlyden(DeferredRegister<EntityType<?>> entities){return entities.register("zlyden",()->EntityType.Builder.of(Zlyden::new,MobCategory.MONSTER).sized(.48F,.85F).clientTrackingRange(10).build("slavicmyths:zlyden"));}
 public static DeferredHolder<EntityType<?>,EntityType<Skarbnik>> skarbnik(DeferredRegister<EntityType<?>> entities){return entities.register("skarbnik",()->EntityType.Builder.of(Skarbnik::new,MobCategory.MONSTER).sized(1.05F,1.85F).clientTrackingRange(12).build("slavicmyths:skarbnik"));}
 public static DeferredHolder<EntityType<?>,EntityType<Podzemnik>> podzemnik(DeferredRegister<EntityType<?>> entities){return entities.register("podzemnik",()->EntityType.Builder.of(Podzemnik::new,MobCategory.MONSTER).sized(.68F,1.68F).clientTrackingRange(10).build("slavicmyths:podzemnik"));}
 public static DeferredHolder<EntityType<?>,EntityType<Kladovik>> kladovik(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik",()->EntityType.Builder.of(Kladovik::new,MobCategory.MONSTER).sized(.82F,1.4F).clientTrackingRange(12).build("slavicmyths:kladovik"));}
 public static DeferredHolder<EntityType<?>,EntityType<LargePodzemnik>> large(DeferredRegister<EntityType<?>> entities){return entities.register("large_podzemnik",()->EntityType.Builder.of(LargePodzemnik::new,MobCategory.MONSTER).sized(1.45F,2.8F).clientTrackingRange(14).build("slavicmyths:large_podzemnik"));}
 public static DeferredHolder<EntityType<?>,EntityType<ThrownStone>> stone(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik_stone",()->EntityType.Builder.<ThrownStone>of(ThrownStone::new,MobCategory.MISC).sized(.35F,.35F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:kladovik_stone"));}
 public static DeferredHolder<EntityType<?>,EntityType<StoneSpike>> spike(DeferredRegister<EntityType<?>> entities){return entities.register("kladovik_spike",()->EntityType.Builder.<StoneSpike>of(StoneSpike::new,MobCategory.MISC).sized(.5F,1.1F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:kladovik_spike"));}
}
