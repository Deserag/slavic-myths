package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native transport factories; holders remain at the original registration site. */
public final class TransportEntityRegistry {
    private TransportEntityRegistry() {}

    public static EntityType<org.slavicmyths.flight.FlyingVessel> flyingBroom() {
        return EntityType.Builder.<org.slavicmyths.flight.FlyingVessel>of((t,w)->new org.slavicmyths.flight.FlyingVessel(t,w,false),MobCategory.MISC).sized(1F,.45F).clientTrackingRange(10).updateInterval(3).build("slavicmyths:flying_broom");
    }

    public static EntityType<org.slavicmyths.flight.FlyingVessel> flyingMortar() {
        return EntityType.Builder.<org.slavicmyths.flight.FlyingVessel>of((t,w)->new org.slavicmyths.flight.FlyingVessel(t,w,true),MobCategory.MISC).sized(.95F,1.2F).clientTrackingRange(10).updateInterval(3).build("slavicmyths:flying_mortar");
    }
}
