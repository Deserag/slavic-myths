package org.slavicmyths.world.dimensions.end;

/** Geometry and determinism, independent of NeoForge runtime. */
public final class LighthouseCheck {
    private static void require(boolean value,String what){if(!value)throw new AssertionError(what);}
    public static void main(String[] args){
        var p=new LighthousePlan(570L);var q=new LighthousePlan(570L);
        int count=0,cores=0,crystals=0,unsupported=0;
        for(int x=-100;x<=100;x++)for(int z=-100;z<=100;z++){
            var c=p.column(x,z);require(c.equals(q.column(x,z)),"deterministic columns");
            for(int y=LighthousePlan.BOTTOM;y<=LighthousePlan.TOP;y++){
                var m=p.material(c,y);
                if(m==null)continue;
                require(m==q.material(c,y),"deterministic voxel");
                count++;
                if(m==LighthousePlan.Material.CORE)cores++;
                if(m==LighthousePlan.Material.CRYSTAL_UP||m==LighthousePlan.Material.CRYSTAL_DOWN)crystals++;
                if(m==LighthousePlan.Material.CRYSTAL_UP||m==LighthousePlan.Material.CRYSTAL_DOWN||m==LighthousePlan.Material.LANTERN){
                    var support=p.material(c,y+(m==LighthousePlan.Material.CRYSTAL_DOWN?1:-1));
                    if(support==null||support==LighthousePlan.Material.CRYSTAL_UP||support==LighthousePlan.Material.CRYSTAL_DOWN||support==LighthousePlan.Material.LANTERN)unsupported++;
                }
            }
        }
        require(count>100000&&count<1000000,"bounded monumental geometry "+count);
        require(cores==1,"one heart");
        require(crystals>50,"natural formations");
        require(unsupported==0,"all crystal formations and lanterns attached: "+unsupported);
        require(p.material(p.column(0,0),40)==null,"hollow shaft");
        require(p.material(p.column(16,0),100)!=null&&p.material(p.column(16,0),101)==null,"one-step crown access");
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
        System.out.println("Great Lighthouse: "+count+" voxels, "+crystals+" formations, one core; route and bounds OK");
    }
}
