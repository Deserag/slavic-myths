package org.slavicmyths.maslenitsa;

import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaPreview;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class MaslenitsaContent{
 public static final DeferredHolder<EntityType<?>,EntityType<MaslenitsaPreview>> PREVIEW=ModEntities.ENTITIES.register("maslenitsa_preview",org.slavicmyths.entity.registry.SeasonalEntityRegistry::maslenitsaPreview);
 public static final DeferredHolder<EntityType<?>,EntityType<MaslenitsaBoss>> BOSS=ModEntities.ENTITIES.register("maslenitsa",org.slavicmyths.entity.registry.SeasonalEntityRegistry::maslenitsa);
 public static void init(){MaslenitsaSounds.init();}
 private MaslenitsaContent(){}
}
