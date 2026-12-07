package org.slavicmyths.kupala;

import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class KupalaContent {
 public static final DeferredHolder<EntityType<?>,EntityType<KupalaBoss>> BOSS=ModEntities.ENTITIES.register("kupala",org.slavicmyths.entity.registry.SeasonalEntityRegistry::kupala);
 public static void init(){}
 private KupalaContent(){}
}
