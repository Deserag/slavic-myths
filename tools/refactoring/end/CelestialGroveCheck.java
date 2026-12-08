package org.slavicmyths.world.dimensions.end;

import java.util.EnumSet;

public final class CelestialGroveCheck {
    private static long checks;
    private static void require(boolean value,String message) {
        checks++;
        if(!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        long regions=0,trees=0,shared=0;
        var species=EnumSet.noneOf(CelestialTreeLayout.Species.class);
        var neighbors=EnumSet.noneOf(EndRegionLayout.Kind.class);
        for(long seed:new long[]{0,1,-1,42,123456789,Long.MIN_VALUE,Long.MAX_VALUE}) {
            for(int cx=-20;cx<=20;cx++) for(int cz=-20;cz<=20;cz++) {
                var r=EndRegionLayout.region(seed,cx,cz);
                if(r.kind()!=EndRegionLayout.Kind.CELESTIAL_GROVE) continue;
                regions++;
                var p=CelestialGroveProfile.create(r);
                require(p.equals(CelestialGroveProfile.create(r)),"profile deterministic");
                require(p.islands().size()>=4&&p.islands().size()<=6,"island count");
                for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) neighbors.add(EndRegionLayout.region(seed,cx+d[0],cz+d[1]).kind());
                for(int i=0;i<p.islands().size();i++) {
                    var a=p.islands().get(i);
                    require(r.contains(a.x()-a.radius(),a.z()-a.radius())&&r.contains(a.x()+a.radius(),a.z()+a.radius()),"footprint");
                    for(int j=0;j<i;j++) {
                        var b=p.islands().get(j);
                        require(Math.hypot(a.x()-b.x(),a.z()-b.z())>a.radius()+b.radius(),"island separation");
                    }
                }
                int gx0=Math.floorDiv(r.centerX()-340,CelestialTreeLayout.GRID),gx1=Math.floorDiv(r.centerX()+340,CelestialTreeLayout.GRID);
                int gz0=Math.floorDiv(r.centerZ()-340,CelestialTreeLayout.GRID),gz1=Math.floorDiv(r.centerZ()+340,CelestialTreeLayout.GRID);
                for(int gx=gx0;gx<=gx1;gx++) for(int gz=gz0;gz<=gz1;gz++) {
                    var t=CelestialTreeLayout.anchor(p,gx,gz);
                    if(t==null) continue;
                    trees++; species.add(t.species());
                    require(t.equals(CelestialTreeLayout.anchor(p,gx,gz)),"anchor deterministic");
                    require(t.y()==p.columnAt(t.x(),t.z()).orElseThrow().topY()+1,"anchor height");
                    require(t.partAt(t.x(),t.y(),t.z())==CelestialTreeLayout.Part.LOG,"trunk base");
                    require(t.partAt(t.x(),t.y()+t.height(),t.z())==CelestialTreeLayout.Part.LOG,"trunk top");
                    require(r.contains(t.x()-t.radius(),t.z()-t.radius())&&r.contains(t.x()+t.radius(),t.z()+t.radius()),"tree bounds");
                    require(t.y()+t.height()+5<256,"build height");
                    require(!CelestialRootLayout.intersectsBridge(p,t.x(),t.z(),t.radius()),"clear bridge corridor");
                    int bx=t.x()&~15,bz=t.z()&~15;
                    require(CelestialTreeLayout.forChunk(p,bx,bz).contains(t),"anchor chunk");
                    if(t.x()+t.radius()>=bx+16) {
                        require(CelestialTreeLayout.forChunk(p,bx+16,bz).contains(t),"east crown chunk"); shared++;
                    }
                    if(t.z()+t.radius()>=bz+16) {
                        require(CelestialTreeLayout.forChunk(p,bx,bz+16).contains(t),"south crown chunk"); shared++;
                    }
                }
            }
        }
        require(species.size()==3&&shared>0,"species and shared chunks");
        require(neighbors.containsAll(EnumSet.of(EndRegionLayout.Kind.VANILLA,EndRegionLayout.Kind.SILENT_ISLANDS,EndRegionLayout.Kind.OBSIDIAN_RIDGES,EndRegionLayout.Kind.FORGOTTEN_LANDS,EndRegionLayout.Kind.STAR_WASTELAND)),"neighbor coverage");
        System.out.printf("PASS checks=%d regions=%d trees=%d shared=%d%n",checks,regions,trees,shared);
    }
}
