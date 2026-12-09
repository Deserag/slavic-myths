package org.slavicmyths.world.dimensions.end;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.structures.WorldgenStructureGuard;

/** Rare exposed clusters, sampled within the owning chunk in every End biome. */
public final class EndCrystalFeature extends Feature<NoneFeatureConfiguration> {
    public EndCrystalFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var world = context.level();
        if (!world.getLevel().dimension().equals(Level.END)) return false;
        int x0 = context.origin().getX() & ~15, z0 = context.origin().getZ() & ~15;
        if (WorldgenStructureGuard.hasReferences(world.getChunk(new BlockPos(x0, 64, z0)))) return false;
        var random = context.random();
        if (random.nextInt(3) != 0) return false;
        boolean placed = false;
        int min = Math.max(1, world.getMinBuildHeight() + 1);
        int max = Math.min(127, world.getMaxBuildHeight() - 2);
        for (int attempt = 0; attempt < 8; attempt++) {
            int x = x0 + random.nextInt(16), z = z0 + random.nextInt(16);
            Direction tip = random.nextBoolean() ? Direction.UP : Direction.DOWN;
            for (int y = min + random.nextInt(Math.max(1, max - min + 1)), step = 0; step <= max - min; step++) {
                int yy = min + Math.floorMod(y - min + step, max - min + 1);
                var pos = new BlockPos(x, yy, z);
                var support = pos.relative(tip.getOpposite());
                var material = world.getBlockState(support);
                if (material.is(net.minecraft.world.level.block.Blocks.BEDROCK) || material.hasBlockEntity()
                    || material.is(LighthouseBlocks.CRYSTALS.get())) continue;
                if (!material.isFaceSturdy(world, support, tip)) continue;
                if (EndNaturePlacement.placeIfAir(world, pos, LighthouseBlocks.CRYSTALS.get().defaultBlockState()
                    .setValue(SilentStoneGrowthBlock.TIP, tip))) { placed = true; break; }
            }
        }
        return placed;
    }
}
