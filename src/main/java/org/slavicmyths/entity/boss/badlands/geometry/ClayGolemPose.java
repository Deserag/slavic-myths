package org.slavicmyths.entity.boss.badlands.geometry;
import org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules;

/** Joint transforms follow the approved Python V1 keyframes; the same points drive rendering and hitboxes. */
public record ClayGolemPose(float heavy,float light,float leftLeg,float rightLeg,float twist,float lean,float lift,float heavyYaw) {
 public ClayGolemPose(float heavy,float light,float leftLeg,float rightLeg,float twist,float lean,float lift){this(heavy,light,leftLeg,rightLeg,twist,lean,lift,0);}

 /** Shape-preserving cubic Hermite: continuous velocity through keyframes, no overshoot. */
 private static float slope(float[] a,int i){
  if(i==0||i==a.length-2)return 0;
  float left=(a[i+1]-a[i-1])/(a[i]-a[i-2]),right=(a[i+3]-a[i+1])/(a[i+2]-a[i]);
  if(left*right<=0)return 0;
  return 2*left*right/(left+right);
 }
 private static float k(float t,float... a){
  for(int i=2;i<a.length;i+=2)if(t<=a[i]){
   float dt=a[i]-a[i-2],u=Math.clamp((t-a[i-2])/dt,0,1),u2=u*u,u3=u2*u;
   return (2*u3-3*u2+1)*a[i-1]+(u3-2*u2+u)*dt*slope(a,i-2)+(-2*u3+3*u2)*a[i+1]+(u3-u2)*dt*slope(a,i);
  }return a[a.length-1];
 }
 public static float ease(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
 public ClayGolemPose blend(ClayGolemPose to,float t){
  if(t<=0)return this;if(t>=1)return to;
  t=ease(t);return new ClayGolemPose(mix(heavy,to.heavy,t),mix(light,to.light,t),mix(leftLeg,to.leftLeg,t),mix(rightLeg,to.rightLeg,t),mix(twist,to.twist,t),mix(lean,to.lean,t),mix(lift,to.lift,t),mix(heavyYaw,to.heavyYaw,t));
 }
 private static float mix(float a,float b,float t){return a+(b-a)*t;}
 public float[] channels(){return new float[]{heavy,light,leftLeg,rightLeg,twist,lean,lift,heavyYaw};}
 public static ClayGolemPose from(float[] v){return new ClayGolemPose(v[0],v[1],v[2],v[3],v[4],v[5],v[6],v[7]);}
 /** Monotonic client playback: never rewind a visible attack on late AGE packets. */
 public static float advanceClock(float current,float authoritative,int duration){
  return Math.min(duration,current+Math.clamp(1+(authoritative-current-1)*.18F,.65F,1.35F));
 }
 /** Match the authored contact pose to the actual locked server release tick. */
 public static float contactProgress(int action,float age,int duration,int contact){
  float p=Math.clamp(age/Math.max(1,duration),0,1);
  float key=switch(action){case ClayGolemRules.SLAM,ClayGolemRules.SPIKES->.60F;case ClayGolemRules.SWEEP->.52F;case ClayGolemRules.THROW->.56F;case ClayGolemRules.GRAB,ClayGolemRules.WALL,ClayGolemRules.BURIAL->.55F;case ClayGolemRules.MINIONS->.64F;case ClayGolemRules.BURST->.60F;default->-1;};
  if(key<0||contact<=0||contact>=duration)return p;
  float pivot=contact/(float)duration;return p<=pivot?key*p/pivot:key+(1-key)*(p-pivot)/(1-pivot);
 }
 public static ClayGolemPose sample(int action,float progress,float walk,float amount){
  float p=Math.clamp(progress,0,1),w=(float)Math.sin(p*Math.PI),h=0,l=0,ll=0,rr=0,t=0,b=0,y=0,hy=0;
  switch(action){
   case ClayGolemRules.IDLE->{float moving=ease(amount/.16F),breath=(float)Math.sin(p*2*Math.PI)*(1-moving);ll=(float)Math.sin(walk*.6)*13*amount;rr=-ll;h=-ll*.6F+2*breath;l=-rr*.6F-2*breath;b=.8F*breath;}
   case ClayGolemRules.SLAM,ClayGolemRules.SPIKES->{h=k(p,0,0,.35F,-148,.48F,-125,.60F,-12,.83F,-12,1,0);b=k(p,0,0,.4F,-12,.6F,25,.83F,25,1,0);y=k(p,0,0,.42F,0,.6F,-.9F,.83F,-.9F,1,0);l=-20*w;}
   case ClayGolemRules.SWEEP->{h=-70*w;hy=k(p,0,0,.35F,-60,.52F,65,.7F,85,1,0);t=k(p,0,0,.35F,-25,.6F,35,1,0);}
   case ClayGolemRules.THROW->{l=k(p,0,0,.32F,85,.56F,-115,.71F,-75,1,0);b=k(p,0,0,.32F,-10,.56F,12,1,0);}
   case ClayGolemRules.GRAB,ClayGolemRules.BURIAL,ClayGolemRules.WALL,ClayGolemRules.MINIONS,ClayGolemRules.REBUILD->{l=-80*w;h=action==ClayGolemRules.REBUILD?-12*w:-25*w;b=5*w;}
   case ClayGolemRules.QUAKE->{float u=(p*3)%1;ll=u<.5F?-20*(float)Math.pow(Math.sin(Math.PI*u/.5),2):0;y=u>.45F&&u<.8F?-.22F*(float)Math.pow(Math.sin(Math.PI*(u-.45)/.35),2):0;}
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
 public static int resolveGroup(int group,float x,float z){return group==17?(x<-13?13:x>13?15:z<34?(x<0?0:1):8):group;}
 /** Precompute one affine transform per rigid group instead of trigonometry per cuboid vertex. */
 public Prepared prepare(){return new Prepared(this);}
 public static final class Prepared{
  private final float[][] m=new float[17][12];
  private Prepared(ClayGolemPose pose){
   for(int g=0;g<m.length;g++){
    float[] o=pose.point(g,0,0,0),x=pose.point(g,10,0,0),y=pose.point(g,0,10,0),z=pose.point(g,0,0,10),r=m[g];
    for(int i=0;i<3;i++){r[i*4]=(x[i]-o[i])*.1F;r[i*4+1]=(y[i]-o[i])*.1F;r[i*4+2]=(z[i]-o[i])*.1F;r[i*4+3]=o[i];}
   }
  }
  public void point(int group,float x,float y,float z,float[] out){float[] a=m[group];for(int i=0;i<3;i++){int j=i*4;out[i]=a[j]*x+a[j+1]*y+a[j+2]*z+a[j+3];}}
 }
 public float[] point(int group,float x,float y,float z){
  if(group==17)group=resolveGroup(group,x,z);
  float[] v=switch(group){case 0->rotate(x,y,z,-7,0,35,leftLeg,0);case 1->rotate(x,y,z,7,0,35,rightLeg,0);case 13,14->rotate(x,y,z,-16.5F,.5F,57.5F,heavy,0);case 15,16->rotate(x,y,z,16.5F,.5F,57.5F,light,0);default->new float[]{x,y,z};};
  if(group==13||group==14)v=rotate(v[0],v[1],v[2],-16.5F,.5F,57.5F,heavyYaw,2);
  if(group!=0&&group!=1){v=rotate(v[0],v[1],v[2],0,0,36,lean,0);v=rotate(v[0],v[1],v[2],0,0,36,twist,2);}
  return new float[]{v[0]*.1F,v[2]*.1F+(group==0||group==1?0:lift),v[1]*.1F};
 }
}
