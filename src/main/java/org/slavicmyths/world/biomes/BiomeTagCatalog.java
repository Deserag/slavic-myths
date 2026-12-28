package org.slavicmyths.world.biomes;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Canonical Java access to the existing native biome tags.
 * Membership belongs exclusively to the matching datapack JSON; independently
 * configurable tags are not collapsed even if their default members coincide.
 */
public final class BiomeTagCatalog {
    // Surface region policies.
    public static final TagKey<Biome> CORE_FOREST = key("worldgen/core_forest");
    public static final TagKey<Biome> CORE_PLAINS = key("worldgen/core_plains");
    public static final TagKey<Biome> CORE_TAIGA = key("worldgen/core_taiga");
    public static final TagKey<Biome> CORE_SAVANNA = key("worldgen/core_savanna");
    public static final TagKey<Biome> CORE_BADLANDS = key("worldgen/core_badlands");
    public static final TagKey<Biome> DESERT_ENCOUNTERS = key("worldgen/desert_encounters");
    public static final TagKey<Biome> CORE_SWAMP = key("worldgen/core_swamp");
    public static final TagKey<Biome> CORE_RIVER = key("worldgen/core_river");
    // Preserve the existing navigation policy: rivers are not included here.
    public static final List<TagKey<Biome>> NAVIGATION_LAND_GROUPS = List.of(
        CORE_FOREST, CORE_PLAINS, CORE_TAIGA, CORE_SAVANNA, CORE_SWAMP);

    // Winter encounter and placement policies.
    public static final TagKey<Biome> WINTER_FOREST = key("winter_forest");
    public static final TagKey<Biome> WINTER_LAND = key("winter_land");
    public static final TagKey<Biome> WINTER_OCEAN = key("winter_ocean");
    public static final TagKey<Biome> WINTER_REGIONS = key("winter_regions");

    // Independent structure and encounter policies.
    public static final TagKey<Biome> SPAWN_OPEN = key("spawn_open");
    public static final TagKey<Biome> MOROVOY_ARENA = key("morovoy_raven_arena_biomes");
    public static final TagKey<Biome> ANCESTOR_SHRINE = key("ancestor_shrine_biomes");
    public static final TagKey<Biome> NOCHNITSA_SURFACE = key("nochnitsa_surface");
    public static final TagKey<Biome> PESIGOLOVTSY_WILDERNESS = key("pesigolovtsy_wilderness");
    public static final TagKey<Biome> SIVKA_GRASSLANDS = key("sivka_grasslands");
    public static final TagKey<Biome> GREY_WOLF_FORESTS = key("grey_wolf_forests");

    /** Preserve the legacy spawn_<entity path> tag convention (including namespace handling). */
    public static TagKey<Biome> marineSpawn(ResourceLocation entityId) {
        return key("spawn_" + entityId.getPath());
    }

    private static TagKey<Biome> key(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("slavicmyths", path));
    }

    private BiomeTagCatalog() {}
}
