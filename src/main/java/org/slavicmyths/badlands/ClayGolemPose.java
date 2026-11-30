package org.slavicmyths.badlands;

/** Joint transforms follow the approved Python V1 keyframes; the same points drive rendering and hitboxes. */
public record ClayGolemPose(float heavy,float light,float leftLeg,float rightLeg,float twist,float lean,float lift,float heavyYaw) {
 public ClayGolemPose(float heavy,float light,float leftLeg,float rightLeg,float twist,float lean,float lift){this(heavy,light,leftLeg,rightLeg,twist,lean,lift,0);}

 private static float k(float t,float... keys){for(int i=2;i<keys.length;i+=2)if(t<=keys[i]){float f=Math.clamp((t-keys[i-2])/(keys[i]-keys[i-2]),0,1);return keys[i-1]+f*(keys[i+1]-keys[i-1]);}return keys[keys.length-1];}
 public static ClayGolemPose sample(int action,float progress,float walk,float amount){
  float p=Math.clamp(progress,0,1),w=(float)Math.sin(p*Math.PI),h=0,l=0,ll=0,rr=0,t=0,b=0,y=0,hy=0;
  switch(action){
   case ClayGolemRules.IDLE->{if(amount>.02F){ll=(float)Math.sin(walk*.6)*13*amount;rr=-ll;h=-ll*.6F;l=-rr*.6F;}else{h=2*(float)Math.sin(p*2*Math.PI);l=-h;b=.8F*(float)Math.sin(p*2*Math.PI);}}
   case ClayGolemRules.SLAM,ClayGolemRules.SPIKES->{h=k(p,0,0,.35F,-148,.48F,-125,.60F,-12,.83F,-12,1,0);b=k(p,0,0,.4F,-12,.6F,25,.83F,25,1,0);y=k(p,0,0,.42F,0,.6F,-.9F,.83F,-.9F,1,0);l=-20*w;}
   case ClayGolemRules.SWEEP->{h=-70*w;hy=k(p,0,0,.35F,-60,.52F,65,.7F,85,1,0);t=k(p,0,0,.35F,-25,.6F,35,1,0);}
   case ClayGolemRules.THROW->{l=k(p,0,0,.32F,85,.56F,-115,.71F,-75,1,0);b=k(p,0,0,.32F,-10,.56F,12,1,0);}
   case ClayGolemRules.GRAB,ClayGolemRules.BURIAL,ClayGolemRules.WALL,ClayGolemRules.MINIONS,ClayGolemRules.REBUILD->{l=-80*w;h=action==ClayGolemRules.REBUILD?-12*w:-25*w;b=5*w;}
   case ClayGolemRules.QUAKE->{float u=(p*3)%1;ll=u<.5F?-20*(float)Math.sin(Math.PI*u/.5):0;y=u>.45F&&u<.8F?-.22F*(float)Math.sin(Math.PI*(u-.45)/.35):0;}
   case ClayGolemRules.BURST->{h=-55*w;l=-65*w;b=-9*w;}
   case ClayGolemRules.TRANSITION->{h=-24*w;l=-32*w;b=-6*w;}
   case ClayGolemRules.DEATH->{b=k(p,0,0,.45F,22,1,75);y=k(p,0,0,.6F,-.9F,1,-2.7F);h=-25*w;l=-35*w;}
  }return new ClayGolemPose(h,l,ll,rr,t,b,y,hy);
 }
 public static float[] rotate(float x,float y,float z,float px,float py,float pz,float degrees,int axis){
  double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
  x-=px;y-=py;z-=pz;
  return axis==0?new float[]{x+px,(float)(y*c-z*s)+py,(float)(y*s+z*c)+pz}:new float[]{(float)(x*c-y*s)+px,(float)(x*s+y*c)+py,z+pz};
 }
 public float[] point(int group,float x,float y,float z){
  if(group==17)group=x<-13?13:x>13?15:z<34?(x<0?0:1):8;
  float[] v=switch(group){case 0->rotate(x,y,z,-7,0,35,leftLeg,0);case 1->rotate(x,y,z,7,0,35,rightLeg,0);case 13,14->rotate(x,y,z,-16.5F,.5F,57.5F,heavy,0);case 15,16->rotate(x,y,z,16.5F,.5F,57.5F,light,0);default->new float[]{x,y,z};};
  if(group==13||group==14)v=rotate(v[0],v[1],v[2],-16.5F,.5F,57.5F,heavyYaw,2);
  if(group!=0&&group!=1){v=rotate(v[0],v[1],v[2],0,0,36,lean,0);v=rotate(v[0],v[1],v[2],0,0,36,twist,2);}
  return new float[]{v[0]*.1F,v[2]*.1F+(group==0||group==1?0:lift),v[1]*.1F};
 }
}
