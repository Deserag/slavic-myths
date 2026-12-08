package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native bandit factories; holders remain at the original registration site. */
public final class BanditEntityRegistry {
    private BanditEntityRegistry() {}

    public static EntityType<org.slavicmyths.entity.boss.bandits.NightingaleEntity> nightingale() {
        return EntityType.Builder.of(org.slavicmyths.entity.boss.bandits.NightingaleEntity::new, MobCategory.MONSTER).sized(.95F,1.85F).eyeHeight(1.25F).clientTrackingRange(12).build("slavicmyths:nightingale");
    }

    public static EntityType<org.slavicmyths.entity.boss.bandits.BanditEntity> banditFighter() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.bandits.BanditEntity>of((t,w)->new org.slavicmyths.entity.boss.bandits.BanditEntity(t,w,0),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_fighter");
    }

    public static EntityType<org.slavicmyths.entity.boss.bandits.BanditEntity> banditArcher() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.bandits.BanditEntity>of((t,w)->new org.slavicmyths.entity.boss.bandits.BanditEntity(t,w,1),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_archer");
    }

    public static EntityType<org.slavicmyths.entity.boss.bandits.BanditEntity> banditHeavy() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.bandits.BanditEntity>of((t,w)->new org.slavicmyths.entity.boss.bandits.BanditEntity(t,w,2),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_heavy");
    }

    public static EntityType<org.slavicmyths.entity.boss.bandits.BanditEntity> banditSenior() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.bandits.BanditEntity>of((t,w)->new org.slavicmyths.entity.boss.bandits.BanditEntity(t,w,3),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:bandit_senior");
    }

    public static EntityType<org.slavicmyths.entity.boss.bandits.BanditEntity> ataman() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.bandits.BanditEntity>of((t,w)->new org.slavicmyths.entity.boss.bandits.BanditEntity(t,w,4),MobCategory.MONSTER).sized(.6F,1.95F).clientTrackingRange(10).build("slavicmyths:ataman");
    }
}
