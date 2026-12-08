package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.blackcinder.CinderContent;
import org.slavicmyths.burningislands.IslandsContent;
import org.slavicmyths.navya.NavyaContent;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob;
import org.slavicmyths.entity.boss.nether.cinder.CinderCoal;
import org.slavicmyths.entity.boss.nether.cinder.CinderSpike;
import org.slavicmyths.entity.boss.nether.islands.IslandsMob;
import org.slavicmyths.entity.boss.nether.navya.NavyaMob;
import org.slavicmyths.entity.boss.nether.navya.NavyaShot;
import org.slavicmyths.entity.boss.nether.navya.NavyaRoots;
import org.slavicmyths.entity.boss.nether.halls.PostenMob;
import org.slavicmyths.entity.boss.nether.halls.ShadowDecoy;
import org.slavicmyths.entity.boss.nether.posad.PosadBoss;
import org.slavicmyths.entity.boss.nether.ritual.NetherSummonBoss;
import org.slavicmyths.entity.boss.nether.ritual.NetherRetainer;

/** Native Nether deferred entity factories. No holders or registration side effects. */
public final class NetherEntityRegistry {
    private NetherEntityRegistry(){}
    public static EntityType<CinderMob> cinder(CinderContent.Kind k,String name){
        float w=switch(k){case COAL_CRAWLER->1.8F;case ASH_SPIRIT->.9F;case PEKELNIK->1.2F;case SPARKLING->.4F;case ZHARENITSA->1.8F;};
        float h=switch(k){case COAL_CRAWLER->1.1F;case ASH_SPIRIT->1.6F;case PEKELNIK->3F;case SPARKLING->.5F;case ZHARENITSA->4F;};
        return EntityType.Builder.<CinderMob>of((t,l)->new CinderMob(t,l,k),k==CinderContent.Kind.SPARKLING?MobCategory.AMBIENT:MobCategory.MONSTER).sized(w,h).fireImmune().clientTrackingRange(12).updateInterval(3).build("slavicmyths:"+name);
    }

    public static EntityType<IslandsMob> islands(IslandsContent.Kind k,String name){
        float w=switch(k){case HEAT_SALAMANDER->1.5F;case SLAG_CRAB->2F;case VENT_GOLEM->1.8F;case MAGMA_LORD->2.2F;};
        float h=switch(k){case HEAT_SALAMANDER->.8F;case SLAG_CRAB->1F;case VENT_GOLEM->3F;case MAGMA_LORD->5.3F;};
        return EntityType.Builder.<IslandsMob>of((t,l)->new IslandsMob(t,l,k),k==IslandsContent.Kind.MAGMA_LORD?MobCategory.MONSTER:MobCategory.CREATURE).sized(w,h).fireImmune().clientTrackingRange(12).updateInterval(2).build("slavicmyths:"+name);
    }

    public static EntityType<NavyaMob> navya(NavyaContent.Kind kind,String name){
        float width=switch(kind){case NAVKA->.7F;case ROOTLING->1.2F;case CRAWLER->1.8F;case WISP->.45F;case GUARDIAN->3F;};
        float height=switch(kind){case NAVKA->2.5F;case ROOTLING->1.8F;case CRAWLER->1.1F;case WISP->.6F;case GUARDIAN->6.5F;};
        return EntityType.Builder.<NavyaMob>of((entity,world)->new NavyaMob(entity,world,kind),kind==NavyaContent.Kind.WISP?MobCategory.AMBIENT:MobCategory.MONSTER)
                    .sized(width,height).eyeHeight(kind==NavyaContent.Kind.GUARDIAN?3.25F:height*.85F).fireImmune().clientTrackingRange(kind==NavyaContent.Kind.GUARDIAN?16:10).updateInterval(3).build("slavicmyths:"+name);
    }

    public static EntityType<NavyaShot> navyaShot(){return EntityType.Builder.<NavyaShot>of(NavyaShot::new,MobCategory.MISC)
            .sized(.5F,.5F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:navya_shot");}

    public static EntityType<NavyaRoots> navyaRoots(){return EntityType.Builder.<NavyaRoots>of(NavyaRoots::new,MobCategory.MISC)
            .sized(1.6F,2F).clientTrackingRange(12).updateInterval(10).build("slavicmyths:navya_attack_roots");}

    public static EntityType<CinderCoal> cinderCoal(){return EntityType.Builder.<CinderCoal>of(CinderCoal::new,MobCategory.MISC).sized(.35F,.35F).fireImmune().clientTrackingRange(10).updateInterval(1).build("slavicmyths:cinder_coal");}

    public static EntityType<CinderSpike> cinderSpike(){return EntityType.Builder.<CinderSpike>of(CinderSpike::new,MobCategory.MISC).sized(.8F,2F).fireImmune().clientTrackingRange(10).updateInterval(3).build("slavicmyths:cinder_ash_spike");}

    public static EntityType<PostenMob> posten(){return EntityType.Builder.<PostenMob>of(PostenMob::new,MobCategory.MONSTER).sized(1.45F,3.9F).fireImmune().clientTrackingRange(14).updateInterval(2).build("slavicmyths:posten");}

    public static EntityType<ShadowDecoy> shadowDecoy(){return EntityType.Builder.<ShadowDecoy>of(ShadowDecoy::new,MobCategory.MISC).sized(.6F,1.8F).clientTrackingRange(10).updateInterval(2).build("slavicmyths:shadow_face_decoy");}

    public static EntityType<PosadBoss> mytar(){return EntityType.Builder.<PosadBoss>of((type, level) -> new PosadBoss(type, level, PosadBoss.Kind.MYTAR), MobCategory.MONSTER).sized(1.1F, 3.5F).clientTrackingRange(16).fireImmune().build("slavicmyths:cursed_mytar");}

    public static EntityType<PosadBoss> bauk(){return EntityType.Builder.<PosadBoss>of((type, level) -> new PosadBoss(type, level, PosadBoss.Kind.BAUK), MobCategory.MONSTER).sized(2.5F, 3F).clientTrackingRange(16).fireImmune().build("slavicmyths:bauk");}

    public static EntityType<NetherRetainer> retainer(){return EntityType.Builder.<NetherRetainer>of(NetherRetainer::new,MobCategory.MONSTER).sized(.6F,1.95F).fireImmune().clientTrackingRange(8).build("slavicmyths:nether_retainer");}

    public static EntityType<NetherSummonBoss> morova(){return EntityType.Builder.<NetherSummonBoss>of((t,w)->new NetherSummonBoss(t,w,NetherSummonBoss.MOROVA),MobCategory.MONSTER).sized(.88F,2.65F).clientTrackingRange(12).updateInterval(2).build("slavicmyths:morova_deva");}

    public static EntityType<NetherSummonBoss> trizna(){return EntityType.Builder.<NetherSummonBoss>of((t,w)->new NetherSummonBoss(t,w,NetherSummonBoss.TRIZNA),MobCategory.MONSTER).sized(1.18F,2.95F).fireImmune().clientTrackingRange(12).updateInterval(2).build("slavicmyths:trizna_prince");}

    public static EntityType<org.slavicmyths.posad.PosadResidentEntity> posadResident() {
        return EntityType.Builder.of(org.slavicmyths.posad.PosadResidentEntity::new, MobCategory.CREATURE).sized(.6F, 1.95F).fireImmune().clientTrackingRange(10).build("slavicmyths:posad_resident");
    }
}
