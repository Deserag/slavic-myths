package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyFireZmey;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyZmeyBolt;
import org.slavicmyths.entity.boss.mor.morovoy.MorovoyZmeyField;
import org.slavicmyths.entity.boss.mor.morovoy.RavenBlightBolt;
import org.slavicmyths.entity.boss.mor.morovoy.RavenMiasma;

/** Entity factories only. Original holders and mixed-content initialization order remain unchanged. */
public final class MorovoyEntityRegistry {
 private MorovoyEntityRegistry(){}
 public static EntityType<MorovoyRaven> raven(){return EntityType.Builder.of(MorovoyRaven::new, MobCategory.MONSTER).sized(2.7F, 4.95F).clientTrackingRange(32).updateInterval(2).build("slavicmyths:morovoy_raven");}
 public static EntityType<MorovoyRaven> ravenMinion(){return EntityType.Builder.of(MorovoyRaven::new, MobCategory.MONSTER).sized(.8F, 1.39F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:morovoy_raven_minion");}
 public static EntityType<RavenBlightBolt> ravenBolt(){return EntityType.Builder.<RavenBlightBolt>of(RavenBlightBolt::new, MobCategory.MISC).sized(.42F, .42F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:morovoy_raven_blight");}
 public static EntityType<RavenMiasma> ravenMiasma(){return EntityType.Builder.<RavenMiasma>of(RavenMiasma::new, MobCategory.MISC).sized(.2F, .2F).clientTrackingRange(12).updateInterval(10).build("slavicmyths:morovoy_raven_miasma");}
 public static EntityType<MorovoyFireZmey> zmey(){return EntityType.Builder.of(MorovoyFireZmey::new,MobCategory.MONSTER).sized(2.7f,2.7f).eyeHeight(2.1f).fireImmune().clientTrackingRange(24).updateInterval(2).build("slavicmyths:morovoy_fire_zmey");}
 public static EntityType<MorovoyZmeyBolt> zmeyBolt(){return EntityType.Builder.<MorovoyZmeyBolt>of(MorovoyZmeyBolt::new,MobCategory.MISC).sized(.52f,.52f).clientTrackingRange(14).updateInterval(1).build("slavicmyths:morovoy_zmey_bolt");}
 public static EntityType<MorovoyZmeyField> zmeyField(){return EntityType.Builder.<MorovoyZmeyField>of(MorovoyZmeyField::new,MobCategory.MISC).sized(.4f,.4f).clientTrackingRange(10).updateInterval(5).build("slavicmyths:morovoy_zmey_field");}
}
