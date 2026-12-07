package org.slavicmyths.world.dimensions.end.mixin;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.slavicmyths.world.dimensions.end.EndGenerationContext;
import org.slavicmyths.world.dimensions.end.SilentIslandTerrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class EndNoiseGeneratorMixin {
    @Unique
    private EndGenerationContext slavicmyths$endContext() {
        var generator = (NoiseBasedChunkGenerator) (Object) this;
        return generator.getBiomeSource() instanceof EndGenerationContext.Access access
            ? access.slavicmyths$endContext() : null;
    }

    @Inject(method = "doFill", at = @At("HEAD"), cancellable = true)
    private void slavicmyths$fill(Blender blender, StructureManager structures, RandomState state,
                                  ChunkAccess chunk, int minCellY, int cellCountY,
                                  CallbackInfoReturnable<ChunkAccess> result) {
        var context = slavicmyths$endContext();
        if (context == null) {
            return;
        }
        // Region edges align to full chunks, so ownership is constant across this chunk.
        context.planAt(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ()).ifPresent(plan -> {
            SilentIslandTerrain.fill(plan, chunk);
            result.setReturnValue(chunk);
        });
    }

    @Inject(method = "getBaseHeight", at = @At("HEAD"), cancellable = true)
    private void slavicmyths$height(int x, int z, Heightmap.Types type, LevelHeightAccessor height,
                                    RandomState state, CallbackInfoReturnable<Integer> result) {
        var context = slavicmyths$endContext();
        if (context != null) {
            context.planAt(x, z).ifPresent(plan -> result.setReturnValue(SilentIslandTerrain.baseHeight(plan, x, z, height)));
        }
    }

    @Inject(method = "getBaseColumn", at = @At("HEAD"), cancellable = true)
    private void slavicmyths$column(int x, int z, LevelHeightAccessor height, RandomState state,
                                    CallbackInfoReturnable<NoiseColumn> result) {
        var context = slavicmyths$endContext();
        if (context != null) {
            context.planAt(x, z).ifPresent(plan -> result.setReturnValue(SilentIslandTerrain.baseColumn(plan, x, z, height)));
        }
    }
}
