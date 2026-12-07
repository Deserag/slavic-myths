package org.slavicmyths.world.dimensions.end;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;

/** Bind only the actual vanilla End generator before ServerLevel creation. */
@EventBusSubscriber(modid = "slavicmyths")
public final class EndWorldgenBootstrap {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceKey<Biome> SILENT_ISLANDS = EndBiomeCatalog.SILENT_ISLANDS;

    @SubscribeEvent
    public static void bind(ServerAboutToStartEvent event) {
        var server = event.getServer();
        var registries = server.registryAccess();
        var stem = registries.registry(Registries.LEVEL_STEM).map(registry -> registry.get(LevelStem.END)).orElse(null);
        if (stem == null || !(stem.generator() instanceof NoiseBasedChunkGenerator generator)
            || !generator.stable(NoiseGeneratorSettings.END)
            || generator.getBiomeSource().getClass() != TheEndBiomeSource.class) {
            LOGGER.warn("Slavic Myths End expansion inactive: unsupported End generator");
            return;
        }
        // The pilot intentionally fits the native 0..127 noise interval.
        if (generator.getMinY() != 0 || generator.getGenDepth() != 128) {
            LOGGER.warn("Slavic Myths End expansion inactive: non-native End noise height");
            return;
        }
        var registry = registries.registryOrThrow(Registries.BIOME);
        var biomes = new java.util.EnumMap<EndRegionLayout.Kind, net.minecraft.core.Holder<Biome>>(EndRegionLayout.Kind.class);
        EndBiomeCatalog.ACTIVE.forEach((kind, key) -> biomes.put(kind, registry.getHolder(key).orElseThrow()));
        var source = (EndGenerationContext.Access) generator.getBiomeSource();
        source.slavicmyths$bindEnd(new EndGenerationContext(server.getWorldData().worldGenOptions().seed(), biomes));
        generator.refreshFeaturesPerStep();
        LOGGER.info("Slavic Myths End expansion bound: {}", EndBiomeCatalog.ACTIVE.values());
    }

    private EndWorldgenBootstrap() {}
}
