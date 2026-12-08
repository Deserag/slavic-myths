package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Pure island and enclosed basin geometry; liquid placement is intentionally separate. */
public final class CelestialLakesProfile {
    private static final long SALT = 0x4A37C6B9E15082FDL;
    public record Island(int x,int z,int radius,int level,int depth,int basinDepth,long seed) {}
    public record Column(int bottomY,int topY,int lakeLevel) implements EndTerrainProfile.Column {
        public boolean hasLake() { return lakeLevel > topY; }
    }
    public record Plan(EndRegionLayout.Region region,List<Island> islands) implements EndTerrainProfile {
        public Plan { islands=List.copyOf(islands); }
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
        islands.add(new Island(x,z,random.nextInt(126,171),random.nextInt(94,110),random.nextInt(43,56),random.nextInt(9,15),random.nextLong()));
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double angle=phase+2*Math.PI*i/count;
            int distance=random.nextInt(250,301);
            islands.add(new Island(x+(int)Math.round(Math.cos(angle)*distance),z+(int)Math.round(Math.sin(angle)*distance),
                random.nextInt(36,61),random.nextInt(76,110),random.nextInt(25,39),random.nextInt(5,10),random.nextLong()));
        }
        return new Plan(region,islands);
    }
    private static Column sample(Island island,int x,int z) {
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
        return new Column(bottom,top,lakeLevel);
    }
    private CelestialLakesProfile() {}
}
