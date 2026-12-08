package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native kurgan factories; holders remain at the original registration site. */
public final class KurganEntityRegistry {
    private KurganEntityRegistry() {}

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> upyr() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.UPYR),MobCategory.MONSTER).sized(0.65F,1.9F).clientTrackingRange(12).build("slavicmyths:upyr");
    }

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> nav() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.NAV),MobCategory.MONSTER).sized(0.6F,2.1F).clientTrackingRange(12).build("slavicmyths:nav");
    }

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> kurganDruzhinnik() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.DRUZHINNIK),MobCategory.MONSTER).sized(0.8F,2F).clientTrackingRange(12).build("slavicmyths:kurgan_druzhinnik");
    }

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> kurganVoevoda() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.VOEVODA),MobCategory.MONSTER).sized(1F,2.3F).clientTrackingRange(12).build("slavicmyths:kurgan_voevoda");
    }

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> buriedVolkhv() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.VOLKHV),MobCategory.MONSTER).sized(0.7F,2.1F).clientTrackingRange(12).build("slavicmyths:buried_volkhv");
    }

    public static EntityType<org.slavicmyths.entity.boss.kurgan.KurganCreature> unrestingPrince() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.kurgan.KurganCreature>of((t,world)->new org.slavicmyths.entity.boss.kurgan.KurganCreature(t,world,org.slavicmyths.kurgan.KurganFighter.Kind.PRINCE),MobCategory.MONSTER).sized(1.1F,2.6F).clientTrackingRange(12).build("slavicmyths:unresting_prince");
    }

    public static EntityType<org.slavicmyths.kurgan.KurganBolt> kurganBolt() {
        return EntityType.Builder.of(org.slavicmyths.kurgan.KurganBolt::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:kurgan_bolt");
    }
}
