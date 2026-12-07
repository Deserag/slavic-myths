package org.slavicmyths.client;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;
public final class GriffonVultureRenderer extends MobRenderer<GriffonVulture,GriffonVultureModel>{
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/badlands/griffon_vulture.png");
    public GriffonVultureRenderer(EntityRendererProvider.Context ctx){super(ctx,new GriffonVultureModel(),.55F);}
    @Override public ResourceLocation getTextureLocation(GriffonVulture e){return TEXTURE;}
}
