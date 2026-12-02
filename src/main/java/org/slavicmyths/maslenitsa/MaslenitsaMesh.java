package org.slavicmyths.maslenitsa;

import java.util.*;
import static java.lang.Math.*;

/** CPU geometry, in Minecraft model units (16 per block). No client or world dependency. */
public final class MaslenitsaMesh {
 public record V(double x,double y,double z){
  V add(V o){return new V(x+o.x,y+o.y,z+o.z);} V sub(V o){return new V(x-o.x,y-o.y,z-o.z);}
  V mul(double k){return new V(x*k,y*k,z*k);} V mix(V o,double k){return mul(1-k).add(o.mul(k));}
  double dot(V o){return x*o.x+y*o.y+z*o.z;} V cross(V o){return new V(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x);}
  V unit(){double n=sqrt(dot(this));return n<1e-8?new V(0,1,0):mul(1/n);}
 }
 record Bone(String name,int parent,V pivot){}
 record Box(int bone,V center,V size,int color,double yaw){}
 record Model(List<Bone> bones,List<Box> boxes,Map<String,Integer> ids){}
 public record Face(V a,V b,V c,V d,int color,boolean luminous){}
 static V v(double x,double y,double z){return new V(x,y,z);}
 static final double TAU=2*PI;
 static final int[][] FACES={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
 static final V[] UNIT={v(-.5,-.5,-.5),v(-.5,-.5,.5),v(-.5,.5,-.5),v(-.5,.5,.5),v(.5,-.5,-.5),v(.5,-.5,.5),v(.5,.5,-.5),v(.5,.5,.5)};
 static final class Builder{
  final List<Bone> bones=new ArrayList<>();final List<Box> boxes=new ArrayList<>();final Map<String,Integer> ids=new LinkedHashMap<>();
  String bone(String n,String p,double x,double y,double z){ids.put(n,bones.size());bones.add(new Bone(n,p==null?-1:ids.get(p),v(x,y,z)));return n;}
  void box(String b,double x,double y,double z,double w,double h,double d,int c){box(b,x,y,z,w,h,d,c,0);}
  void box(String b,double x,double y,double z,double w,double h,double d,int c,double yaw){boxes.add(new Box(ids.get(b),v(x,y,z),v(w,h,d),c,yaw));}
  Model finish(){return new Model(List.copyOf(bones),List.copyOf(boxes),Map.copyOf(ids));}
 }
 static int pick(int form,int a,int b,int c){return form==1?a:form==2?b:c;}
 static Model build(int f){
  Builder b=new Builder();
  int skin=pick(f,0xd9b78a,0x815141,0x3a343b),shade=pick(f,0xba9264,0x5b382e,0x29262d),red=pick(f,0xa72c2e,0x692529,0x4a3339),light=pick(f,0xd54736,0xa33d2a,0x73504a),white=pick(f,0xe8dbc1,0xa18c72,0x645b56),gold=pick(f,0xdab153,0xf5a441,0xef8b38),hair=pick(f,0xbd8b46,0x7d492e,0x39343e),hi=pick(f,0xe5bf75,0xe78e41,0x71534c);
  b.bone("root",null,0,0,0);b.bone("pelvis","root",0,52,0);b.bone("spine","pelvis",0,60,0);b.bone("spine_mid","spine",0,65,0);b.bone("chest","spine_mid",0,70,0);b.bone("neck","chest",0,85,0);b.bone("head","neck",0,90,0);b.bone("jaw","head",0,93,0);
  // The dress itself is the only outer torso surface; no layered coplanar boxes.
  b.box("neck",0,87,0,5.5,6,5.7,skin);
  for(double[] a:new double[][]{{91,8,8},{94,11,10},{98,12.5,11},{102,11.5,10}})b.box(a[0]==91?"jaw":"head",0,a[0],0,a[1],4.2,a[2],skin);
  b.box("head",0,96,5.8,1.5,3.4,1.6,shade);b.box("jaw",0,92.5,4.95,4,.65,.5,f==1?0x863d36:gold);
  for(int s:new int[]{-1,1}){
   String eye=b.bone("eye"+s,"head",s*3,98,5.6),lid=b.bone("lid"+s,"head",s*3,99,5.9);
   b.box("head",s*3,98,5.65,3.4,1.85,.45,0x3b2928);b.box("head",s*3,98,5.98,2.1,1.25,.25,f==1?0xf3d9a1:0xfff0b0);b.box(eye,s*3,98,6.17,.85,1.25,.2,gold);b.box(lid,s*3,100,5.4,3.6,.6,.5,shade);b.box("head",s*6.4,96,0,1.1,3,2.1,skin);
   String n=s<0?"L":"R",cl=b.bone(n+"cl","chest",s*7,82,0),up=b.bone(n+"upper",cl,s*13,81,0),lo=b.bone(n+"elbow",up,s*15.5,63,0),tw=b.bone(n+"twist",lo,s*17,54,0),ha=b.bone(n+"hand",tw,s*18,46,0);
   // Cloth is rendered as a connected surface, with a slim solid arm beneath it.
   if(f==3){b.box(up,s*13.8,77,0,5.5,9,6,skin);b.box(up,s*15,68,0,4.8,10,5.1,skin);}
   if(f>1){b.box(lo,s*15.8,62.5,0,4.4,6,4.6,skin);b.box(lo,s*16.5,57,0,4.2,7,4.4,skin);b.box(tw,s*17.4,50,0,3.8,8,3.9,skin);}
   b.box(ha,s*18,43.8,0,4.7,5,3.3,skin);
   for(int k=0;k<4;k++){double x=s*18+(k-1.5)*1.12;String finger=b.bone(n+"finger"+k,ha,x,41.5,0),tip=b.bone(n+"tip"+k,finger,x,39.4,0),end=b.bone(n+"end"+k,tip,x,38,0);b.box(finger,x,40.5,0,1.03,2.1,1.5,skin);b.box(tip,x,38.7,0,.92,1.55,1.35,skin);b.box(end,x,37.4,0,.83,1.3,1.2,skin);}
   String th=b.bone(n+"thumb",ha,s*15.6,44,0),tt=b.bone(n+"thumbtip",th,s*15.2,42.2,.5);b.box(th,s*15.2,43.2,.5,1.3,2,1.7,skin);b.box(tt,s*15.2,41.4,.5,1.15,1.8,1.5,skin);
   String thigh=b.bone(n+"thigh","pelvis",s*5.7,49,0),shin=b.bone(n+"knee",thigh,s*6.3,27,0),foot=b.bone(n+"foot",shin,s*6.6,6,0);
   int leg=f==1?0x6f4033:skin;b.box(thigh,s*5.8,43,0,9,13,10,leg);b.box(thigh,s*6,33,0,7.8,11,8.5,leg);b.box(shin,s*6.3,27,0,7.1,6.5,7.5,leg);b.box(shin,s*6.4,21,-.5,7.2,8,7.6,leg);b.box(shin,s*6.5,12,0,5.8,12,6,leg);b.box(foot,s*6.6,6,0,5.8,4.8,6.2,leg);b.box(foot,s*6.6,3,2,7.7,6,12,f==1?0x4c2929:shade);
   if(f>1){for(int k=0;k<3;k++){b.box(lo,s*(15.9+k*.45),63-k*3.1,3.12,.8,2.2,.35,0xeb783a);b.box(shin,s*(6.4+k*.35),25-k*5,3.82,.8,2.7,.4,0xe46d34);}b.box(up,s*14.1,79,-3.9,2,4.5,1.5,0xb8492a);}
  }
  // Collar, embroidery, belt and fire core are assigned on the continuous bodice mesh.
  // Preserve all prototype bone identifiers, including retired rigid skirt chains, for future animation imports.
  for(int i=0;i<12;i++){double a=i*TAU/12,sx=sin(a),sz=cos(a);String p=b.bone("skirt"+i,"pelvis",sx*10,52,sz*7);for(int j=0;j<10;j++){double y=50-j*4.65;p=b.bone("skirt"+i+"_"+j,p,sx*(10.4+j*1.23),y+2.5,sz*(7.5+j*.77));}}
  if(f>1)for(int i=0;i<7;i++){double a=i*TAU/7;b.box("chest",sin(a)*8,78+i%3*3,-5+cos(a)*2,1.4,6+i%3,1.4,f==2?0xd15b29:0xb57240,i*15);}
  // Identical named hair chains in every form, with full scalp coverage and flexible locks emitted below.
  for(int i=0;i<9;i++){
   double a=-.42+(PI+.84)*i/8,x=cos(a)*6.7,z=-sin(a)*6.0;String p="head";
   for(int j=0;j<5;j++){double y=100-j*8.6;p=b.bone("hair"+i+"_"+j,p,x*(1+.14*j),y+3,z-(i==0||i==8?0:j*.85));}
  }
  if(f==3)for(int i=0;i<8;i++){double a=i*TAU/8;b.box("head",sin(a)*8,108,cos(a)*5,1.5,3,1.5,gold);}
  for(int s:new int[]{-1,1}){String p="head";for(int j=0;j<4;j++){double x=s*(7.4+j*.35),y=103-j*6;p=b.bone("ribbon"+s+"_"+j,p,x,y+3,-1);/* Ribbon geometry emitted as a continuous strip. */}}
  return b.finish();
 }
 static final Model[] MODELS={build(1),build(2),build(3)};
 // Column basis with parent-local rotation, matching prototype Rz*Ry*Rx.
 record T(V x,V y,V z,V p){
  V dir(V q){return x.mul(q.x).add(y.mul(q.y)).add(z.mul(q.z));}
  V point(V q){return p.add(dir(q));}
 }
 static final T ID=new T(v(1,0,0),v(0,1,0),v(0,0,1),v(0,0,0));
 static V rotate(V q,V a){
  double x=toRadians(a.x),y=toRadians(a.y),z=toRadians(a.z);
  V r=v(q.x,q.y*cos(x)-q.z*sin(x),q.y*sin(x)+q.z*cos(x));r=v(r.x*cos(y)+r.z*sin(y),r.y,-r.x*sin(y)+r.z*cos(y));return v(r.x*cos(z)-r.y*sin(z),r.x*sin(z)+r.y*cos(z),r.z);
 }
 static double smooth(double x){x=max(0,min(1,x));return x*x*(3-2*x);}
 static void set(Map<String,V> a,String n,double x,double y,double z){a.put(n,v(x,y,z));}
 static Map<String,V> pose(Model m,double time,int motion){
  double t=time*TAU/80;Map<String,V> a=new HashMap<>();
  set(a,"chest",1.6*sin(t),0,1.2*sin(t));set(a,"head",0,4*sin(t),0);set(a,"pelvis",0,0,1.2*sin(t));
  for(int s:new int[]{-1,1}){String n=s<0?"L":"R";set(a,n+"upper",2*sin(t+s),0,s*7);set(a,n+"elbow",-9,0,0);set(a,n+"hand",0,0,s*3);for(int k=0;k<4;k++){set(a,n+"finger"+k,-9-5*sin(t+k*.3),0,0);set(a,n+"tip"+k,-10,0,0);set(a,n+"end"+k,-8,0,0);}}
  for(Bone bone:m.bones){String n=bone.name;if(n.startsWith("hair")||n.startsWith("ribbon")){int j=Integer.parseInt(n.substring(n.lastIndexOf('_')+1));set(a,n,2.4*sin(t-j*.6),0,2*cos(t));}}
  if(motion==1){double u=(time%80)/80;double[][] keys={{0,0,0,-9,7,0},{.28,-24,-30,-90,26,10},{.47,28,-82,-12,8,-9},{.65,38,-62,-28,-18,-13},{1,0,0,-9,7,0}};double[] k=keys[0],l=keys[1];for(int i=0;i<4;i++)if(u<=keys[i+1][0]){k=keys[i];l=keys[i+1];break;}double q=smooth((u-k[0])/(l[0]-k[0]));double[] r=new double[5];for(int i=0;i<5;i++)r[i]=k[i+1]+(l[i+1]-k[i+1])*q;double yaw=r[0],arm=r[1],elbow=r[2],side=r[3],lean=r[4],w=pow(sin(PI*u),2);set(a,"pelvis",2*w,yaw*.45,-3*w);set(a,"spine",lean*.22,yaw*.18,0);set(a,"spine_mid",lean*.2,yaw*.15,0);set(a,"chest",lean*.58,yaw*.42,-4*w);set(a,"head",-lean*.4,-yaw*.48,0);set(a,"Rcl",0,yaw*.25,-7*w);set(a,"Rupper",arm,yaw*.2,side);set(a,"Relbow",elbow,0,0);set(a,"Rtwist",0,yaw*.6,0);set(a,"Rhand",-10*w,0,8*w);set(a,"Lupper",-25*w,0,-25*w);set(a,"Lelbow",-58*w-9,0,0);set(a,"Rthigh",-10*w,0,0);set(a,"Rknee",15*w,0,0);set(a,"Rfoot",-5*w,0,0);set(a,"Lthigh",8*w,0,0);set(a,"Lknee",5*w,0,0);}
  if(motion==2){double w=time*TAU/32;for(int s:new int[]{-1,1}){String n=s<0?"L":"R";double q=sin(w+(s<0?PI:0));set(a,n+"thigh",18*q,0,0);set(a,n+"knee",max(0,-q)*28,0,0);set(a,n+"foot",-max(0,-q)*14,0,0);set(a,n+"upper",-12*q,0,s*7);set(a,n+"elbow",-12-max(0,q)*20,0,0);}set(a,"pelvis",0,4*sin(w),2*cos(w));set(a,"chest",2,-6*sin(w),-2*cos(w));}
  return a;
 }
 static T[] transforms(Model m,Map<String,V> angles){
  T[] ts=new T[m.bones.size()];for(int i=0;i<ts.length;i++){Bone b=m.bones.get(i);T p=b.parent<0?ID:ts[b.parent];V off=b.parent<0?b.pivot:b.pivot.sub(m.bones.get(b.parent).pivot);V a=angles.getOrDefault(b.name,v(0,0,0));ts[i]=new T(p.dir(rotate(ID.x,a)),p.dir(rotate(ID.y,a)),p.dir(rotate(ID.z,a)),p.point(off));}return ts;
 }
 static V world(Model m,T[] t,int bone,V q){return t[bone].point(q.sub(m.bones.get(bone).pivot));}
 static V world(Model m,T[] t,String bone,V q){return world(m,t,m.ids.get(bone),q);}
 static V[] verts(Model m,T[] t,Box b){V[] q=new V[8];for(int i=0;i<8;i++){V u=UNIT[i];q[i]=world(m,t,b.bone,rotate(v(u.x*b.size.x,u.y*b.size.y,u.z*b.size.z),v(0,b.yaw,0)).add(b.center));}return q;}
 static int shade(int c,double q){return ((int)min(255,((c>>16)&255)*q)<<16)|((int)min(255,((c>>8)&255)*q)<<8)|(int)min(255,(c&255)*q);}
 static boolean glow(int c){return c==0xffb84e||c==0xfff0b0||c==0xeb783a||c==0xe46d34||c==0xee6d35;}
 static void quad(List<Face> out,V a,V b,V c,V d,int color,boolean luminous){out.add(new Face(a,b,c,d,0xff000000|color,luminous));}
 // Each ring is computed once; adjacent cells reuse the exact same vertex objects.
 static void surface(List<Face> out,V[][] rings,int[][] colors,boolean reverse){int n=rings[0].length;for(int j=0;j<rings.length-1;j++)for(int i=0;i<n;i++){int k=(i+1)%n;if(reverse)quad(out,rings[j][i],rings[j][k],rings[j+1][k],rings[j+1][i],colors[j][i],false);else quad(out,rings[j][i],rings[j+1][i],rings[j+1][k],rings[j][k],colors[j][i],false);}}
 static void sleeve(List<Face> out,Model m,T[] t,int form,String side){
  if(form==3)return;
  int s=side.equals("L")?-1:1,rows=form==1?18:12,n=20;
  V[][] rings=new V[rows+1][n];int[][] colors=new int[rows][n];
  for(int j=0;j<=rows;j++){
   double u=j/(double)rows,y=81-(form==1?35.2:18)*u,x=s*(13+(81-y)*5/35);
   double radius=form==1?3.9+1.35*sin(PI*u)-1.2*pow(u,5):4.1+.4*sin(PI*u);
   double blend=smooth((68-y)/10),twist=smooth((58-y)/10);
   // Blend rigid joint transforms, then re-orthogonalize the ring basis.
   // Ordinary linear blend skinning collapses the cross-section during a 90-degree bend.
   V p=v(x,y,0);
   T a0=t[m.ids.get(side+"upper")],a1=t[m.ids.get(side+"elbow")],a2=t[m.ids.get(side+"twist")];
   V center=world(m,t,side+"upper",p).mix(world(m,t,side+"elbow",p),blend).mix(world(m,t,side+"twist",p),twist);
   V axisX=a0.x.mix(a1.x,blend).mix(a2.x,twist).unit();
   V z0=a0.z.mix(a1.z,blend).mix(a2.z,twist);
   V axisZ=z0.sub(axisX.mul(z0.dot(axisX))).unit();
   for(int i=0;i<n;i++){
    double a=i*TAU/n,fold=1+.055*cos(5*a);
    rings[j][i]=center.add(axisX.mul(radius*fold*cos(a))).add(axisZ.mul(1.12*radius*fold*sin(a)));
    if(j<rows){int color=form==1?0xe8dbc1:0xa18c72;if(j>=rows-2)color=form==1?0xa72c2e:0x5b382e;if(j==rows-2)color=form==1?0xdab153:0x81432e;colors[j][i]=shade(color,.89+.11*(.5+.5*cos(a*5)));}
   }
  }
  surface(out,rings,colors,true);
  // Close the cuff/shoulder annulus with the inner arm radius, no hollow end.
  for(int j:new int[]{0,rows}){V center=v(0,0,0);for(V p:rings[j])center=center.add(p);center=center.mul(1.0/n);for(int i=0;i<n;i++){int k=(i+1)%n;V a=rings[j][i],b=rings[j][k];quad(out,a,b,center,center,form==1?0xa72c2e:0x5b382e,false);}}
 }
 static V local(Model m,T[] t,String bone,V w){T a=t[m.ids.get(bone)];V d=w.sub(a.p);return m.bones.get(m.ids.get(bone)).pivot.add(v(d.dot(a.x),d.dot(a.y),d.dot(a.z)));}
 static void skirt(List<Face> out,Model m,T[] t,int form,double time,int motion){
  int rows=24,n=48;V[][] rings=new V[rows+1][n];int[][] colors=new int[rows][n];
  double phase=time*TAU/80;
  record Clearance(V center,double radius){}
  List<Clearance> legs=new ArrayList<>(54);
  for(String side:new String[]{"L","R"}){
   int sign=side.equals("L")?-1:1;
   V hip=t[m.ids.get(side+"thigh")].p,knee=t[m.ids.get(side+"knee")].p,ankle=t[m.ids.get(side+"foot")].p;
   V toe=world(m,t,side+"foot",v(sign*6.6,3,7));
   for(int segment=0;segment<3;segment++){
    V a=segment==0?hip:segment==1?knee:ankle,b=segment==0?knee:segment==1?ankle:toe;
    for(int k=0;k<=8;k++){double u=k/8.0;legs.add(new Clearance(local(m,t,"pelvis",a.mix(b,u)),segment==0?6.5-u:segment==1?5.5-u*1.5:5.0));}
   }
  }
  for(int j=0;j<=rows;j++){double u=j/(double)rows;
   for(int i=0;i<n;i++){
    double a=i*TAU/n,hem=form==1?4:form==2?19+5*sin(a*5)+3*cos(a*9):31+8*sin(a*4)+3*cos(a*7);
    double y=61+(hem-61)*u,rx=8.1+14.4*pow(u,.93),rz=6+9.4*pow(u,.95),fold=(.3+1.1*u)*cos(a*12);
    double x=(rx+fold)*sin(a),z=(rz+.65*fold)*cos(a);
    // Cloth follow-through, increasing toward the hem; no separate rotating panels.
    x+=1.2*pow(u,2)*sin(phase-u*1.8);z+=.75*pow(u,2)*cos(phase-u*2.1);
    // Sample the legs in pelvis-local coordinates and expand the cloth wherever it would pass through a limb.
    double radial=max(.001,sqrt(x*x+z*z)),dx=x/radial,dz=z/radial,required=radial;
    for(Clearance sample:legs){
     V p=sample.center;double dy=abs(p.y-y);
     if(dy>=sample.radius)continue;
     double radius2=sample.radius*sample.radius-dy*dy;
     double along=p.x*dx+p.z*dz,perp2=p.x*p.x+p.z*p.z-along*along;
     if(perp2<radius2)required=max(required,along+sqrt(max(0,radius2-perp2))+.4);
    }
    x=dx*required;z=dz*required;
    V p=v(x,y,z);V w=world(m,t,"pelvis",p);
    if(j<=3)w=world(m,t,"spine",p).mix(w,smooth(j/3.0));
    rings[j][i]=j==0?waist(m,t,a):w;
    if(j<rows){int c=pick(form,0xa72c2e,0x692529,0x4a3339);if(j<2||j==rows-2)c=pick(form,0xdab153,0x9a5431,0x795044);else if(j==rows-3&&form==1)c=0xc43e31;colors[j][i]=shade(c,.82+.18*(.5+.5*cos(a*12)));}
   }
  }
  surface(out,rings,colors,false);
 }
 // Single garment surface: one color per quad, no stacked decorative overlays.
 static double superCoord(double a){return copySign(pow(abs(a),.43),a);}
 static int fabric(int f){return pick(f,0xa72c2e,0x692529,0x4a3339);}
 static int trim(int f){return pick(f,0xdab153,0x9a5431,0x795044);}
 static V waist(Model m,T[] t,double a){double fold=.3*cos(a*12);return world(m,t,"spine",v((8.1+fold)*sin(a),61,(6+.65*fold)*cos(a)));}
 static void bodice(List<Face> out,Model m,T[] t,int f){
  int rows=24,n=48;V[][] rings=new V[rows+1][n];int[][] colors=new int[rows][n];
  double[][] profile={{61,8.1,6,0},{65,8.0,5.8,0},{70,9.3,6.6,.2},{76,11.0,7.7,.7},{80,11.7,7.4,.4},{82.5,10.4,6.1,0},{84,7.2,4.6,0},{85.8,3.3,3.5,0}};
  for(int j=0;j<=rows;j++){
   double y=61+24.8*j/rows;int k=0;while(k<profile.length-2&&y>profile[k+1][0])k++;
   double[] p=profile[k],q=profile[k+1];double u=(y-p[0])/(q[0]-p[0]),rx=p[1]+(q[1]-p[1])*u,rz=p[2]+(q[2]-p[2])*u,front=p[3]+(q[3]-p[3])*u;
   for(int i=0;i<n;i++){
    double a=i*TAU/n,fold=.3*cos(a*12)*(1-smooth((y-61)/7));double side=sin(a),forward=cos(a);
    V local=v((rx+fold)*side,y,(rz+.65*fold)*forward+front*max(0,forward));
    V w=world(m,t,"spine",local).mix(world(m,t,"spine_mid",local),smooth((y-62)/8));w=w.mix(world(m,t,"chest",local),smooth((y-69)/6));
    rings[j][i]=j==0?waist(m,t,a):w;
    if(j==rows)continue;
    int c=fabric(f),d=min(i,n-i),back=abs(i-24);
    if(j<3)c=trim(f);
    else if(j>=20)c=pick(f,0xe8dbc1,0xa18c72,0x645b56);
    else if(f==1&&(d==5||d==6||back==5||back==6))c=(j%3==0)?0xe8dbc1:0xdab153;
    else if(f==1&&((d+j)%7==0)&&d<=7)c=0xdab153;
    else if(f>1&&d<3&&j>=10&&j<=16)c=0xffb84e;
    else if(f>1&&d<5&&((d+j)%4==0))c=0xee6d35;
    colors[j][i]=c;
   }
  }
  // Rings rise from waist to neck, hence reversed winding relative to descending skirt.
  surface(out,rings,colors,true);
  for(int i=0;i<n;i++){int k=(i+1)%n;V a=rings[rows][i],b=rings[rows][k];double x0=i*TAU/n,x1=k*TAU/n;V innerA=world(m,t,"chest",v(2.6*sin(x0),85.8,2.65*cos(x0))),innerB=world(m,t,"chest",v(2.6*sin(x1),85.8,2.65*cos(x1)));quad(out,a,b,innerB,innerA,pick(f,0xe8dbc1,0xa18c72,0x645b56),false);}
 }
 // Continuous fitted hair shell: top, temples and occiput. Front hairline stays above eyes.
 static void scalp(List<Face> out,Model m,T[] t,int f){
  int rows=12,n=48;V[][] rings=new V[rows+1][n];int[][] colors=new int[rows][n];
  int base=pick(f,0xbd8b46,0x7d492e,0x39343e);
  for(int j=0;j<=rows;j++){double u=j/(double)rows;
   for(int i=0;i<n;i++){
    double a=i*TAU/n,front=max(0,cos(a)),back=max(0,-cos(a));
    double hairline=94.4+7.0*pow(front,3)-2.5*back;
    double dome=min(1,j/3.0),fall=max(0,(j-3.0)/(rows-3.0));
    double y=j<=3?107-2.45*dome:104.55+(hairline-104.55)*fall;
    double rx=.38+7.17*sin(PI*.5*dome),rz=.38+6.72*sin(PI*.5*dome);
    // The full-width cap starts ABOVE the highest head cube (104.1). The
    // superellipse covers its square corners, not merely the circular radius.
    // Front hairline is kept clear of the eyes. 
    V p=v(rx*superCoord(sin(a)),y,rz*superCoord(cos(a))-.35);
    rings[j][i]=world(m,t,"head",p);
    if(j<rows)colors[j][i]=shade(base,.88+.12*(.5+.5*cos(a*13)));
   }
  }
  surface(out,rings,colors,false);
  V top=world(m,t,"head",v(0,107.03,-.35));for(int i=0;i<n;i++){V a=rings[0][i],b=rings[0][(i+1)%n];quad(out,a,b,b.mix(top,.999),a.mix(top,.999),base,false);}
 }
 // Nine independent tapered solid locks, with shared ring vertices instead of stacked strips.
 static void locks(List<Face> out,Model m,T[] t,int f){
  int n=12,rows=20;
  for(int k=0;k<9;k++){
   double a=-.42+(PI+.84)*k/8,x=cos(a)*6.7,z=-sin(a)*6.0;
   double len=(k==0||k==8?38:46)-(f==2?7:0)+(k%3)*1.5;
   V[][] rings=new V[rows+1][n];int[][] colors=new int[rows][n];
   for(int j=0;j<=rows;j++){
    double u=j/(double)rows,y=103-len*u,xx=x*(1+.58*u)+.48*sin(u*PI*2+k),zz=z-(k==0||k==8?-.5*u:3.5*u);
    double r=(2.18+.16*(k%3))*pow(1-u,.53)+.20;
    double index=max(0,min(4,(103-y)/8.6)),q=smooth(index-floor(index));int seg=(int)floor(index),next=min(4,seg+1);
    String b="hair"+k+"_"+seg,c="hair"+k+"_"+next;
    double fromHead=smooth(u/.15);
    for(int i=0;i<n;i++){
     double angle=i*TAU/n;
     V p=v(xx+r*cos(angle),y,zz+.77*r*sin(angle));
     V w=world(m,t,b,p).mix(world(m,t,c,p),q);
     rings[j][i]=world(m,t,"head",p).mix(w,fromHead);
     if(j<rows){int color=pick(f,0xbd8b46,0x7d492e,0x39343e);if(f>1&&j>rows*.63)color=pick(f,0xbd8b46,0xcc7440,0x71534c);colors[j][i]=shade(color,.81+.19*(.5+.5*cos(angle*3+k)));}
    }
   }
   surface(out,rings,colors,true);
   for(int j:new int[]{0,rows}){V center=v(0,0,0);for(V p:rings[j])center=center.add(p);center=center.mul(1.0/n);
    for(int i=0;i<n;i++){V a0=rings[j][i],a1=rings[j][(i+1)%n];quad(out,a0,a1,a1.mix(center,.55),a0.mix(center,.55),colors[min(j,rows-1)][i],false);}
   }
  }
 }
 // Kokoshnik: a single extruded stepped arch with non-overlapping color panels.
 static void crown(List<Face> out,Model m,T[] t,int f){
  if(f==3)return;
  int n=11;double step=1.85,front=6.9,back=4.8;
  int red=fabric(f),gold=pick(f,0xdab153,0xf5a441,0xef8b38);
  int from=f==1?0:2,to=f==1?n:n-2;
  for(int i=from;i<to;i++){
   double x0=(i-n*.5)*step,x1=x0+step;
   double h0=106+7*sqrt(max(0,1-pow(x0/10.8,2))),h1=106+7*sqrt(max(0,1-pow(x1/10.8,2)));
   V a=world(m,t,"head",v(x0,104,front)),b=world(m,t,"head",v(x1,104,front)),c=world(m,t,"head",v(x1,h1-1.1,front)),d=world(m,t,"head",v(x0,h0-1.1,front)),e=world(m,t,"head",v(x1,h1,front)),g=world(m,t,"head",v(x0,h0,front));
   quad(out,a,b,c,d,red,false);quad(out,d,c,e,g,gold,false);
   V ba=world(m,t,"head",v(x0,104,back)),bb=world(m,t,"head",v(x1,104,back)),be=world(m,t,"head",v(x1,h1,back)),bg=world(m,t,"head",v(x0,h0,back));
   quad(out,bb,ba,bg,be,red,false);quad(out,g,e,be,bg,gold,false);quad(out,ba,bb,b,a,gold,false);
   if(i==from)quad(out,ba,a,g,bg,gold,false);if(i==to-1)quad(out,b,bb,be,e,gold,false);
  }
 }
 static void ribbons(List<Face> out,Model m,T[] t,int f){
  if(f==3)return;
  int rows=f==1?16:8;
  for(int s:new int[]{-1,1}){
   V[][] rings=new V[rows+1][4];int[][] colors=new int[rows][4];
   for(int j=0;j<=rows;j++){
    double u=j/(double)rows,y=106-(f==1?26:14)*u,x=s*(7.4+1.15*u),z=3.0-.9*u;
    double ix=min(3,max(0,(106-y)/6)),q=smooth(ix-floor(ix));int a=(int)floor(ix),b=min(3,a+1);
    String a0="ribbon"+s+"_"+a,b0="ribbon"+s+"_"+b;
    double w=.9-.25*u;
    for(int k=0;k<4;k++){
     V p=v(x+(k==0||k==3?-w:w),y,z+(k<2?-.20:.20));
     rings[j][k]=world(m,t,a0,p).mix(world(m,t,b0,p),q);
     if(j<rows)colors[j][k]=j%4==0?trim(f):fabric(f);
    }
   }
   surface(out,rings,colors,true);
  }
 }

 // Instrument-local frame. The fret hand and strumming hand share these same coordinates.
 static final V I_ORIGIN=v(5,64,15),I_AXIS=v(-.86,.51,0).unit(),I_SIDE=v(I_AXIS.y,-I_AXIS.x,0),I_FRONT=v(0,0,1);
 static V ip(double along,double side,double depth){return I_ORIGIN.add(I_AXIS.mul(along)).add(I_SIDE.mul(side)).add(I_FRONT.mul(depth));}
 static double pluckAmount(int skill,double age){double p=0;for(var note:MaslenitsaScore.cue(MaslenitsaRules.Skill.byId(skill))){double t=age-note.tick();if(t>=0&&t<4)p=max(p,1-t/4);}return p;}
 static double fretting(int skill,double age){double value=0;for(var note:MaslenitsaScore.cue(MaslenitsaRules.Skill.byId(skill)))if(age>=note.tick())value=note.midi()-64;return value;}
 static T aligned(V pivot,V rest,V desired,V hint){
  V ry=rest.unit(),rx=v(0,0,1).cross(ry).unit(),rz=rx.cross(ry).unit();
  V wy=desired.unit(),wx=hint.cross(wy).unit(),wz=wx.cross(wy).unit();
  return new T(wx.mul(rx.x).add(wy.mul(ry.x)).add(wz.mul(rz.x)),wx.mul(rx.y).add(wy.mul(ry.y)).add(wz.mul(rz.y)),wx.mul(rx.z).add(wy.mul(ry.z)).add(wz.mul(rz.z)),pivot);
 }
 static void solveArm(Model m,T[] t,Map<String,T> overrides,String side,V target,V fingers){
  int upper=m.ids.get(side+"upper"),elbow=m.ids.get(side+"elbow"),twist=m.ids.get(side+"twist"),hand=m.ids.get(side+"hand");
  Bone u=m.bones.get(upper),e=m.bones.get(elbow),w=m.bones.get(twist),h=m.bones.get(hand);
  T parent=t[u.parent];V start=parent.point(u.pivot.sub(m.bones.get(u.parent).pivot));
  T chest=t[m.ids.get("chest")];
  V restA=e.pivot.sub(u.pivot),restB=h.pivot.sub(e.pivot);
  double l1=sqrt(restA.dot(restA)),l2=sqrt(restB.dot(restB));
  V delta=target.sub(start);double distance=max(.1,min(l1+l2-.05,sqrt(delta.dot(delta))));
  V dir=delta.unit(),pole=chest.x.mul(side.equals("L")?-1:1).add(chest.y.mul(-.65));
  pole=pole.sub(dir.mul(pole.dot(dir))).unit();
  double a=(l1*l1-l2*l2+distance*distance)/(2*distance),b=sqrt(max(0,l1*l1-a*a));
  V joint=start.add(dir.mul(a)).add(pole.mul(b)),end=start.add(dir.mul(distance));
  T upperT=aligned(start,restA,joint.sub(start),chest.z),lowerT=aligned(joint,restB,end.sub(joint),chest.z);
  overrides.put(u.name,upperT);overrides.put(e.name,lowerT);
  overrides.put(w.name,new T(lowerT.x,lowerT.y,lowerT.z,lowerT.point(w.pivot.sub(e.pivot))));
  overrides.put(h.name,aligned(end,v(0,-1,0),fingers.sub(end),chest.z));
 }
 static T[] musicianTransforms(Model m,Map<String,V> angles,int skill,double age){
  T[] ts=new T[m.bones.size()];Map<String,T> overrides=new HashMap<>();
  for(int i=0;i<ts.length;i++){
   Bone b=m.bones.get(i);
   if(b.name.equals("Lupper")||b.name.equals("Rupper")){
    String side=b.name.substring(0,1);boolean left=side.equals("L");
    double fret=fretting(skill,age),pluck=pluckAmount(skill,age);
    V palm=left?ip(20+fret*.24,1,3):ip(1,-5+pluck*3.5,4);
    V finger=left?ip(20+fret*.24,-2.5,1.8):ip(1,2+pluck*2,2);
    solveArm(m,ts,overrides,side,world(m,ts,"chest",palm),world(m,ts,"chest",finger));
   }
   if(overrides.containsKey(b.name)){ts[i]=overrides.get(b.name);continue;}
   T p=b.parent<0?ID:ts[b.parent];V off=b.parent<0?b.pivot:b.pivot.sub(m.bones.get(b.parent).pivot),a=angles.getOrDefault(b.name,v(0,0,0));
   ts[i]=new T(p.dir(rotate(ID.x,a)),p.dir(rotate(ID.y,a)),p.dir(rotate(ID.z,a)),p.point(off));
  }
  return ts;
 }
 static void instQuad(List<Face> out,Model m,T[] t,V a,V b,V c,V d,int color,boolean light){
  quad(out,world(m,t,"chest",a),world(m,t,"chest",b),world(m,t,"chest",c),world(m,t,"chest",d),color,light);
 }
 static void instBox(List<Face> out,Model m,T[] t,double along,double side,double depth,double l,double w,double h,int color,boolean light){
  V[] q=new V[8];for(int i=0;i<8;i++){V u=UNIT[i];q[i]=ip(along+u.x*l,side+u.y*w,depth+u.z*h);}
  for(int[] f:FACES)instQuad(out,m,t,q[f[0]],q[f[1]],q[f[2]],q[f[3]],color,light);
 }
 static void instrument(List<Face> out,Model m,T[] t,int form,int skill,double age){
  int wood=form==2?0xb87939:0x49332e,face=form==2?0xd4a15b:0x795044,edge=form==2?0x6a3821:0x261d21,gold=form==2?0xe4b55c:0xed8a38;
  // Triangular body, rounded corners as short chamfers, separate bridge and fretted neck.
  double[][] shape={{-9,-7.7},{-10,-6.2},{-10,6.2},{-9,7.7},{5,1.1},{5.4,0},{5,-1.1}};
  for(int i=0;i<shape.length;i++){
   var a=shape[i];var b=shape[(i+1)%shape.length];V p=ip(a[0],a[1],1.7),q=ip(b[0],b[1],1.7),r=ip(a[0],a[1],-1.6),s=ip(b[0],b[1],-1.6);
   // Three quadrants per triangular front cell preserve nondegenerate first three vertices.
   V center=ip(-3,0,1.7);instQuad(out,m,t,p,q,center,center,face,false);
   V rear=ip(-3,0,-1.6);instQuad(out,m,t,s,r,rear,rear,wood,false);
   instQuad(out,m,t,q,p,r,s,edge,false);
  }
  instBox(out,m,t,15.2,0,.4,21,2.4,1.55,edge,false);
  instBox(out,m,t,27,0,.5,4.2,3.8,1.9,wood,false);
  for(int i=0;i<9;i++)instBox(out,m,t,7+i*2.15,0,1.31,.10,2.3,.12,gold,false);
  // Sound hole is a recessed-looking dark disk on the soundboard; no coplanar faces.
  V center=ip(-1,0,1.73);for(int i=0;i<12;i++){
   double a=i*TAU/12,b=(i+1)*TAU/12;instQuad(out,m,t,ip(-1+1.85*cos(a),1.85*sin(a),1.74),ip(-1+1.85*cos(b),1.85*sin(b),1.74),center,center,0x211c20,false);
  }
  instBox(out,m,t,-6.5,0,2,1.1,5.5,.5,edge,false);
  instBox(out,m,t,25.1,0,1.7,.45,2.6,.38,gold,false);
  double pulse=pluckAmount(skill,age);
  for(int i=-1;i<=1;i++){
   double side=i*.66;
   V a=ip(-7,side,2.33),b=ip(25,side*.73,2.33);
   // Vibrating strings share endpoints with the bridge and nut.
   for(int j=0;j<20;j++){
    double u=j/20.0,v=(j+1)/20.0;V p=a.mix(b,u).add(I_SIDE.mul(.16*pulse*sin(u*PI)*sin(age*4+i))),q=a.mix(b,v).add(I_SIDE.mul(.16*pulse*sin(v*PI)*sin(age*4+i)));
    instQuad(out,m,t,p.add(I_SIDE.mul(-.055)),q.add(I_SIDE.mul(-.055)),q.add(I_SIDE.mul(.055)),p.add(I_SIDE.mul(.055)),gold,form==3&&pulse>.15);
   }
   instBox(out,m,t,27+i*.95,i%2==0?2.3:-2.3,.5,.75,1.3,1,gold,false);
  }
 }
 static void weaponRibbons(List<Face> out,Model m,T[] t,int skill,double age){
  var a=MaslenitsaRules.Skill.byId(skill);double p=a.duration==0?0:min(1,age/a.duration),power=a.duration==0?0:pow(sin(PI*p),1.3);
  for(int side:new int[]{-1,1}){
   String hand=side<0?"Lhand":"Rhand";T h=t[m.ids.get(hand)];V start=world(m,t,hand,v(side*18,41,0));
   int rows=30;V[][] ring=new V[rows+1][4];int[][] colors=new int[rows][4];
   double length=18+power*(skill==2?112:skill==3?90:80);
   T chest=t[m.ids.get("chest")];
   V[] centers=new V[rows+1];
   for(int j=0;j<=rows;j++){
    double u=j/(double)rows,arc=side*(.4+power*2.4*u+(skill==3?age*.16:0));
    V direction=chest.x.mul(sin(arc)).add(chest.z.mul(cos(arc)));
    centers[j]=start.add(h.y.mul(-length*u*(1-power)*.75)).add(direction.mul(length*u*power)).add(chest.y.mul(-8*u*u+power*5*sin(PI*u))).add(chest.z.mul(1.7*u*sin(u*6-age*.22)));
   }
   for(int j=0;j<=rows;j++){
    double u=j/(double)rows;V tangent=centers[min(rows,j+1)].sub(centers[max(0,j-1)]).unit();
    V reference=abs(tangent.dot(chest.x))>.88?chest.y:chest.x;
    V width=reference.sub(tangent.mul(reference.dot(tangent))).unit().mul(.60*(1-u)+.24);
    V thick=tangent.cross(width).unit().mul(.11),end=centers[j];
    ring[j][0]=end.sub(width).sub(thick);ring[j][1]=end.add(width).sub(thick);ring[j][2]=end.add(width).add(thick);ring[j][3]=end.sub(width).add(thick);
    if(j<rows)for(int k=0;k<4;k++)colors[j][k]=k%2==0?0xb52e30:0xe9b94e;
   }
   surface(out,ring,colors,true);
  }
 }
 public static List<Face> frame(int form,double time,int motion){return frameInternal(form,time,motion,0,0,false,-1);}
 public static List<Face> combatFrame(int form,double time,int skill,double age,boolean walking){
  var s=MaslenitsaRules.Skill.byId(skill);
  double strike=s.duration==0?time:80*age/s.duration;
  return frameInternal(form,form==1&&skill!=0?strike:time,form==1&&skill!=0?1:walking?2:0,skill,age,true,-1);
 }
 public static List<Face> deathFrame(int form,double ticks){if(ticks>=MaslenitsaRules.DEATH_TICKS)return List.of();return frameInternal(form,0,0,0,0,true,max(0,ticks));}
 private static Map<String,V> deathPose(Model m,double time){
  Map<String,V> p=pose(m,0,0);double stagger=sin(PI*smooth(time/18)),kneel=smooth((time-10)/32),fall=smooth((time-34)/26);
  set(p,"pelvis",12*kneel+18*fall,0,-6*stagger);
  set(p,"spine",11*kneel+19*fall,0,0);set(p,"spine_mid",9*kneel+18*fall,0,0);set(p,"chest",11*kneel+24*fall,0,4*fall);set(p,"neck",10*kneel+18*fall,0,0);set(p,"head",12*kneel+20*fall,0,-6*fall);
  for(int s:new int[]{-1,1}){String n=s<0?"L":"R";set(p,n+"thigh",-76*kneel,0,s*5*kneel);set(p,n+"knee",132*kneel,0,0);set(p,n+"foot",-50*kneel,0,0);set(p,n+"upper",-12-48*fall,0,s*(7+18*stagger));set(p,n+"elbow",-15-25*kneel,0,0);set(p,n+"hand",-8*fall,0,0);}
  for(Bone b:m.bones)if(b.name.startsWith("hair")||b.name.startsWith("ribbon")){int j=Integer.parseInt(b.name.substring(b.name.lastIndexOf('_')+1));set(p,b.name,8*fall*(1+j*.2)+3*stagger,0,2*stagger);}
  return p;
 }
 private static List<Face> frameInternal(int form,double time,int motion,int skill,double age,boolean combat,double death){
  Model m=MODELS[max(1,min(3,form))-1];
  Map<String,V> angles=death>=0?deathPose(m,death):pose(m,time,motion);
  if(combat&&form>1&&death<0){
   double note=pluckAmount(skill,age),fret=fretting(skill,age);
   for(int k=0;k<4;k++){
    set(angles,"Rfinger"+k,-16-18*note,0,0);set(angles,"Rtip"+k,-15-20*note,0,0);
    set(angles,"Lfinger"+k,-32-12*sin(fret*.35+k),0,0);set(angles,"Ltip"+k,-40,0,0);set(angles,"Lend"+k,-19,0,0);
   }
  }
  T[] t=combat&&form>1&&death<0?musicianTransforms(m,angles,skill,age):transforms(m,angles);
  List<Face> out=new ArrayList<>(6000);
  double ground=Double.POSITIVE_INFINITY;for(Box b:m.boxes)if(m.bones.get(b.bone).name.endsWith("foot"))for(V p:verts(m,t,b))ground=min(ground,p.y);if(!Double.isFinite(ground))ground=0;
  for(Box b:m.boxes){V[] q=verts(m,t,b);for(int[] f:FACES)quad(out,q[f[0]],q[f[1]],q[f[2]],q[f[3]],b.color,form>1&&glow(b.color));}
  scalp(out,m,t,form);locks(out,m,t,form);crown(out,m,t,form);ribbons(out,m,t,form);bodice(out,m,t,form);
  sleeve(out,m,t,form,"L");sleeve(out,m,t,form,"R");skirt(out,m,t,form,time,motion);
  if(combat&&death<0){if(form==1)weaponRibbons(out,m,t,skill,age);else instrument(out,m,t,form,skill,age);}
  if(abs(ground)>1e-6){V offset=v(0,-ground,0);for(int i=0;i<out.size();i++){Face f=out.get(i);out.set(i,new Face(f.a.add(offset),f.b.add(offset),f.c.add(offset),f.d.add(offset),f.color,f.luminous));}}
  if(death>=48){
   double fade=smooth((death-48)/(MaslenitsaRules.DEATH_TICKS-48.0));
   // Stable spatially scattered disappearance, never flickering random faces per frame.
   for(int k=out.size()-1;k>=0;k--){long h=(k*0x9E3779B9L+0x85EBCA6BL)&0xffffffffL;h^=h>>>16;double threshold=(h&0xffffL)/65535.0;
    if(threshold<fade)out.remove(k);else{Face f=out.get(k);int c=shade(f.color,.55+.45*(1-fade));out.set(k,new Face(f.a,f.b,f.c,f.d,0xff000000|c,false));}}
  }
  return out;
 }
 public static int boneCount(){return MODELS[0].bones.size();}
 public static boolean sharedRig(){return MODELS[0].bones.equals(MODELS[1].bones)&&MODELS[0].bones.equals(MODELS[2].bones);}
 private MaslenitsaMesh(){}
}
