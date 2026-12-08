package org.slavicmyths.world.biomes.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.biome.*;
import org.slavicmyths.world.biomes.OverworldBiomeCatalog;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiNoiseBiomeSourceParameterList.class)
public abstract class OverworldPresetMixin {
    @Shadow @Final @Mutable private Climate.ParameterList<Holder<Biome>> parameters;
    @Inject(method = "<init>", at = @At("TAIL"))
    private void slavicmyths$deadBog(MultiNoiseBiomeSourceParameterList.Preset preset,
            HolderGetter<Biome> lookup, CallbackInfo ci) {
        if (!preset.equals(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD)) return;
        // Bootstrap's provisional getter creates dangling references for unknown modded keys.
        if (!(lookup instanceof HolderLookup<?> available)
                || available.listElementIds().noneMatch(OverworldBiomeCatalog.DEAD_BOG::equals)) return;
        lookup.get(OverworldBiomeCatalog.DEAD_BOG).ifPresent(holder ->
            parameters = OverworldBiomeCatalog.advertise(parameters, holder));
    }
}
