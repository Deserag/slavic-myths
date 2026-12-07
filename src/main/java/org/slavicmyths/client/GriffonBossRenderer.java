package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
public final class GriffonBossRenderer extends MobRenderer<GriffonBoss,GriffonBossModel>{
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/griffon_boss.png");
    public GriffonBossRenderer(EntityRendererProvider.Context ctx){super(ctx,new GriffonBossModel(),1.4F);}
    @Override protected void scale(GriffonBoss e,PoseStack pose,float partial){float s=16F*1.14F/7F;pose.scale(s,s,s);}
    @Override public ResourceLocation getTextureLocation(GriffonBoss e){return TEXTURE;}
}
