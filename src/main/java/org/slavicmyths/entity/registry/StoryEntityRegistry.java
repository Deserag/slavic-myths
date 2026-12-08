package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native story factories; holders remain at the original registration site. */
public final class StoryEntityRegistry {
    private StoryEntityRegistry() {}

    public static EntityType<org.slavicmyths.entity.boss.story.wolf.GreyWolf> greyWolf() {
        return EntityType.Builder.of(org.slavicmyths.entity.boss.story.wolf.GreyWolf::new,MobCategory.CREATURE).sized(2.2F,3.5F).clientTrackingRange(16).build("slavicmyths:grey_wolf");
    }

    public static EntityType<org.slavicmyths.yaga.BabaYaga> babaYaga() {
        return EntityType.Builder.of(org.slavicmyths.yaga.BabaYaga::new,MobCategory.CREATURE).sized(.6F,1.75F).clientTrackingRange(8).build("slavicmyths:baba_yaga");
    }
}
