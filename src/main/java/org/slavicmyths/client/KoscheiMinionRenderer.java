package org.slavicmyths.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.slavicmyths.entity.boss.end.koschei.*;
/** Interim vanilla skeletal silhouette, full custom minion models are a separate pass. */
public final class KoscheiMinionRenderer extends MobRenderer<KoscheiMinion,SkeletonModel<KoscheiMinion>>{
    private static final ResourceLocation TEXTURE=ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    public KoscheiMinionRenderer(EntityRendererProvider.Context c){super(c,new SkeletonModel<>(c.bakeLayer(ModelLayers.SKELETON)),.5F);addLayer(new ItemInHandLayer<>(this,c.getItemInHandRenderer()));}
    @Override public ResourceLocation getTextureLocation(KoscheiMinion e){return TEXTURE;}
    public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(KoscheiContent.MINION.get(),KoscheiMinionRenderer::new);}
}
