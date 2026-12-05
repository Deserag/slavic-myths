package org.slavicmyths.world.biomes;

import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import org.slavicmyths.navya.NavyaPresetAccess;

/**
 * Canonical keys and climate points for the four custom Nether biomes.
 * Biome definitions and spawn/feature data remain in the native datapack.
 * The existing regional subscribers retain their lifecycle and append order.
 */
public final class NetherBiomeCatalog {
    public static final ResourceKey<Biome> NAVYA_GROVE = key("navya_grove");
    public static final ResourceKey<Biome> BLACK_CINDER = key("black_cinder");
    public static final ResourceKey<Biome> LOST_HALLS = key("lost_halls");
    public static final ResourceKey<Biome> BURNING_ISLANDS = key("burning_islands");

    public record Definition(ResourceKey<Biome> key, Climate.ParameterPoint point) {}

    private static final Definition NAVYA = new Definition(
        NAVYA_GROVE, Climate.parameters(-.3F, .4F, 0, 0, 0, 0, .175F));
    private static final List<Definition> DEFINITIONS = List.of(
        NAVYA,
        new Definition(BLACK_CINDER, Climate.parameters(.7F, -.4F, 0, 0, 0, 0, .175F)),
        new Definition(LOST_HALLS, Climate.parameters(-.7F, -.55F, 0, 0, 0, 0, .175F)),
        new Definition(BURNING_ISLANDS, Climate.parameters(.9F, .9F, 0, 0, 0, 0, 1F))
    );

    private static ResourceKey<Biome> key(String path) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("slavicmyths", path));
    }

    public static List<Definition> definitions() {
        return DEFINITIONS;
    }

    /** Preserve the original Navya fallback for an unrecognized key. */
    public static Climate.ParameterPoint climatePoint(ResourceKey<Biome> key) {
        for (Definition definition : DEFINITIONS) {
            if (definition.key().equals(key)) {
                return definition.point();
            }
        }
        return NAVYA.point();
    }

    /** Only append holders from the active registry to an already loaded preset. */
    public static void appendToPreset(RegistryAccess registries, ResourceKey<Biome> key) {
        var holder = registries.registryOrThrow(Registries.BIOME).getHolder(key);
        var preset = registries.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
            .get(MultiNoiseBiomeSourceParameterLists.NETHER);
        if (holder.isPresent() && preset != null) {
            ((NavyaPresetAccess) (Object) preset).slavicmyths$append(holder.get());
        }
    }

    private NetherBiomeCatalog() {}
}
