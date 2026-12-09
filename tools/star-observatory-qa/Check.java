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
   for(int y:new int[]{10,22})if(m(p,-75,y,27)!=StarObservatoryPlan.Material.GLOW)throw new AssertionError("academy floor lighting "+y);
   for(int x=-78;x<=-68;x++){int y=10+x+79;if(m(p,x,y,21)!=StarObservatoryPlan.Material.WOOD||m(p,x,y+1,21)!=null)throw new AssertionError("academy stair "+x);}
   var rnd=new Random(571);for(int i=0;i<10000;i++){int x=rnd.nextInt(271)-135,z=rnd.nextInt(271)-135,y=rnd.nextInt(241)-75;if(m(p,x,y,z)!=m(q,x,y,z))throw new AssertionError("determinism");}
   System.out.println("seed "+seed+": 13 supported chests, 3 devices, ladder supports, main/east path samples and 10,000 deterministic samples OK");
  }
 }
}
