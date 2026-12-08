package org.slavicmyths.world.dimensions.end;

public final class CrimsonArchipelagoCheck {
    private static long checks;
    private static void require(boolean value,String message) {checks++; if(!value) throw new AssertionError(message);}
    public static void main(String[] args) {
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
