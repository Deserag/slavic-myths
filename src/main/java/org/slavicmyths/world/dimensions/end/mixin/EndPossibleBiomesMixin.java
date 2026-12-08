package org.slavicmyths.world.dimensions.end.mixin;

import java.util.LinkedHashSet;
import java.util.Collections;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import org.slavicmyths.world.dimensions.end.EndGenerationContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Include the bound biome even when native possibleBiomes was memoized before startup. */
@Mixin(BiomeSource.class)
public abstract class EndPossibleBiomesMixin {
    @Inject(method = "possibleBiomes", at = @At("RETURN"), cancellable = true)
    private void slavicmyths$possible(CallbackInfoReturnable<Set<Holder<Biome>>> result) {
        if (!((Object) this instanceof EndGenerationContext.Access access)) {
            return;
        }
        var context = access.slavicmyths$endContext();
        if (context == null || result.getReturnValue().containsAll(context.biomes())) {
            return;
        }
        var biomes = new LinkedHashSet<>(result.getReturnValue());
        biomes.addAll(context.biomes());
        result.setReturnValue(Collections.unmodifiableSet(biomes));
    }
}
