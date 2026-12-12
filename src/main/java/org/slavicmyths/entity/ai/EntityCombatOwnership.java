package org.slavicmyths.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;

/** Existing entity ownership protocols. Affiliation and player responsibility are intentionally distinct. */
public final class EntityCombatOwnership {
    private EntityCombatOwnership() {}
    private static final String[] SUMMON_OWNER_KEYS={"IdolOwner","KartausBoss174","greyWolfActor"};
    public static java.util.UUID affiliation(LivingEntity e){
        if(e.getPersistentData().hasUUID("AcademyRewardOwner"))return e.getPersistentData().getUUID("AcademyRewardOwner");
        if(e.getPersistentData().hasUUID("SeaRelicSummonOwner"))return e.getPersistentData().getUUID("SeaRelicSummonOwner");
        if(e.getPersistentData().hasUUID("MilitiaAccessoryOwner"))return e.getPersistentData().getUUID("MilitiaAccessoryOwner");
        if(e.getPersistentData().hasUUID("MageSummonOwner"))return e.getPersistentData().getUUID("MageSummonOwner");
        if(e.getPersistentData().hasUUID("BadlandsPlayerOwner"))return e.getPersistentData().getUUID("BadlandsPlayerOwner");
        if(e instanceof org.slavicmyths.entity.boss.desert.AntMinionEntity a)return a.ownerId();
        if(e instanceof org.slavicmyths.entity.boss.winter.icequeen.QueenMinion m)return m.ownerId();
        if(e instanceof org.slavicmyths.entity.boss.nether.ritual.NetherRetainer retainer)return retainer.owner();
        if(e.getPersistentData().hasUUID("summonedByPolozUUID"))return e.getPersistentData().getUUID("summonedByPolozUUID");
        if(e.getPersistentData().hasUUID("GreyPackOwner"))return e.getPersistentData().getUUID("GreyPackOwner");
        for(String key:SUMMON_OWNER_KEYS)if(e.getPersistentData().hasUUID(key))return e.getPersistentData().getUUID(key);
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.finist.BannerEntity prop)return prop.boss;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.marinka.HexAnchor prop)return prop.boss;
        if(e instanceof org.slavicmyths.entity.boss.hunt.SerpentProjection prop)return prop.parent;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinSoldier soldier)return soldier.commander;
        if(e instanceof TamableAnimal a)return a.getOwnerUUID();
        if(e instanceof NativeCompanionOwnership companion)return companion.nativeAffiliationOwner();
        return org.slavicmyths.kalin.KalinParty.owner(e);
    }
    public static java.util.UUID playerOwner(LivingEntity e){
        if(e.getPersistentData().hasUUID("AcademyRewardOwner"))return e.getPersistentData().getUUID("AcademyRewardOwner");
        if(e.getPersistentData().hasUUID("SeaRelicSummonOwner"))return e.getPersistentData().getUUID("SeaRelicSummonOwner");
        if(e.getPersistentData().hasUUID("MilitiaAccessoryOwner"))return e.getPersistentData().getUUID("MilitiaAccessoryOwner");
        if(e.getPersistentData().hasUUID("BadlandsPlayerOwner"))return e.getPersistentData().getUUID("BadlandsPlayerOwner");
        if(e instanceof org.slavicmyths.entity.boss.desert.AntMinionEntity a&&a.playerBound())return a.ownerId();
        if(e instanceof org.slavicmyths.entity.boss.nether.ritual.NetherRetainer retainer)return retainer.owner();
        if(e instanceof org.slavicmyths.entity.boss.winter.icequeen.QueenMinion m&&m.playerBound())return m.ownerId();
        if(e instanceof Player p)return p.getUUID();
        if(e instanceof TamableAnimal pet)return pet.getOwnerUUID();
        if(e instanceof NativeCompanionOwnership companion&&companion.nativePlayerResponsible())return companion.nativeAffiliationOwner();
        if(e.getPersistentData().hasUUID("GreyPackOwner"))return e.getPersistentData().getUUID("GreyPackOwner");
        return org.slavicmyths.kalin.KalinParty.owner(e);
    }
}
