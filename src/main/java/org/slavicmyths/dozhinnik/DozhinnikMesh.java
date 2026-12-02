package org.slavicmyths.dozhinnik;

import java.util.*;
import static java.lang.Math.*;
import static org.slavicmyths.dozhinnik.DozhinnikRules.Skill;

/** Procedural port of the accepted Python Guardian: local cuboids, extruded curved blades, two-bone IK. */
public final class DozhinnikMesh {
 public record V(double x,double y,double z){
  V add(V o){return v(x+o.x,y+o.y,z+o.z);} V sub(V o){return v(x-o.x,y-o.y,z-o.z);} V mul(double n){return v(x*n,y*n,z*n);}
  double dot(V o){return x*o.x+y*o.y+z*o.z;} V cross(V o){return v(y*o.z-z*o.y,z*o.x-x*o.z,x*o.y-y*o.x);}
  double len(){return sqrt(dot(this));} V unit(){double n=len();return n<1e-10?ZERO:mul(1/n);}
 }
 static V v(double x,double y,double z){return new V(x,y,z);}
 private static final V ZERO=v(0,0,0);
 private record M(V x,V y,V z){
  V at(V a){return x.mul(a.x).add(y.mul(a.y)).add(z.mul(a.z));}
  M times(M a){return new M(at(a.x),at(a.y),at(a.z));}
 }
 private static final M ID=new M(v(1,0,0),v(0,1,0),v(0,0,1));
 private static M rot(double x,double y,double z){
  x=toRadians(x);y=toRadians(y);z=toRadians(z);
  M a=new M(v(1,0,0),v(0,cos(x),sin(x)),v(0,-sin(x),cos(x)));
  M b=new M(v(cos(y),0,-sin(y)),v(0,1,0),v(sin(y),0,cos(y)));
  M c=new M(v(cos(z),sin(z),0),v(-sin(z),cos(z),0),v(0,0,1));
  return c.times(b).times(a);
 }
 private static M orient(V d){V y=d.unit(),x=y.cross(v(0,0,1)).unit();if(x.len()<.01)x=y.cross(v(1,0,0)).unit();return new M(x,y,x.cross(y).unit());}
 private static double smooth(double t){t=clamp(t,0,1);return t*t*(3-2*t);}
 private static V ik(V a,V c,double l1,double l2,V pole){
  V d=c.sub(a);double distance=d.len();if(distance<1e-7)throw new IllegalArgumentException("coincident IK endpoints");
  // Never stretch the segments. Pose targets in the approved prototype are inside this annulus.
  if(distance>=l1+l2||distance<=abs(l1-l2))throw new IllegalArgumentException("unreachable grip "+distance);
  V u=d.mul(1/distance);double h=(l1*l1-l2*l2+distance*distance)/(2*distance);
  return a.add(u.mul(h)).add(pole.sub(u.mul(pole.dot(u))).unit().mul(sqrt(max(0,l1*l1-h*h))));
 }
 public record Face(V a,V b,V c,V d,int color,boolean luminous){}
 private record T(V p,M r){V at(V q){return p.add(r.at(q));}}
 private static final int WOOD=0x795234,BARK=0x493326,AMBER=0xa77942,ROOT=0x97603a,DARK=0x34271e,GOLD=0xd3a047,WHEAT=0xe9bb55,PALE=0xf5d992,MOSS=0x637538,STONE=0x6b6d64,ASH=0x96988e,STEEL=0xbdc0b9,EDGE=0xe7e1d1,LINEN=0xdbc6a0,RED=0x913e2c,EYE=0xffc13c;
 private static final int[][] SIDES={{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
 private static final class Guardian {
  final boolean big;final double hips,ch,sh,a,b,l,hw,hd,hh,scale;final int backN,sN;
  final Map<String,List<Face>> geo=new LinkedHashMap<>();
  Guardian(boolean big){
   this.big=big;hips=big?40:27;ch=big?65:53;sh=big?28:20;a=big?25.5:19;b=big?25.5:18;l=big?18.5:12.5;hw=big?21:25;hd=big?18:21;hh=big?17:22;backN=big?9:7;sN=big?11:5;
   scale=big?1.1729575265693457:.25952192430909143;build();
  }
  void quad(String bone,V a,V b,V c,V d,int col){geo.computeIfAbsent(bone,k->new ArrayList<>()).add(new Face(a,b,c,d,0xff000000|col,col==EYE));}
  void box(String n,double x,double y,double z,double w,double h,double d,int col){box(n,x,y,z,w,h,d,col,ID);}
  void box(String n,double x,double y,double z,double w,double h,double d,int col,M r){
   V[] p=new V[8];int i=0;for(double a:new double[]{-.5,.5})for(double b:new double[]{-.5,.5})for(double c:new double[]{-.5,.5})p[i++]=r.at(v(a*w,b*h,c*d)).add(v(x,y,z));
   for(int[] f:SIDES)quad(n,p[f[0]],p[f[1]],p[f[2]],p[f[3]],col);
  }
  void rod(String n,V a,V b,double w,double d,int col){V c=a.add(b).mul(.5);box(n,c.x,c.y,c.z,w,b.sub(a).len()+.3,d,col,orient(b.sub(a)));}
  void wood(String n,double x,double y,double z,double w,double h,double d,int count){
   box(n,x,y,z,w,h,d,WOOD);
   int[] front={BARK,AMBER,ROOT,WOOD},back={ROOT,BARK,WOOD};
   for(int i=0;i<count;i++){double xx=x+w*((i+.5)/count-.5),hh=h*(.84+.13*(i%3)/2);box(n,xx,y,z+d*.50,.72*w/count,hh,.75,front[i%4]);box(n,xx,y,z-d*.50,.7*w/count,hh,.8,back[i%3]);}
  }
  void rock(String n,double x,double y,double z,double w,double h,double d,M r){box(n,x,y,z,w,h,d,STONE,r);box(n,x-.13*w,y+.15*h,z+d*.46,w*.6,h*.5,.8,ASH,r);box(n,x+.18*w,y-.22*h,z+d*.49,w*.34,h*.25,1,MOSS,r);}
  void cuff(String n,double y,double w,double d,double h){box(n,0,y,0,w,h,d,BARK);box(n,0,y+h*.32,0,w+.15,.7,d+.15,GOLD);box(n,0,y-h*.32,0,w+.15,.7,d+.15,AMBER);}
  void ear(String n,double L,double w){
   rod(n,ZERO,v(0,L,0),w*.25,w*.25,GOLD);
   for(int j=0;j<5;j++){double y=L*(.48+j*.095),r=w*(1-.09*j);for(int s:new int[]{-1,1})box(n,s*r*.48,y,0,r*.7,L*.135,r*.86,j%2==0?PALE:WHEAT,rot(0,0,-s*32));}
   box(n,0,L*.98,0,w*.45,L*.13,w*.55,PALE);
  }
  void blade(String n,V a,V b,V c,V d,int count,double width,double start,double depth,double extra){
   V[] p=new V[count];V[][] rings=new V[count][4];int[] colors={EDGE,STEEL,ASH,EDGE};
   for(int i=0;i<count;i++){double t=i/(double)(count-1),u=1-t;p[i]=a.mul(u*u*u).add(b.mul(3*u*u*t)).add(c.mul(3*u*t*t)).add(d.mul(t*t*t));}
   for(int i=0;i<count;i++){V q=p[i],t=p[min(i+1,count-1)].sub(p[max(i-1,0)]).unit(),normal=v(-t.y,t.x,0);double w=width*sin(start+(PI-.02-start)*i/(count-1))+extra;
    rings[i]=new V[]{q.add(normal.mul(w*.5)),q.add(normal.mul(w*.15)).add(v(0,0,depth*.5)),q.sub(normal.mul(w*.5)),q.add(normal.mul(w*.15)).sub(v(0,0,depth*.5))};
   }
   for(int i=0;i<count-1;i++)for(int k=0;k<4;k++)quad(n,rings[i][k],rings[i+1][k],rings[i+1][(k+1)%4],rings[i][(k+1)%4],colors[k]);
   for(V[] r:new V[][]{rings[0],rings[count-1]})quad(n,r[0],r[1],r[2],r[3],STEEL);
  }
  void weapon(String n,int s){
   if(big){box(n,0,3,0,2.8,81,3,WOOD);box(n,.6,3,1.55,.8,78,.4,AMBER);for(int y:new int[]{-35,-17,-8,8,17,36,43})cuff(n,y,3.8,3.8,1.7);
    box(n,-1,43,0,8,5,5,DARK);box(n,-3,44,0,7,3.5,4.7,GOLD);blade(n,v(-2,43,0),v(-25,50,0),v(-47,30,0),v(-42,4,0),20,8,.42,2.1,.2);rod(n,v(-2,37,0),v(-9,43,0),2,2,ROOT);
    for(int i=0;i<3;i++)box(n,-4-i*2,47+i*.7,0,1.6,4.8,1.5,WHEAT,rot(0,0,30+i*10));
   }else{box(n,0,0,0,2.8,13,3,WOOD);cuff(n,-5.7,3.7,3.7,1.8);cuff(n,5.7,4.1,3.8,2);box(n,s,7,0,5,4,4.4,AMBER);blade(n,v(0,8,0),v(s*17,15,0),v(s*23,-1,0),v(s*13,-11,0),14,5.2,.48,1.65,.15);}
  }
  void build(){
   wood("pelvis",0,-1,0,big?30:28,12,big?22:19,5);box("pelvis",0,4,0,big?34:30,5,23,BARK);box("pelvis",0,4,12,8,5,1.6,GOLD);box("pelvis",0,4,13,4,2.9,.7,MOSS);
   wood("chest",0,-7,0,big?34:30,20,big?22:21,7);wood("chest",0,4,0,big?49:35,17,big?27:21,8);box("chest",0,9,-3,34,11,19,WOOD);
   for(int s:new int[]{-1,1}){for(int j=0;j<3;j++){
    V[] p={v(s*(17-j*4),10-j*2,11),v(s*(12-j*2),3-j*3,14),v(s*(7+j*2),-7,12),v(s*(12+j*2),-16,9)};
    for(int i=0;i<3;i++)rod("chest",p[i],p[i+1],big?3.2:2.4,3.3,j%2==0?ROOT:AMBER);}
    rock("chest",s*(big?18:15),7,-1,big?10:7,10,16,rot(0,0,-s*15));}
   box("tabard",0,-7,0,big?12:10,big?17:12,1.8,LINEN);box("tabard",0,-.8,1,big?12:10,1.5,.4,RED);
   for(int i=-3;i<=3;i++){box("tabard",i,-6-abs(i),1.01,1.05,1.05,.42,RED);box("tabard",i,-9+abs(i),1.01,1.05,1.05,.42,RED);}
   for(int i=0;i<5;i++)box("tabard",-4.5+i*2.2,big?-15:-12,0,1.7,3,1.8,i%2==0?LINEN:GOLD);
   wood("head",0,0,0,hw,hh,hd,5);box("head",0,hh*.33,hd*.48,hw+2,4,3.8,BARK);
   for(int s:new int[]{-1,1}){box("head",s*hw*.255,hh*.08,hd*.54,hw*.38,5.1,1.6,DARK);box("head",s*hw*.255,hh*.08,hd*.60,hw*.29,2.7,.6,EYE);box("head",s*hw*.255,hh*.12+3,hd*.63,hw*.43,3.3,2,AMBER,rot(0,0,-s*12));box("head",s*hw*.47,-hh*.15,hd*.52,4,8,2.8,WOOD,rot(0,0,s*11));}
   box("head",0,-1,hd*.66,4.5,7,4.7,ROOT);box("head",0,-hh*.30,hd*.59,9,2,1.2,DARK);
   for(int i=0;i<7;i++){double L=(big?11:16)-abs(i-3)*1.6;V mid=v(.4*(i-3),-L*.65,.8);rod("beard"+i,ZERO,mid,2.6,3,i%2==0?GOLD:AMBER);rod("beard"+i,mid,v(.7*(i-3),-L,0),2,2.6,i%2==0?AMBER:ROOT);}
   for(int i=0;i<12;i++){double angle=i*2*PI/12;box("head",sin(angle)*hw*.48,hh*.44,cos(angle)*hd*.47,6,3.1,3.5,MOSS,rot(0,toDegrees(angle),0));ear("crown"+i,9.5+2*(i%3),big?2.3:2);}
   for(int i=0;i<backN;i++){String n="back"+i;ear(n,big?22:18,2.9);rod(n,ZERO,v(.8,big?18:13,.5),1.9,1.8,WHEAT);rod(n,v(-1.5,0,0),v(-2.2,big?15:11,1.2),1.4,1.4,AMBER);}
   for(int s:new int[]{-1,1}){
    String n=s<0?"L":"R";double w=big?19:11;
    wood(n+"upper",0,a*.5,0,w,a+1,w*.89,5);rock(n+"upper",0,4,0,w+6,big?10:8,w+3,rot(0,0,s*10));rock(n+"upper",s*2,9,2,w+1,7,w*.85,rot(0,0,-s*12));cuff(n+"upper",a-4,w+.5,w*.9,2.7);
    for(int i=0;i<sN;i++)ear(n+"shoulder"+i,big?19:12,big?3:2.2);
    wood(n+"fore",0,b*.5,0,w+1,b+1,w*.94,5);rock(n+"fore",0,b*.38,3,w+2,9,w*.75,rot(0,0,s*9));cuff(n+"fore",b-5,w+2,w,4);
    double h=big?8.2:6.4;box(n+"hand",0,0,-h*.36,h,h,h*.48,WOOD);
    for(int i=0;i<4;i++){box(n+"finger"+i,0,0,0,h*.75,h*.21,h*.4,AMBER);box(n+"finger"+i,h*.34,0,-h*.25,h*.26,h*.21,h*.45,ROOT);}
    box(n+"thumb",-h*.36,0,0,h*.27,h*.55,h*.55,ROOT);
    w=big?19:12;wood(n+"thigh",0,l*.5,0,w,l+.6,w*.9,5);rock(n+"thigh",0,l*.7,3,w*.8,7,w*.65,rot(0,0,s*7));wood(n+"shin",0,l*.5,0,w-1,l+.6,w*.88,5);rock(n+"shin",0,2,2,w,6,w*.7,rot(0,0,-s*7));box(n+"foot",0,-2.5,3,w+3,6,w+6,BARK);
    for(int i=0;i<4;i++)box(n+"foot",(i-1.5)*(w+1)/4,-2.2,w*.48+4,(w+2)/4-.15,5.8,4.2,i%2==0?WOOD:AMBER);
    if(big){for(int i=0;i<4;i++){double x=(i-1.5)*4.3,shift=(i-1.5)*1.4;
     rod(n+"thigh",v(x,1,7.5),v(x+shift,10,10),3.7,3.8,i%2==0?AMBER:ROOT);rod(n+"thigh",v(x+shift,10,10),v(x*.9,17,8),3.2,3.5,WOOD);
     rod(n+"shin",v(x,1,7),v(x+shift,12,9),3.8,3.5,i%2==0?WOOD:ROOT);rod(n+"shin",v(x+shift,12,9),v(x*1.12,18,8),3.1,3.3,AMBER);}
     rock(n+"upper",s*2,2,-2,w+8,13,w+4,rot(0,0,s*13));rock(n+"fore",0,8,-2,w+4,10,w*.78,rot(0,0,-s*13));
    }else weapon(n+"weapon",s);
   }
   if(big)weapon("scythe",1);
  }
  Map<String,T> pose(boolean walking,double clock,Skill skill,double age,double death){
   var p=new HashMap<String,T>();boolean attack=skill!=Skill.NONE;double ph=clock*(big?.19:.36),u=0,sw=0;
   // For every impact, use a distinct wind-up, contact and recovery window, with the original safe IK range.
   if(!skill.impacts.isEmpty()){
    int first=skill.impacts.getFirst(),last=skill.impacts.getLast();
    if(age<=first){double d=age-first;u=smooth((d+12)/7);sw=(2*smooth((d+5)/5)-1)*u;}
    else if(age>=last){u=1-smooth((age-last-3)/7);sw=(skill.impacts.size()%2==1?1:-1)*u;}
    else for(int i=1;i<skill.impacts.size();i++){int next=skill.impacts.get(i),prev=skill.impacts.get(i-1);if(age<=next){u=1;double window=min(5,next-prev),q=smooth((age-next+window)/window);sw=(i%2==1?1:-1)*(1-2*q);break;}}
   }
   double bob=walking&&!attack?.65*(1-cos(ph*2)):.35*sin(ph),crouch=(big?3:2)*u,yaw=walking&&!attack?10*sin(ph):29*sw;
   if(death>=0){u=0;sw=0;yaw=0;bob=0;crouch=big?3:2;walking=false;}
   V pelvis=v(0,hips+bob-crouch,0);M pr=rot(0,yaw*.35,0);p.put("pelvis",new T(pelvis,pr));V chest=v(0,ch+bob-crouch,0);M cr=rot(walking&&!attack?4:6*u,yaw,0);
   p.put("chest",new T(chest,cr));V head=chest.add(cr.at(v(0,16,2)));M hr=cr.times(rot(0,-yaw*.45,0));p.put("head",new T(head,hr));
   for(int i=0;i<7;i++)p.put("beard"+i,new T(head.add(hr.at(v((i-3)*hw*.118,-hh*.3,hd*.59))),hr.times(rot(3*sin(ph+i*.3)*(walking?2:1),0,0))));
   for(int i=0;i<12;i++){double angle=i*2*PI/12;p.put("crown"+i,new T(head.add(hr.at(v(sin(angle)*hw*.48,hh*.44,cos(angle)*hd*.47))),hr.times(rot(15*cos(angle),0,-20*sin(angle)+2*sin(ph+i)))));}
   for(int i=0;i<backN;i++)p.put("back"+i,new T(chest.add(cr.at(v((i-(backN-1)/2.0)*3.5,13,-14))),cr.times(rot(-155+5*sin(ph+i*.4),0,(i-4)*4))));
   p.put("tabard",new T(pelvis.add(pr.at(v(0,1,12))),pr.times(rot(walking&&!attack?-9+5*sin(ph):-6*u,0,0))));
   V wc=ZERO;M wr=ID;
   if(big){double ang=61+(walking&&!attack?11*sin(ph):-38*sw);
    // Vertical raise for terrain casts, retaining the shared hand targets.
    boolean cast=skill==Skill.EARTH_RIFT||skill==Skill.QUAKE||skill==Skill.RISE||skill==Skill.LOG_WALL||skill==Skill.WOOD_MAZE||skill.aerial();
    wr=cr.times(rot((cast?-20:12)*u,0,ang));wc=chest.add(cr.at(v(0,-10,17+2*u)));p.put("scythe",new T(wc,wr));}
   for(int s:new int[]{-1,1}){
    String n=s<0?"L":"R";V shoulder=chest.add(cr.at(v(s*sh,big?8:5,0))),hand;M grip;
    if(big){hand=wc.add(wr.at(v(0,-s*12,0)));grip=wr;}
    else{double reach=walking&&!attack?sin(ph)*s:sw*(s==1?1:-.82);hand=chest.add(cr.at(v(s*(29-5*u),-20+12*u*(1+s*sw)*.5,12+8*reach)));grip=cr.times(rot(20+55*reach,0,-s*(28+35*reach)));}
    V elbow=ik(shoulder,hand,a,b,v(s,.12,-.55));p.put(n+"upper",new T(shoulder,orient(elbow.sub(shoulder))));p.put(n+"fore",new T(elbow,orient(hand.sub(elbow))));p.put(n+"hand",new T(hand,grip));
    double h=big?8.2:6.4;for(int i=0;i<4;i++)p.put(n+"finger"+i,new T(hand.add(grip.at(v(0,(i-1.5)*h*.215,h*.31))),grip));p.put(n+"thumb",new T(hand,grip));if(!big)p.put(n+"weapon",new T(hand,grip));
    for(int i=0;i<sN;i++){double sp=i-(sN-1)/2.0;p.put(n+"shoulder"+i,new T(shoulder.add(cr.at(v(s*(2+abs(sp)),6,-sp*2))),cr.times(rot(sp*7,0,-s*(105+abs(sp)*3)+3*sin(ph+i)))));}
    V hip=pelvis.add(pr.at(v(s*(big?12:9),-3,0)));double lift=walking&&!attack?max(0,cos(ph)*s)*(big?3.1:2):0;
    V ankle=v(s*(big?16:11),5.5+lift,walking&&!attack?(big?7:5)*sin(ph)*s:s*3*u);V knee=ik(hip,ankle,l,l,v(0,0,1));
    p.put(n+"thigh",new T(hip,orient(knee.sub(hip))));p.put(n+"shin",new T(knee,orient(ankle.sub(knee))));p.put(n+"foot",new T(ankle,rot(0,-s*8,0)));
   }
   return p;
  }
 }
 private static final Guardian SMALL=new Guardian(false),BIG=new Guardian(true);
 public static int bones(boolean big){return (big?BIG:SMALL).geo.size();}
 public static double gripError(boolean big,Skill skill,double age,boolean walking,double clock){
  Guardian g=big?BIG:SMALL;var p=g.pose(walking,clock,skill,age,-1);double err=0;
  for(int s:new int[]{-1,1}){String n=s<0?"L":"R";V hand=p.get(n+"hand").p,elbow=p.get(n+"fore").p,shoulder=p.get(n+"upper").p;
   V expected=big?p.get("scythe").at(v(0,-s*12,0)):p.get(n+"weapon").p;
   err=max(err,max(hand.sub(expected).len(),max(abs(elbow.sub(shoulder).len()-g.a),abs(hand.sub(elbow).len()-g.b))));}
  return err;
 }
 public static List<Face> frame(int phase,double clock,boolean walking,Skill skill,double age,int growth,double death){
  if(death>=60)return List.of();
  boolean big=phase>1;Guardian g=big?BIG:SMALL;
  // The growing colossus follows the same easing as the server collision dimensions.
  if(phase==1&&growth>20){g=BIG;skill=Skill.NONE;walking=false;}
  double scale=g.scale;
  if(phase==1&&growth>20)scale*=.20+.80*smooth((growth-20.0)/40);
  var p=g.pose(walking,clock,skill,age,death);
  double spin=skill==Skill.STRAW_SPIN?360*smooth((age-5)/35):0;M motion=rot(0,spin,0);
  if(death>=0)motion=rot(0,0,72*smooth(death/42));
  double floor=Double.POSITIVE_INFINITY;
  for(var entry:g.geo.entrySet()){
   if(!entry.getKey().endsWith("foot")&&death<0)continue;T t=p.get(entry.getKey());for(Face f:entry.getValue())for(V point:new V[]{f.a,f.b,f.c,f.d})floor=min(floor,motion.at(t.at(point)).y);
  }
  if(!Double.isFinite(floor))floor=0;V offset=v(0,-floor,0);double fade=death<0?0:smooth((death-42)/18);int index=0;
  List<Face> result=new ArrayList<>(g.big?5520:4176);
  for(var entry:g.geo.entrySet()){
   T t=p.get(entry.getKey());if(death>=12&&(entry.getKey().endsWith("weapon")||entry.getKey().equals("scythe")))continue;
   for(Face f:entry.getValue()){
    if(fade>0&&((index++*0x9e3779b9L)&65535)/65535.0<fade)continue;
    int color=f.color;if(phase==3&&f.luminous)color=0xffff9a25;
    result.add(new Face(motion.at(t.at(f.a)).add(offset).mul(scale),motion.at(t.at(f.b)).add(offset).mul(scale),motion.at(t.at(f.c)).add(offset).mul(scale),motion.at(t.at(f.d)).add(offset).mul(scale),color,f.luminous&&death<0));
   }
  }return result;
 }
 private DozhinnikMesh(){}
}
