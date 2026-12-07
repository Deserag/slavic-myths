package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.entity.boss.guardians.*;

/** Guardian entity factories at the original mixed-content initialization sites. */
public final class GuardianEntityRegistry {
 private GuardianEntityRegistry(){}
 public static DeferredHolder<EntityType<?>,EntityType<FireGuardian>> fire(DeferredRegister<EntityType<?>> entities){return entities.register("extinguished_flame_guardian",()->EntityType.Builder.of(FireGuardian::new,MobCategory.MONSTER).sized(1.5f,3.6f).clientTrackingRange(12).updateInterval(2).build("slavicmyths:extinguished_flame_guardian"));}
 public static DeferredHolder<EntityType<?>,EntityType<SpringKeeper>> water(DeferredRegister<EntityType<?>> entities){return entities.register("defiled_spring_keeper",()->EntityType.Builder.of(SpringKeeper::new,MobCategory.MONSTER).sized(1f,3f).clientTrackingRange(12).updateInterval(2).build("slavicmyths:defiled_spring_keeper"));}
 public static DeferredHolder<EntityType<?>,EntityType<WaterEcho>> echo(DeferredRegister<EntityType<?>> entities){return entities.register("guardian_water_echo",()->EntityType.Builder.of(WaterEcho::new,MobCategory.MONSTER).sized(.65f,1.4f).noSave().clientTrackingRange(10).build("slavicmyths:guardian_water_echo"));}
 public static DeferredHolder<EntityType<?>,EntityType<WaterPrison>> prison(DeferredRegister<EntityType<?>> entities){return entities.register("guardian_water_prison",()->EntityType.Builder.<WaterPrison>of(WaterPrison::new,MobCategory.MISC).sized(2f,2.8f).noSave().clientTrackingRange(10).updateInterval(2).build("slavicmyths:guardian_water_prison"));}
}
