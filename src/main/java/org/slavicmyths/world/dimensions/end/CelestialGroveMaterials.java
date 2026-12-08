package org.slavicmyths.world.dimensions.end;

import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class CelestialGroveMaterials {
    public static BlockState state(long seed,int depth,int x,int y,int z) {
        double n=DeterministicNoise.sample(seed^0x6A5819L,x,z,19);
        if(depth==0) return (n>0.1D?CelestialGroveBlocks.MOSS:CelestialGroveBlocks.OVERGROWN).get().defaultBlockState();
        if(depth<=2 && n>0.4D) return CelestialGroveBlocks.OVERGROWN.get().defaultBlockState();
        return (DeterministicNoise.sample(seed^0x2B8C41L,x+y,z-y,17)>0.42D?CelestialGroveBlocks.POROUS:CelestialGroveBlocks.STONE).get().defaultBlockState();
    }
    private CelestialGroveMaterials() {}
}
