import org.slavicmyths.world.dimensions.end.StarObservatoryPlan;
import java.util.*;
public class Routes {
 static final int R=125,W=251,B=-65,H=218; static final StarObservatoryPlan.Material[] M=StarObservatoryPlan.Material.values();
 final byte[] vox=new byte[W*W*H];final BitSet seen=new BitSet(vox.length);final ArrayDeque<Integer> queue=new ArrayDeque<>();
 int key(int x,int y,int z){return ((x+R)*W+(z+R))*H+(y-B);}
 boolean inside(int x,int y,int z){return Math.abs(x)<=R&&Math.abs(z)<=R&&y>=B&&y<B+H;}
 StarObservatoryPlan.Material m(int x,int y,int z){if(!inside(x,y,z))return null;int v=vox[key(x,y,z)];return v==0?null:M[v-1];}
 boolean clear(int x,int y,int z,boolean open){var a=m(x,y,z);return a==null||a==StarObservatoryPlan.Material.LADDER||(open&&a==StarObservatoryPlan.Material.GATE);}
 boolean walk(int x,int y,int z,boolean open){return inside(x,y,z)&&clear(x,y,z,open)&&clear(x,y+1,z,open)&&(!clear(x,y-1,z,open)||m(x,y,z)==StarObservatoryPlan.Material.LADDER);}
 void add(int x,int y,int z,boolean open){if(!walk(x,y,z,open))return;int i=key(x,y,z);if(!seen.get(i)){seen.set(i);queue.add(i);}}
 Routes(long seed){var p=new StarObservatoryPlan(seed);for(int x=-R;x<=R;x++)for(int z=-R;z<=R;z++){var c=p.column(x,z);for(int y=B;y<B+H;y++){var m=p.material(c,y);if(m!=null)vox[key(x,y,z)]=(byte)(m.ordinal()+1);}}}
 void flood(boolean open){seen.clear();queue.clear();add(0,11,101,open);while(!queue.isEmpty()){int i=queue.remove(),y=i%H+B,z=(i/H)%W-R,x=i/H/W-R;for(var d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}})for(int dy=-1;dy<=1;dy++){if(dy==1&&!clear(x,y+2,z,open))continue;if(dy==-1&&!clear(x+d[0],y+1,z+d[1],open))continue;add(x+d[0],y+dy,z+d[1],open);}if(m(x,y,z)==StarObservatoryPlan.Material.LADDER||m(x,y-1,z)==StarObservatoryPlan.Material.LADDER){add(x,y-1,z,open);add(x,y+1,z,open);}}}
 boolean adjacent(StarObservatoryPlan.Point p){for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if(Math.abs(dx)+Math.abs(dz)==1&&seen.get(key(p.x()+dx,p.y(),p.z()+dz)))return true;return false;}
 void connected(){
  int total=0,start=-1;for(int i=0;i<vox.length;i++)if(vox[i]!=0){total++;if(start<0)start=i;}
  var visited=new BitSet(vox.length);int[] pending=new int[total];int read=0,write=0;
  pending[write++]=start;visited.set(start);
  while(read<write){int i=pending[read++],y=i%H,z=(i/H)%W,x=i/H/W;
   int[] neighbors={y>0?i-1:-1,y<H-1?i+1:-1,z>0?i-H:-1,z<W-1?i+H:-1,x>0?i-W*H:-1,x<W-1?i+W*H:-1};
   for(int n:neighbors)if(n>=0&&vox[n]!=0&&!visited.get(n)){visited.set(n);pending[write++]=n;}
  }
  require(write==total,"disconnected blocks: "+(total-write));
  System.out.println("OBSERVATORY_CONNECTED "+total+" blocks");
 }
 static void require(boolean good,String label){if(!good)throw new AssertionError(label);}
 public static void main(String[] args){for(long seed:new long[]{0,1,-1,571202612L}){
  var r=new Routes(seed);r.connected();r.flood(false);for(var c:StarObservatoryPlan.CACHES)require(r.adjacent(c.position())==(c.loot()!=StarObservatoryPlan.Loot.SECRET),"closed: "+c);
  for(var p:StarObservatoryPlan.DEVICES)require(r.adjacent(p),"device "+p);
  require(r.adjacent(StarObservatoryPlan.LOCK),"lock");
  r.flood(true);require(r.adjacent(StarObservatoryPlan.CACHES.getLast().position()),"secret after gate");
  System.out.println("seed "+seed+": reachable ordinary chests and all controls; secret gated correctly");
 }}
}
