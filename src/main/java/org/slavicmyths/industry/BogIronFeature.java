package org.slavicmyths.industry;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Finite surface-relative ore patch; no player or world polling. */
public final class BogIronFeature extends Feature<NoneFeatureConfiguration> {
    public BogIronFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
        var world = c.level();
        if (!world.getLevel().dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        var r = c.random();
        if (r.nextFloat() >= BogIronRules.CHUNK_CHANCE) {
            return false;
        }
        int veins = r.nextFloat() < BogIronRules.SECOND_VEIN_CHANCE ? 2 : 1;
        int placed = 0;
        for (int attempt = 0; attempt < veins; attempt++) {
            int x = c.origin().getX() + BogIronRules.CENTER_OFFSET + r.nextInt(BogIronRules.CENTER_RANGE);
            int z = c.origin().getZ() + BogIronRules.CENTER_OFFSET + r.nextInt(BogIronRules.CENTER_RANGE);
            int surface = world.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            if (surface < BogIronRules.MIN_SURFACE) {
                continue;
            }
            int y = surface - 1 - r.nextInt(BogIronRules.DEPTH_RANGE);
            int size = BogIronRules.MIN_SIZE + r.nextInt(BogIronRules.SIZE_RANGE);
            for (int i = 0; i < size; i++) {
                var p = new BlockPos(x + BogIronRules.offsetX(i), y + BogIronRules.offsetY(i),
                        z + BogIronRules.offsetZ(i));
                var old = world.getBlockState(p);
                if (!world.isOutsideBuildHeight(p) && !old.hasBlockEntity()
                        && (old.is(BlockTags.DIRT) || old.is(BlockTags.BASE_STONE_OVERWORLD))
                        && old.getFluidState().isEmpty() && world.getBlockState(p.below()).isSolid()) {
                    world.setBlock(p, Industry.ORE.get().defaultBlockState(), 2);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
