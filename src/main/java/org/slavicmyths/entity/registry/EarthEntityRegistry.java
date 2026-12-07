package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.elemental.EarthSpirit;
import org.slavicmyths.entity.boss.elemental.EarthServant;
import org.slavicmyths.entity.boss.elemental.EarthActor;

/** Original Earth deferred factories. */
public final class EarthEntityRegistry {
    private EarthEntityRegistry(){}
    public static EntityType<EarthSpirit> spirit(){return EntityType.Builder.<EarthSpirit>of(EarthSpirit::new,MobCategory.MONSTER).sized(3.1F,6.35F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:earth_spirit");}
    public static EntityType<EarthServant> servant(){return EntityType.Builder.<EarthServant>of(EarthServant::new,MobCategory.MONSTER).sized(.85F,1.4F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:earth_servant");}
    public static EntityType<EarthActor> actor(){return EntityType.Builder.<EarthActor>of(EarthActor::new,MobCategory.MISC).sized(.6F,.6F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:earth_encounter_actor");}
}
