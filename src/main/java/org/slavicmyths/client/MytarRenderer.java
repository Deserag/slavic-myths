package org.slavicmyths.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss;

public final class MytarRenderer extends MobRenderer<PosadBoss,MytarModel> {
    public MytarRenderer(EntityRendererProvider.Context context){super(context,new MytarModel(),1.15F);}
    @Override public ResourceLocation getTextureLocation(PosadBoss entity){return MytarModel.ATLAS;}
    @Override protected boolean shouldShowName(PosadBoss boss){return false;}
    @Override protected float getFlipDegrees(PosadBoss entity){return 0;}
}
