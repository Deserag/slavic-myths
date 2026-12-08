package org.slavicmyths.world.dimensions.end;

import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.world.terrain.DeterministicNoise;

public final class DeepIslandMaterials {
    public static BlockState state(long seed,DeepIslandProfile.Column c,int x,int y,int z) {
        if(y<c.baseY()) return DeepIslandBlocks.SLATE.get().defaultBlockState();
        boolean exposed=!c.solid(y+1)||!c.solid(y-1);
        double vein=DeterministicNoise.sample(seed^0x3A57B92DL,x+y,z-y,9);
        if(vein>0.63D) return DeepIslandBlocks.MINERAL.get().defaultBlockState();
        if(!c.solid(y+1)&&DeterministicNoise.sample(seed^0x6B12ACD1L,x,z,13)>0.18D) return DeepIslandBlocks.MOSS.get().defaultBlockState();
        if(exposed||DeterministicNoise.sample(seed^0x1C4E97L,x,z,21)>0.45D) return DeepIslandBlocks.SLATE.get().defaultBlockState();
        return DeepIslandBlocks.STONE.get().defaultBlockState();
    }
    private DeepIslandMaterials() {}
}
