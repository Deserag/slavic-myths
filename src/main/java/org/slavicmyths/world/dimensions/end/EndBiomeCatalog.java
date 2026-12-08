package org.slavicmyths.world.dimensions.end;

import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

/** Registered End biomes; unimplemented slots are not published as possible biomes. */
public final class EndBiomeCatalog {
    public static final ResourceKey<Biome> SILENT_ISLANDS = key("silent_islands");
    public static final ResourceKey<Biome> OBSIDIAN_RIDGES = key("obsidian_ridges");
    public static final ResourceKey<Biome> FORGOTTEN_LANDS = key("forgotten_lands");
    public static final ResourceKey<Biome> STAR_WASTELAND = key("star_wasteland");
    public static final ResourceKey<Biome> CELESTIAL_GROVE = key("celestial_grove");
    public static final ResourceKey<Biome> CELESTIAL_LAKES = key("celestial_lakes");
    public static final ResourceKey<Biome> CRIMSON_ARCHIPELAGO = key("crimson_archipelago");
    public static final ResourceKey<Biome> DEEP_ISLANDS = key("deep_islands");
    public static final Map<EndRegionLayout.Kind, ResourceKey<Biome>> ACTIVE = Map.of(
        EndRegionLayout.Kind.SILENT_ISLANDS, SILENT_ISLANDS,
        EndRegionLayout.Kind.OBSIDIAN_RIDGES, OBSIDIAN_RIDGES,
        EndRegionLayout.Kind.FORGOTTEN_LANDS, FORGOTTEN_LANDS,
        EndRegionLayout.Kind.STAR_WASTELAND, STAR_WASTELAND,
        EndRegionLayout.Kind.CELESTIAL_GROVE, CELESTIAL_GROVE,
        EndRegionLayout.Kind.CELESTIAL_LAKES, CELESTIAL_LAKES,
        EndRegionLayout.Kind.CRIMSON_ARCHIPELAGO, CRIMSON_ARCHIPELAGO,
        EndRegionLayout.Kind.DEEP_ISLANDS, DEEP_ISLANDS);

    private static ResourceKey<Biome> key(String id) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
    }
    private EndBiomeCatalog() {}
}
