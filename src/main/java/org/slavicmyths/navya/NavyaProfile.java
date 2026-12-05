package org.slavicmyths.navya;

import org.slavicmyths.world.terrain.DeterministicNoise;

/** Continuous bounded geology, sampled identically by worldgen and offline QA. */
public final class NavyaProfile {
    public static final int BIOME_SAMPLE_Y = 80;
    public static final int MIN_TERRAIN_Y = 33;
    public static final int MAX_TERRAIN_Y = 144;
    public static final int LAVA_SAMPLE_Y = 31;
    public static final int BLEND_SAMPLE_DISTANCE = 12;

    /** Same ordered rounding as the original geology feature at a biome boundary. */
    public static Column blend(Column target, int nativeFloor, int neighbors) {
        double blend = neighbors / 5.;
        int upper = (int) Math.round(nativeFloor * (1 - blend) + target.upper() * blend);
        int middle = (int) Math.round(Math.min(nativeFloor, upper - 6) * (1 - blend)
                + target.middle() * blend);
        return new Column(target.lower(), middle, upper, target.pillar());
    }

    public record Column(int lower,int middle,int upper,double pillar) { }
    public static double noise(long seed,int x,int z,int scale){
        return DeterministicNoise.sample(seed,x,z,scale);
    }
    public static Column at(long seed,int x,int z){
        int lower=(int)Math.round(39+6*noise(seed+17,x,z,96));
        double raw=102+12*noise(seed+31,x,z,128)+6*noise(seed+43,x,z,48);
        // Local valleys join the middle shelf to the cavern floor instead of
        // sealing the lower zone under a continuous, unreachable stone plate.
        int middle=(int)Math.round(Math.max(lower+1,raw-30+5*noise(seed+59,x,z,80)-Math.max(0,noise(seed+71,x,z,64)-.1)*45));
        int upper=(int)Math.round(Math.max(middle+3,raw-Math.max(0,noise(seed+89,x,z,80)+.1)*35));
        return new Column(lower,middle,upper,noise(seed+101,x,z,48));
    }
    public static boolean solid(Column column,int y){
        return y<=column.lower || y>=column.upper-6 && y<=column.upper || y>=column.middle-4 && y<=column.middle
                || y<=column.upper && column.pillar>.61+.06*Math.sin(y*.08);
    }
    private NavyaProfile() { }
}
