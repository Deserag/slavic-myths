package org.slavicmyths.world.dimensions.end;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.blackcinder.CinderBlocks;
import org.slavicmyths.world.terrain.DeterministicNoise;

/** Existing materials only. Rare solid amethyst/obsidian veins, no new ore or equipment. */
public final class ObsidianRidgeMaterials {
    public static BlockState state(long seed, EndTerrainProfile.Column column, int x, int y, int z) {
        double band = DeterministicNoise.sample(seed ^ 0x4D6321BFL, x + y * 2, z - y, 22);
        if (band > 0.78D) return Blocks.AMETHYST_BLOCK.defaultBlockState();
        if (band > 0.56D) return Blocks.OBSIDIAN.defaultBlockState();
        double rock = DeterministicNoise.sample(seed ^ 0x2187B4L, x, z, 31);
        if (y == column.topY() && rock < -0.25D) return CinderBlocks.get("cracked_charred_stone").defaultBlockState();
        if (rock > 0.28D) return Blocks.BASALT.defaultBlockState();
        if (rock < -0.42D) return Blocks.DEEPSLATE.defaultBlockState();
        if (rock > -0.08D) return Blocks.BLACKSTONE.defaultBlockState();
        return CinderBlocks.get("charred_stone").defaultBlockState();
    }
    private ObsidianRidgeMaterials() {}
}
