package org.slavicmyths.badlands;

/** Coordinates are those of approved Python V1: lateral X, depth Y, vertical Z, 10 units/block. */
public record ClayGolemPose(float heavy,float light,float leftLeg,float rightLeg,float twist,float lean,float lift) {
 public static ClayGolemPose sample(int action,float progress,float walk,float amount){
  float p=Math.clamp(progress,0,1), wave=(float)Math.sin(p*Math.PI), wind=(float)Math.sin(Math.min(1,p*2)*Math.PI);
  float h=0,l=0,ll=0,rr=0,t=0,b=0,y=0;
  switch(action){
   case ClayGolemRules.IDLE->{ll=(float)Math.sin(walk*.6)*18*amount;rr=-ll;h=-ll*.6F;l=-rr*.6F;}
   case ClayGolemRules.SLAM->{h=p<.43F?-150*wind:(p<.78F?32:32*(1-p)/.22F);b=19*wave;}
   case ClayGolemRules.SWEEP->{h=-38*wave;t=80*(p<.5F?-wind:wave);}
   case ClayGolemRules.SPIKES->{h=-105*wind;b=12*wave;}
   case ClayGolemRules.THROW->{l=-145*wind;t=-18*wave;}
   case ClayGolemRules.GRAB,ClayGolemRules.BURIAL,ClayGolemRules.WALL->{l=-95*wave;b=7*wave;}
   case ClayGolemRules.QUAKE->{ll=25*Math.abs((float)Math.sin(p*Math.PI*3));y=.14F*Math.abs((float)Math.sin(p*Math.PI*3));}
   case ClayGolemRules.MINIONS,ClayGolemRules.REBUILD->{h=-18*wave;l=-75*wave;}
   case ClayGolemRules.BURST->{h=-45*wave;l=-45*wave;b=-12*wave;}
   case ClayGolemRules.TRANSITION->{h=-20*wave;l=-20*wave;b=12*wave;}
   case ClayGolemRules.DEATH->{b=65*p;y=-p;}
  }return new ClayGolemPose(h,l,ll,rr,t,b,y);
 }
 public static float[] rotate(float x,float y,float z,float px,float py,float pz,float degrees,int axis){
  double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);
  x-=px;y-=py;z-=pz;
  return axis==0?new float[]{x+px,(float)(y*c-z*s)+py,(float)(y*s+z*c)+pz}:new float[]{(float)(x*c-y*s)+px,(float)(x*s+y*c)+py,z+pz};
 }
 public float[] point(int group,float x,float y,float z){
  float[] v=switch(group){case 0->rotate(x,y,z,-7,0,34,leftLeg,0);case 1->rotate(x,y,z,7,0,34,rightLeg,0);case 13,14->rotate(x,y,z,-15,0,59,heavy,0);case 15,16->rotate(x,y,z,15,0,59,light,0);default->new float[]{x,y,z};};
  if(group!=0&&group!=1){v=rotate(v[0],v[1],v[2],0,0,38,twist,2);v=rotate(v[0],v[1],v[2],0,0,38,lean,0);}
  return new float[]{v[0]*.1F,v[2]*.1F+lift,v[1]*.1F};
 }
}
