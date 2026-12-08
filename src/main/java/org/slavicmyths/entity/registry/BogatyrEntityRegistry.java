package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity;
import org.slavicmyths.entity.boss.bogatyr.core.IlyaEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.BannerEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.FinistEntity;
import org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity;
import org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity;
import org.slavicmyths.entity.boss.bogatyr.kalin.KalinSoldier;
import org.slavicmyths.entity.boss.bogatyr.kalin.WarHorse;
import org.slavicmyths.entity.boss.bogatyr.marinka.DobrynyaEntity;
import org.slavicmyths.entity.boss.bogatyr.marinka.HexAnchor;
import org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity;
import org.slavicmyths.entity.boss.bogatyr.marinka.TurMinion;
import org.slavicmyths.entity.boss.bogatyr.marinka.WitchBolt;
import org.slavicmyths.entity.boss.bogatyr.marinka.WitchRune;
import org.slavicmyths.entity.boss.bogatyr.skim.AlyoshaArrow;
import org.slavicmyths.entity.boss.bogatyr.skim.AlyoshaEntity;
import org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity;

/** Original deferred factories; registration holders and listeners remain in content owners. */
public final class BogatyrEntityRegistry {
    private BogatyrEntityRegistry(){}
    public static EntityType<IlyaEntity> ilyaMuromets(){return EntityType.Builder.<IlyaEntity>of(IlyaEntity::new,MobCategory.CREATURE).sized(.93F,2.45F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:ilya_muromets");}
    public static EntityType<IdolishcheEntity> idolishchePoganoe(){return EntityType.Builder.<IdolishcheEntity>of(IdolishcheEntity::new,MobCategory.MONSTER).sized(4.2F,8.8F).clientTrackingRange(12).updateInterval(1).fireImmune().build("slavicmyths:idolishche_poganoe");}
    public static EntityType<FinistEntity> finist(){return EntityType.Builder.<FinistEntity>of(FinistEntity::new,MobCategory.CREATURE).sized(.76F,2.2F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:finist");}
    public static EntityType<KartausEntity> kartaus(){return EntityType.Builder.<KartausEntity>of(KartausEntity::new,MobCategory.MONSTER).sized(.92F,2.65F).clientTrackingRange(14).updateInterval(1).build("slavicmyths:kartaus");}
    public static EntityType<BannerEntity> kartausBanner(){return EntityType.Builder.<BannerEntity>of(BannerEntity::new,MobCategory.MISC).sized(.85F,1.95F).clientTrackingRange(12).build("slavicmyths:kartaus_banner");}
    public static EntityType<BannerEntity> kartausCurseAnchor(){return EntityType.Builder.<BannerEntity>of(BannerEntity::new,MobCategory.MISC).sized(.7F,.95F).clientTrackingRange(12).build("slavicmyths:kartaus_curse_anchor");}
    public static EntityType<KalinEntity> kalinTsar(){return EntityType.Builder.<KalinEntity>of(KalinEntity::new,MobCategory.MONSTER).sized(1.05F,2.8F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:kalin_tsar");}
    public static EntityType<WarHorse> kalinWarHorse(){return EntityType.Builder.<WarHorse>of(WarHorse::new,MobCategory.CREATURE).sized(1.65F,3.2F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:kalin_war_horse");}
    public static EntityType<KalinSoldier> kalinCommonSoldier(){return EntityType.Builder.<KalinSoldier>of(KalinSoldier::new,MobCategory.MONSTER).sized(.65F,1.95F).clientTrackingRange(12).build("slavicmyths:kalin_common_soldier");}
    public static EntityType<KalinSoldier> kalinEliteSoldier(){return EntityType.Builder.<KalinSoldier>of(KalinSoldier::new,MobCategory.MONSTER).sized(.8F,2.2F).clientTrackingRange(12).build("slavicmyths:kalin_elite_soldier");}
    public static EntityType<KalinSoldier> kalinArcher(){return EntityType.Builder.<KalinSoldier>of(KalinSoldier::new,MobCategory.MONSTER).sized(.65F,1.95F).clientTrackingRange(12).build("slavicmyths:kalin_archer");}
    public static EntityType<KalinSoldier> kalinSpearman(){return EntityType.Builder.<KalinSoldier>of(KalinSoldier::new,MobCategory.MONSTER).sized(.65F,1.95F).clientTrackingRange(12).build("slavicmyths:kalin_spearman");}
    public static EntityType<KalinSoldier> kalinShieldBearer(){return EntityType.Builder.<KalinSoldier>of(KalinSoldier::new,MobCategory.MONSTER).sized(.65F,1.95F).clientTrackingRange(12).build("slavicmyths:kalin_shield_bearer");}
    public static EntityType<DobrynyaEntity> dobrynyaNikitich(){return EntityType.Builder.<DobrynyaEntity>of(DobrynyaEntity::new,MobCategory.CREATURE).sized(.8F,2.2F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:dobrynya_nikitich");}
    public static EntityType<MarinkaEntity> marinka(){return EntityType.Builder.<MarinkaEntity>of(MarinkaEntity::new,MobCategory.MONSTER).sized(.68F,1.96F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:marinka");}
    public static EntityType<HexAnchor> marinkaHexFocus(){return EntityType.Builder.<HexAnchor>of(HexAnchor::new,MobCategory.MISC).sized(1,1.8F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:marinka_hex_focus");}
    public static EntityType<TurMinion> marinkaTurMinion(){return EntityType.Builder.<TurMinion>of(TurMinion::new,MobCategory.MONSTER).sized(1.15F,1.7F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:marinka_tur_minion");}
    public static EntityType<WitchBolt> marinkaBolt(){return EntityType.Builder.<WitchBolt>of(WitchBolt::new,MobCategory.MISC).sized(.35F,.35F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:marinka_bolt");}
    public static EntityType<WitchRune> marinkaRune(){return EntityType.Builder.<WitchRune>of(WitchRune::new,MobCategory.MISC).sized(2.5F,.05F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:marinka_rune");}
    public static EntityType<AlyoshaEntity> alyoshaPopovich(){return EntityType.Builder.<AlyoshaEntity>of(AlyoshaEntity::new,MobCategory.CREATURE).sized(.72F,2.15F).clientTrackingRange(12).updateInterval(1).build("slavicmyths:alyosha_popovich");}
    public static EntityType<SkimBeastEntity> skimBeast(){return EntityType.Builder.<SkimBeastEntity>of(SkimBeastEntity::new,MobCategory.MONSTER).sized(2.1F,2.95F).clientTrackingRange(14).updateInterval(1).build("slavicmyths:skim_beast");}
    public static EntityType<AlyoshaArrow> alyoshaArrow(){return EntityType.Builder.<AlyoshaArrow>of(AlyoshaArrow::new,MobCategory.MISC).sized(.5F,.5F).clientTrackingRange(8).updateInterval(1).build("slavicmyths:alyosha_arrow");}

    public static EntityType<org.slavicmyths.finist.FinistArrow> finistMagicArrow() {
        return net.minecraft.world.entity.EntityType.Builder.<org.slavicmyths.finist.FinistArrow>of(org.slavicmyths.finist.FinistArrow::new,net.minecraft.world.entity.MobCategory.MISC).sized(.5F,.5F).clientTrackingRange(4).updateInterval(1).build("finist_magic_arrow");
    }
}
