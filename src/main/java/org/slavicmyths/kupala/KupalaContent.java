package org.slavicmyths.kupala;

import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class KupalaContent {
 public static final DeferredHolder<EntityType<?>,EntityType<KupalaBoss>> BOSS=ModEntities.ENTITIES.register("kupala",()->EntityType.Builder.of(KupalaBoss::new,MobCategory.MONSTER).sized(1.95F,4.15F).fireImmune().clientTrackingRange(16).updateInterval(2).build("slavicmyths:kupala"));
 public static void init(){}
 private KupalaContent(){}
}
