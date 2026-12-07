package org.slavicmyths.badlands.kingdom;

import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;

import net.minecraft.client.model.IronGolemModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
public final class MalachiteGuardClient {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/malachite_guard.png");
    public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MalachiteGuard.TYPE.get(),Renderer::new);}
    private static final class Renderer extends MobRenderer<MalachiteGuard,IronGolemModel<MalachiteGuard>> {
        Renderer(EntityRendererProvider.Context c){super(c,new IronGolemModel<>(c.bakeLayer(ModelLayers.IRON_GOLEM)),.38F);}
        @Override protected void scale(MalachiteGuard entity,PoseStack pose,float partial){pose.scale(.55F,.55F,.55F);}
        @Override public ResourceLocation getTextureLocation(MalachiteGuard entity){return TEXTURE;}
    }
}
