package org.slavicmyths.world.dimensions.end;

public final class CelestialRootCheck {
    private static long checks;
    private static void require(boolean value,String message) {
        checks++;
        if(!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        long regions=0,bridges=0,steps=0,roots=0;
        for(long seed:new long[]{0,1,-1,42,123456789,Long.MIN_VALUE,Long.MAX_VALUE}) {
            for(int cx=-20;cx<=20;cx++) for(int cz=-20;cz<=20;cz++) {
                var r=EndRegionLayout.region(seed,cx,cz);
                if(r.kind()!=EndRegionLayout.Kind.CELESTIAL_GROVE) continue;
                regions++;
                var p=CelestialGroveProfile.create(r);
                require(p.bridges().equals(CelestialRootLayout.bridges(p)),"bridge determinism");
                require(p.bridges().size()<=2,"bridge count bound");
                for(var b:p.bridges()) {
                    bridges++;
                    require(b.steps().size()>=13&&b.steps().size()<=137,"length bound");
                    var first=b.steps().getFirst();var last=b.steps().getLast();
                    require(p.columnAt(first.x(),first.z()).orElseThrow().topY()+1==first.y(),"start");
                    require(p.columnAt(last.x(),last.z()).orElseThrow().topY()+1==last.y(),"end");
                    int air=0;
                    CelestialRootLayout.Step prev=null;
                    for(var s:b.steps()) {
                        steps++;
                        require(r.contains(s.x()-1,s.z()-1)&&r.contains(s.x()+1,s.z()+1),"region bound");
                        require(s.y()>0&&s.y()<256,"height");
                        var land=p.columnAt(s.x(),s.z()).orElse(null);
                        if(land==null) air++;
                        else require(s.y()>land.topY(),"clear deck above terrain");
                        if(prev!=null) {
                            require(Math.abs(s.x()-prev.x())+Math.abs(s.z()-prev.z())==1,"horizontal continuity");
                            require(Math.abs(s.y()-prev.y())<=1,"walkable slope");
                        }
                        prev=s;
                    }
                    require(air>=10,"real void span");
                }
                for(int x=r.centerX()-100;x<r.centerX()+100;x+=3) for(int z=r.centerZ()-100;z<r.centerZ()+100;z+=3) {
                    int n=CelestialRootLayout.rootLength(seed,x,z);
                    require(n>=0&&n<=21,"root length");
                    require(n==CelestialRootLayout.rootLength(seed,x,z),"root determinism");
                    if(n>0) roots++;
                }
            }
        }
        require(regions>0&&bridges>0&&roots>0,"coverage");
        System.out.printf("PASS checks=%d regions=%d bridges=%d steps=%d roots=%d%n",checks,regions,bridges,steps,roots);
    }
}
