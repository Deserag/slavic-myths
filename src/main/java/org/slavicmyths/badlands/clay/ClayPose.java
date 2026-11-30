package org.slavicmyths.badlands.clay;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.badlands.clay.ClayRules.*;
import static org.slavicmyths.badlands.clay.ClayGeometry.*;
/** Shared renderer/server cuboid transformations; normalized keyframes from approved Python prototype. */
public record ClayPose(double heavy,double light,double sweep,double pitch,double twist,double drop,double leftLeg,double rightLeg,double damage) {
 private static double k(double t,double... keys){for(int i=2;i<keys.length;i+=2)if(t<=keys[i]){double f=Math.clamp((t-keys[i-2])/(keys[i]-keys[i-2]),0,1);return keys[i-1]+f*(keys[i+1]-keys[i-1]);}return keys[keys.length-1];}
 public static ClayPose sample(int a,double t){
  t=Math.clamp(t,0,1);double w=Math.sin(Math.PI*t),h=0,l=0,s=0,p=0,y=0,d=0,ll=0,rl=0,damage=0;
  switch(a){
   case IDLE->{h=2*Math.sin(t*2*Math.PI);l=-h;p=.8*Math.sin(t*2*Math.PI);}
   case WALK->{ll=13*Math.sin(t*2*Math.PI);rl=-ll;h=-ll*.6;l=-rl*.6;}
   case SLAM,SPIKES->{h=k(t,0,0,.35,-148,.48,-125,.60,-12,.83,-12,1,0);p=k(t,0,0,.4,-12,.6,25,.83,25,1,0);d=k(t,0,0,.42,0,.6,-.9,.83,-.9,1,0);l=-20*w;}
   case SWEEP->{h=-70*w;s=k(t,0,0,.35,-60,.52,65,.7,85,1,0);y=k(t,0,0,.35,-25,.6,35,1,0);}
   case THROW->{l=k(t,0,0,.32,85,.56,-115,.71,-75,1,0);p=k(t,0,0,.32,-10,.56,12,1,0);}
   case GRAB,BURIAL,WALL,MINIONS,RECONSTRUCT->{l=-80*w;h=-25*w;p=5*w;if(a==RECONSTRUCT){damage=k(t,0,1,.45,1,.8,0,1,0);h=-12*w;}}
   case QUAKE->{double u=(t*3)%1;ll=u<.5?-20*Math.sin(Math.PI*u/.5):0;d=u>.45&&u<.8?-.22*Math.sin(Math.PI*(u-.45)/.35):0;}
   case BURST->{h=-55*w;l=-65*w;p=-9*w;damage=.6;}
   case PHASE->{damage=k(t,0,0,.35,0,.8,.7,1,.7);h=-24*w;l=-32*w;p=-6*w;}
   case DEATH->{damage=k(t,0,.25,.85,1,1,1);p=k(t,0,0,.45,22,1,75);d=k(t,0,0,.6,-.9,1,-2.7);h=-25*w;l=-35*w;}
  }
  return new ClayPose(h,l,s,p,y,d,ll,rl,damage);
 }
 private static Vec3 rotate(Vec3 v,Vec3 o,double x,double y){
  double a=Math.toRadians(x),b=Math.toRadians(y),c=Math.cos(a),s=Math.sin(a),e=Math.cos(b),f=Math.sin(b);
  Vec3 q=v.subtract(o);double yy=q.y*c-q.z*s,zz=q.y*s+q.z*c;
  return o.add(q.x*e+zz*f,yy,-q.x*f+zz*e);
 }
 public Vec3 transform(Vec3 v,int g){
  if(g==HEAVY||g==HEAVY_HAND)v=rotate(v,new Vec3(-1.65,5.75,-.05),heavy,sweep);
  if(g==LIGHT||g==LIGHT_HAND)v=rotate(v,new Vec3(1.65,5.75,-.05),light,0);
  if(g==LEFT_LEG||g==RIGHT_LEG){v=rotate(v,new Vec3(g==LEFT_LEG?-.7:.7,3.5,0),g==LEFT_LEG?leftLeg:rightLeg,0);return v;}
  return rotate(v,new Vec3(0,3.6,0),pitch,twist).add(0,drop,0);
 }
 public static int region(ClayGeometry.Cuboid c){
  int g=c.group();
  if(g==HEAVY||g==HEAVY_HAND)return 3;
  if(g==LIGHT||g==LIGHT_HAND)return 4;
  if(g==LEFT_LEG)return 5;if(g==RIGHT_LEG)return 6;
  if(g==HEAD||g==NECK)return 0;if(g==CORE)return 2;
  if(g==CHEST){double x=c.x()+c.w()*.5,y=c.y()+c.h()*.5;return x<-.55?7:x>.55?8:y>5.85?9:10;}
  return 1;
 }
 public static boolean visible(ClayGeometry.Cuboid c,int i,int stage,int mask){
  int region=region(c);
  if((region==3||region==4)&&(mask&(1<<region))!=0)return false;
  boolean plate=c.group()==CHEST||c.group()==BACK||c.group()==HIP||c.group()==BELT||c.group()==TABARD;
  return !plate||((i*73)%101)>=stage*21;
 }
}
