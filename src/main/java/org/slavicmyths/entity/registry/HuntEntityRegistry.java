package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.hunt.CursedVolkolak;
import org.slavicmyths.entity.boss.hunt.ElementHuntMob;
import org.slavicmyths.entity.boss.hunt.OvinnikEntity;
import org.slavicmyths.entity.boss.hunt.SerpentProjection;
import org.slavicmyths.entity.boss.hunt.VolkolakEntity;
import org.slavicmyths.entity.boss.hunt.WorldBoss;
import org.slavicmyths.entity.projectile.hunt.BossStone;
import org.slavicmyths.entity.projectile.hunt.EmberClump;

/** Original hunt deferred factories. Registry holders stay in ModEntities. */
public final class HuntEntityRegistry {
    private HuntEntityRegistry(){}
    public static EntityType<OvinnikEntity> ovinnik(){return EntityType.Builder.<OvinnikEntity>of(OvinnikEntity::new, MobCategory.MONSTER).sized(1.15F,2.45F).clientTrackingRange(12).fireImmune().build("slavicmyths:ovinnik");}
    public static EntityType<ElementHuntMob> fireSerpent(){return EntityType.Builder.<ElementHuntMob>of(ElementHuntMob::new,MobCategory.MONSTER).sized(1.25F,1.55F).clientTrackingRange(12).fireImmune().build("slavicmyths:fire_serpent");}
    public static EntityType<ElementHuntMob> podvey(){return EntityType.Builder.<ElementHuntMob>of(ElementHuntMob::new,MobCategory.MONSTER).sized(1.1F,2.55F).clientTrackingRange(12).build("slavicmyths:podvey");}
    public static EntityType<SerpentProjection> serpentProjection(){return EntityType.Builder.<SerpentProjection>of(SerpentProjection::new,MobCategory.MISC).sized(1.25F,1.55F).clientTrackingRange(12).updateInterval(2).fireImmune().build("slavicmyths:serpent_projection");}
    public static EntityType<VolkolakEntity> volkolak(){return EntityType.Builder.<VolkolakEntity>of(VolkolakEntity::new,MobCategory.MONSTER).sized(1.05F,2.25F).clientTrackingRange(12).build("slavicmyths:volkolak");}
    public static EntityType<CursedVolkolak> cursedVolkolak(){return EntityType.Builder.<CursedVolkolak>of(CursedVolkolak::new,MobCategory.MONSTER).sized(1.65F,1.9F).eyeHeight(1.55F).clientTrackingRange(12).build("slavicmyths:cursed_volkolak");}
    public static EntityType<EmberClump> emberClump(){return EntityType.Builder.<EmberClump>of(EmberClump::new,MobCategory.MISC).sized(.3F,.3F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:ember_clump");}
    public static EntityType<WorldBoss> likhoOneEyed(){return EntityType.Builder.<WorldBoss>of(WorldBoss::new,MobCategory.MONSTER).sized(.95F,3.25F).clientTrackingRange(12).build("slavicmyths:likho_one_eyed");}
    public static EntityType<WorldBoss> tugarinZmey(){return EntityType.Builder.<WorldBoss>of(WorldBoss::new,MobCategory.MONSTER).sized(3.5F,4.85F).eyeHeight(4.15F).clientTrackingRange(12).build("slavicmyths:tugarin_zmey");}
    public static EntityType<BossStone> tugarinStone(){return EntityType.Builder.<BossStone>of(BossStone::new,MobCategory.MISC).sized(.4F,.4F).clientTrackingRange(8).updateInterval(2).build("slavicmyths:tugarin_stone");}
}
