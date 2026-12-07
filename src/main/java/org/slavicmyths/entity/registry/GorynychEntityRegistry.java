package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.slavicmyths.entity.boss.serpent.gorynych.*;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychEntityAttributes;

/** Entity factories at the original legacy mixed-content registration sites. */
public final class GorynychEntityRegistry {
 private GorynychEntityRegistry(){}
 public static DeferredHolder<EntityType<?>,EntityType<Gorynych>> boss(DeferredRegister<EntityType<?>> entities){return entities.register("zmey_gorynych",()->EntityType.Builder.of(Gorynych::new,MobCategory.MONSTER).sized(4.8f,5.5f).eyeHeight(4.8f).fireImmune().clientTrackingRange(20).updateInterval(2).build("slavicmyths:zmey_gorynych"));}
 public static DeferredHolder<EntityType<?>,EntityType<BreathCloud>> cloud(DeferredRegister<EntityType<?>> entities){return entities.register("gorynych_breath_cloud",()->EntityType.Builder.<BreathCloud>of(BreathCloud::new,MobCategory.MISC).sized(6,1.4f).noSave().clientTrackingRange(12).updateInterval(2).build("slavicmyths:gorynych_breath_cloud"));}
 public static DeferredHolder<EntityType<?>,EntityType<BreathShot>> shot(DeferredRegister<EntityType<?>> entities){return entities.register("gorynych_breath_shot",()->EntityType.Builder.<BreathShot>of(BreathShot::new,MobCategory.MISC).sized(.6f,.6f).noSave().clientTrackingRange(16).updateInterval(1).build("slavicmyths:gorynych_breath_shot"));}
 public static void attributes(EntityAttributeCreationEvent e,DeferredHolder<EntityType<?>,EntityType<Gorynych>> boss){e.put(boss.get(),GorynychEntityAttributes.gorynych().build());}
}
