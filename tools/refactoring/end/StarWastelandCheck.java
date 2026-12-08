package org.slavicmyths.world.dimensions.end;

import java.util.EnumSet;

public final class StarWastelandCheck {
    private static long checks;
    private static void require(boolean value,String message) {
        checks++;
        if(!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        long regions=0,islands=0,samples=0,caves=0;
        var neighbors=EnumSet.noneOf(EndRegionLayout.Kind.class);
        var materials=EnumSet.noneOf(StarWastelandRules.Material.class);
        var decorations=EnumSet.noneOf(StarWastelandRules.Decoration.class);
        for(long seed:new long[]{0,1,-1,42,123456789,Long.MIN_VALUE,Long.MAX_VALUE}) {
            for(int cx=-20;cx<=20;cx++) for(int cz=-20;cz<=20;cz++) {
                var r=EndRegionLayout.region(seed,cx,cz);
                if(r.kind()!=EndRegionLayout.Kind.STAR_WASTELAND) continue;
                regions++;
                var p=StarWastelandProfile.create(r);
                require(p.equals(StarWastelandProfile.create(r)),"determinism");
                require(p.islands().size()>=5 && p.islands().size()<=8,"island count");
                require(EndRegionLayout.customRegionAt(seed,r.centerX(),r.centerZ()).orElseThrow().equals(r),"ownership");
                for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) neighbors.add(EndRegionLayout.region(seed,cx+d[0],cz+d[1]).kind());
                require(p.columnAt(cx*EndRegionLayout.CELL_SIZE+EndRegionLayout.EDGE_BUFFER-1,r.centerZ()).isEmpty(),"native edge");
                for(int i=0;i<p.islands().size();i++) {
                    var island=p.islands().get(i); islands++;
                    int rad=island.radius();
                    require(r.contains(island.x()-rad,island.z()-rad)&&r.contains(island.x()+rad,island.z()+rad),"region bounds");
                    for(int j=0;j<i;j++) {
                        var other=p.islands().get(j);
                        require(Math.hypot(island.x()-other.x(),island.z()-other.z())>rad+other.radius(),"footprint overlap");
                    }
                    for(int dx=-rad;dx<=rad;dx+=Math.max(1,rad/8)) for(int dz=-rad;dz<=rad;dz+=Math.max(1,rad/8)) {
                        int x=island.x()+dx,z=island.z()+dz;
                        var c=p.columnAt(x,z).orElse(null);
                        if(c==null) continue;
                        samples++;
                        require(c.bottomY()>=1&&c.topY()<=122&&c.bottomY()<=c.topY(),"height");
                        require(c.solid(c.topY()),"roof");
                        if(c.caveLow()<=c.caveHigh()) {
                            caves++;
                            require(!c.solid(c.caveLow())&&!c.solid(c.caveHigh()),"cave mask");
                        }
                        var m=StarWastelandRules.material(seed,0,x,c.topY(),z);
                        require(m==StarWastelandRules.Material.SAND||m==StarWastelandRules.Material.COMPACT,"surface");
                        materials.add(m);
                        for(int depth:new int[]{1,2,3,7,13}) materials.add(StarWastelandRules.material(seed,depth,x,c.topY()-depth,z));
                        decorations.add(StarWastelandRules.decoration(seed,x,z));
                        int h=StarWastelandRules.crystalHeight(seed,x,z);
                        require(h>=2&&h<=6,"crystal height");
                    }
                }
            }
        }
        require(neighbors.containsAll(EnumSet.of(EndRegionLayout.Kind.VANILLA,EndRegionLayout.Kind.SILENT_ISLANDS,EndRegionLayout.Kind.OBSIDIAN_RIDGES,EndRegionLayout.Kind.FORGOTTEN_LANDS)),"adjacency coverage");
        require(caves>0&&materials.size()==StarWastelandRules.Material.values().length&&decorations.size()==StarWastelandRules.Decoration.values().length,"coverage");
        System.out.printf("PASS checks=%d regions=%d islands=%d samples=%d cave_columns=%d%n",checks,regions,islands,samples,caves);
    }
}
