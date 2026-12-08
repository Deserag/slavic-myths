package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Rounded island clusters, with separate islands and no liquid floor in the void. */
public final class CrimsonArchipelagoProfile {
    private static final long SALT=0x5C71A3BE49D6028FL;
    public record Island(int x,int z,int radius,int surface,int depth,long seed) {}
    public record Column(int bottomY,int topY) implements EndTerrainProfile.Column {}
    public record Plan(EndRegionLayout.Region region,List<Island> islands) implements EndTerrainProfile {
        public Plan { islands=List.copyOf(islands); }
        @Override public Optional<CrimsonArchipelagoProfile.Column> columnAt(int x,int z) {
            if(!region.contains(x,z)) return Optional.empty();
            for(var island:islands) {
                var column=sample(island,x,z);
                if(column!=null) return Optional.of(column);
            }
            return Optional.empty();
        }
    }
    public static Plan create(EndRegionLayout.Region region) {
        if(region.kind()!=EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO) throw new IllegalArgumentException("Expected Crimson Archipelago");
        var random=EndRegionLayout.random(region,SALT);
        var islands=new ArrayList<Island>();
        int x=region.centerX(),z=region.centerZ(),count=random.nextInt(5,8);
        islands.add(new Island(x,z,random.nextInt(95,126),random.nextInt(72,91),random.nextInt(36,52),random.nextLong()));
        if(region.entry()) return new Plan(region,islands);
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double angle=phase+2*Math.PI*i/count;
            int distance=random.nextInt(225,281);
            islands.add(new Island(x+(int)Math.round(Math.cos(angle)*distance),z+(int)Math.round(Math.sin(angle)*distance),
                random.nextInt(34,66),random.nextInt(54,91),random.nextInt(22,39),random.nextLong()));
        }
        return new Plan(region,islands);
    }
    private static Column sample(Island island,int x,int z) {
        double radial=Math.hypot((double)x-island.x(),(double)z-island.z())/island.radius();
        if(radial>=1D) return null;
        long seed=island.seed();
        double edge=0.9D+0.08D*DeterministicNoise.sample(seed,x,z,27);
        if(radial>=edge) return null;
        double t=radial/edge;
        double hill=6D*DeterministicNoise.sample(seed+7,x,z,27)+2D*DeterministicNoise.sample(seed+19,x,z,9);
        int top=island.surface()+(int)Math.round(hill-15D*Math.pow(t,4D));
        int depth=Math.max(4,(int)Math.round(island.depth()*Math.pow(1D-t*t,0.72D)));
        return new Column(Math.max(1,top-depth+1),top);
    }
    private CrimsonArchipelagoProfile() {}
}
