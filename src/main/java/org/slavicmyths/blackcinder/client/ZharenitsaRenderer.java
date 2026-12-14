package org.slavicmyths.blackcinder.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob;

/** A single base pass, no coincident emissive layer. */
public final class ZharenitsaRenderer extends MobRenderer<CinderMob,ZharenitsaModel> {
    public ZharenitsaRenderer(EntityRendererProvider.Context context){super(context,new ZharenitsaModel(),.9F);}
    @Override public ResourceLocation getTextureLocation(CinderMob entity){return ZharenitsaModel.ATLAS;}
    @Override protected float getFlipDegrees(CinderMob entity){return 0;}
}
