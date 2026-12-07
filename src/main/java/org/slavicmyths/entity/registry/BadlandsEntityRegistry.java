package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Badlands entity-only factories. ModEntities calls each method in the original
 * interleaved registration order; no eager initialization of grouped holders.
 */
public final class BadlandsEntityRegistry {
    private BadlandsEntityRegistry() {}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.Aspid>> aspid(DeferredRegister<EntityType<?>> entities){return entities.register("aspid",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.Aspid::new,MobCategory.MONSTER).sized(2.2F,3.8F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:aspid"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress>> copperMistress(DeferredRegister<EntityType<?>> entities){return entities.register("copper_mistress",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress::new,MobCategory.MONSTER).sized(1.45F,3.5F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:copper_mistress"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem>> copperTrialGolem(DeferredRegister<EntityType<?>> entities){return entities.register("copper_trial_golem",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem::new,MobCategory.MISC).sized(.77F,1.48F).clientTrackingRange(10).build("slavicmyths:copper_trial_golem"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialVisual>> copperTrialVisual(DeferredRegister<EntityType<?>> entities){return entities.register("copper_trial_visual",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialVisual::new,MobCategory.MISC).sized(.65F,1.7F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:copper_trial_visual"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.Basilisk>> basilisk(DeferredRegister<EntityType<?>> entities){return entities.register("basilisk",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.Basilisk::new,MobCategory.MONSTER).sized(2.5F,4.6F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:basilisk"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.BasiliskGuard>> basiliskGuard(DeferredRegister<EntityType<?>> entities){return entities.register("basilisk_guard",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.BasiliskGuard::new,MobCategory.MONSTER).sized(.9F,1.8F).clientTrackingRange(16).build("slavicmyths:basilisk_guard"));}

    public static DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.boss.badlands.GriffonBoss>> greatGriffonVulture(DeferredRegister<EntityType<?>> entities){return entities.register("great_griffon_vulture",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.GriffonBoss::new,MobCategory.CREATURE).sized(2.2F,4.5F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:great_griffon_vulture"));}

    public static DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.boss.badlands.GoldLizard>> goldLizard(DeferredRegister<EntityType<?>> entities){return entities.register("gold_lizard",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.GoldLizard::new,MobCategory.MONSTER).sized(4.5F,4.3F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:gold_lizard"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.ClayGolem>> clayGolem(DeferredRegister<EntityType<?>> entities){return entities.register("clay_ivanushka",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.ClayGolem::new,MobCategory.MONSTER).sized(2.5F,7.5F).fireImmune().clientTrackingRange(32).updateInterval(1).build("slavicmyths:clay_ivanushka"));}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.ClayGolemMinion>> clayGolemMinion(DeferredRegister<EntityType<?>> entities){return entities.register("clay_ivanushka_minion",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.ClayGolemMinion::new,MobCategory.MONSTER).sized(1.15F,1.8F).fireImmune().clientTrackingRange(12).updateInterval(2).build("slavicmyths:clay_ivanushka_minion"));}

    public static DeferredHolder<EntityType<?>, EntityType<org.slavicmyths.entity.boss.badlands.GriffonVulture>> griffonVulture(DeferredRegister<EntityType<?>> entities){return entities.register("griffon_vulture",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.GriffonVulture::new,MobCategory.CREATURE).sized(.85F,1.25F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:griffon_vulture"));}

    public static void aspidAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.Aspid>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.Aspid.attributes().build());}

    public static void copperMistressAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress.attributes().build());}

    public static void copperTrialGolemAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialGolem.attributes().build());}

    public static void basiliskAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.Basilisk>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.Basilisk.attributes().build());}

    public static void basiliskGuardAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.BasiliskGuard>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.BasiliskGuard.attributes().build());}

    public static void greatGriffonVultureAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.GriffonBoss>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.GriffonBoss.attributes().build());}

    public static void goldLizardAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.GoldLizard>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.GoldLizard.attributes().build());}

    public static void clayGolemAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.ClayGolem>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.ClayGolem.attributes().build());}

    public static void clayGolemMinionAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.ClayGolemMinion>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.ClayGolemMinion.attributes().build());}

    public static void griffonVultureAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.GriffonVulture>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.GriffonVulture.attributes().build());}

    public static DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard>> malachiteGuard(DeferredRegister<EntityType<?>> entities){return entities.register("malachite_guard",()->EntityType.Builder.of(org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard::new,MobCategory.MISC).sized(org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard.WIDTH,org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard.HEIGHT).clientTrackingRange(10).build("slavicmyths:malachite_guard"));}

    public static void malachiteGuardAttributes(EntityAttributeCreationEvent event,DeferredHolder<EntityType<?>,EntityType<org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard>> holder){event.put(holder.get(),org.slavicmyths.entity.boss.badlands.rules.BadlandsEntityAttributes.malachiteGuard().build());}
}
