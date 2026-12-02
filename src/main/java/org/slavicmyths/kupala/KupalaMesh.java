package org.slavicmyths.kupala;

import java.util.*;
import static java.lang.Math.*;
import static org.slavicmyths.kupala.KupalaRules.*;

/** Direct procedural port of approved Python V2: 104 joint hierarchy, weighted torso, hair and fabric. Units: model voxels. */
public final class KupalaMesh {
 public record V(double x,double y,double z){
  V add(V b){return v(x+b.x,y+b.y,z+b.z);} V sub(V b){return v(x-b.x,y-b.y,z-b.z);} V mul(double f){return v(x*f,y*f,z*f);}
  V cross(V b){return v(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);} double len(){return sqrt(x*x+y*y+z*z);}
  V unit(){double d=len();return d<1e-9?v(0,1,0):mul(1/d);}
 }
 public record Face(V a,V b,V c,V d,int color,boolean luminous){}
 private static V v(double x,double y,double z){return new V(x,y,z);}
 private static final V ZERO=v(0,0,0);
 private record M(V a,V b,V c){
  V at(V p){return a.mul(p.x).add(b.mul(p.y)).add(c.mul(p.z));}
  M times(M r){return new M(at(r.a),at(r.b),at(r.c));}
 }
 private static final M ID=new M(v(1,0,0),v(0,1,0),v(0,0,1));
 private static M rot(V r){
  double x=toRadians(r.x),y=toRadians(r.y),z=toRadians(r.z);
  M a=new M(v(1,0,0),v(0,cos(x),sin(x)),v(0,-sin(x),cos(x)));
  M b=new M(v(cos(y),0,-sin(y)),v(0,1,0),v(sin(y),0,cos(y)));
  M c=new M(v(cos(z),sin(z),0),v(-sin(z),cos(z),0),v(0,0,1));
  return c.times(b).times(a);
 }
 private record Bone(String name,int parent,V rest){}
 private record T(M m,V p){V at(V local){return p.add(m.at(local));}}
 private record Weight(int bone,V local,double w){}
 private record Point(List<Weight> weights){V at(T[] t){V p=ZERO;for(var w:weights)p=p.add(t[w.bone].at(w.local).mul(w.w));return p;}}
 private record Quad(Point a,Point b,Point c,Point d,int color,boolean lit,boolean foot){}
 private static final List<Bone> B=new ArrayList<>();
 private static final Map<String,Integer> IDX=new LinkedHashMap<>();
 private static final List<Quad> Q=new ArrayList<>();
 private static final int SKIN=0xcda37c,DARK=0xa87554,LINEN=0xe9dfc5,SEAM=0xb7ad8e,GREEN=0x355844,TROUSER=0x3c514e,LEATHER=0x463628,GOLD=0xd3a75c,RED=0x9d3e2b,HAIR=0x4c322b,HILITE=0x77513a,FIRE=0xed6b24,WATER=0x238eaf;
 private static V remap(String n,V p){
  if(n.equals("head")||n.equals("jaw")||n.startsWith("hair"))return v(p.x*.81,62+(p.y-62)*.86,p.z*.84);
  if(n.matches("[LR](cl|upper|elbow|twist|hand|finger.*|tip.*|end.*|thumb.*|sword)"))return p.add(v(n.startsWith("L")?-2.6:2.6,0,0));
  return p;
 }
 private static String bone(String n,String par,double x,double y,double z){IDX.put(n,B.size());B.add(new Bone(n,par==null?-1:IDX.get(par),remap(n,v(x,y,z))));return n;}
 private static Point point(String n,V p){int id=IDX.get(n);return new Point(List.of(new Weight(id,remap(n,p).sub(B.get(id).rest),1)));}
 private static Point blend(Point a,Point b,double t){
  var ws=new ArrayList<Weight>(a.weights.size()+b.weights.size());for(var w:a.weights)if(t<1)ws.add(new Weight(w.bone,w.local,w.w*(1-t)));for(var w:b.weights)if(t>0)ws.add(new Weight(w.bone,w.local,w.w*t));return new Point(List.copyOf(ws));
 }
 private static double smooth(double t){t=clamp(t,0,1);return t*t*(3-2*t);}
 private static void q(Point a,Point b,Point c,Point d,int col,boolean lit,boolean foot){Q.add(new Quad(a,b,c,d,0xff000000|col,lit,foot));}
 private static boolean lit(int c){return c==FIRE||c==WATER||c==0xffe07d||c==0xa3ebeb;}
 private static final int[][] SIDES={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
 private static void box(String n,double x,double y,double z,double w,double h,double d,int c){box(n,x,y,z,w,h,d,c,0);}
 private static void box(String n,double x,double y,double z,double w,double h,double d,int c,double yaw){
  M r=rot(v(0,yaw,0));Point[] ps=new Point[8];int i=0;
  for(double a:new double[]{-.5,.5})for(double b:new double[]{-.5,.5})for(double e:new double[]{-.5,.5})ps[i++]=point(n,r.at(v(a*w,b*h,e*d)).add(v(x,y,z)));
  for(int[] f:SIDES)q(ps[f[0]],ps[f[1]],ps[f[2]],ps[f[3]],c,lit(c),n.endsWith("ankle")||n.endsWith("toe"));
 }
 private static void rigid(String n,V a,V b,V c,V d,int col){q(point(n,a),point(n,b),point(n,c),point(n,d),col,lit(col),false);}
 private interface Color {int at(int j,int k);}
 private static void surface(Point[][] p,Color color){
  for(int j=0;j<p.length-1;j++)for(int k=0;k<p[j].length;k++){int z=(k+1)%p[j].length;q(p[j][k],p[j][z],p[j+1][z],p[j+1][k],color.at(j,k),false,false);}
 }
 static {
  bone("root",null,0,0,0);bone("pelvis","root",0,35,0);bone("waist","pelvis",0,41,0);bone("spine","waist",0,47,0);bone("chest","spine",0,54,0);bone("neck","chest",0,62,0);bone("head","neck",0,68,0);bone("jaw","head",0,69,0);
  box("pelvis",0,35,0,18,8,11,TROUSER);box("neck",0,63,0,7,5,7,SKIN);box("pelvis",0,39.2,0,19,3.8,12.7,GREEN);box("pelvis",0,39.2,6.6,4.4,3.7,.7,GOLD);box("pelvis",0,39.2,7.05,2.4,1.8,.22,RED);
  double[] clothA={-.75,.75,2.35,3.93};
  for(int i=0;i<4;i++){double a=clothA[i],x=8.1*sin(a),z=5.7*cos(a);String p="pelvis";for(int j=0;j<3;j++)p=bone("cloth"+i+"_"+j,p,x*(1+j*.12),37-j*4,z*(1+j*.12));}
  box("head",0,73,0,17,15,15,SKIN);box("jaw",0,66.8,.2,14.2,3,13.4,SKIN);box("head",0,81,0,18,3.5,16,HAIR);box("head",0,72,-7.3,18,16,2.6,HAIR);
  for(int s:new int[]{-1,1}){
   box("head",s*8.15,75,-.7,2,10.8,15.2,HAIR);box("head",s*7.9,69.5,-4.8,2.7,8,6,HAIR);box("head",s*8.85,71,1.5,1.2,3.3,2.5,SKIN);
   box("head",s*3.65,74.1,7.57,4.3,1.75,.22,0x604536);box("head",s*3.65,74.1,7.73,3.4,1.2,.15,0xeee4ce);box("head",s*3.65,74.1,7.86,1.35,1.28,.13,s<0?0x54b8bf:0xeeb65b);box("head",s*3.65,76.1,7.61,4.5,.85,.25,HAIR);
  }
  box("head",0,72.1,8.05,1.8,3.4,1.5,DARK);box("jaw",0,68.1,7.65,4.2,.72,.24,0x8e4d3e);
  for(int i=0;i<7;i++)box("head",-7.2+i*2.35,79.8-.48*abs(i-3),6.9,2.5,3.5+.4*abs(i-3),2.1,i%2==0?HILITE:HAIR);
  for(int i=0;i<9;i++){double a=-.2+PI*1.12*i/8,x=8.4*cos(a),z=-7.8*sin(a);String p="head";for(int j=0;j<4;j++)p=bone("hair"+i+"_"+j,p,x*(1+.11*j),79-j*6.2,z-.55*j);}
  int[] flowers={0xf0e2c3,0xe6b14d,0xb95145};
  for(int i=0;i<20;i++){double a=i*2*PI/20,x=9*sin(a),z=8.1*cos(a);box("head",x,80.8,z,3.8,1.8,2.6,GREEN,toDegrees(a));box("head",x*1.05,82.1,z*1.05,2.5,2.2,1.6,0x527d3d,toDegrees(a+.6));if(i%3==0){box("head",x*1.05,83,z*1.05,2.7,2.3,2.6,flowers[i/3%3],toDegrees(a));box("head",x*1.06,84.25,z*1.06,1.15,.5,1.1,GOLD);}}
  for(int s:new int[]{-1,1})for(int j=0;j<4;j++)box("head",s*(7+j*.65),82+j*.9,-4.5-j*.45,2.2,1.1,2.9,0x658c47,s*20+j*8);
  for(int s:new int[]{-1,1}){
   String n=s<0?"L":"R",cl=bone(n+"cl","chest",s*8,59,0),up=bone(n+"upper",cl,s*13,57,0),el=bone(n+"elbow",up,s*15,44,0),tw=bone(n+"twist",el,s*16,38,0),ha=bone(n+"hand",tw,s*17,29,1);
   box(up,s*13.4,54,0,9,9,9.2,LINEN);box(up,s*14.1,49.5,0,7,6.8,7.2,SKIN);box(el,s*15,44,0,6.2,5,6.6,SKIN);box(el,s*15.6,40,0,5.5,7,5.5,SKIN);box(tw,s*16.5,35,0,5.1,6.5,5.4,LEATHER);box(tw,s*16.5,35,2.88,3.1,4.1,.24,s<0?WATER:FIRE);box(tw,s*16.5,37.5,0,5.4,1,5.7,GOLD);box(ha,s*17,30,0,5,5,4,SKIN);
   for(int i=0;i<4;i++){double x=s*17+(i-1.5)*1.12;String f=bone(n+"finger"+i,ha,x,28,1),t=bone(n+"tip"+i,f,x,26.5,1),e=bone(n+"end"+i,t,x,25.3,1);box(f,x,27.3,1,1,1.6,1.55,SKIN);box(t,x,25.9,1,1,1.4,1.45,SKIN);box(e,x,24.8,1,.9,1.15,1.35,SKIN);}
   String th=bone(n+"thumb",ha,s*14.3,30,1),tt=bone(n+"thumbtip",th,s*14.4,28.5,2);box(th,s*14.4,29.3,1.5,1.45,1.8,1.5,SKIN);box(tt,s*14.4,27.9,2.1,1.3,1.5,1.4,SKIN);
   String thigh=bone(n+"thigh","pelvis",s*5.2,32,0),knee=bone(n+"knee",thigh,s*5.4,17,0),ank=bone(n+"ankle",knee,s*5.7,4,0),toe=bone(n+"toe",ank,s*5.7,2,4);
   box(thigh,s*5.2,25,0,9.3,14,10,TROUSER);box(knee,s*5.4,16,0,8.1,5.4,8.8,TROUSER);box(knee,s*5.5,10,0,7.4,12,8.4,LEATHER);box(knee,s*5.5,13,0,7.8,2.1,8.8,GREEN);box(knee,s*5.5,8,0,7.8,1.1,8.8,GOLD);box(ank,s*5.7,3,1,8,6,11,LEATHER);box(toe,s*5.7,1.6,5,8,3.2,5,LEATHER);
   String sword=bone(n+"sword",ha,s*17,29,1);int main=s<0?WATER:FIRE,bright=s<0?0xa3ebeb:0xffe07d,edge=s<0?0x235e83:0x9c3428;double x=s*17;
   box(sword,x,29,1,1.9,8.6,2,LEATHER);box(sword,x,33.7,1,3.1,2.2,3,GOLD);box(sword,x,24,1,10.1,1.9,3.1,edge);box(sword,x,24,1,7.5,1.05,3.3,GOLD);
   V[][] rings=new V[13][4];for(int j=0;j<=12;j++){double u=j/12.,y=23-42*u,w=(2.65-.55*u)*(u<.82?1:max(.08,(1-u)/.18)),d=.65*(1-.65*u);rings[j]=new V[]{v(x-w,y,1),v(x,y,1+d),v(x+w,y,1),v(x,y,1-d)};}
   for(int j=0;j<12;j++)for(int k=0;k<4;k++)rigid(sword,rings[j][k],rings[j+1][k],rings[j+1][(k+1)%4],rings[j][(k+1)%4],k%2==0?bright:main);
   for(int j=0;j<10;j++)box(sword,x,21-j*3.7,1.68,.46,2.9,.18,edge);
   for(int j=0;j<5;j++){double u=j/5.,off=(2.5-.5*u)*(u<.8?1:(1-u)/.2);box(sword,x+(j%2==0?1:-1)*(off+.23),20-37*u,1,.33,1.8,.65,main);}
  }
  double[][] profile={{39.8,9.4,6},{44,10.1,6},{49,12.3,6.8},{55,14.4,7.6},{59.7,14,6.9},{61.5,4,4}};
  Point[][] torso=new Point[27][40];
  for(int j=0;j<=26;j++){double y=39.8+(61.5-39.8)*j/26,rx=interp(profile,y,1),rz=interp(profile,y,2);
   for(int k=0;k<40;k++){double a=k*2*PI/40,u=sin(a),z0=cos(a),x=rx*signum(u)*pow(abs(u),.30),z=rz*signum(z0)*pow(abs(z0),.30);
    if(y>48&&y<59&&z0>0)z+=.65*max(0,1-abs(y-54)/6)*max(0,1-abs(x)/10);V p=v(x,y,z);torso[j][k]=blend(point("pelvis",p),point("chest",p),smooth((y-41)/5));
   }
  }
  surface(torso,(j,k)->{int d=min(k,39-k);if(j>=24&&d<2)return SKIN;if(j>=21&&d==0)return DARK;if(j>=20&&d==1)return j%2==0?GOLD:RED;if(j>=24&&d>=2&&d<=4)return j%2==0?GREEN:RED;if(j==1||j==2)return SEAM;return (k+j)%7==0?0xddd2b7:LINEN;});
  for(int i=0;i<4;i++){double a=clothA[i];Point[][] rings=new Point[13][4];for(int j=0;j<=12;j++){double u=j/12.,y=37.5-12*u,cx=8.1*sin(a)*(1+.24*u),cz=5.7*cos(a)*(1+.24*u),w=3.7+.35*u,ix=min(2,u*3);int k=(int)ix,l=min(2,k+1);double b=smooth(ix-k);double[][] corners={{-w,-.48},{w,-.48},{w,.48},{-w,.48}};
    for(int e=0;e<4;e++){double s=corners[e][0],d=corners[e][1];V p=v(cx+s*cos(a)+d*sin(a),y,cz-s*sin(a)+d*cos(a));rings[j][e]=blend(point("cloth"+i+"_"+k,p),point("cloth"+i+"_"+l,p),b);}}
   surface(rings,(j,k)->j==10?RED:j==11?GOLD:LINEN);
  }
  for(int i=0;i<9;i++){double a=-.2+PI*1.12*i/8,x=8.4*cos(a),z=-7.8*sin(a);Point[][] rings=new Point[17][8];
   for(int j=0;j<=16;j++){double u=j/16.,y=79-25*u,cx=x*(1+.17*u),cz=z-2.8*u,r=1.65-.55*u,ix=min(3,u*4);int k=(int)ix,l=min(3,k+1);double b=smooth(ix-k);for(int e=0;e<8;e++){double a2=e*2*PI/8;V p=v(cx+r*cos(a2),y,cz+r*.85*sin(a2));rings[j][e]=blend(point("head",p),blend(point("hair"+i+"_"+k,p),point("hair"+i+"_"+l,p),b),smooth(u/.15));}}
   surface(rings,(j,k)->k<2?HILITE:HAIR);
  }
 }
 private static double interp(double[][] p,double y,int c){for(int i=1;i<p.length;i++)if(y<=p[i][0]){double t=(y-p[i-1][0])/(p[i][0]-p[i-1][0]);return p[i-1][c]*(1-t)+p[i][c]*t;}return p[p.length-1][c];}
 private static void set(Map<String,V> p,String n,double x,double y,double z){p.put(n,v(x,y,z));}
 private static void set(Map<String,V> p,String n,double x){set(p,n,x,0,0);}
 private static Map<String,V> base(boolean display){
  Map<String,V> p=new HashMap<>();
  for(String n:new String[]{"L","R"}){int s=n.equals("L")?-1:1;for(int i=0;i<4;i++){set(p,n+"finger"+i,-45);set(p,n+"tip"+i,-60);set(p,n+"end"+i,-30);}set(p,n+"thumb",-30);set(p,n+"thumbtip",-35);
   if(display){set(p,n+"upper",-5,0,s*10);set(p,n+"elbow",-28);set(p,n+"hand",-30,0,s*7);set(p,n+"sword",-92,0,s*14);}
   else{set(p,n+"upper",n.equals("L")?-38:-29,0,s*20);set(p,n+"elbow",-66);set(p,n+"hand",-5,-s*12,0);set(p,n+"sword",-92,0,s*13);}
  }
  if(!display){set(p,"Lthigh",-23,0,-9);set(p,"Lknee",25);set(p,"Lankle",-2);set(p,"Rthigh",17,0,8);set(p,"Rknee",19);set(p,"Rankle",-36);set(p,"chest",-3,-10,0);set(p,"head",0,-5,0);}
  return p;
 }
 private static Map<String,V> mix(Map<String,V> a,Map<String,V> b,double t){Map<String,V> p=new HashMap<>();t=smooth(t);for(Bone n:B)p.put(n.name,a.getOrDefault(n.name,ZERO).mul(1-t).add(b.getOrDefault(n.name,ZERO).mul(t)));return p;}
 private static Map<String,V> swordPose(Strike strike,boolean impact){
  Map<String,V> p=base(false);String n=strike.element()==Element.WATER?"L":"R";int s=n.equals("R")?1:-1;
  for(String hand:strike.element()==Element.BOTH?new String[]{"L","R"}:new String[]{n}){
   int sign=hand.equals("R")?1:-1;
   double x=impact?-78:-32,y=impact?sign*20:-sign*15,z=impact?-sign*21:sign*47,el=impact?-19:-92,blade=impact?-6:-45,bz=impact?-sign*42:sign*10;
   switch(strike.arc()){
    case LOW->{x=impact?-42:-25;z=impact?-sign*28:sign*58;el=impact?-22:-75;blade=impact?24:-42;bz=impact?-sign*48:sign*12;}
    case DIAGONAL->{x=impact?-62:-95;z=impact?-sign*39:sign*32;el=impact?-18:-92;blade=impact?12:-48;bz=impact?-sign*36:sign*15;}
    case THRUST->{x=impact?-86:-30;z=impact?0:sign*10;el=impact?-6:-96;blade=impact?0:-38;bz=0;}
    case UPPER->{x=impact?-125:-15;z=impact?-sign*12:sign*30;el=impact?-18:-65;blade=impact?-12:20;bz=impact?-sign*12:0;}
    case OVERHEAD,SLAM->{x=impact?-55:-150;z=impact?sign*6:sign*18;el=impact?-15:-65;blade=impact?12:-35;bz=0;}
    case SPIN->{x=impact?-55:-45;z=impact?sign*62:sign*40;el=impact?-10:-60;blade=impact?0:-45;bz=impact?sign*15:0;}
    default->{}
   }
   set(p,hand+"upper",x,y,z);set(p,hand+"elbow",el);set(p,hand+"hand",0,0,0);set(p,hand+"sword",blade,0,bz);
  }
  set(p,"chest",strike.arc()==Arc.LOW?(impact?9:5):impact?3:-3,s*(impact?20:-19),0);set(p,"head",0,-s*(impact?18:-13),0);
  if(strike.arc()==Arc.THRUST){set(p,"Lthigh",impact?-38:-16);set(p,"Lknee",impact?35:25);set(p,"Lankle",impact?3:-9);set(p,"Rthigh",impact?30:14);set(p,"Rknee",impact?10:21);set(p,"Rankle",impact?-40:-35);}
  if(strike.arc()==Arc.LOW){set(p,"Lthigh",-35,0,-10);set(p,"Lknee",47);set(p,"Lankle",-12);set(p,"Rthigh",-15,0,10);set(p,"Rknee",41);set(p,"Rankle",-26);}
  return p;
 }
 private static Map<String,V> pose(int phase,double clock,Skill skill,double age,boolean walking,boolean aerial,double death){
  Map<String,V> p=base(skill==Skill.NONE&&!walking&&!aerial);
  if(death>=0){
   p=base(false);double k=smooth(death/28),f=smooth((death-24)/25);set(p,"pelvis",12*k,0,10*f);set(p,"chest",20*k+35*f,0,15*f);set(p,"head",22*k,0,0);
   for(String n:new String[]{"L","R"}){int s=n.equals("L")?-1:1;set(p,n+"thigh",-75*k,0,s*8*k);set(p,n+"knee",128*k);set(p,n+"ankle",-53*k);set(p,n+"upper",10*f,0,s*(12+25*f));set(p,n+"elbow",-12);set(p,n+"hand",0);set(p,n+"sword",20*f);}
   return p;
  }
  if(skill.guard){p=base(false);double a=smooth(age/5)*(1-smooth((age-16)/8));for(String n:new String[]{"L","R"}){int s=n.equals("L")?-1:1;set(p,n+"upper",-35,0,s*8);set(p,n+"elbow",-78);set(p,n+"sword",-72,0,-s*35*a);}if(skill.strikes.isEmpty())return p;}
  if(!skill.strikes.isEmpty()){
   for(Strike h:skill.strikes){double delta=age-h.tick();if(delta>=-8&&delta<=7){var wind=swordPose(h,false);var hit=swordPose(h,true);if(delta<-3)p=mix(p,wind,(delta+8)/5);else if(delta<=0)p=mix(wind,hit,(delta+3)/3);else p=mix(hit,p,delta/7);}}
   if(skill==Skill.FIRE_WHEEL||skill==Skill.WHIRLWIND){double turns=skill==Skill.FIRE_WHEEL?1:4;double end=skill==Skill.FIRE_WHEEL?25:49;set(p,"root",0,360*turns*smooth((age-7)/(end-7)),0);}
   if(skill.approach>0&&!skill.aerial&&age>7&&age<skill.strikes.getFirst().tick()-5){double stride=sin(age*.85);set(p,"Lthigh",30*stride);set(p,"Rthigh",-30*stride);set(p,"Lknee",max(0,-32*stride));set(p,"Rknee",max(0,32*stride));}
   if(skill.aerial&&age>8&&age<skill.duration-5){set(p,"Lthigh",-33);set(p,"Lknee",55);set(p,"Lankle",-12);set(p,"Rthigh",15);set(p,"Rknee",45);set(p,"Rankle",-28);}
  }else if(walking&&!skill.guard){double a=sin(clock*.42);for(String n:new String[]{"L","R"}){int s=n.equals("L")?-1:1;set(p,n+"thigh",s*32*a);set(p,n+"knee",max(0,-s*30*a));set(p,n+"ankle",-s*12*a);set(p,n+"upper",-18-s*16*a,0,s*15);set(p,n+"elbow",-40);}}
  for(int i=0;i<9;i++)for(int j=0;j<4;j++)set(p,"hair"+i+"_"+j,(walking?5:1.6)*sin(clock*.2+i*.5-j*.45),0,1.5*sin(clock*.15+i));
  for(int i=0;i<4;i++)for(int j=0;j<3;j++)set(p,"cloth"+i+"_"+j,(walking?7:2)*sin(clock*.35+i*PI-j*.6),0,1.5*sin(clock*.2+i));
  return p;
 }
 private static T[] transform(Map<String,V> p){
  T[] t=new T[B.size()];for(int i=0;i<t.length;i++){Bone b=B.get(i);M r=rot(p.getOrDefault(b.name,ZERO));if(b.name.equals("Lhand")||b.name.equals("Rhand"))r=r.times(rot(p.getOrDefault(b.name.substring(0,1)+"sword",ZERO)));if(b.name.endsWith("sword"))r=ID;
   if(b.parent<0)t[i]=new T(r,b.rest);else{T pr=t[b.parent];t[i]=new T(pr.m.times(r),pr.at(b.rest.sub(B.get(b.parent).rest)));}}
  return t;
 }
 public static int boneCount(){return B.size();}
 public static List<Face> frame(int phase,double clock,Skill skill,double age,boolean walking,boolean airborne,double death){
  if(death>=60)return List.of();
  T[] t=transform(pose(phase,clock,skill,age,walking,airborne,death));double floor=Double.POSITIVE_INFINITY;
  for(Quad q:Q)if(q.foot)for(Point pt:new Point[]{q.a,q.b,q.c,q.d})floor=min(floor,pt.at(t).y);if(!Double.isFinite(floor))floor=0;
  V offset=v(0,-floor,0);List<Face> out=new ArrayList<>(Q.size());double fade=death<0?0:smooth((death-40)/20);
  for(int i=0;i<Q.size();i++){Quad q=Q.get(i);if(fade>0&&((i*0x9e3779b9L)&65535)/65535.0<fade)continue;
   V a=q.a.at(t).add(offset).mul(.8),b=q.b.at(t).add(offset).mul(.8),c=q.c.at(t).add(offset).mul(.8),d=q.d.at(t).add(offset).mul(.8);
   out.add(new Face(a,b,c,d,q.color,q.lit&&death<0));
  }
  return out;
 }
 public static boolean attachedGrip(){T[] t=transform(base(false));for(String s:new String[]{"L","R"})if(t[IDX.get(s+"hand")].p.sub(t[IDX.get(s+"sword")].p).len()>1e-9)return false;return true;}
 private KupalaMesh(){}
}
