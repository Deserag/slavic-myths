package org.slavicmyths.world.dimensions.end;

/** Geometry and determinism, independent of NeoForge runtime. */
public final class LighthouseCheck {
    private static void require(boolean value,String what){if(!value)throw new AssertionError(what);}
    private record Pos(int x,int y,int z){}
    private static boolean walkable(LighthousePlan p,Pos pos){
        var c=p.column(pos.x,pos.z);
        return p.material(c,pos.y)!=null&&p.material(c,pos.y+1)==null&&p.material(c,pos.y+2)==null;
    }
    private static void verifyCrownRoute(LighthousePlan p){
        var seen=new java.util.HashSet<Pos>();var queue=new java.util.ArrayDeque<Pos>();
        // Pick any accessible stair tread at Y95 and walk/jump one block at a time.
        for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
            var c=p.column(x,z);var pos=new Pos(x,95,z);
            if(c.r()>=9.5&&c.r()<=14.5&&walkable(p,pos)){seen.add(pos);queue.add(pos);}
        }
        boolean reached=false;
        while(!queue.isEmpty()){
            Pos pos=queue.remove();
            if(pos.y==100&&Math.hypot(pos.x,pos.z)<8){reached=true;break;}
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}})for(int dy=-1;dy<=1;dy++){
                var next=new Pos(pos.x+d[0],pos.y+dy,pos.z+d[1]);
                if(next.y<94||next.y>100||Math.hypot(next.x,next.z)>22||!walkable(p,next))continue;
                if(dy>0&&p.material(p.column(pos.x,pos.z),pos.y+3)!=null)continue;
                if(seen.add(next))queue.add(next);
            }
        }
        require(reached,"continuous stairs to crown chamber");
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
