package org.slavicmyths.burningislands.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;

public final class MagmaLordRenderer extends MobRenderer<IslandsMob,MagmaLordModel> {
    public MagmaLordRenderer(EntityRendererProvider.Context context){super(context,new MagmaLordModel(),1F);}
    @Override public ResourceLocation getTextureLocation(IslandsMob entity){return MagmaLordModel.ATLAS;}
    @Override protected float getFlipDegrees(IslandsMob entity){return 0;}
}
