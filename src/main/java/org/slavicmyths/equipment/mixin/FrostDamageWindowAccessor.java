package org.slavicmyths.equipment.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface FrostDamageWindowAccessor {
    @Accessor("lastHurt") float slavicmyths$getLastHurt();
    @Accessor("lastHurt") void slavicmyths$setLastHurt(float value);
}
