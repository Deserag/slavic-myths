package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.badlands.GoldLizard;
public final class GoldLizardRenderer extends MobRenderer<GoldLizard,GoldLizardModel>{
 private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/gold_lizard.png");
 public GoldLizardRenderer(EntityRendererProvider.Context ctx){super(ctx,new GoldLizardModel(),1.7F);}
 @Override protected void scale(GoldLizard e,PoseStack pose,float partial){float s=16F/6F;pose.scale(s,s,s);}
 @Override public ResourceLocation getTextureLocation(GoldLizard e){return TEXTURE;}
}
