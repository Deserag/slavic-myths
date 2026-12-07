package org.slavicmyths.maslenitsa;

import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaPreview;

import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class MaslenitsaContent{
 public static final DeferredHolder<EntityType<?>,EntityType<MaslenitsaPreview>> PREVIEW=ModEntities.ENTITIES.register("maslenitsa_preview",()->EntityType.Builder.<MaslenitsaPreview>of(MaslenitsaPreview::new,MobCategory.MISC).sized(3F,7.25F).clientTrackingRange(16).updateInterval(3).build("slavicmyths:maslenitsa_preview"));
 public static final DeferredHolder<EntityType<?>,EntityType<MaslenitsaBoss>> BOSS=ModEntities.ENTITIES.register("maslenitsa",()->EntityType.Builder.of(MaslenitsaBoss::new,MobCategory.MONSTER).sized(2.8F,6.6F).fireImmune().clientTrackingRange(16).updateInterval(2).build("slavicmyths:maslenitsa"));
 public static void init(){MaslenitsaSounds.init();}
 private MaslenitsaContent(){}
}
