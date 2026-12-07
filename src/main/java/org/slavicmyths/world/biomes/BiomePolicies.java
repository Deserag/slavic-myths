package org.slavicmyths.world.biomes;

import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/** Shared exact predicates. Vanilla keys and vanilla tags intentionally remain distinct
 * from NeoForge and Slavic Myths tags, whose datapack membership can differ. */
public final class BiomePolicies {
    public static boolean isVanillaBadlands(Holder<Biome> biome) {
        return biome.is(Biomes.BADLANDS)
            || biome.is(Biomes.WOODED_BADLANDS)
            || biome.is(Biomes.ERODED_BADLANDS);
    }

    public static boolean isVanillaForestOrTaiga(Holder<Biome> biome) {
        return biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA);
    }

    public static boolean isVanillaOceanOrRiver(Holder<Biome> biome) {
        return biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER);
    }

    private BiomePolicies() {}
}
