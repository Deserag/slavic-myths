package org.slavicmyths.dozhinnik;

import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;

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
public final class DozhinnikClient {
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(DozhinnikContent.BOSS.get(),Renderer::new);}
 static final class Renderer extends EntityRenderer<DozhinnikBoss>{
  private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath("slavicmyths","textures/entity/maslenitsa_white.png");
  Renderer(EntityRendererProvider.Context c){super(c);shadowRadius=.5F;}
  @Override public ResourceLocation getTextureLocation(DozhinnikBoss e){return WHITE;}
  @Override public void render(DozhinnikBoss e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
   if(e.isInvisible())return;
   shadowRadius=e.form()==1?.5F:1.75F;
   pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.scale(1F/16,1F/16,1F/16);
   VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var matrix=pose.last();
   for(var f:DozhinnikMesh.frame(e.form(),e.tickCount+partial,e.walkAnimation.speed(partial)>.04F,e.skill(),e.age(partial),e.growth(),e.isDeadOrDying()?e.deathAge(partial):-1)){
    var n=f.b().sub(f.a()).cross(f.c().sub(f.a())).unit();int l=f.luminous()?0xF000F0:light;
    vertex(vc,matrix,f.a(),n,0,0,f.color(),l);vertex(vc,matrix,f.b(),n,0,1,f.color(),l);vertex(vc,matrix,f.c(),n,1,1,f.color(),l);vertex(vc,matrix,f.d(),n,1,0,f.color(),l);
   }
   pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
  }
  static void vertex(VertexConsumer out,PoseStack.Pose m,DozhinnikMesh.V v,DozhinnikMesh.V n,float u,float w,int color,int light){
   out.addVertex(m,(float)v.x(),(float)v.y(),(float)v.z()).setColor(color).setUv(u,w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m,(float)n.x(),(float)n.y(),(float)n.z());
  }
 }
 private DozhinnikClient(){}
}
