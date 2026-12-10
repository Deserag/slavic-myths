package org.slavicmyths.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.marine.cursedship.crew.DrownedSkeleton;

/** Vanilla skeleton rig and armor layers, with an existing weathered green bone texture. */
public final class DrownedSkeletonRenderer extends SkeletonRenderer<DrownedSkeleton> {
    private static final ResourceLocation TEXTURE=ResourceLocation.withDefaultNamespace("textures/entity/skeleton/bogged.png");
    public DrownedSkeletonRenderer(EntityRendererProvider.Context context){super(context);}
    @Override public ResourceLocation getTextureLocation(DrownedSkeleton skeleton){return TEXTURE;}
}
