package org.slavicmyths.world.dimensions.end;

public final class DeepIslandCheck {
    private static long checks;
    private static void require(boolean value,String message) {checks++;if(!value) throw new AssertionError(message);}
    public static void main(String[] args) {
        long regions=0,islands=0,caves=0,shafts=0,spires=0;
        for(long seed:new long[]{0,1,-1,42,987654321L,Long.MIN_VALUE,Long.MAX_VALUE}) {
            int selected=0;
            for(int cx=-12;cx<=12&&selected<8;cx++) for(int cz=-12;cz<=12&&selected<8;cz++) {
                if(EndRegionLayout.reservedKind(seed,cx,cz)!=EndRegionLayout.Kind.DEEP_ISLANDS) continue;
                var r=new EndRegionLayout.Region(seed,cx,cz,EndRegionLayout.Kind.DEEP_ISLANDS);
                var p=DeepIslandProfile.create(r);
                require(p.equals(DeepIslandProfile.create(r)),"determinism");
                require(p.islands().size()>=4&&p.islands().size()<=6,"island count");
                for(int i=0;i<p.islands().size();i++) {
                    var a=p.islands().get(i);islands++;
                    require(r.contains(a.x()-a.radius(),a.z()-a.radius())&&r.contains(a.x()+a.radius(),a.z()+a.radius()),"footprint");
                    for(int j=0;j<i;j++) {
                        var b=p.islands().get(j);
                        require(Math.hypot(a.x()-b.x(),a.z()-b.z())>a.radius()+b.radius(),"separation");
                    }
                    var center=p.columnAt(a.x(),a.z()).orElseThrow();
                    require(center.hasCave()&&!center.entrance(),"central chamber");
                    var entry=p.columnAt(a.entranceX(),a.z()).orElseThrow();
                    require(entry.entrance()&&!entry.solid(entry.topY()),"open shaft");
                    int previousLow=center.caveLow(),previousHigh=center.caveHigh();
                    for(int x=a.x();x<=a.entranceX();x++) {
                        var c=p.columnAt(x,a.z()).orElseThrow();
                        require(c.hasCave()&&Math.min(previousHigh,c.caveHigh())-Math.max(previousLow,c.caveLow())>=2,"connected cave passage");
                        previousLow=c.caveLow();previousHigh=c.caveHigh();
                    }
                    for(int x=a.x()-a.radius();x<=a.x()+a.radius();x+=2) for(int z=a.z()-a.radius();z<=a.z()+a.radius();z+=2) {
                        var c=p.columnAt(x,z).orElse(null);
                        if(c==null) continue;
                        require(c.bottomY()>=1&&c.topY()<128&&c.bottomY()<=c.baseY()&&c.baseY()<=c.topY(),"height");
                        require(c.solid(c.bottomY())&&c.solid(c.baseY()),"solid underside");
                        if(c.bottomY()<c.baseY()) spires++;
                        if(c.hasCave()) {
                            caves++;
                            require(c.caveLow()>=c.baseY()+3&&c.caveHigh()-c.caveLow()>=3,"solid floor and headroom");
                            require(c.solid(c.caveLow()-1)&&!c.solid(c.caveLow())&&!c.solid(c.caveHigh()),"cave mask");
                            if(c.entrance()) {shafts++;require(c.caveHigh()==c.topY(),"shaft open");}
                            else require(c.caveHigh()<=c.topY()-3&&c.solid(c.topY()),"roof");
                        }
                    }
                }
                require(p.columnAt(cx*1024,r.centerZ()).isEmpty(),"region margin");
                selected++;regions++;
            }
            require(selected==8,"seed coverage");
        }
        require(caves>0&&shafts>0&&spires>0,"shape diversity");
        System.out.printf("PASS checks=%d regions=%d islands=%d caveColumns=%d shaftColumns=%d spireColumns=%d%n",checks,regions,islands,caves,shafts,spires);
    }
}
