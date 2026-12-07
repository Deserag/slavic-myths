package org.slavicmyths.world.regions.deadbog;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.slavicmyths.wood.Woodlands;

/** Bounded vegetation generation, only during chunk decoration. No entity spawning. */
public final class DeadBogNatureFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SMALL_ATTEMPTS = 3, ANCIENT_CHANCE = 16, FALLEN_CHANCE = 6;
    private static final int FLORA_ATTEMPTS = 20, MAX_VINE_LENGTH = 5, MAX_VINE_STARTS = 36;
    public DeadBogNatureFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel w = context.level();
        if (!w.getLevel().dimension().equals(Level.OVERWORLD)) return false;
        int bx = context.origin().getX() & ~15, bz = context.origin().getZ() & ~15;
        RandomSource r = context.random();
        Map<Long,Boolean> protectedChunks = new HashMap<>();
        boolean changed = false;
        if (r.nextInt(ANCIENT_CHANCE) == 0)
            changed |= attempt(w,r,bx,bz,DeadBogTreePlan.Kind.ANCIENT,protectedChunks);
        for (int i=0; i<SMALL_ATTEMPTS; i++)
            changed |= attempt(w,r,bx,bz,r.nextInt(3)==0 ? DeadBogTreePlan.Kind.DEAD : DeadBogTreePlan.Kind.WILLOW,protectedChunks);
        if (r.nextInt(FALLEN_CHANCE) == 0)
            changed |= attempt(w,r,bx,bz,DeadBogTreePlan.Kind.FALLEN,protectedChunks);
        for (int i=0; i<FLORA_ATTEMPTS; i++) {
            int x = bx+r.nextInt(16), z = bz+r.nextInt(16);
            int top = Math.min(96,w.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z));
            for (int y=top; y>=Math.max(48,top-40); y--) {
                BlockPos p = new BlockPos(x,y,z);
                if (!w.isEmptyBlock(p)) continue;
                if (!w.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG) || !writable(w,p,protectedChunks)) continue;
                BlockState below = w.getBlockState(p.below());
                String id = null;
                if (below.getFluidState().is(FluidTags.WATER) && below.getFluidState().isSource()) {
                    if (r.nextInt(3)==0) id="bog_lily";
                } else if (soil(below)) {
                    int roll=r.nextInt(8);
                    if (roll==0) id="lightflower";
                    else if (roll<5 && nearWater(w,p)) id="black_reed";
                    else if (roll<7) id="moss_carpet";
                } else continue;
                if (id!=null) {
                    var state=block(id).defaultBlockState();
                    if (state.canSurvive(w,p)) { w.setBlock(p,state,2); changed=true; }
                }
                break;
            }
        }
        return changed;
    }

    private static Block block(String id) { return DeadBogContent.get("deadbog_"+id); }
    private static boolean soil(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(Blocks.MUD) || s.is(Blocks.CLAY) ||
            s.is(Blocks.SAND) || s.is(Blocks.GRAVEL) || s.is(block("moss"));
    }
    private static boolean open(BlockState s) {
        return s.isAir() || s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN) ||
            s.is(Blocks.VINE) || s.is(Blocks.DEAD_BUSH);
    }
    private static boolean nearWater(WorldGenLevel w, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q=p.below().relative(d);
            if (w.hasChunkAt(q) && w.getFluidState(q).is(FluidTags.WATER)) return true;
        }
        return false;
    }
    private static BlockPos at(BlockPos p, DeadBogTreePlan.Cell c) { return p.offset(c.x(),c.y(),c.z()); }

    private static boolean writable(WorldGenLevel w, BlockPos p, Map<Long,Boolean> protectedChunks) {
        if (p.getY()<w.getMinBuildHeight() || p.getY()>=w.getMaxBuildHeight() || !w.hasChunkAt(p) || !w.ensureCanWrite(p)) return false;
        long key = ((long)(p.getX()>>4)<<32) ^ ((p.getZ()>>4)&0xffffffffL);
        return !protectedChunks.computeIfAbsent(key,k ->
            w.getChunk(p).getAllReferences().values().stream().anyMatch(s->!s.isEmpty()));
    }

    private static boolean attempt(WorldGenLevel w, RandomSource r, int bx, int bz,
            DeadBogTreePlan.Kind kind, Map<Long,Boolean> protectedChunks) {
        int x=bx+2+r.nextInt(12), z=bz+2+r.nextInt(12);
        int y=w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,x,z);
        var origin=new BlockPos(x,y,z);
        if (y<49 || y>89 || !w.getBiome(origin).is(OverworldBiomeCatalog.DEAD_BOG)
                || !soil(w.getBlockState(origin.below())) || !writable(w,origin,protectedChunks)) return false;
        boolean wet=w.getFluidState(origin).is(FluidTags.WATER);
        if (wet && (kind==DeadBogTreePlan.Kind.FALLEN || w.getFluidState(origin.above(2)).is(FluidTags.WATER))) return false;
        var plan=new DeadBogTreePlan(kind,r.nextLong());
        for (var c:plan.logs.keySet()) {
            var p=at(origin,c);
            if (!writable(w,p,protectedChunks)) return false;
            var s=w.getBlockState(p);
            if (kind==DeadBogTreePlan.Kind.FALLEN && (!writable(w,p.below(),protectedChunks) || !soil(w.getBlockState(p.below())))) return false;
            if (plan.roots.contains(c) && !w.getBiome(p).is(OverworldBiomeCatalog.DEAD_BOG)) return false;
            if (!open(s) && !(plan.roots.contains(c) && soil(s))
                    && !(c.y()<=1 && s.getFluidState().is(FluidTags.WATER))) return false;
        }
        for (var c:plan.leaves.keySet()) {
            var p=at(origin,c);
            if (!writable(w,p,protectedChunks) || !open(w.getBlockState(p))) return false;
        }
        boolean dead=kind==DeadBogTreePlan.Kind.DEAD || kind==DeadBogTreePlan.Kind.FALLEN;
        Block log=dead ? block("rotten_log") : kind==DeadBogTreePlan.Kind.ANCIENT ?
            Blocks.DARK_OAK_LOG : Woodlands.SETS.get("willow").get("log");
        Block leaf=kind==DeadBogTreePlan.Kind.ANCIENT ? Blocks.DARK_OAK_LEAVES : Woodlands.SETS.get("willow").get("leaves");
        for (var e:plan.logs.entrySet())
            w.setBlock(at(origin,e.getKey()),log.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.values()[e.getValue()]),2);
        for (var e:plan.leaves.entrySet())
            w.setBlock(at(origin,e.getKey()),leaf.defaultBlockState().setValue(LeavesBlock.DISTANCE,e.getValue()).setValue(LeavesBlock.PERSISTENT,false),2);
        // Optional vegetation never invalidates a successful tree.
        int starts=0;
        for (var c:plan.leaves.keySet()) {
            if (starts>=MAX_VINE_STARTS) break;
            if (plan.leaves.containsKey(c.offset(0,-1,0)) || plan.logs.containsKey(c.offset(0,-1,0)) || r.nextInt(6)!=0) continue;
            var p=at(origin,c).below();
            int roll=r.nextInt(12);
            String vine=roll==0?"ghost_vine":roll==1?"thorn_vine":roll<4?"hanging_moss":"bog_vine";
            var state=block(vine).defaultBlockState();
            int length=2+r.nextInt(MAX_VINE_LENGTH-1);
            for (int n=0;n<length;n++) {
                var q=p.below(n);
                if (!writable(w,q,protectedChunks) || !w.isEmptyBlock(q) || !state.canSurvive(w,q)) break;
                w.setBlock(q,state,2);
            }
            starts++;
        }
        for (var c:plan.logs.keySet()) {
            if (c.y()<0 || c.y()>5 || r.nextInt(15)!=0) continue;
            var p=at(origin,c);
            Direction d=Direction.Plane.HORIZONTAL.getRandomDirection(r);
            var q=p.relative(d);
            var state=block("bracket_fungus").defaultBlockState().setValue(DeadBogBracketBlock.FACING,d);
            if (writable(w,q,protectedChunks) && w.isEmptyBlock(q) && state.canSurvive(w,q)) w.setBlock(q,state,2);
        }
        return true;
    }
}
