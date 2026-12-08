package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Native savanna animal factories; deferred holders and attribute registration stay in ModEntities. */
public final class SavannaAnimalEntityRegistry {
    private SavannaAnimalEntityRegistry() {}

    public static EntityType<org.slavicmyths.entity.boss.savanna.SavannaAnimal> animal(org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind kind,float width,float height) {
        return EntityType.Builder.<org.slavicmyths.entity.boss.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.entity.boss.savanna.SavannaAnimal(type,world,kind),MobCategory.CREATURE).sized(width,height).clientTrackingRange(10).build("slavicmyths:"+kind.id);
    }

    public static EntityType<org.slavicmyths.entity.boss.savanna.SavannaAnimal> packJackal() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.entity.boss.savanna.SavannaAnimal(type,world,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.JACKAL,true),MobCategory.CREATURE).sized(.65F*1.5F,.85F*1.5F).clientTrackingRange(10).build("slavicmyths:steppe_pack_jackal");
    }

    public static EntityType<org.slavicmyths.entity.boss.savanna.SavannaAnimal> blackHyena() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.entity.boss.savanna.SavannaAnimal(type,world,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.entity.boss.savanna.SavannaAnimal.HyenaRole.LEADER),MobCategory.CREATURE).sized(.85F*2.5F,1.1F*2.5F).clientTrackingRange(10).build("slavicmyths:black_hyena");
    }

    public static EntityType<org.slavicmyths.entity.boss.savanna.SavannaAnimal> hyenaBodyguard() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.entity.boss.savanna.SavannaAnimal(type,world,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.entity.boss.savanna.SavannaAnimal.HyenaRole.GUARD),MobCategory.CREATURE).sized(.85F*2F,1.1F*2F).clientTrackingRange(10).build("slavicmyths:hyena_bodyguard");
    }

    public static EntityType<org.slavicmyths.entity.boss.savanna.SavannaAnimal> hyenaRetinue() {
        return EntityType.Builder.<org.slavicmyths.entity.boss.savanna.SavannaAnimal>of((type,world)->new org.slavicmyths.entity.boss.savanna.SavannaAnimal(type,world,org.slavicmyths.entity.boss.savanna.SavannaAnimal.Kind.STRIPED_HYENA,org.slavicmyths.entity.boss.savanna.SavannaAnimal.HyenaRole.RETINUE),MobCategory.CREATURE).sized(.85F*1F,1.1F*1F).clientTrackingRange(10).build("slavicmyths:hyena_retinue");
    }
}
