package org.slavicmyths.maslenitsa;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModEntities;
public final class MaslenitsaContent{
 public static final DeferredHolder<EntityType<?>,EntityType<MaslenitsaPreview>> PREVIEW=ModEntities.ENTITIES.register("maslenitsa_preview",()->EntityType.Builder.<MaslenitsaPreview>of(MaslenitsaPreview::new,MobCategory.MISC).sized(3F,7.25F).clientTrackingRange(16).updateInterval(3).build("slavicmyths:maslenitsa_preview"));
 public static void init(){}
 private MaslenitsaContent(){}
}
