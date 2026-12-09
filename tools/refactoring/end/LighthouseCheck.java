package org.slavicmyths.world.dimensions.end;

/** Geometry and determinism, independent of NeoForge runtime. */
public final class LighthouseCheck {
    private static void require(boolean value,String what){if(!value)throw new AssertionError(what);}
    private record Pos(int x,int y,int z){}
    private static boolean walkable(LighthousePlan p,Pos pos){
        var c=p.column(pos.x,pos.z);
        return p.material(c,pos.y)!=null&&p.material(c,pos.y+1)==null&&p.material(c,pos.y+2)==null;
    }
    private static boolean step(LighthousePlan p,Pos from,Pos to){
        if(!walkable(p,from)||!walkable(p,to)||Math.abs(from.y-to.y)>1||Math.abs(from.x-to.x)+Math.abs(from.z-to.z)!=1)return false;
        // A step up or down must leave space over the lower tread for the player's head.
        Pos lower=from.y<=to.y?from:to;
        return from.y==to.y||p.material(p.column(lower.x,lower.z),lower.y+3)==null;
    }
    private static void verifyCrownRoute(LighthousePlan p){
        // Fixed real tread at the end of the old helix, not an arbitrary reachable sample.
        Pos previous=new Pos(0,94,-11);
        require(walkable(p,previous),"existing helical stair entry");
        for(int x=1;x<=9;x++){
            Pos next=new Pos(x,LighthousePlan.crownRampFloor(x),-11);
            require(step(p,previous,next)&&step(p,next,previous),"connected ramp tread "+x);
            previous=next;
        }
        // Walk from ramp onto the actual floor of the optical chamber.
        for(int z=-10;z<=-6;z++){
            Pos next=new Pos(9,100,z);
            require(step(p,previous,next),"continuous crown floor "+z);previous=next;
        }
        // Check the whole staircase, starting from the actual entry, and the upper bridge.
        verifyRoute(p,new Pos(0,0,0),new Pos(9,100,-6),0,100,28);
        verifyRoute(p,new Pos(-23,81,0),new Pos(9,100,-6),78,100,25);
    }
    private static void verifyRoute(LighthousePlan p,Pos start,Pos goal,int minY,int maxY,int radius){
        var seen=new java.util.HashSet<Pos>();var queue=new java.util.ArrayDeque<Pos>();
        require(walkable(p,start),"walkable starting point "+start);seen.add(start);queue.add(start);
        while(!queue.isEmpty()){
            Pos pos=queue.remove();
            if(pos.equals(goal))return;
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}})for(int dy=-1;dy<=1;dy++){
                var next=new Pos(pos.x+d[0],pos.y+dy,pos.z+d[1]);
                if(next.y<minY||next.y>maxY||Math.hypot(next.x,next.z)>radius||seen.contains(next)||!step(p,pos,next))continue;
                seen.add(next);queue.add(next);
            }
        }
        throw new AssertionError("no continuous route "+start+" -> "+goal+"; visited "+seen.size());
    }
    private static void verifyLighting(LighthousePlan p){
        require(p.material(p.column(0,0),0)==LighthousePlan.Material.GLOW,"arena floor emitter");
        require(p.material(p.column(7,7),0)==LighthousePlan.Material.GLOW,"arena light grid");
        require(p.material(p.column(0,10),81)==LighthousePlan.Material.GLOW||p.material(p.column(0,10),81)==null,"no obstruction in shaft");
        require(p.material(p.column(7,7),100)==LighthousePlan.Material.GLOW,"crown light grid");
        require(p.material(p.column(-64,4),81)==LighthousePlan.Material.BRICK||p.material(p.column(-64,4),81)==LighthousePlan.Material.GLOW,"bridge flooring");
        for(int x=1;x<=9;x++)require(p.material(p.column(x,-12),LighthousePlan.crownRampFloor(x))==LighthousePlan.Material.GLOW,"lit ramp edge");
        int stairLights=0,wallLights=0,roadLights=0;
        for(int x=-100;x<=100;x++)for(int z=-100;z<=100;z++){
            var c=p.column(x,z);
            if(c.r()>=9.5&&c.r()<=14.5)for(int y=1;y<94;y++)if(p.material(c,y)==LighthousePlan.Material.GLOW)stairLights++;
            if(c.r()>=16&&c.r()<=18)for(int y=1;y<100;y++)if(p.material(c,y)==LighthousePlan.Material.GLOW)wallLights++;
            if(c.spiralY()>=0&&Math.abs(c.spiralOffset())>=4.5&&Math.abs(c.spiralOffset())<=5.6&&p.material(c,c.spiralY())==LighthousePlan.Material.GLOW)roadLights++;
        }
        require(stairLights>100&&wallLights>50&&roadLights>100,"integrated lighting coverage");
        System.out.println("LIGHTHOUSE_V4_LIGHTS stair="+stairLights+" wall="+wallLights+" road="+roadLights);
    }
    public static void main(String[] args){
        var p=new LighthousePlan(570L);var q=new LighthousePlan(570L);
        int count=0,cores=0,aux=0,crystals=0,unsupported=0;
        for(int x=-100;x<=100;x++)for(int z=-100;z<=100;z++){
            var c=p.column(x,z);require(c.equals(q.column(x,z)),"deterministic columns");
            for(int y=LighthousePlan.BOTTOM;y<=LighthousePlan.TOP;y++){
                var m=p.material(c,y);
                if(m==null)continue;
                require(m==q.material(c,y),"deterministic voxel");
                count++;
                if(m==LighthousePlan.Material.CORE)cores++;
                if(m==LighthousePlan.Material.AUX_CORE)aux++;
                if(m==LighthousePlan.Material.CRYSTAL_UP||m==LighthousePlan.Material.CRYSTAL_DOWN)crystals++;
                if(m==LighthousePlan.Material.CRYSTAL_UP||m==LighthousePlan.Material.CRYSTAL_DOWN||m==LighthousePlan.Material.LANTERN){
                    var support=p.material(c,y+(m==LighthousePlan.Material.CRYSTAL_DOWN?1:-1));
                    if(support==null||support==LighthousePlan.Material.CRYSTAL_UP||support==LighthousePlan.Material.CRYSTAL_DOWN||support==LighthousePlan.Material.LANTERN)unsupported++;
                }
            }
        }
        require(count>100000&&count<1000000,"bounded monumental geometry "+count);
        require(cores==1&&aux==4,"one owner and four auxiliary hearts");
        require(crystals>50,"natural formations");
        require(unsupported==0,"all crystal formations and lanterns attached: "+unsupported);
        require(p.material(p.column(0,0),40)==null,"hollow shaft");
        require(p.material(p.column(16,0),100)!=null&&p.material(p.column(16,0),101)==null,"one-step crown access");
        verifyCrownRoute(p);
        verifyLighting(p);
        require(new LighthousePlan(570L,3).material(p.column(7,7),0)==LighthousePlan.Material.BRICK,"v3 geometry preserved");
        require(p.material(p.column(25,25),125)==null,"v2 crown is render-only");
        require(new LighthousePlan(570L,1).material(p.column(25,25),125)!=null,"v1 saved ring remains physical");
        require(p.material(p.column(20,0),45)!=null,"radius 20 wall");
        require(p.material(p.column(20,0),5)==null,"entrance open");
        require(p.material(p.column(-20,0),85)==null,"upper bridge entrance");
        require(p.material(p.column(-64,0),81)!=null,"upper bridge deck");
        require(p.column(43,0).spiralY()==0,"spiral begins at ground");
        require(p.column(-84,0).spiralY()>=80,"spiral terminates at gallery");
        for(int i=0;i<450;i++){
            double t=3*Math.PI*i/449.0,r=43+4.4*t;
            var c=p.column((int)Math.round(r*Math.cos(t)),(int)Math.round(r*Math.sin(t)));
            require(c.spiralY()>=0,"continuous external route "+i);
            require(Math.abs(c.spiralY()-(int)Math.round(t*8.6))<=2,"walkable gradient "+i);
            require(p.material(c,c.spiralY())!=null,"walkable deck "+i);
        }
        System.out.println("Great Lighthouse: "+count+" voxels, "+crystals+" formations, one owner + four auxiliary hearts; route and bounds OK");
    }
}
