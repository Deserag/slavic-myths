package org.slavicmyths.progression.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import org.slavicmyths.entity.boss.shared.RegionalBossRecovery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ServerPlayer has its own die implementation and does not call LivingEntity.die. */
@Mixin(ServerPlayer.class)
abstract class BossAttemptPlayerDeathMixin {
    @Unique private int slavicmyths$deathsBefore;

    @Inject(method = "die", at = @At("HEAD"))
    private void slavicmyths$beforeDeath(DamageSource source, CallbackInfo ci) {
        var player = (ServerPlayer) (Object) this;
        slavicmyths$deathsBefore = player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
    }

    @Inject(method = "die", at = @At("RETURN"))
    private void slavicmyths$afterDeath(DamageSource source, CallbackInfo ci) {
        var player = (ServerPlayer) (Object) this;
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)) > slavicmyths$deathsBefore)
            RegionalBossRecovery.playerDied(player);
    }
}
