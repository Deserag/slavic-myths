package org.slavicmyths.client;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import org.slavicmyths.entity.boss.badlands.GoldLizard;
import static org.slavicmyths.entity.boss.badlands.rules.GoldLizardRules.*;
public final class GoldLizardModel extends EntityModel<GoldLizard>{
 private static final float U=6;
 private final FolkModelGeometry g=new FolkModelGeometry();
 private final ModelPart root=g.part(256,256);
 private final ModelPart body,head,jaw;
 private final ModelPart[] legs=new ModelPart[4],tail=new ModelPart[8];
 private final List<ModelPart> plates=new ArrayList<>();
 private ModelPart part(ModelPart p,double x,double y,double z){ModelPart q=g.part(256,256);q.setPos((float)(y*U),(float)(-z*U),(float)(x*U));g.attach(p,q);return q;}
 private ModelPart b(ModelPart p,int c,double x,double y,double z,double l,double w,double h,double pitch,double bank,boolean armor){ModelPart q=part(p,x,y,z);q.xRot=(float)pitch;q.zRot=(float)bank;g.box(q,(c%4)*64,(c/4)*64,(float)(-w*U/2),(float)(-h*U/2),(float)(-l*U/2),(float)(w*U),(float)(h*U),(float)(l*U));if(armor)plates.add(q);return q;}
 private ModelPart b(ModelPart p,int c,double x,double y,double z,double l,double w,double h){return b(p,c,x,y,z,l,w,h,0,0,false);}
 public GoldLizardModel(){
  root.setPos(0,24,0);body=part(root,0,0,0);
  double[][] torso={{-1.65,2.1,1.65,2.18,1.4},{-.65,2.55,1.85,2.05,1.5},{.55,2.48,1.75,2,1.5},{1.6,1.95,1.55,1.99,1.35}};
  for(double[] t:torso)b(body,0,t[0],0,t[3],t[4],t[1],t[2]);
  for(int i=0;i<7;i++){double x=-1.9+i*3.8/6;b(body,4,x,0,1.38,.62,1.72-.13*Math.abs(x),.40);}
  head=part(body,-1.65,0,2.22);b(head,0,-.40,0,.60,1.4,1.6,1.4,-.75,0,false);b(head,2,-.95,0,1.10,1.04,1.36,1.13,-.65,0,false);
  for(int i=0;i<4;i++)b(head,4,-.63-.2*i,0,.03+.29*i,.47,1.26-.06*i,.43,-.4,0,false);
  b(head,0,-1.45,0,1.33,1.35,1.4,1.08);b(head,2,-2.15,0,1.4,1.2,1.1,.66);b(head,2,-2.64,0,1.37,.38,1.05,.48);b(head,6,-2.11,0,1.065,1.15,.88,.13);
  jaw=part(head,-1.47,0,.88);b(jaw,4,-.65,0,-.22,1.37,1.03,.30,-.14,0,false);b(jaw,7,-.66,0,-.08,.74,.50,.08);
  for(int s:new int[]{-1,1}){for(int i=0;i<6;i++){double x=-2.57+i*.174;b(head,5,x,s*.40,1.05,.13,.14,i==0||i==3?.23:.16);b(jaw,5,x+1.52,s*.37,-.07,.12,.13,.15);}
   b(head,6,-1.69,s*.704,1.54,.39,.075,.29);b(head,3,-1.74,s*.755,1.55,.23,.05,.19);b(head,6,-1.75,s*.787,1.55,.065,.017,.155);b(head,1,-1.63,s*.76,1.72,.58,.2,.17);b(head,6,-2.58,s*.46,1.57,.15,.16,.045);
   for(int i=0;i<3;i++)b(head,2,-1.29+.23*i,s*(.70+.06*i),1.30-.2*i,.60,.24,.31,-.22,0,true);}
  for(int i=0;i<3;i++)b(head,8,-1.67+i*.34,0,1.85-i*.02,.51,1.23,.20,.10,0,true);
  for(int i=0;i<8;i++){double x=-1.98+i*.54,r=1.49-.20*Math.abs(x)/2;for(int k=0;k<5;k++){double a=Math.toRadians(-67+33.5*k);b(body,(i+k)%3==0?2:8,x+(k%2==1?.13:0),Math.sin(a)*r,2.28+Math.cos(a)*(1.02-.08*Math.abs(x)),.89,.88,.27,-.15,-a,true);}}
  for(int s:new int[]{-1,1})for(int i=0;i<6;i++){double x=-1.6+i*.61;b(body,i%3==0?8:2,x,s*(1.32-.09*Math.abs(x)),1.78,.80,.54,.19,-.14,-s*1.37,true);}
  for(int i=0;i<4;i++)for(int s=-1;s<=1;s++)b(head,8,-1.07+i*.24,s*.46,1.74-i*.19-Math.abs(s)*.18,.66,.62,.22,-.55,-s*.45,true);
  for(int i=0;i<4;i++){int s=i<2?-1:1;boolean f=i%2==0;double x=f?-1.48:1.43,z=f?2.22:1.93;ModelPart l=legs[i]=part(body,x,s*.94,z);b(l,0,f?.08:-.15,s*.29,-.48,1,1,1.13,0,s*.43,false);b(l,1,f?-.05:-.12,s*.63,-1.08,.83,.77,1.06,0,s*.12,false);b(l,8,0,s*.16,.02,1.07,1.12,.40,-.13,-s*.41,true);
   for(int k=0;k<3;k++)b(l,8,(f?.08:-.10)-.09*k,s*(.52+k*.10),1.78-k*.37-z,.85-.08*k,.56,.45,-.12,-s*.48,true);
   double px=f?-.41:-.04,py=s*.72;b(l,1,px,py,.30-z,.94,.94,.55);b(l,0,px-.15,py,.41-z,.68,.92,.28);for(int k=-1;k<=1;k++)b(l,5,px-.58,py+k*.3,.22-z,.59,.23,.34,-.08,0,false);}
  double[][] pts={{1.90,0,2},{2.55,0,1.91},{3.18,.06,1.82},{3.78,.18,1.84},{4.32,.38,1.96},{4.83,.62,2.20},{5.20,.87,2.52},{5.43,1.06,2.89},{5.52,1.13,3.24}};
  for(int i=0;i<8;i++){double[] a=pts[i],e=pts[i+1];double dx=e[0]-a[0],dy=e[1]-a[1],dz=e[2]-a[2],len=Math.sqrt(dx*dx+dy*dy+dz*dz),w=1.42-.115*i,h=1.10-.07*i;ModelPart p=tail[i]=part(i==0?body:tail[i-1],i==0?a[0]:a[0]-pts[i-1][0],i==0?a[1]:a[1]-pts[i-1][1],i==0?a[2]:a[2]-pts[i-1][2]);b(p,1,dx*.5,dy*.5,dz*.5,len+.12,w,h);
   for(int k=-1;k<=1;k++){double ang=k*1.13;b(p,8,dx*.5,dy*.5+Math.sin(ang)*w*.45,dz*.5+Math.cos(ang)*h*.48,len+.20,w*.58,.22,-.12,-ang,true);}}
  double[][] crystals={{-1.54,-.74,3.10,.27},{-.36,.1,3.40,.32},{.82,-.15,3.30,.24},{1.56,.64,2.91,.24}};for(double[] a:crystals)for(int k=0;k<3;k++)b(body,3,a[0]+.16*k,a[1]+.06*(k%2),a[2]+.04*k,a[3]*.70,a[3]*.67,a[3]*(k==1?1.28:1),.2+.11*k,0,true);
 }
 private static float smooth(float a){a=Math.clamp(a,0,1);return a*a*(3-2*a);}
 private static float pulse(float t,float a,float b,float c){return t<b?smooth((t-a)/(b-a)):1-smooth((t-b)/(c-b));}
 @Override public void setupAnim(GoldLizard e,float walk,float amount,float age,float yaw,float pitch){
  int a=e.action();float t=Math.clamp((e.actionAge()+Math.clamp(age-e.tickCount,0,1))/duration(a),0,1);root.visible=!e.underground();body.xRot=body.yRot=body.zRot=0;body.y=0;head.xRot=jaw.xRot=0;head.z=-1.65F*U;float curl=0,sw=0,tp=0;
  for(int i=0;i<4;i++){legs[i].xRot=(float)Math.sin(walk*.8+(i==0||i==3?0:Math.PI))*amount*.32F;legs[i].zRot=0;legs[i].yScale=1;}
  switch(a){case BITE->{head.xRot=.32F*pulse(t,.05F,.45F,.8F);jaw.xRot=-.45F*pulse(t,.02F,.32F,.58F);head.z-=.8F*U*pulse(t,.30F,.47F,.8F);}case TAIL->{sw=-.75F*pulse(t,0,.32F,.45F)+1.2F*pulse(t,.35F,.53F,.95F);body.yRot=sw*.35F;}case CHARGE->{curl=smooth(t/.30F)*(1-smooth((t-.76F)/.22F));body.xRot=(float)(-Math.PI*2*Math.max(0,Math.min(1,(t-.31)/.44)));}case BURROW->{body.y=U*4*pulse(t,.12F,.42F,.75F);head.xRot=.42F*pulse(t,0,.20F,.46F);for(int i=0;i<4;i++)legs[i].xRot=(float)Math.sin(t*60+i*Math.PI)*.38F*pulse(t,0,.18F,.40F);}case QUAKE->{body.xRot=-.43F*pulse(t,.02F,.35F,.57F);legs[0].xRot=legs[2].xRot=-.38F*pulse(t,0,.35F,.5F);}case SCALES,TRANSITION->{body.yRot=(float)Math.sin(t*75)*.10F*pulse(t,0,.30F,.85F);}case RIFT->{tp=.65F*pulse(t,0,.30F,.47F)-.75F*pulse(t,.30F,.49F,.9F);}case DEATH->{body.zRot=1.1F*smooth(t);}default->{sw=(float)Math.sin(walk*.5)*amount*.12F;}}
  if(curl>0){head.xRot=-1.5F*curl;jaw.xRot=.2F*curl;for(int i=0;i<4;i++){legs[i].zRot=(i<2?1:-1)*.92F*curl;legs[i].yScale=1-.55F*curl;}}
  for(int i=0;i<8;i++){tail[i].yRot=sw*(.12F+i*.018F);tail[i].xRot=tp*.20F-.55F*curl;}
  for(int i=0;i<plates.size();i++){int rank=Math.floorMod(i*37+13,100);plates.get(i).visible=rank>=(e.phase()==1?0:e.phase()==2?40:82);}
 }
 @Override public void renderToBuffer(PoseStack pose,VertexConsumer out,int light,int overlay,int color){root.render(pose,out,light,overlay,color);}
}
