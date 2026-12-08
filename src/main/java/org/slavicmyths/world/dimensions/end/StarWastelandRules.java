package org.slavicmyths.world.dimensions.end;

import org.slavicmyths.world.terrain.DeterministicNoise;

public final class StarWastelandRules {
    public enum Material { SAND, COMPACT, STONE, SLATE, ORE, AMETHYST, CALCITE }
    public enum Decoration { NONE, GRASS, FLOWER, MUSHROOM, CRYSTAL }
    public static Material material(long seed,int depth,int x,int y,int z) {
        double band=DeterministicNoise.sample(seed^0x76419ABL,x+y*2,z-y,18);
        if(depth>0 && band>0.82D) return Material.ORE;
        if(depth>0 && band>0.68D) return Material.AMETHYST;
        if(depth==0) return band>0.38D?Material.COMPACT:Material.SAND;
        if(depth<=2) return Material.COMPACT;
        double rock=DeterministicNoise.sample(seed^0x17B3ACDL,x,z,29);
        if(rock>0.66D) return Material.CALCITE;
        return rock>0.12D?Material.SLATE:Material.STONE;
    }
    public static Decoration decoration(long seed,int x,int z) {
        double n=DeterministicNoise.sample(seed^0x9DE401L,x,z,1);
        if(n>0.985D) return Decoration.CRYSTAL;
        if(n>0.96D) return Decoration.FLOWER;
        if(n>0.935D) return Decoration.MUSHROOM;
        if(n>0.88D) return Decoration.GRASS;
        return Decoration.NONE;
    }
    public static int crystalHeight(long seed,int x,int z) {
        double n=DeterministicNoise.sample(seed^0x6C45A2L,x,z,1);
        return 2+(int)((n+1D)*2D);
    }
    public static boolean caveCrystal(long seed,int x,int y,int z) {
        return DeterministicNoise.sample(seed^0x14A79CL,x+y,z-y,1)>0.965D;
    }
    public static int vineLength(long seed,int x,int y,int z) {
        return DeterministicNoise.sample(seed^0x9AC472L,x+y,z-y,1)>0.98D?2+Math.floorMod(x+z+y,4):0;
    }
    private StarWastelandRules() {}
}
