package org.slavicmyths.kupala;

import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;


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
public final class KupalaClient {
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(KupalaContent.BOSS.get(),Renderer::new);}
 static final class Renderer extends EntityRenderer<KupalaBoss>{
  private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/maslenitsa_white.png");
  Renderer(EntityRendererProvider.Context c){super(c);shadowRadius=.75F;}
  @Override public ResourceLocation getTextureLocation(KupalaBoss e){return WHITE;}
  @Override public void render(KupalaBoss e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
   if(e.isInvisible())return;
   pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
   VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var matrix=pose.last();
   for(var f:KupalaMesh.frame(e.form(),e.tickCount+partial,e.skill(),e.age(partial),e.walkAnimation.speed(partial)>.04F,!e.onGround(),e.isDeadOrDying()?e.deathAge(partial):-1)){
    var n=f.b().sub(f.a()).cross(f.c().sub(f.a())).unit();int l=f.luminous()?0xF000F0:light;
    vertex(vc,matrix,f.a(),n,0,0,f.color(),l);vertex(vc,matrix,f.b(),n,0,1,f.color(),l);vertex(vc,matrix,f.c(),n,1,1,f.color(),l);vertex(vc,matrix,f.d(),n,1,0,f.color(),l);
   }
   pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
  }
  static void vertex(VertexConsumer out,PoseStack.Pose m,KupalaMesh.V v,KupalaMesh.V n,float u,float w,int color,int light){
   out.addVertex(m,(float)v.x(),(float)v.y(),(float)v.z()).setColor(color).setUv(u,w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m,(float)n.x(),(float)n.y(),(float)n.z());
  }
 }
 private KupalaClient(){}
}
