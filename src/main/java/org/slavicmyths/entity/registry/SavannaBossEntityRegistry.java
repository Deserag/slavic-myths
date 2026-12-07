package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.savanna.Div;
import org.slavicmyths.entity.boss.savanna.Polkan;
import org.slavicmyths.entity.boss.savanna.Skarapeya;
import org.slavicmyths.entity.boss.savanna.SavannaAnimal;
import org.slavicmyths.entity.boss.savanna.PolkanMissile;

/** Original deferred factories; registration holders and call order remain in ModEntities. */
public final class SavannaBossEntityRegistry {
    private SavannaBossEntityRegistry(){}
    public static EntityType<Div> div(){return EntityType.Builder.<Div>of(Div::new,MobCategory.MONSTER).sized(4.5F,8.8F).clientTrackingRange(16).updateInterval(2).build("slavicmyths:div");}
    public static EntityType<Polkan> polkan(){return EntityType.Builder.<Polkan>of(Polkan::new,MobCategory.CREATURE).sized(1.7F,3.5F).clientTrackingRange(12).build("slavicmyths:polkan");}
    public static EntityType<Skarapeya> skarapeya(){return EntityType.Builder.<Skarapeya>of(Skarapeya::new,MobCategory.MONSTER).sized(4.5F,7F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:skarapeya");}
    public static EntityType<SavannaAnimal> polkanTarpan(){return EntityType.Builder.<SavannaAnimal>of((type,w)->new SavannaAnimal(type,w,SavannaAnimal.Kind.TARPAN),MobCategory.CREATURE).sized(1F,1.95F).clientTrackingRange(10).build("slavicmyths:polkan_tarpan");}
    public static EntityType<PolkanMissile> polkanMissile(){return EntityType.Builder.<PolkanMissile>of(PolkanMissile::new,MobCategory.MISC).sized(.35F,.35F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:polkan_missile");}
}
