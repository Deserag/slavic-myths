package org.slavicmyths.world.regions.deadbog;

import net.minecraft.core.BlockPos;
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

/** Local, seed-dependent bog terrain; never edits a neighboring chunk. */
public final class DeadBogSurface extends Feature<NoneFeatureConfiguration> {
    private static final int GEOLOGY_DEPTH = 24, MAX_SURFACE_Y = 88, MIN_SURFACE_Y = 48;
    private static final int POND_CHANCE = 5, POND_RADIUS = 4;
    private static final long SOIL_SALT = 0x5ca1ab1eL, STONE_SALT = 0x4b09d33fL;

    public DeadBogSurface() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel w = context.level();
        if (!w.getLevel().dimension().equals(Level.OVERWORLD)) return false;
        int bx = context.origin().getX() & ~15, bz = context.origin().getZ() & ~15;
        if (w.getChunk(new BlockPos(bx, 64, bz)).getAllReferences().values().stream().anyMatch(s -> !s.isEmpty())) return false;
        long seed = w.getSeed();
        var peat = block("peat");
        var soil = block("peat_soil");
        var mire = block("mire");
        var moss = block("moss");
        var stone = block("stone");
        var slate = block("black_slate");
        var rooted = block("rooted_stone");
        boolean changed = false;
        RandomSource random = context.random();
        if (random.nextInt(POND_CHANCE) == 0) {
            changed = pond(w, bx + 6 + random.nextInt(4), bz + 6 + random.nextInt(4),
                context.chunkGenerator().getSeaLevel(), random, peat);
        }
        for (int x = bx; x < bx + 16; x++) for (int z = bz; z < bz + 16; z++) {
            int y = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            var surface = new BlockPos(x, y, z);
            if (y < MIN_SURFACE_Y || y > MAX_SURFACE_Y || !bog(w, surface.above())) continue;
            var s = w.getBlockState(surface);
            boolean dry = w.getFluidState(surface.above()).isEmpty();
            double wetness = noise(seed ^ SOIL_SALT, x, z, 9);
            double strata = noise(seed ^ STONE_SALT, x, z, 17);
            boolean shore = adjacentWater(w, surface, bx, bz);
            if (w.ensureCanWrite(surface) && bog(w, surface) && ground(s)) {
                var lower = surface.below();
                var base = surface.below(2);
                boolean supported = w.getBlockState(lower).isFaceSturdy(w, lower, net.minecraft.core.Direction.UP);
                BlockState top = !dry ? peat : wetness > .72 && shore && supported ? mire
                    : wetness < .32 ? moss : soil;
                if (top.is(mire.getBlock()) && wetness > .86 && w.ensureCanWrite(lower)
                        && bog(w, lower) && ground(w.getBlockState(lower))
                        && w.getBlockState(base).isFaceSturdy(w, base, net.minecraft.core.Direction.UP)) {
                    w.setBlock(lower, mire, 2);
                }
                w.setBlock(surface, top, 2);
                changed = true;
            }
            int peatDepth = wetness > .58 || !dry ? 4 : 2;
            int slateDepth = 8 + (int)(strata * 8);
            for (int depth = 1; depth <= GEOLOGY_DEPTH; depth++) {
                var p = surface.below(depth);
                if (p.getY() < w.getMinBuildHeight() || !w.ensureCanWrite(p) || !bog(w, p)) continue;
                var state = w.getBlockState(p);
                if (depth <= peatDepth && ground(state)) {
                    w.setBlock(p, peat, 2); changed = true;
                } else if (state.is(Blocks.STONE) && strata > .27) {
                    var rock = depth >= slateDepth ? slate : depth <= 6 && wetness > .65 ? rooted : stone;
                    w.setBlock(p, rock, 2); changed = true;
                }
            }
        }
        return changed;
    }

    private static BlockState block(String id) { return DeadBogContent.get("deadbog_" + id).defaultBlockState(); }
    private static boolean bog(WorldGenLevel w, BlockPos p) { return w.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG); }

    private static boolean ground(BlockState s) {
        return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT)
            || s.is(Blocks.MUD) || s.is(Blocks.CLAY) || s.is(Blocks.SAND) || s.is(Blocks.GRAVEL);
    }

    private static boolean nativeSolid(BlockState s) {
        return ground(s) || s.is(Blocks.STONE);
    }

    private static boolean adjacentWater(WorldGenLevel w, BlockPos p, int bx, int bz) {
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var q = p.relative(d);
            if (q.getX() < bx || q.getX() >= bx + 16 || q.getZ() < bz || q.getZ() >= bz + 16) continue;
            if (w.getFluidState(q).is(FluidTags.WATER) || w.getFluidState(q.above()).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    /** Excavate only an enclosed, shallow basin. Validate all cells before writing any. */
    private static boolean pond(WorldGenLevel w, int cx, int cz, int sea, RandomSource random, BlockState peat) {
        int waterY = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx, cz) - 2;
        if (waterY < sea - 1 || waterY > sea + 5) return false;
        int rx = 3 + random.nextInt(2), rz = 2 + random.nextInt(3);
        boolean[][] inside = new boolean[11][11];
        for (int dx = -POND_RADIUS; dx <= POND_RADIUS; dx++) for (int dz = -POND_RADIUS; dz <= POND_RADIUS; dz++) {
            inside[dx + 5][dz + 5] = ellipse(dx, dz, rx, rz);
        }
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            boolean inner = inside[dx + 5][dz + 5];
            boolean rim = !inner && ((dx > -5 && inside[dx + 4][dz + 5])
                || (dx < 5 && inside[dx + 6][dz + 5])
                || (dz > -5 && inside[dx + 5][dz + 4])
                || (dz < 5 && inside[dx + 5][dz + 6]));
            if (!inner && !rim) continue;
            int x = cx + dx, z = cz + dz;
            var p = new BlockPos(x, waterY, z);
            int top = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            if (top < waterY || top > waterY + 2 || !w.getBlockState(new BlockPos(x, top + 1, z)).isAir()) return false;
            int bottom = inner && ellipse(dx, dz, Math.max(1, rx - 1), Math.max(1, rz - 1)) ? waterY - 2 : waterY - 1;
            for (int y = inner ? bottom - 1 : waterY - 1; y <= top; y++) {
                var q = p.atY(y);
                if (!w.ensureCanWrite(q) || !bog(w, q) || !nativeSolid(w.getBlockState(q))) return false;
            }
        }
        var water = Blocks.WATER.defaultBlockState();
        var air = Blocks.AIR.defaultBlockState();
        for (int dx = -POND_RADIUS; dx <= POND_RADIUS; dx++) for (int dz = -POND_RADIUS; dz <= POND_RADIUS; dz++) {
            if (!inside[dx + 5][dz + 5]) continue;
            int x = cx + dx, z = cz + dz;
            int top = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            int bottom = ellipse(dx, dz, Math.max(1, rx - 1), Math.max(1, rz - 1)) ? waterY - 2 : waterY - 1;
            w.setBlock(new BlockPos(x, bottom, z), peat, 2);
            for (int y = bottom + 1; y <= waterY; y++) w.setBlock(new BlockPos(x, y, z), water, 2);
            for (int y = waterY + 1; y <= top; y++) w.setBlock(new BlockPos(x, y, z), air, 2);
        }
        return true;
    }

    private static boolean ellipse(int x, int z, int rx, int rz) {
        return x * x * rz * rz + z * z * rx * rx <= rx * rx * rz * rz;
    }

    private static double noise(long seed, int x, int z, int scale) {
        int cx = Math.floorDiv(x, scale), cz = Math.floorDiv(z, scale);
        double tx = smooth(Math.floorMod(x, scale) / (double) scale);
        double tz = smooth(Math.floorMod(z, scale) / (double) scale);
        double a = lerp(value(seed, cx, cz), value(seed, cx + 1, cz), tx);
        double b = lerp(value(seed, cx, cz + 1), value(seed, cx + 1, cz + 1), tx);
        return lerp(a, b, tz);
    }
    private static double smooth(double t) { return t * t * (3 - 2 * t); }
    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    private static double value(long seed, int x, int z) {
        long h = seed ^ ((long)x * 0x9e3779b97f4a7c15L) ^ ((long)z * 0xc2b2ae3d27d4eb4fL);
        h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
        h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
        return ((h ^ (h >>> 31)) >>> 11) * 0x1.0p-53;
    }
}
