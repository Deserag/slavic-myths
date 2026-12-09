package org.slavicmyths.world.dimensions.end;

public final class CrimsonArchipelagoCheck {
    private static long checks;
    private static void require(boolean value,String message) {checks++; if(!value) throw new AssertionError(message);}
    private record Cell(int x,int y,int z) {}
    private static void shapeConnectivity() {
        int variants=0;
        for(var kind:CrimsonPlantLayout.Kind.values()) {
            boolean bloom=kind==CrimsonPlantLayout.Kind.BLOOM;
            for(int h=bloom?12:6;h<=(bloom?20:10);h++)
                for(int r=bloom?6:3;r<=(bloom?8:5);r++)
                    for(int rotation=0;rotation<4;rotation++) {
                        var plant=new CrimsonPlantLayout.Plant(0,0,0,h,r,kind,rotation);
                        var cells=new java.util.HashSet<Cell>();
                        for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) for(int y=0;y<=h+3;y++)
                            if(plant.partAt(x,y,z)!=null) cells.add(new Cell(x,y,z));
                        var queue=new java.util.ArrayDeque<Cell>();
                        var root=new Cell(0,0,0);
                        require(cells.remove(root),"plant root");
                        queue.add(root);
                        int[][] dirs={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
                        while(!queue.isEmpty()) {
                            var c=queue.remove();
                            for(var d:dirs) {
                                var neighbor=new Cell(c.x()+d[0],c.y()+d[1],c.z()+d[2]);
                                if(cells.remove(neighbor)) queue.add(neighbor);
                            }
                        }
                        require(cells.isEmpty(),"disconnected flower/coral geometry");
                        variants++;
                    }
        }
        require(variants==168,"all shape combinations");
    }
    public static void main(String[] args) {
        shapeConnectivity();
        long regions=0,islands=0,blooms=0,corals=0,shared=0;
        for(long seed:new long[]{0,1,-1,42,987654321L,Long.MIN_VALUE,Long.MAX_VALUE}) {
            int selected=0;
            for(int cx=-12;cx<=12&&selected<8;cx++) for(int cz=-12;cz<=12&&selected<8;cz++) {
                if(EndRegionLayout.reservedKind(seed,cx,cz)!=EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO) continue;
                var r=new EndRegionLayout.Region(seed,cx,cz,EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO);
                var p=CrimsonArchipelagoProfile.create(r);
                require(p.equals(CrimsonArchipelagoProfile.create(r)),"determinism");
                require(p.islands().size()>=6&&p.islands().size()<=8,"island count");
                for(int i=0;i<p.islands().size();i++) {
                    var a=p.islands().get(i);islands++;
                    require(r.contains(a.x()-a.radius(),a.z()-a.radius())&&r.contains(a.x()+a.radius(),a.z()+a.radius()),"footprint");
                    for(int j=0;j<i;j++) {
                        var b=p.islands().get(j);
                        require(Math.hypot(a.x()-b.x(),a.z()-b.z())>a.radius()+b.radius(),"separation");
                    }
                    for(int x=a.x()-a.radius();x<=a.x()+a.radius();x+=4) for(int z=a.z()-a.radius();z<=a.z()+a.radius();z+=4) {
                        var c=p.columnAt(x,z).orElse(null);
                        if(c!=null) require(c.bottomY()>=1&&c.topY()<128&&c.bottomY()<=c.topY(),"height");
                    }
                }
                int left=cx*EndRegionLayout.CELL_SIZE,back=cz*EndRegionLayout.CELL_SIZE;
                require(p.columnAt(left,r.centerZ()).isEmpty(),"region margin");
                for(int gx=Math.floorDiv(left,28);gx<=Math.floorDiv(left+1023,28);gx++)
                    for(int gz=Math.floorDiv(back,28);gz<=Math.floorDiv(back+1023,28);gz++) {
                        var plant=CrimsonPlantLayout.anchor(p,gx,gz);
                        if(plant==null) continue;
                        require(plant.equals(CrimsonPlantLayout.anchor(p,gx,gz)),"plant determinism");
                        require(plant.partAt(plant.x(),plant.y(),plant.z())!=null,"stem base");
                        require(plant.y()+plant.height()+3<256,"plant height");
                        if(plant.kind()==CrimsonPlantLayout.Kind.BLOOM) blooms++; else corals++;
                        for(int x=(plant.x()-plant.radius())&~15;x<=plant.x()+plant.radius();x+=16)
                            for(int z=(plant.z()-plant.radius())&~15;z<=plant.z()+plant.radius();z+=16) {
                                require(CrimsonPlantLayout.forChunk(p,x,z).contains(plant),"chunk anchor shared");shared++;
                            }
                    }
                selected++;regions++;
            }
            require(selected==8,"seed coverage");
        }
        require(blooms>0&&corals>0,"plant diversity");
        System.out.printf("PASS checks=%d regions=%d islands=%d blooms=%d corals=%d chunkIntersections=%d%n",checks,regions,islands,blooms,corals,shared);
    }
}
