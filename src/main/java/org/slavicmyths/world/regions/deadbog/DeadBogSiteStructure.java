package org.slavicmyths.world.regions.deadbog;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.slavicmyths.world.structures.StructureRegistry;
import org.slavicmyths.worldgen.StructureCandidates;

/** Native structure start; footprint is entirely in the candidate chunk. */
public final class DeadBogSiteStructure extends Structure {
    public static final String SHRINE = "deadbog_root_shrine", GATE = "deadbog_ruined_gate";
    public static final int RADIUS = 6;
    private final boolean shrine;

    public DeadBogSiteStructure(StructureSettings settings, boolean shrine) {
        super(settings);
        this.shrine = shrine;
    }
    public static MapCodec<DeadBogSiteStructure> codec(boolean shrine) {
        return simpleCodec(settings -> new DeadBogSiteStructure(settings, shrine));
    }
    @Override public StructureType<?> type() {
        return shrine ? StructureRegistry.DEADBOG_SHRINE.get() : StructureRegistry.DEADBOG_GATE.get();
    }

    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        int x = c.chunkPos().getMinBlockX() + 8, z = c.chunkPos().getMinBlockZ() + 8;
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, floor = Integer.MAX_VALUE;
        for (int dx = -RADIUS; dx <= RADIUS; dx++) for (int dz = -RADIUS; dz <= RADIUS; dz++) {
            int px = x + dx, pz = z + dz;
            int y = c.chunkGenerator().getBaseHeight(px, pz, Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
            int ground = c.chunkGenerator().getBaseHeight(px, pz, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState());
            if (y - ground > 2 || !c.biomeSource().getNoiseBiome(QuartPos.fromBlock(px),
                    QuartPos.fromBlock(y), QuartPos.fromBlock(pz), c.randomState().sampler()).is(OverworldBiomeCatalog.DEAD_BOG)) return Optional.empty();
            min = Math.min(min, y); max = Math.max(max, y); floor = Math.min(floor, ground);
        }
        if (min < 54 || max > 80 || max - min > 2 || max - floor > 4
                || max + 8 >= c.heightAccessor().getMaxBuildHeight()) return Optional.empty();
        // Yield to nearby existing candidate families, without recursive start planning.
        if (!StructureCandidates.clear(c, id -> {
            if (id == null || id.getNamespace().equals("slavicmyths")
                    && (id.getPath().equals(SHRINE) || id.getPath().equals(GATE))) return 0;
            if (id.getNamespace().equals("slavicmyths") && (id.getPath().contains("sanctuary")
                    || id.getPath().contains("settlement") || id.getPath().contains("city")
                    || id.getPath().contains("gorodishche") || id.getPath().contains("pure_spring"))) return 5;
            return StructureCandidates.vanilla(id, "village", "woodland_mansion", "monument") ? 5 : 1;
        })) return Optional.empty();
        BlockPos origin = new BlockPos(x, max, z);
        long seed = c.random().nextLong();
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(new DeadBogSitePiece(origin, shrine, seed))));
    }
}
