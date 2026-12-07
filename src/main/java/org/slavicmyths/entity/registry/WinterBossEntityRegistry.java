package org.slavicmyths.entity.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slavicmyths.entity.boss.winter.NorthernWolverine;
import org.slavicmyths.entity.boss.winter.WinterOwl;
import org.slavicmyths.entity.boss.winter.captain.ShipCaptain;
import org.slavicmyths.entity.boss.winter.captain.ShipCaptainAxe;
import org.slavicmyths.entity.boss.winter.icequeen.IceQueen;
import org.slavicmyths.entity.boss.winter.icequeen.QueenMinion;
import org.slavicmyths.entity.boss.winter.morozko.Morozko;
import org.slavicmyths.entity.boss.winter.morozko.IceDouble;
import org.slavicmyths.entity.boss.winter.karachun.Karachun;
import org.slavicmyths.icequeen.QueenContent;

/** Native factories invoked at their original lazy supplier sites. */
public final class WinterBossEntityRegistry {
    private WinterBossEntityRegistry() {}
    public static EntityType<ShipCaptain> shipCaptain() {
        return EntityType.Builder.of(ShipCaptain::new,MobCategory.MONSTER).sized(1.25F,3.125F).eyeHeight(2.68F).clientTrackingRange(20).updateInterval(1).build("slavicmyths:ship_captain");
    }

    public static EntityType<ShipCaptainAxe> shipCaptainAxe() {
        return EntityType.Builder.of(ShipCaptainAxe::new,MobCategory.MISC).sized(.5F,.5F).noSave().clientTrackingRange(16).updateInterval(1).build("slavicmyths:ship_captain_axe");
    }

    public static EntityType<IceQueen> iceQueen() {
        return EntityType.Builder.of(IceQueen::new,MobCategory.MONSTER).sized(.95F,2.5F).clientTrackingRange(16).updateInterval(1).build("slavicmyths:ice_queen");
    }

    public static EntityType<QueenMinion> queenMinion(QueenContent.Kind k) {
        return EntityType.Builder.<QueenMinion>of((t,w)->new QueenMinion(t,w,k),MobCategory.MONSTER).sized(k.width,k.height).noSave().clientTrackingRange(12).updateInterval(2).build("slavicmyths:"+k.id);
    }

    public static EntityType<Morozko> morozko() {
        return EntityType.Builder.of(Morozko::new,MobCategory.MONSTER).sized(1.35f,3.15f).clientTrackingRange(16).build("slavicmyths:morozko");
    }

    public static EntityType<IceDouble> iceDouble() {
        return EntityType.Builder.of(IceDouble::new,MobCategory.MONSTER).sized(1.35f,3.15f).clientTrackingRange(16).build("slavicmyths:morozko_ice_double");
    }

    public static EntityType<Karachun> karachun() {
        return EntityType.Builder.of(Karachun::new,MobCategory.MONSTER).sized(1.5f,3.95f).clientTrackingRange(16).build("slavicmyths:karachun");
    }

    public static EntityType<WinterOwl> winterOwl() {
        return EntityType.Builder.of(WinterOwl::new,MobCategory.MONSTER).sized(2.6F,4.5F).clientTrackingRange(32).updateInterval(1).build("slavicmyths:winter_owl");
    }

    public static EntityType<WinterOwl> winterOwlSpirit() {
        return EntityType.Builder.of(WinterOwl::new,MobCategory.MONSTER).sized(.78F,1.35F).noSave().clientTrackingRange(16).updateInterval(2).build("slavicmyths:winter_owl_spirit");
    }

    public static EntityType<NorthernWolverine> northernWolverine() {
        return EntityType.Builder.of(NorthernWolverine::new, MobCategory.MONSTER)
                .sized(2.35F, 2.8F).clientTrackingRange(20).updateInterval(1).build("slavicmyths:northern_wolverine");
    }
}
