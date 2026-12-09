package org.slavicmyths.world.dimensions.end;

public final class CelestialLakesCheck {
    public static void main(String[] args) {
        long checks=0,wet=0,regions=0,falls=0,closed=0,lips=0;
        int[][] neighbors={{1,0},{-1,0},{0,1},{0,-1}};
        for(long seed:new long[]{0,1,-1,42,987654321L,Long.MIN_VALUE}) {
            int selected=0;
            for(int cx=-30;cx<=30 && selected<40;cx++) for(int cz=-30;cz<=30 && selected<40;cz++) {
                if(EndRegionLayout.reservedKind(seed,cx,cz)!=EndRegionLayout.Kind.CELESTIAL_LAKES) continue;
                var region=new EndRegionLayout.Region(seed,cx,cz,EndRegionLayout.Kind.CELESTIAL_LAKES);
                var plan=CelestialLakesProfile.create(region);
                if(!plan.equals(CelestialLakesProfile.create(region))) throw new AssertionError("nondeterministic plan");
                if(plan.islands().size()<4 || plan.islands().size()>6 || plan.islands().getFirst().outlet()==null) throw new AssertionError("island count or main outlet");
                if(EndRegionLayout.region(seed,cx,cz).kind()!=EndRegionLayout.Kind.CELESTIAL_LAKES) throw new AssertionError("lake region not active");
                selected++; regions++;
                for(var island:plan.islands()) {
                    var center=plan.columnAt(island.x(),island.z()).orElseThrow();
                    if(!center.hasLake() || center.lakeLevel()!=island.level()) throw new AssertionError("dry center");
                    var outlet=island.outlet();
                    if(outlet==null) closed++;
                    else {
                        for(int t=outlet.start();t<=outlet.end();t++) {
                            var c=plan.columnAt(island.x()+t*outlet.dx(),island.z()+t*outlet.dz()).orElseThrow();
                            if(!plan.spillwayAt(island.x()+t*outlet.dx(),island.z()+t*outlet.dz()) || !c.hasLake() || !c.waterAt(island.level())) throw new AssertionError("broken spillway");
                            checks++;
                        }
                    }
                    long islandWet=0, islandFalls=0,islandLips=0;
                    for(int x=island.x()-island.radius();x<=island.x()+island.radius();x++) for(int z=island.z()-island.radius();z<=island.z()+island.radius();z++) {
                        if(Math.hypot((double)x-island.x(),(double)z-island.z())>island.radius()) continue;
                        var col=plan.columnAt(x,z).orElse(null);
                        if(col==null) continue;
                        if(!region.contains(x,z)) throw new AssertionError("outside region");
                        if(col.cascade()) {
                            if(outlet==null || col.topY()!=-1 || col.lakeLevel()!=island.level() || !col.waterAt(0) || col.waterAt(-1) || col.waterAt(col.lakeLevel()+1)) throw new AssertionError("invalid cascade bounds");
                            for(int y=0;y<=col.lakeLevel();y++) { if(col.solid(y)||!col.waterAt(y)) throw new AssertionError("interrupted fall"); checks++; }
                            islandFalls++; falls++; continue;
                        }
                        if(col.bottomY()<1 || col.topY()>=128 || col.topY()-col.bottomY()<3) throw new AssertionError("invalid bounds");
                        checks++;
                        if(!col.hasLake()) continue;
                        islandWet++; wet++;
                        if(col.spillLip()) {islandLips++;lips++;}
                        if(col.lakeLevel()!=island.level() || col.lakeLevel()>=128 || col.waterAt(col.topY())) throw new AssertionError("lake level seed="+seed+" region="+cx+","+cz+" island="+island+" pos="+x+","+z+" col="+col);
                        for(var d:neighbors) {
                            var adjacent=plan.columnAt(x+d[0],z+d[1]).orElse(null);
                            boolean contained=adjacent!=null && (adjacent.waterAt(col.lakeLevel()) || adjacent.solid(col.lakeLevel()));
                            boolean exit=col.spillLip() && outlet!=null && d[0]==outlet.dx() && d[1]==outlet.dz();
                            if(!contained && !exit) throw new AssertionError("unplanned leak at "+x+","+z);
                            checks++;
                        }
                    }
                    if(islandWet<100 || islandFalls!=(outlet==null?0:1) || islandLips!=(outlet==null?0:3)) throw new AssertionError("lake/outlet count");
                }
                if(plan.columnAt(cx*EndRegionLayout.CELL_SIZE,cz*EndRegionLayout.CELL_SIZE).isPresent()) throw new AssertionError("buffer occupied");
            }
            if(selected!=40) throw new AssertionError("insufficient samples");
        }
        if(falls==0 || closed==0) throw new AssertionError("missing variety");
        System.out.printf("PASS checks=%d regions=%d lakeColumns=%d waterfalls=%d closed=%d lips=%d%n",checks,regions,wet,falls,closed,lips);
    }
}
