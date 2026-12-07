package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.marine.DeepSeaSerpentEntity;
import org.slavicmyths.entity.boss.marine.OceanZmeyEntity;
import org.slavicmyths.entity.boss.marine.PharaohkaEntity;
import org.slavicmyths.entity.boss.marine.StratimBirdEntity;
import org.slavicmyths.entity.boss.marine.TsarPikeEntity;
import org.slavicmyths.entity.boss.marine.ZhelvaEntity;

/** Original marine entity factories, invoked at the existing deferred registration sites. */
public final class MarineBossEntityRegistry {
    private MarineBossEntityRegistry() {}
    public static EntityType<DeepSeaSerpentEntity> deepSeaSerpent() {
        return EntityType.Builder.of(DeepSeaSerpentEntity::new, MobCategory.MONSTER)
                .sized(3.0F, 3.4F).clientTrackingRange(48).updateInterval(1)
                .build("slavicmyths:deep_sea_serpent");
    }

    public static EntityType<OceanZmeyEntity> oceanZmey() {
        return EntityType.Builder.of(OceanZmeyEntity::new,MobCategory.MONSTER)
                .sized(5.2F,4.4F).clientTrackingRange(64).updateInterval(1)
                .build("slavicmyths:ocean_zmey");
    }

    public static EntityType<PharaohkaEntity> pharaohka() {
        return EntityType.Builder.of(PharaohkaEntity::new, MobCategory.MONSTER)
                .sized(0.9F, 2.15F).clientTrackingRange(14).updateInterval(2).build("slavicmyths:pharaohka");
    }

    public static EntityType<PharaohkaEntity> pharaohkaLeader() {
        return EntityType.Builder.of(PharaohkaEntity::new, MobCategory.MONSTER)
                .sized(1.45F, 3.8F).clientTrackingRange(24).updateInterval(1).build("slavicmyths:pharaohka_leader");
    }

    public static EntityType<StratimBirdEntity> stratimBird() {
        return EntityType.Builder.of(StratimBirdEntity::new,MobCategory.MONSTER)
                .sized(4.5F,4.0F).clientTrackingRange(48).updateInterval(1)
                .build("slavicmyths:stratim_bird");
    }

    public static EntityType<TsarPikeEntity> tsarPike() {
        return EntityType.Builder.of(TsarPikeEntity::new, MobCategory.MONSTER)
                .sized(2.5F, 2.5F).clientTrackingRange(24).updateInterval(1)
                .build("slavicmyths:tsar_pike");
    }

    public static EntityType<ZhelvaEntity> zhelva() {
        return EntityType.Builder.of(ZhelvaEntity::new, MobCategory.MONSTER)
                .sized(5.1F, 3.75F).clientTrackingRange(32).updateInterval(2)
                .build("slavicmyths:zhelva");
    }
}
