package org.slavicmyths.client;
import org.slavicmyths.entity.boss.badlands.geometry.BasiliskGeometry;

import org.slavicmyths.entity.boss.badlands.Basilisk;
import org.slavicmyths.entity.boss.badlands.BasiliskGuard;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.badlands.*;
public final class BasiliskRenderer extends EntityRenderer<Basilisk> {
 private static final ResourceLocation WHITE=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
 public BasiliskRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.6F;}
 @Override public ResourceLocation getTextureLocation(Basilisk b){return WHITE;}
 @Override public boolean shouldRender(Basilisk b,Frustum f,double x,double y,double z){return b.shouldRender(x,y,z)&&f.isVisible(b.getBoundingBox().inflate(8,4,8));}
 private static int tint(int color,double a){int r=(int)(((color>>16)&255)*(1-a)+133*a),g=(int)(((color>>8)&255)*(1-a)+135*a),b=(int)((color&255)*(1-a)+125*a);return 0xff000000|r<<16|g<<8|b;}
 @Override public void render(Basilisk b,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
  p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));var pose=b.pose(partial);var prepared=new BasiliskGeometry.Prepared(pose);int index=0,overlay=b.hurtTime>0?OverlayTexture.pack(0,OverlayTexture.v(true)):OverlayTexture.NO_OVERLAY;
  for(var f:BasiliskGeometry.FACES){int color=f.rgb(),g=f.group(),i=index++;boolean stone=(g==0||g==1||g==4)&&i%7<2;int rgb=tint(color,stone?.55*pose.stone():0),lit=(color==0xe4a32b||color==0xfff0ac)&&pose.glow()>.1?LightTexture.FULL_BRIGHT:light;
   var points=f.points();var a=prepared.point(points[0],g);
   if(points.length==4){var c=prepared.point(points[1],g);var d=prepared.point(points[2],g);var e=prepared.point(points[3],g);quad(out,p.last(),a,c,d,e,rgb,lit,overlay);}
   else for(int k=1;k+1<points.length;k++){var c=prepared.point(points[k],g);var d=prepared.point(points[k+1],g);quad(out,p.last(),a,c,d,d,rgb,lit,overlay);}
  }
  p.popPose();super.render(b,yaw,partial,p,buffers,light);
 }
 private static void quad(VertexConsumer out,PoseStack.Pose p,BasiliskGeometry.V a,BasiliskGeometry.V b,BasiliskGeometry.V c,BasiliskGeometry.V d,int rgb,int light,int overlay){
  var n=b.sub(a).cross(c.sub(a)).norm();BasiliskGeometry.V[] v={a,b,c,d};for(int i=0;i<4;i++){var q=v[i];out.addVertex(p.pose(),(float)q.x(),(float)q.y(),(float)q.z()).setColor(rgb).setUv(i==0||i==3?0:1,i<2?0:1).setOverlay(overlay).setLight(light).setNormal(p,(float)n.x(),(float)n.y(),(float)n.z());}
 }
 public static final class Guard extends EntityRenderer<BasiliskGuard>{
  private static final int[][] F={{0,1,3,2},{4,6,7,5},{0,4,5,1},{1,5,7,3},{3,7,6,2},{2,6,4,0}};
  public Guard(EntityRendererProvider.Context c){super(c);shadowRadius=.35F;}
  @Override public ResourceLocation getTextureLocation(BasiliskGuard b){return WHITE;}
  private void cube(PoseStack p,VertexConsumer out,double x,double y,double z,double w,double h,double d,int color,int light){
   var v=new BasiliskGeometry.V[8];for(int j=0;j<8;j++)v[j]=new BasiliskGeometry.V(x+((j&1)==0?0:w),y+((j&4)==0?0:h),z+((j&2)==0?0:d));for(int[] f:F)quad(out,p.last(),v[f[0]],v[f[1]],v[f[2]],v[f[3]],color,light,OverlayTexture.NO_OVERLAY);
  }
  @Override public void render(BasiliskGuard b,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));double walk=Math.sin((b.tickCount+partial)*.55)*Math.min(.2,b.getDeltaMovement().horizontalDistance());
   cube(p,out,-.23,0,-.13+walk,.2,.6,.27,0xff777972,light);cube(p,out,.03,0,-.13-walk,.2,.6,.27,0xff84847c,light);cube(p,out,-.31,.6,-.21,.62,.65,.42,0xff898982,light);cube(p,out,-.23,1.25,-.21,.46,.43,.42,0xff9a998f,light);cube(p,out,-.50,.65,-.13-walk,.18,.60,.28,0xff777972,light);cube(p,out,.32,.65,-.13+walk,.18,.60,.28,0xff777972,light);cube(p,out,-.16,1.45,-.22,.32,.06,.02,0xffe4a32b,LightTexture.FULL_BRIGHT);p.popPose();super.render(b,yaw,partial,p,buffers,light);}
 }
}
