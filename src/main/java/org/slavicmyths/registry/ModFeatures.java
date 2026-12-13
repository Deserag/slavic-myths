package org.slavicmyths.registry;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import org.slavicmyths.world.ShrineFeature;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, "slavicmyths");
    public static final DeferredHolder<Feature<?>,org.slavicmyths.netherstructures.BridgeClearanceFeature> BRIDGE_CLEARANCE=FEATURES.register("bridge_clearance",org.slavicmyths.netherstructures.BridgeClearanceFeature::new);
    public static final DeferredHolder<Feature<?>,org.slavicmyths.industry.BogIronFeature> BOG_IRON=FEATURES.register("bog_iron",org.slavicmyths.industry.BogIronFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SHRINE = FEATURES.register("ancient_shrine", ShrineFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> PATH_SHRINE=FEATURES.register("path_shrine",org.slavicmyths.world.PathShrineFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> BERRY_PATCH=FEATURES.register("berry_patch",org.slavicmyths.world.BerryPatchFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> WATER_PATCH=FEATURES.register("water_patch",org.slavicmyths.water.WaterFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DEEP_POOL=FEATURES.register("deep_pool",org.slavicmyths.depth.DeepPoolFeature::new);
    public static final DeferredHolder<Feature<?>,org.slavicmyths.swamp.SwampNatureFeature> SWAMP_NATURE=FEATURES.register("swamp_nature",org.slavicmyths.swamp.SwampNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.SilentIslandNatureFeature> SILENT_ISLAND_NATURE =
            FEATURES.register("silent_island_nature", org.slavicmyths.world.dimensions.end.SilentIslandNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.ObsidianRidgeNatureFeature> OBSIDIAN_RIDGE_NATURE =
            FEATURES.register("obsidian_ridge_nature", org.slavicmyths.world.dimensions.end.ObsidianRidgeNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.ForgottenLandNatureFeature> FORGOTTEN_LAND_NATURE =
            FEATURES.register("forgotten_land_nature", org.slavicmyths.world.dimensions.end.ForgottenLandNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.StarWastelandNatureFeature> STAR_WASTELAND_NATURE =
            FEATURES.register("star_wasteland_nature", org.slavicmyths.world.dimensions.end.StarWastelandNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.CelestialGroveNatureFeature> CELESTIAL_GROVE_NATURE =
            FEATURES.register("celestial_grove_nature", org.slavicmyths.world.dimensions.end.CelestialGroveNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.CelestialLakeNatureFeature> CELESTIAL_LAKE_NATURE =
            FEATURES.register("celestial_lake_nature", org.slavicmyths.world.dimensions.end.CelestialLakeNatureFeature::new);
    public static final DeferredHolder<Feature<?>,org.slavicmyths.world.dimensions.end.CrimsonIslandNatureFeature> CRIMSON_ISLAND_NATURE =
            FEATURES.register("crimson_island_nature", org.slavicmyths.world.dimensions.end.CrimsonIslandNatureFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.DeepIslandNatureFeature> DEEP_ISLAND_NATURE =
            FEATURES.register("deep_island_nature", org.slavicmyths.world.dimensions.end.DeepIslandNatureFeature::new);
    public static final DeferredHolder<Feature<?>,org.slavicmyths.world.dimensions.end.GroveSaplingFeature> CELESTIAL_GIANT_SAPLING=FEATURES.register("celestial_giant_sapling",()->new org.slavicmyths.world.dimensions.end.GroveSaplingFeature(org.slavicmyths.world.dimensions.end.CelestialTreeLayout.Species.GIANT));
    public static final DeferredHolder<Feature<?>,org.slavicmyths.world.dimensions.end.GroveSaplingFeature> AZURE_WILLOW_SAPLING=FEATURES.register("azure_willow_sapling",()->new org.slavicmyths.world.dimensions.end.GroveSaplingFeature(org.slavicmyths.world.dimensions.end.CelestialTreeLayout.Species.WILLOW));
    public static final DeferredHolder<Feature<?>,org.slavicmyths.world.dimensions.end.GroveSaplingFeature> STAR_CONIFER_SAPLING=FEATURES.register("star_conifer_sapling",()->new org.slavicmyths.world.dimensions.end.GroveSaplingFeature(org.slavicmyths.world.dimensions.end.CelestialTreeLayout.Species.SPIRE));
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.EndCrystalFeature> END_CRYSTALS =
            FEATURES.register("end_crystals", org.slavicmyths.world.dimensions.end.EndCrystalFeature::new);
    public static final DeferredHolder<Feature<?>, org.slavicmyths.world.dimensions.end.EndNaturalHomesFeature> END_NATURAL_HOMES =
            FEATURES.register("end_natural_homes", org.slavicmyths.world.dimensions.end.EndNaturalHomesFeature::new);
    private ModFeatures() { }
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> BATHHOUSE = FEATURES.register("bathhouse", () -> new org.slavicmyths.world.HomesteadFeature(false));
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> OLD_BARN = FEATURES.register("old_barn", () -> new org.slavicmyths.world.HomesteadFeature(true));
}
