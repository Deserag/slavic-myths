package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Pure island, basin and seed-stable spillway geometry. */
public final class CelestialLakesProfile {
    private static final long SALT = 0x4A37C6B9E15082FDL;
    public record Outlet(int dx,int dz,int start,int end) {
        public int along(int x,int z) { return x*dx+z*dz; }
        public int side(int x,int z) { return -x*dz+z*dx; }
    }
    public record Island(int x,int z,int radius,int level,int depth,int basinDepth,long seed,Outlet outlet) {}
    public record Column(int bottomY,int topY,int lakeLevel,boolean spillLip,boolean cascade) implements EndTerrainProfile.Column {
        public boolean hasLake() { return !cascade && lakeLevel > topY; }
        public boolean waterAt(int y) { return cascade ? y>=0 && y<=lakeLevel : hasLake() && y>topY && y<=lakeLevel; }
    }
    public record Plan(EndRegionLayout.Region region,List<Island> islands) implements EndTerrainProfile {
        public Plan { islands=List.copyOf(islands); }
        /** Protect the whole source-water channel, including its submerged start in the basin. */
        public boolean spillwayAt(int x,int z) {
            for(var island:islands) {
                var outlet=island.outlet();
                if(outlet==null) continue;
                int along=outlet.along(x-island.x(),z-island.z());
                if(along>=outlet.start()&&along<=outlet.end()&&Math.abs(outlet.side(x-island.x(),z-island.z()))<=1) return true;
            }
            return false;
        }
        @Override public Optional<CelestialLakesProfile.Column> columnAt(int x,int z) {
            if(!region.contains(x,z)) return Optional.empty();
            for(var island:islands) {
                CelestialLakesProfile.Column column=sample(island,x,z);
                if(column!=null) return Optional.of(column);
            }
            return Optional.empty();
        }
    }
    public static Plan create(EndRegionLayout.Region region) {
        if(region.kind()!=EndRegionLayout.Kind.CELESTIAL_LAKES) throw new IllegalArgumentException("Expected Celestial Lakes");
        var random=EndRegionLayout.random(region,SALT);
        var islands=new ArrayList<Island>();
        int x=region.centerX(),z=region.centerZ(),count=random.nextInt(3,6);
        islands.add(island(x,z,random.nextInt(126,171),random.nextInt(94,110),random.nextInt(43,56),random.nextInt(9,15),random.nextLong(),true));
        if(region.entry()) return new Plan(region,islands);
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double angle=phase+2*Math.PI*i/count;
            int distance=random.nextInt(250,301);
            int sx=x+(int)Math.round(Math.cos(angle)*distance),sz=z+(int)Math.round(Math.sin(angle)*distance);
            int radius=random.nextInt(36,61),level=random.nextInt(76,110),depth=random.nextInt(25,39),basin=random.nextInt(5,10);
            long seed=random.nextLong();
            islands.add(island(sx,sz,radius,level,depth,basin,seed,(seed&1L)==0L));
        }
        return new Plan(region,islands);
    }
    private static Island island(int x,int z,int radius,int level,int depth,int basin,long seed,boolean spill) {
        var base=new Island(x,z,radius,level,depth,basin,seed,null);
        if(!spill) return base;
        int direction=(int)((seed>>>1)&3);
        int dx=direction==0?1:direction==1?-1:0;
        int dz=direction==2?1:direction==3?-1:0;
        int start=radius/3,end=start;
        // First void on the chosen ray; never extend the channel beyond its own island radius.
        while(end<radius && terrain(base,x+(end+1)*dx,z+(end+1)*dz)!=null) end++;
        return new Island(x,z,radius,level,depth,basin,seed,new Outlet(dx,dz,start,end));
    }
    private static Column sample(Island island,int x,int z) {
        var base=terrain(island,x,z);
        var outlet=island.outlet();
        if(outlet==null) return base;
        int along=outlet.along(x-island.x(),z-island.z());
        int side=Math.abs(outlet.side(x-island.x(),z-island.z()));
        int level=island.level();
        if(along==outlet.end()+1 && side==0 && base==null) {
            // A void column: no solid blocks, only falling water below the outlet.
            return new Column(0,-1,level,false,true);
        }
        if(along<outlet.start() || along>outlet.end() || side>2) return base;
        if(side<=1) {
            int floor=base!=null?Math.min(base.topY(),level-1):level-1;
            int bottom=base!=null?Math.min(base.bottomY(),floor-3):floor-3;
            return new Column(bottom,floor,level,along==outlet.end(),false);
        }
        if(base!=null && base.hasLake()) return base;
        int bank=base!=null?Math.max(base.topY(),level+1):level+1;
        int bottom=base!=null?Math.min(base.bottomY(),bank-3):bank-3;
        return new Column(bottom,bank,-1,false,false);
    }
    private static Column terrain(Island island,int x,int z) {
        double radial=Math.hypot((double)x-island.x(),(double)z-island.z())/island.radius();
        if(radial>=1D) return null;
        long seed=island.seed();
        double edge=0.91D+0.07D*DeterministicNoise.sample(seed,x,z,31);
        if(radial>=edge) return null;
        double t=radial/edge;
        double basin=0.51D+0.06D*DeterministicNoise.sample(seed+7,x,z,23);
        double q=t/basin;
        int level=island.level();
        int top;
        int lakeLevel=-1;
        if(q<1D) {
            top=level-Math.max(1,(int)Math.round(island.basinDepth()*(1D-q*q)));
            lakeLevel=level;
        } else {
            double hills=2D*DeterministicNoise.sample(seed+17,x,z,19);
            double outer=Math.max(0D,(t-0.74D)/0.26D);
            top=level+3+(int)Math.round(hills-13D*outer*outer);
        }
        int thickness=Math.max(4,(int)Math.round(island.depth()*Math.pow(1D-t*t,0.65D)));
        // Thickness is measured from the uncarved plateau: carving cannot pierce the base.
        int bottom=Math.max(1,Math.min(top-3,level-thickness+1));
        return new Column(bottom,top,lakeLevel,false,false);
    }
    private CelestialLakesProfile() {}
}
