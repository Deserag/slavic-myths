package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Dune archipelagos with a broad impact basin and small satellite fragments. */
public final class StarWastelandProfile {
    private static final long SALT = 0x7F4B1D283A956CE2L;
    public record Island(int x, int z, int radius, int surface, int depth, long seed, boolean main) {}
    public record Column(int bottomY, int topY, int caveLow, int caveHigh) implements EndTerrainProfile.Column {
        @Override public boolean solid(int y) {
            return y >= bottomY && y <= topY && !(y >= caveLow && y <= caveHigh);
        }
    }
    public record Plan(EndRegionLayout.Region region, List<Island> islands) implements EndTerrainProfile {
        public Plan { islands = List.copyOf(islands); }
        @Override public Optional<StarWastelandProfile.Column> columnAt(int x, int z) {
            if (!region.contains(x,z)) return Optional.empty();
            for (Island island : islands) {
                StarWastelandProfile.Column c = sample(island,x,z);
                if (c != null) return Optional.of(c);
            }
            return Optional.empty();
        }
    }
    public static Plan create(EndRegionLayout.Region region) {
        if (region.kind() != EndRegionLayout.Kind.STAR_WASTELAND) throw new IllegalArgumentException("Expected Star Wasteland");
        var random = EndRegionLayout.random(region,SALT);
        int x=region.centerX(), z=region.centerZ(), count=random.nextInt(4,8);
        var islands=new ArrayList<Island>(count+1);
        islands.add(new Island(x,z,random.nextInt(125,181),random.nextInt(91,106),random.nextInt(40,58),random.nextLong(),true));
        if(region.entry()) return new Plan(region,islands);
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double a=phase+2*Math.PI*i/count;
            int d=random.nextInt(260,311);
            islands.add(new Island(x+(int)Math.round(Math.cos(a)*d),z+(int)Math.round(Math.sin(a)*d),
                random.nextInt(12,46),random.nextInt(43,111),random.nextInt(12,32),random.nextLong(),false));
        }
        return new Plan(region,islands);
    }
    private static Column sample(Island island,int x,int z) {
        double dx=(double)x-island.x(), dz=(double)z-island.z();
        double radial=Math.hypot(dx,dz)/island.radius();
        if(radial>=1D) return null;
        long seed=island.seed();
        double edge=0.90D+0.09D*DeterministicNoise.sample(seed,x,z,31);
        if(radial>=edge) return null;
        double t=radial/edge;
        double broad=DeterministicNoise.sample(seed+11,x,z,43);
        double wave=Math.sin((dx+dz*0.42D+12D*broad)/9D);
        double crater=Math.hypot(dx-island.radius()*0.22D,dz+island.radius()*0.12D)/(island.radius()*0.26D);
        double basin=island.main()?Math.max(0D,1D-crater*crater)*15D:0D;
        double rim=island.main()?Math.max(0D,1D-Math.abs(crater-1D)*5D)*4D:0D;
        int top=Math.max(18,Math.min(122,island.surface()+(int)Math.round(5D*wave+3D*broad+rim-basin-9D*Math.pow(t,6D))));
        int thick=Math.max(4,(int)Math.round(island.depth()*Math.pow(1D-t*t,0.72D)));
        int bottom=Math.max(1,top-thick+1),low=1,high=0;
        if(island.main() && t<0.7D) {
            double axis=dx+12D*DeterministicNoise.sample(seed+29,island.x(),z,42);
            double arch=1D-Math.pow(axis/19D,2D)-Math.pow(dz/(island.radius()*0.68D),2D);
            if(arch>0.08D) {
                int center=island.surface()-24;
                int half=(int)Math.round(8D*Math.sqrt(arch));
                low=Math.max(bottom+3,center-half); high=Math.min(top-4,center+half);
            }
        }
        return new Column(bottom,top,low,high);
    }
    private StarWastelandProfile() {}
}
