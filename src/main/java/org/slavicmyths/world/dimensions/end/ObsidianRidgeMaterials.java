package org.slavicmyths.world.dimensions.end;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.blackcinder.CinderBlocks;

public final class ObsidianRidgeMaterials {
    public static BlockState state(long seed, EndTerrainProfile.Column column, int x, int y, int z) {
        return state(ObsidianRidgeRules.material(seed, y == column.topY(), x, y, z));
    }

    public static BlockState state(ObsidianRidgeRules.Material material) {
        return switch (material) {
            case AMETHYST -> Blocks.AMETHYST_BLOCK.defaultBlockState();
            case CRYSTAL_STONE -> ObsidianRidgeBlocks.CRYSTAL_STONE.get().defaultBlockState();
            case OBSIDIAN -> Blocks.OBSIDIAN.defaultBlockState();
            case MOSS -> ObsidianRidgeBlocks.MOSS.get().defaultBlockState();
            case BASALT -> Blocks.BASALT.defaultBlockState();
            case DEEPSLATE -> Blocks.DEEPSLATE.defaultBlockState();
            case BLACKSTONE -> Blocks.BLACKSTONE.defaultBlockState();
            case CHARRED -> CinderBlocks.get("charred_stone").defaultBlockState();
            case CRACKED -> CinderBlocks.get("cracked_charred_stone").defaultBlockState();
        };
    }

    private ObsidianRidgeMaterials() {}
}
