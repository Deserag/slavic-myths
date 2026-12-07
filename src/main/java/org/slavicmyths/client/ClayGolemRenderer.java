package org.slavicmyths.client;
import org.slavicmyths.entity.boss.badlands.geometry.ClayGolemPose;
import org.slavicmyths.entity.boss.badlands.geometry.ClayGolemGeometry;

import org.slavicmyths.entity.boss.badlands.ClayGolem;
import org.slavicmyths.entity.boss.badlands.ClayGolemMinion;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.slavicmyths.badlands.*;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.*;
public final class ClayGolemRenderer extends EntityRenderer<ClayGolem> {
 private static final ResourceLocation WHITE=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
 private static final int[][] FACES={{0,1,3,2},{4,6,7,5},{0,4,5,1},{1,5,7,3},{3,7,6,2},{2,6,4,0}};
 public ClayGolemRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=2.2F;}
 @Override public ResourceLocation getTextureLocation(ClayGolem b){return WHITE;}
 @Override public boolean shouldRender(ClayGolem b,Frustum f,double x,double y,double z){return b.shouldRender(x,y,z)&&f.isVisible(b.getBoundingBox().inflate(5,5,5));}
 @Override public void render(ClayGolem b,float yaw,float partial,PoseStack p,MultiBufferSource buffers,int light){
  p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));int overlay=b.hurtTime>0?OverlayTexture.pack(0,OverlayTexture.v(true)):OverlayTexture.NO_OVERLAY;
  mesh(p,buffers,light,overlay,b.pose(partial),b.mask(),b.action()==DEATH?b.progress(partial):0,b.action()==BURST?b.progress(partial):0,b.action()==TRANSITION?b.progress(partial):-1,b.action()==REBUILD?b.progress(partial):-1,(b.tickCount+partial)*.14F);
  p.popPose();super.render(b,yaw,partial,p,buffers,light);
 }
 private static void mesh(PoseStack stack,MultiBufferSource buffers,int light,int overlay,ClayGolemPose pose,int mask,float death,float burst,float transition,float rebuild,float pulse){
  var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));float[][] vertices=new float[8][3];ClayGolemPose.Prepared prepared=pose.prepare();int index=0,repair=-1;
  if(rebuild>=0)for(int z:new int[]{HEAVY,LIGHT,CHEST,HEAD,LEFT_LEG,RIGHT_LEG})if(!intact(mask,z)){repair=z;break;}
  for(float[] b:ClayGolemGeometry.BOXES){
   int id=index++;int zone=ClayGolemGeometry.zone(b);boolean visible=ClayGolemGeometry.visible(b,mask),falling=!visible&&transition>=0&&transition<.90F&&(zone==CHEST||zone==HEAD),restoring=!visible&&repair==zone&&rebuild>=0;
   if(!visible&&!falling&&!restoring)continue;
   int group=(int)b[7],color=ClayGolemGeometry.COLORS[(int)b[6]],packed=b[6]==5||b[6]==8||b[6]==9?LightTexture.FULL_BRIGHT:light;
   if(death>0&&group==9){packed=light;color=0xff672d23;}
   float cx=0,cy=0,cz=0;int bone=ClayGolemPose.resolveGroup(group,b[0]+b[3]*.5F,b[2]+b[5]*.5F);
   for(int j=0;j<8;j++){
    float[] v=vertices[j];prepared.point(bone,b[0]+((j&1)==0?0:b[3]),b[1]+((j&2)==0?0:b[4]),b[2]+((j&4)==0?0:b[5]),v);
    if(falling){float t=Math.max(0,(transition-.35F)/.55F);v[0]+=(float)Math.sin(id*2.7)*t*2;v[2]+=(float)Math.cos(id*3.1)*t*1.5F;v[1]=Math.max(.05F,v[1]-t*t*(3+(id%5)*.4F));}
    if(restoring){float t=Math.clamp(1-(rebuild-.25F)/.72F,0,1);v[0]+=(float)Math.sin(id*2.7)*t*1.8F;v[2]+=(float)Math.cos(id*3.1)*t*1.4F;v[1]+=t*(.3F+id%4*.18F);}
    if(death>0){v[0]+=(float)Math.sin(id*2.7)*death*1.7F;v[2]+=(float)Math.cos(id*3.1)*death*1.2F;v[1]=Math.max(.05F,v[1]-death*death*(3+(id%5)*.4F));}
    if(group==9&&death==0){float s=1+.035F*(float)Math.sin(pulse)+.2F*(float)Math.sin(burst*Math.PI);v[0]*=s;v[1]=5.4F+(v[1]-5.4F)*s;}
    cx+=v[0]/8;cy+=v[1]/8;cz+=v[2]/8;
   }for(int[] f:FACES)face(stack.last(),out,vertices,f,cx,cy,cz,color,packed,overlay);
  }
 }
 private static void face(PoseStack.Pose pose,VertexConsumer out,float[][] v,int[] f,float cx,float cy,float cz,int color,int light,int overlay){
  float[] a=v[f[0]],b=v[f[1]],c=v[f[2]];float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2],vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
  float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;boolean reverse=nx*(a[0]-cx)+ny*(a[1]-cy)+nz*(a[2]-cz)<0;
  float length=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(length<1e-7)return;float k=(reverse?-1:1)/length;nx*=k;ny*=k;nz*=k;
  for(int i=0;i<4;i++){float[] q=v[f[reverse?3-i:i]];out.addVertex(pose.pose(),q[0],q[1],q[2]).setColor(color).setUv(i==0||i==3?0:1,i<2?0:1).setOverlay(overlay).setLight(light).setNormal(pose,nx,ny,nz);}
 }
 private static void cube(PoseStack stack,VertexConsumer out,float x,float y,float z,float w,float h,float d,int color,int light){
  float[][] v=new float[8][];for(int j=0;j<8;j++)v[j]=new float[]{x+((j&1)==0?0:w),y+((j&4)==0?0:h),z+((j&2)==0?0:d)};
  for(int[] f:FACES)face(stack.last(),out,v,f,x+w/2,y+h/2,z+d/2,color,light,OverlayTexture.NO_OVERLAY);
 }
 public static final class Minion extends EntityRenderer<ClayGolemMinion>{
  public Minion(EntityRendererProvider.Context c){super(c);shadowRadius=.35F;}
  @Override public ResourceLocation getTextureLocation(ClayGolemMinion m){return WHITE;}
  @Override public void render(ClayGolemMinion m,float yaw,float partial,PoseStack p,MultiBufferSource b,int light){
   p.pushPose();p.mulPose(Axis.YP.rotationDegrees(180-yaw));var out=b.getBuffer(RenderType.entityCutoutNoCull(WHITE));
   cube(p,out,-.24F,0,-.2F,.18F,.5F,.4F,0xff91472d,light);cube(p,out,.08F,0,-.2F,.18F,.5F,.4F,0xff91472d,light);
   cube(p,out,-.34F,.5F,-.28F,.68F,.67F,.56F,0xffbd7044,light);cube(p,out,-.23F,1.17F,-.22F,.46F,.4F,.44F,0xffaa5231,light);
   cube(p,out,-.16F,1.32F,-.245F,.32F,.09F,.05F,0xffff9c22,LightTexture.FULL_BRIGHT);
   cube(p,out,-.54F,.45F,-.22F,.2F,.68F,.44F,0xffa25230,light);cube(p,out,.34F,.45F,-.22F,.2F,.68F,.44F,0xffa25230,light);
   p.popPose();super.render(m,yaw,partial,p,b,light);
  }
 }
}
