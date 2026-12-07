package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;

/** Decorates existing caves below the bog without carving or changing aquifers. */
public final class DeadBogCaveFeature extends Feature<NoneFeatureConfiguration> {
    private static final int GRID = 4, MIN_DEPTH = 6, MAX_DEPTH = 44, MIN_Y = 12;
    private static final int MAX_VINE = 4;

    public DeadBogCaveFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel w = context.level();
        if (!w.getLevel().dimension().equals(Level.OVERWORLD)) return false;
        int bx = context.origin().getX() & ~15, bz = context.origin().getZ() & ~15;
        if (w.getChunk(new BlockPos(bx, 64, bz)).getAllReferences().values().stream().anyMatch(s -> !s.isEmpty())) return false;
        RandomSource random = context.random();
        boolean changed = false;
        for (int dx = 0; dx < 16; dx += GRID) for (int dz = 0; dz < 16; dz += GRID) {
            int x = bx + dx + random.nextInt(GRID), z = bz + dz + random.nextInt(GRID);
            int top = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
            if (!bog(w, new BlockPos(x, top, z))) continue;
            int low = Math.max(Math.max(MIN_Y, w.getMinBuildHeight() + 2), top - MAX_DEPTH);
            int high = Math.min(w.getMaxBuildHeight() - 2, top - MIN_DEPTH);
            int dry = 0, flooded = 0;
            for (int y = high; y >= low; y--) {
                BlockPos p = new BlockPos(x, y, z);
                if (!bog(w, p)) continue;
                BlockState state = w.getBlockState(p);
                if (state.isAir() && dry < 2) {
                    if (nativeRock(w.getBlockState(p.above())) && w.getBlockState(p.below()).isAir()) {
                        changed |= ceiling(w, p, bx, bz, top, random);
                        dry++;
                    } else if (nativeRock(w.getBlockState(p.below())) && w.getBlockState(p.above()).isAir()) {
                        changed |= floor(w, p, bx, bz, top, false, random);
                        dry++;
                    }
                } else if (flooded < 1 && state.is(Blocks.WATER) && state.getFluidState().isSource()
                        && nativeRock(w.getBlockState(p.below()))) {
                    changed |= floor(w, p, bx, bz, top, true, random);
                    flooded++;
                }
                if (dry >= 2 && flooded >= 1) break;
            }
        }
        return changed;
    }

    private static boolean ceiling(WorldGenLevel w, BlockPos p, int bx, int bz, int top, RandomSource r) {
        boolean changed = coat(w, p, Direction.UP, bx, bz, top, false, r);
        if (!writable(w, p, bx, bz) || !w.isEmptyBlock(p)) return changed;
        int roll = r.nextInt(12);
        if (roll < 2) return changed;
        if (roll < 6) {
            var decoration = block(roll < 4 ? "tangled_roots" : "stalactite");
            if (decoration.canSurvive(w, p)) {
                w.setBlock(p, decoration, 2);
                return true;
            }
            return changed;
        }
        var plant = roll == 6 ? Blocks.HANGING_ROOTS.defaultBlockState()
            : block(roll == 7 ? "ghost_vine" : roll < 10 ? "hanging_moss" : "bog_vine");
        int length = roll == 6 ? 1 : 1 + r.nextInt(MAX_VINE);
        for (int i = 0; i < length; i++) {
            var q = p.below(i);
            if (!writable(w, q, bx, bz) || !w.isEmptyBlock(q) || !plant.canSurvive(w, q)) break;
            w.setBlock(q, plant, 2);
            changed = true;
        }
        return changed;
    }

    private static boolean floor(WorldGenLevel w, BlockPos p, int bx, int bz, int top, boolean wet, RandomSource r) {
        boolean changed = coat(w, p, Direction.DOWN, bx, bz, top, wet, r);
        if (wet || !writable(w, p, bx, bz) || !w.isEmptyBlock(p) || r.nextInt(3) != 0) return changed;
        int roll = r.nextInt(6);
        var plant = block(roll < 3 ? "glowing_cave_mushroom" : roll == 3 ? "lightflower" : "moss_carpet");
        var below = w.getBlockState(p.below());
        boolean moss = below.is(block("moss").getBlock());
        boolean regionalRock = below.is(block("stone").getBlock()) || below.is(block("black_slate").getBlock())
            || below.is(block("rooted_stone").getBlock());
        if (plant.canSurvive(w, p) && (moss || (roll < 3 && regionalRock))) {
            w.setBlock(p, plant, 2);
            changed = true;
        }
        return changed;
    }

    /** At most five exposed rock cells per patch; never modifies an ore or an opening. */
    private static boolean coat(WorldGenLevel w, BlockPos opening, Direction face, int bx, int bz,
            int top, boolean wet, RandomSource r) {
        boolean changed = false;
        for (int i = 0; i < 5; i++) {
            BlockPos air = i == 0 ? opening : opening.relative(Direction.from2DDataValue(i - 1));
            BlockPos rock = air.relative(face);
            if (!writable(w, air, bx, bz) || !writable(w, rock, bx, bz)) continue;
            BlockState exposed = w.getBlockState(air);
            if (wet ? !exposed.is(Blocks.WATER) || !exposed.getFluidState().is(FluidTags.WATER)
                    : !exposed.isAir()) continue;
            if (!nativeRock(w.getBlockState(rock))) continue;
            int depth = top - rock.getY();
            int roll = r.nextInt(10);
            String material = depth > 23 ? roll < 7 ? "black_slate" : "stone"
                : face == Direction.UP ? roll < 7 ? "rooted_stone" : "stone"
                : wet ? roll < 6 ? "peat" : "stone"
                : roll < 5 ? "moss" : roll < 7 ? "rooted_stone" : "stone";
            w.setBlock(rock, block(material), 2);
            changed = true;
        }
        return changed;
    }

    private static boolean bog(WorldGenLevel w, BlockPos p) {
        return w.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG);
    }
    private static boolean writable(WorldGenLevel w, BlockPos p, int bx, int bz) {
        return p.getX() >= bx && p.getX() < bx + 16 && p.getZ() >= bz && p.getZ() < bz + 16
            && p.getY() >= MIN_Y && p.getY() < w.getMaxBuildHeight()
            && w.ensureCanWrite(p) && bog(w, p);
    }
    private static boolean nativeRock(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)
            || state.is(Blocks.GRANITE) || state.is(block("stone").getBlock());
    }
    private static BlockState block(String id) { return DeadBogContent.get("deadbog_" + id).defaultBlockState(); }
}
