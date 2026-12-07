package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;
import org.slavicmyths.entity.boss.seasonal.kupala.KupalaBoss;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaPreview;
import org.slavicmyths.entity.boss.seasonal.maslenitsa.MaslenitsaBoss;

/** Existing deferred suppliers: no new registrations or bootstrap side effects. */
public final class SeasonalEntityRegistry {
 private SeasonalEntityRegistry(){}
 public static EntityType<DozhinnikBoss> dozhinnik(){return EntityType.Builder.of(DozhinnikBoss::new,MobCategory.MONSTER).sized(1.05F,1.5F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:dozhinnik");}
 public static EntityType<KupalaBoss> kupala(){return EntityType.Builder.of(KupalaBoss::new,MobCategory.MONSTER).sized(1.95F,4.15F).fireImmune().clientTrackingRange(16).updateInterval(2).build("slavicmyths:kupala");}
 public static EntityType<MaslenitsaPreview> maslenitsaPreview(){return EntityType.Builder.<MaslenitsaPreview>of(MaslenitsaPreview::new,MobCategory.MISC).sized(3F,7.25F).clientTrackingRange(16).updateInterval(3).build("slavicmyths:maslenitsa_preview");}
 public static EntityType<MaslenitsaBoss> maslenitsa(){return EntityType.Builder.of(MaslenitsaBoss::new,MobCategory.MONSTER).sized(2.8F,6.6F).fireImmune().clientTrackingRange(16).updateInterval(2).build("slavicmyths:maslenitsa");}
}
