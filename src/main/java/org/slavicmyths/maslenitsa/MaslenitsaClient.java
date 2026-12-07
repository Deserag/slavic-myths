package org.slavicmyths.maslenitsa;

import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaPreview;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid="slavicmyths",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class MaslenitsaClient {
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(MaslenitsaContent.PREVIEW.get(),Renderer::new);e.registerEntityRenderer(MaslenitsaContent.BOSS.get(),BossRenderer::new);}
 static final class Renderer extends EntityRenderer<MaslenitsaPreview>{
  private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/maslenitsa_white.png");
  Renderer(EntityRendererProvider.Context c){super(c);shadowRadius=.9F;}
  @Override public ResourceLocation getTextureLocation(MaslenitsaPreview e){return WHITE;}
  @Override public void render(MaslenitsaPreview e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
   pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
   VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var matrix=pose.last();
   for(var f:MaslenitsaMesh.frame(e.form(),e.animationTime(partial),e.motion())){
    var normal=f.b().sub(f.a()).cross(f.c().sub(f.a())).unit();int l=f.luminous()?0xF000F0:light;
    vertex(vc,matrix,f.a(),normal,0,0,f.color(),l);vertex(vc,matrix,f.b(),normal,0,1,f.color(),l);vertex(vc,matrix,f.c(),normal,1,1,f.color(),l);vertex(vc,matrix,f.d(),normal,1,0,f.color(),l);
   }
   pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
  }
  static void vertex(VertexConsumer out,PoseStack.Pose m,MaslenitsaMesh.V v,MaslenitsaMesh.V n,float u,float w,int color,int light){
   out.addVertex(m,(float)v.x(),(float)v.y(),(float)v.z()).setColor(color).setUv(u,w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m,(float)n.x(),(float)n.y(),(float)n.z());
  }
 }
 static final class BossRenderer extends EntityRenderer<MaslenitsaBoss>{
  BossRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.1F;}
  @Override public ResourceLocation getTextureLocation(MaslenitsaBoss e){return Renderer.WHITE;}
  @Override public void render(MaslenitsaBoss e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
   if(e.isInvisible())return;
   pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
   VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(Renderer.WHITE));var matrix=pose.last();
   for(var f:(e.isDeadOrDying()?MaslenitsaMesh.deathFrame(e.form(),e.deathAge(partial)):MaslenitsaMesh.combatFrame(e.form(),e.tickCount+partial,e.skill().id,e.age(partial),e.walkAnimation.speed(partial)>.04F))){
    var n=f.b().sub(f.a()).cross(f.c().sub(f.a())).unit();int l=f.luminous()?0xF000F0:light;
    Renderer.vertex(vc,matrix,f.a(),n,0,0,f.color(),l);Renderer.vertex(vc,matrix,f.b(),n,0,1,f.color(),l);Renderer.vertex(vc,matrix,f.c(),n,1,1,f.color(),l);Renderer.vertex(vc,matrix,f.d(),n,1,0,f.color(),l);
   }
   pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
  }
 }
 private MaslenitsaClient(){}
}
