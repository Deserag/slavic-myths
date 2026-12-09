import org.slavicmyths.world.dimensions.end.StarObservatoryPlan;
import java.util.*;
public class Check {
 static StarObservatoryPlan.Material m(StarObservatoryPlan p,int x,int y,int z){return p.material(p.column(x,z),y);}
 public static void main(String[] args){
  for(long seed:new long[]{0,1,-1,571202612L}){
   var p=new StarObservatoryPlan(seed);var q=new StarObservatoryPlan(seed);
   Set<StarObservatoryPlan.Point> distinct=new HashSet<>();
   for(var c:StarObservatoryPlan.CACHES){var a=c.position();if(!distinct.add(a)||m(p,a.x(),a.y(),a.z())!=StarObservatoryPlan.Material.CHEST||m(p,a.x(),a.y()-1,a.z())==null||m(p,a.x(),a.y()+1,a.z())!=null)throw new AssertionError("cache "+c);}
   for(var a:StarObservatoryPlan.DEVICES){if(!distinct.add(a)||m(p,a.x(),a.y(),a.z())!=StarObservatoryPlan.Material.DEVICE||m(p,a.x(),a.y()-1,a.z())==null)throw new AssertionError("device "+a);}
   for(int y=-11;y<=48;y++){if(m(p,-22,y,-10)!=StarObservatoryPlan.Material.LADDER||m(p,-23,y,-10)!=StarObservatoryPlan.Material.BRICK)throw new AssertionError("ladder "+y);}
   for(int z=33;z<=104;z++){int y=48-Math.min(38,Math.max(0,z-33));if(m(p,0,y,z)!=StarObservatoryPlan.Material.BRICK||m(p,0,y+1,z)!=null||m(p,0,y+2,z)!=null)throw new AssertionError("arrival "+z);}
   for(int x=34;x<=58;x++){int y=82-x;if(m(p,x,y,0)!=StarObservatoryPlan.Material.BRICK||m(p,x,y+1,0)!=null||m(p,x,y+2,0)!=null)throw new AssertionError("east "+x);}
   for(int y=16;y<=34;y++)if(m(p,-50,y,31)==null)throw new AssertionError("academy east wall gap "+y);
   for(int y:new int[]{48,68,88})if(m(p,0,y,0)!=StarObservatoryPlan.Material.GLOW)throw new AssertionError("rotunda floor lighting "+y);
   for(int y:new int[]{10,22})if(m(p,-78,y,24)!=StarObservatoryPlan.Material.GLOW)throw new AssertionError("academy floor lighting "+y);
   for(int x=-78;x<=-68;x++){int y=10+x+79;if(m(p,x,y,21)!=StarObservatoryPlan.Material.WOOD||m(p,x,y+1,21)!=null)throw new AssertionError("academy stair "+x);}
   // Full width, eight blocks of headroom under the former obstructing gallery.
   for(int z=30;z<=43;z++)for(int x=-5;x<=5;x++){
    int y=48-Math.min(38,Math.max(0,z-33));
    if(m(p,x,y,z)==null)throw new AssertionError("missing entrance tread");
    for(int h=1;h<=8;h++)if(m(p,x,y+h,z)!=null)throw new AssertionError("blocked entrance "+x+","+y+","+z+" +"+h);
   }
   for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++)if(Math.hypot(x,z)<=18){
    if(m(p,x,48,z)==null)throw new AssertionError("arena floor hole");
    for(int y=49;y<=66;y++)if(m(p,x,y,z)!=null)throw new AssertionError("arena obstruction "+x+","+y+","+z);
   }
   for(int x=-2;x<=8;x++)for(int y=99;y<=111;y++)for(int z=-8;z<=8;z++){
    double t=(x-3)*.8660254037844386+(y-105)*.5, cross=-(x-3)*.5+(y-105)*.8660254037844386;
    if(t>=0&&t<=3&&Math.hypot(cross,z)<=8.5&&m(p,x,y,z)==null)throw new AssertionError("open telescope rear cap");
   }
   var rnd=new Random(571);for(int i=0;i<10000;i++){int x=rnd.nextInt(271)-135,z=rnd.nextInt(271)-135,y=rnd.nextInt(241)-75;if(m(p,x,y,z)!=m(q,x,y,z))throw new AssertionError("determinism");}
   System.out.println("seed "+seed+": 13 supported chests, 3 devices, ladder supports, main/east path samples and 10,000 deterministic samples OK");
  }
 }
}
