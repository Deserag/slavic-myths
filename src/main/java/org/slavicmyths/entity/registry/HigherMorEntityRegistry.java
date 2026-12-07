package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.mor.MorZone;

/** Higher-form zone only; mixed MorContent retains its registration order. */
public final class HigherMorEntityRegistry {
    private HigherMorEntityRegistry() {}
    public static EntityType<MorZone> zone() {
        return EntityType.Builder.<MorZone>of(MorZone::new,MobCategory.MISC).sized(.1F,.1F).clientTrackingRange(8).updateInterval(20).build("slavicmyths:mor_zone");
    }
}
