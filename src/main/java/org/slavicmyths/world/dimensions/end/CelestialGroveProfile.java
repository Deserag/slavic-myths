package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** High, rounded forest plateaus. Tree crowns extend above the native terrain noise interval. */
public final class CelestialGroveProfile {
    private static final long SALT = 0x32579BA8CD61EF04L;
    public record Island(int x,int z,int radius,int surface,int depth,long seed) {}
    public record Column(int bottomY,int topY) implements EndTerrainProfile.Column {}
    public record Plan(EndRegionLayout.Region region,List<Island> islands,List<CelestialRootLayout.Bridge> bridges) implements EndTerrainProfile {
        public Plan { islands=List.copyOf(islands); bridges=List.copyOf(bridges); }
        @Override public Optional<CelestialGroveProfile.Column> columnAt(int x,int z) {
            if(!region.contains(x,z)) return Optional.empty();
            for(var island:islands) {
                CelestialGroveProfile.Column c=sample(island,x,z);
                if(c!=null) return Optional.of(c);
            }
            return Optional.empty();
        }
    }
    public static Plan create(EndRegionLayout.Region r) {
        if(r.kind()!=EndRegionLayout.Kind.CELESTIAL_GROVE) throw new IllegalArgumentException("Expected Celestial Grove");
        var random=EndRegionLayout.random(r,SALT);
        var islands=new ArrayList<Island>();
        int x=r.centerX(),z=r.centerZ(),count=random.nextInt(3,6);
        islands.add(new Island(x,z,random.nextInt(135,191),random.nextInt(88,108),random.nextInt(44,61),random.nextLong()));
        if(r.entry()) return new Plan(r,islands,List.of());
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double a=phase+2*Math.PI*i/count;
            int d=random.nextInt(265,306);
            islands.add(new Island(x+(int)Math.round(Math.cos(a)*d),z+(int)Math.round(Math.sin(a)*d),
                random.nextInt(32,61),random.nextInt(55,109),random.nextInt(21,38),random.nextLong()));
        }
        var draft=new Plan(r,islands,List.of());
        return new Plan(r,islands,CelestialRootLayout.bridges(draft));
    }
    private static Column sample(Island island,int x,int z) {
        double dx=(double)x-island.x(),dz=(double)z-island.z();
        double radial=Math.hypot(dx,dz)/island.radius();
        if(radial>=1D) return null;
        long seed=island.seed();
        double edge=0.90D+0.09D*DeterministicNoise.sample(seed,x,z,33);
        if(radial>=edge) return null;
        double t=radial/edge;
        double hills=5D*DeterministicNoise.sample(seed+11,x,z,33)+2D*DeterministicNoise.sample(seed+19,x,z,11);
        int top=Math.max(24,Math.min(119,island.surface()+(int)Math.round(hills-11D*Math.pow(t,6D))));
        int depth=Math.max(4,(int)Math.round(island.depth()*Math.pow(1D-t*t,0.64D)));
        return new Column(Math.max(1,top-depth+1),top);
    }
    private CelestialGroveProfile() {}
}
