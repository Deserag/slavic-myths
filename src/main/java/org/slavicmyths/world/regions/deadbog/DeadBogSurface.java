package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;

/** New-chunk surface and shallow geology. Only native ground in this chunk is replaced. */
public final class DeadBogSurface extends Feature<NoneFeatureConfiguration> {
    private static final int GEOLOGY_DEPTH = 18, MAX_SURFACE_Y = 88, MIN_SURFACE_Y = 48;
    public DeadBogSurface() { super(NoneFeatureConfiguration.CODEC); }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var w = context.level();
        if (!w.getLevel().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return false;
        int bx = context.origin().getX() & ~15, bz = context.origin().getZ() & ~15;
        if (w.getChunk(new BlockPos(bx, 64, bz)).getAllReferences().values().stream().anyMatch(s -> !s.isEmpty())) return false;
        var peat = DeadBogContent.get("deadbog_peat").defaultBlockState();
        var soil = DeadBogContent.get("deadbog_peat_soil").defaultBlockState();
        var mire = DeadBogContent.get("deadbog_mire").defaultBlockState();
        var moss = DeadBogContent.get("deadbog_moss").defaultBlockState();
        var stone = DeadBogContent.get("deadbog_stone").defaultBlockState();
        var slate = DeadBogContent.get("deadbog_black_slate").defaultBlockState();
        var rooted = DeadBogContent.get("deadbog_rooted_stone").defaultBlockState();
        boolean changed = false;
        for (int x = bx; x < bx + 16; x++) for (int z = bz; z < bz + 16; z++) {
            int y = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            var surface = new BlockPos(x, y, z);
            if (y < MIN_SURFACE_Y || y > MAX_SURFACE_Y || !w.getBiome(surface.above()).is(OverworldBiomeCatalog.DEAD_BOG)) continue;
            var s = w.getBlockState(surface);
            boolean dry = w.getFluidState(surface.above()).isEmpty();
            int patch = Math.floorMod(Math.floorDiv(x, 5) * 73428767 ^ Math.floorDiv(z, 5) * 912931, 100);
            if (w.ensureCanWrite(surface) && (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT)
                    || s.is(Blocks.MUD) || s.is(Blocks.CLAY) || s.is(Blocks.SAND) || s.is(Blocks.GRAVEL))) {
                w.setBlock(surface, dry ? patch < 7 ? mire : patch < 20 ? moss : soil : peat, 2);
                changed = true;
            }
            for (int depth = 1; depth <= GEOLOGY_DEPTH; depth++) {
                var p = surface.below(depth);
                if (p.getY() < w.getMinBuildHeight() || !w.ensureCanWrite(p) || !w.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG)) continue;
                var state = w.getBlockState(p);
                if (depth <= 3 && (state.is(Blocks.DIRT) || state.is(Blocks.MUD) || state.is(Blocks.CLAY))) {
                    w.setBlock(p, peat, 2); changed = true;
                } else if (state.is(Blocks.STONE) && patch < 64) {
                    w.setBlock(p, depth > 9 ? slate : patch < 10 && depth < 5 ? rooted : stone, 2); changed = true;
                }
            }
        }
        return changed;
    }
}
