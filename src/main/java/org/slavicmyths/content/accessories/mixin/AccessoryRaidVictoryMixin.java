package org.slavicmyths.content.accessories.mixin;
import org.slavicmyths.content.accessories.mixin.*;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Raid selects actual participating winners, even if their advancement is already complete. */
@Mixin(PlayerTrigger.class)
public abstract class AccessoryRaidVictoryMixin {
    @Inject(method="trigger",at=@At("HEAD"))
    private void slavicmyths$victory(ServerPlayer player,CallbackInfo ci){
        if((Object)this==CriteriaTriggers.RAID_WIN)PeacefulAccessories.raidVictory(player);
    }
}
