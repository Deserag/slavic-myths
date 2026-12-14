package org.slavicmyths.losthalls.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.halls.PostenMob;

public final class PostenRenderer extends MobRenderer<PostenMob,PostenModel> {
    public PostenRenderer(EntityRendererProvider.Context context){super(context,new PostenModel(),.7F);}
    @Override public ResourceLocation getTextureLocation(PostenMob entity){return PostenModel.ATLAS;}
    @Override protected float getFlipDegrees(PostenMob entity){return 0;}
}
