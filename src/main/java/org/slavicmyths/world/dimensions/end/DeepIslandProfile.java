package org.slavicmyths.world.dimensions.end;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Low islands with roofed caverns, open entrance shafts and tapered underside spires. */
public final class DeepIslandProfile {
    private static final long SALT=0x5D71B43A9E260FC8L;
    public record Island(int x,int z,int radius,int surface,int depth,long seed) {
        public int entranceX() {return x+radius/3;}
    }
    public record Column(int bottomY,int topY,int baseY,int caveLow,int caveHigh,boolean entrance) implements EndTerrainProfile.Column {
        public boolean hasCave() {return caveLow<=caveHigh;}
        @Override public boolean solid(int y) {
            return y>=bottomY&&y<=topY&&!(hasCave()&&y>=caveLow&&y<=caveHigh);
        }
    }
    public record Plan(EndRegionLayout.Region region,List<Island> islands) implements EndTerrainProfile {
        public Plan {islands=List.copyOf(islands);}
        @Override public Optional<DeepIslandProfile.Column> columnAt(int x,int z) {
            if(!region.contains(x,z)) return Optional.empty();
            for(var island:islands) {
                var c=sample(island,x,z);
                if(c!=null) return Optional.of(c);
            }
            return Optional.empty();
        }
    }
    public static Plan create(EndRegionLayout.Region region) {
        if(region.kind()!=EndRegionLayout.Kind.DEEP_ISLANDS) throw new IllegalArgumentException("Expected Deep Islands");
        var random=EndRegionLayout.random(region,SALT);
        var islands=new ArrayList<Island>();
        int x=region.centerX(),z=region.centerZ(),count=random.nextInt(3,6);
        islands.add(new Island(x,z,random.nextInt(130,171),random.nextInt(49,62),random.nextInt(35,44),random.nextLong()));
        if(region.entry()) return new Plan(region,islands);
        double phase=random.nextDouble(2*Math.PI);
        for(int i=0;i<count;i++) {
            double a=phase+2*Math.PI*i/count;
            int d=random.nextInt(260,301);
            islands.add(new Island(x+(int)Math.round(Math.cos(a)*d),z+(int)Math.round(Math.sin(a)*d),
                random.nextInt(40,66),random.nextInt(40,61),random.nextInt(29,37),random.nextLong()));
        }
        return new Plan(region,islands);
    }
    private static Column sample(Island island,int x,int z) {
        double dx=(double)x-island.x(),dz=(double)z-island.z();
        double radial=Math.hypot(dx,dz)/island.radius();
        if(radial>=1D) return null;
        long seed=island.seed();
        double edge=0.90D+0.08D*DeterministicNoise.sample(seed,x,z,31);
        if(radial>=edge) return null;
        double t=radial/edge;
        int top=island.surface()+(int)Math.round(4D*DeterministicNoise.sample(seed+3,x,z,23)-8D*Math.pow(t,6D));
        int thickness=Math.max(4,(int)Math.round(island.depth()*Math.pow(1D-t*t,0.65D)));
        int base=Math.max(5,top-thickness+1);
        int bottom=base;
        double spike=Math.max(0D,DeterministicNoise.sample(seed+19,x,z,9)-0.25D);
        if(t<0.92D) bottom=Math.max(1,base-(int)Math.round(24D*spike));
        int low=1,high=0;
        boolean entrance=false;
        double cavern=Math.hypot(dx/(island.radius()*0.65D),dz/(island.radius()*0.45D));
        double rim=0.93D+0.06D*DeterministicNoise.sample(seed+31,x,z,17);
        if(cavern<rim) {
            int floor=island.surface()-22+(int)Math.round(2D*DeterministicNoise.sample(seed+41,x,z,25));
            int roof=island.surface()-8+(int)Math.round(2D*DeterministicNoise.sample(seed+51,x,z,21));
            low=Math.max(base+3,floor);
            high=Math.min(top-3,roof);
            if(high-low<3) {low=1;high=0;}
            else if(Math.abs(x-island.entranceX())<=3&&Math.abs(z-island.z())<=3) {
                high=top;
                entrance=true;
            }
        }
        return new Column(bottom,top,base,low,high,entrance);
    }
    private DeepIslandProfile() {}
}
