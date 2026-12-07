package org.slavicmyths.world.dimensions.end.mixin;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import org.slavicmyths.world.dimensions.end.EndGenerationContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TheEndBiomeSource.class)
public abstract class EndBiomeSourceMixin implements EndGenerationContext.Access {
    @Unique
    private volatile EndGenerationContext slavicmyths$end;

    @Override
    public EndGenerationContext slavicmyths$endContext() {
        return slavicmyths$end;
    }

    @Override
    public void slavicmyths$bindEnd(EndGenerationContext context) {
        slavicmyths$end = context;
    }

    @Inject(method = "getNoiseBiome", at = @At("HEAD"), cancellable = true)
    private void slavicmyths$biome(int x, int y, int z, Climate.Sampler sampler,
                                  CallbackInfoReturnable<Holder<Biome>> result) {
        var context = slavicmyths$end;
        // Noise biome coordinates are quart coordinates, not blocks.
        if (context != null && context.owns(x * 4, z * 4)) {
            result.setReturnValue(context.silent());
        }
    }

    @Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
    private void slavicmyths$collect(CallbackInfoReturnable<Stream<Holder<Biome>>> result) {
        var context = slavicmyths$end;
        if (context != null) {
            result.setReturnValue(Stream.concat(result.getReturnValue(), Stream.of(context.silent())));
        }
    }
}
