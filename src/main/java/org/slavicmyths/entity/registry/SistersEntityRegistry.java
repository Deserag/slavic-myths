package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.*;
import org.slavicmyths.entity.boss.sisters.*;

/** Entity-only deferred factories invoked at original mixed-content initialization sites. */
public final class SistersEntityRegistry {
    private SistersEntityRegistry(){}
    public static DeferredHolder<EntityType<?>,EntityType<GluheyaBoss>> gluheya(DeferredRegister<EntityType<?>> entities){return entities.register("gluheya", () -> EntityType.Builder.of(GluheyaBoss::new, MobCategory.MONSTER).sized(1.1F,3.75F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:gluheya"));}
    public static DeferredHolder<EntityType<?>,EntityType<LedeyaBoss>> ledeya(DeferredRegister<EntityType<?>> entities){return entities.register("ledeya", () -> EntityType.Builder.of(LedeyaBoss::new, MobCategory.MONSTER).sized(1.75F,4.65F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:ledeya"));}
    public static DeferredHolder<EntityType<?>,EntityType<NeveyaBoss>> neveya(DeferredRegister<EntityType<?>> entities){return entities.register("neveya", () -> EntityType.Builder.of(NeveyaBoss::new, MobCategory.MONSTER).sized(1.45F,7.25F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:neveya"));}
    public static DeferredHolder<EntityType<?>,EntityType<NeveyaBolt>> neveya_bolt(DeferredRegister<EntityType<?>> entities){return entities.register("neveya_death_bolt", () -> EntityType.Builder.<NeveyaBolt>of(NeveyaBolt::new, MobCategory.MISC).sized(.42F,.42F).clientTrackingRange(20).updateInterval(1).build("slavicmyths:neveya_death_bolt"));}
    public static DeferredHolder<EntityType<?>,EntityType<LomeyaBoss>> lomeya(DeferredRegister<EntityType<?>> entities){return entities.register("lomeya", () -> EntityType.Builder.of(LomeyaBoss::new, MobCategory.MONSTER).sized(1.55F,6.75F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:lomeya"));}
    public static DeferredHolder<EntityType<?>,EntityType<AgneyaBoss>> agneya(DeferredRegister<EntityType<?>> entities){return entities.register("agneya", () -> EntityType.Builder.of(AgneyaBoss::new, MobCategory.MONSTER).sized(1.75F,5.10F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:agneya"));}
    public static DeferredHolder<EntityType<?>,EntityType<SisterBoss>> gneteya(DeferredRegister<EntityType<?>> entities){return entities.register("gneteya", () -> EntityType.Builder.of(SisterBoss::new, MobCategory.MONSTER).sized(2.2F,5.5F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:gneteya"));}
    public static DeferredHolder<EntityType<?>,EntityType<SisterBoss>> tryaseya(DeferredRegister<EntityType<?>> entities){return entities.register("tryaseya", () -> EntityType.Builder.of(SisterBoss::new, MobCategory.MONSTER).sized(1.15F,3.5F).clientTrackingRange(24).updateInterval(2).build("slavicmyths:tryaseya"));}
    public static DeferredHolder<EntityType<?>,EntityType<FeverSpirit>> spirit(DeferredRegister<EntityType<?>> entities){return entities.register("tryaseya_fever_spirit", () -> EntityType.Builder.of(FeverSpirit::new, MobCategory.MONSTER).sized(.7F,1.1F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:tryaseya_fever_spirit"));}
    public static DeferredHolder<EntityType<?>,EntityType<SisterBolt>> bolt(DeferredRegister<EntityType<?>> entities){return entities.register("tryaseya_fever_bolt", () -> EntityType.Builder.<SisterBolt>of(SisterBolt::new, MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:tryaseya_fever_bolt"));}
    public static DeferredHolder<EntityType<?>,EntityType<SisterBolt>> frost_bolt(DeferredRegister<EntityType<?>> entities){return entities.register("ledeya_frost_bolt", () -> EntityType.Builder.<SisterBolt>of(SisterBolt::new, MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(24).updateInterval(1).build("slavicmyths:ledeya_frost_bolt"));}
    public static DeferredHolder<EntityType<?>,EntityType<BoneBarrier>> barrier(DeferredRegister<EntityType<?>> entities){return entities.register("gneteya_bone_barrier", () -> EntityType.Builder.<BoneBarrier>of(BoneBarrier::new, MobCategory.MISC).sized(.95F,2.8F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:gneteya_bone_barrier"));}
    public static DeferredHolder<EntityType<?>,EntityType<SistersZone>> zone(DeferredRegister<EntityType<?>> entities){return entities.register("tryaseya_trembling_zone", () -> EntityType.Builder.<SistersZone>of(SistersZone::new, MobCategory.MISC).sized(.2F,.2F).clientTrackingRange(12).updateInterval(10).build("slavicmyths:tryaseya_trembling_zone"));}
    public static DeferredHolder<EntityType<?>,EntityType<ViyBoss>> viy(DeferredRegister<EntityType<?>> entities){return entities.register("viy",()->EntityType.Builder.of(ViyBoss::new,MobCategory.MONSTER)
            .sized(2.90F,4.0F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:viy"));}
    public static DeferredHolder<EntityType<?>,EntityType<ViyServant>> viy_upyr(DeferredRegister<EntityType<?>> entities){return entities.register("viy_grave_upyr",()->EntityType.Builder.<ViyServant>of(
            (t,w)->new ViyServant(t,w,ViyServant.Kind.UPYR),MobCategory.MONSTER)
            .sized(ViyServant.Kind.UPYR.width,ViyServant.Kind.UPYR.height).clientTrackingRange(16).build("slavicmyths:viy_grave_upyr"));}
    public static DeferredHolder<EntityType<?>,EntityType<ViyServant>> viy_nav(DeferredRegister<EntityType<?>> entities){return entities.register("viy_faceless_nav",()->EntityType.Builder.<ViyServant>of(
            (t,w)->new ViyServant(t,w,ViyServant.Kind.NAV),MobCategory.MONSTER)
            .sized(ViyServant.Kind.NAV.width,ViyServant.Kind.NAV.height).clientTrackingRange(16).build("slavicmyths:viy_faceless_nav"));}
    public static DeferredHolder<EntityType<?>,EntityType<ViyServant>> viy_kornelap(DeferredRegister<EntityType<?>> entities){return entities.register("viy_kornelap",()->EntityType.Builder.<ViyServant>of(
            (t,w)->new ViyServant(t,w,ViyServant.Kind.KORNELAP),MobCategory.MONSTER)
            .sized(ViyServant.Kind.KORNELAP.width,ViyServant.Kind.KORNELAP.height).clientTrackingRange(16).build("slavicmyths:viy_kornelap"));}
}
