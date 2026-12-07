package org.slavicmyths.world.biomes;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.biome.*;

/** Custom Overworld regions refine vanilla choices, never replace unrelated climate points. */
public final class OverworldBiomeCatalog {
    public static final ResourceKey<Biome> DEAD_BOG = ResourceKey.create(Registries.BIOME,
        ResourceLocation.fromNamespaceAndPath("slavicmyths", "dead_bog"));
    private static final int CELL_QUART = 256, MIN_RADIUS_QUART = 40, RADIUS_VARIATION = 8, JITTER_QUART = 32;

    /** Dominated entry advertises the holder to possibleBiomes without winning climate lookup. */
    public static Climate.ParameterList<Holder<Biome>> advertise(
            Climate.ParameterList<Holder<Biome>> source, Holder<Biome> holder) {
        if (source.values().stream().anyMatch(p -> p.getSecond().is(DEAD_BOG))) return source;
        for (var entry : source.values()) {
            if (!entry.getSecond().is(Biomes.SWAMP)) continue;
            var p = entry.getFirst();
            var marker = new Climate.ParameterPoint(p.temperature(), p.humidity(), p.continentalness(),
                p.erosion(), p.depth(), p.weirdness(), p.offset() + 10000L);
            var values = new ArrayList<>(source.values());
            values.add(Pair.of(marker, holder));
            return new Climate.ParameterList<>(values);
        }
        return source;
    }

    public static Holder<Biome> select(Holder<Biome> vanilla, Holder<Biome> deadBog, int quartX, int quartZ) {
        return deadBog != null && vanilla.is(Biomes.SWAMP) && contains(quartX, quartZ) ? deadBog : vanilla;
    }

    /** Coherent patches clipped by seed-dependent vanilla swamp geography. No world access. */
    public static boolean contains(int x, int z) {
        int cx = Math.floorDiv(x, CELL_QUART), cz = Math.floorDiv(z, CELL_QUART);
        long h = mix(((long) cx << 32) ^ (cz & 0xffffffffL) ^ 0x564f47534cL);
        int dx = Math.floorMod(h, 2 * JITTER_QUART + 1) - JITTER_QUART;
        int dz = Math.floorMod(h >>> 17, 2 * JITTER_QUART + 1) - JITTER_QUART;
        double px = Math.floorMod(x, CELL_QUART) - CELL_QUART / 2.0 - dx;
        double pz = Math.floorMod(z, CELL_QUART) - CELL_QUART / 2.0 - dz;
        double angle = Math.atan2(pz, px);
        double radius = MIN_RADIUS_QUART + Math.floorMod(h >>> 34, RADIUS_VARIATION)
            + 4 * Math.sin(3 * angle + (h & 15)) + 2 * Math.cos(5 * angle);
        return px * px + pz * pz < radius * radius;
    }

    private static long mix(long x) {
        x = (x ^ (x >>> 30)) * 0xbf58476d1ce4e5b9L;
        x = (x ^ (x >>> 27)) * 0x94d049bb133111ebL;
        return x ^ (x >>> 31);
    }
    private OverworldBiomeCatalog() {}
}
