package org.slavicmyths.entity.boss.shared;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.slavicmyths.entity.creatures.spirits.LandSpiritEntity;

/** Native encounter-state queries; no targeting, state mutation or event subscriptions. */
public final class EntityEncounterPolicy {
    private EntityEncounterPolicy() {}
    /** Explicit dynamic gates precede static hostile tags. No target selectors are added here. */
    public static boolean sceneProtected(LivingEntity e, TagKey<EntityType<?>> story){
        if(e instanceof org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian)return true;
        if(e instanceof org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress)return true;
        if(e instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen q)return !q.active();
        if(e instanceof LandSpiritEntity s&&(s.morState()==1||s.morConcealed()))return true;
        if(e instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity g)return true;
        if(e instanceof org.slavicmyths.entity.boss.serpent.gorynych.Gorynych g)return g.state()>=org.slavicmyths.gorynych.GorynychRules.EXHAUSTED;
        if(e instanceof org.slavicmyths.entity.boss.story.wolf.GreyWolf wolf)return wolf.narrativeActor(); // No automatic intervention against higher Mor-Likho.
        if(e instanceof org.slavicmyths.entity.boss.story.firebird.FirebirdEntity)return true;
        if(e instanceof org.slavicmyths.entity.boss.hunt.CursedVolkolak b)return b.encounter!=null;
        if(e instanceof org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz)return true;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity b)return b.arena!=null;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity b)return b.arena!=null;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity b)return b.encounter!=null;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity b)return b.encounter!=null;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity b)return b.active&&!b.debug;
        if(e instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko)return true;
        if(e instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun)return true;
        return e.getType().is(story)||e.getPersistentData().getBoolean("HeroRecalling")||e.getPersistentData().getBoolean("HeroSpent")||org.slavicmyths.kalin.KalinParty.recovering(e);
    }
    public static boolean bossMode(LivingEntity e){
        if(e instanceof org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian g)return g.fighting();
        if(e instanceof org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress b)return b.fighting();
        if(e instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen q)return q.active();
        if(org.slavicmyths.entity.boss.mor.higher.HigherMor.higher(e))return true;
        if(e instanceof org.slavicmyths.entity.boss.winter.morozko.IceDouble)return false;
        if(e instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko b)return b.fighting();
        if(e instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun b)return b.fighting();
        if(e instanceof org.slavicmyths.entity.boss.guardians.GuardianEntity b)return b.fighting();
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity b)return b.active;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity b)return b.active();
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity b)return b.active;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity b)return b.validEncounter()&&b.getTarget()!=null;
        if(e instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity b)return b.valid()&&b.getTarget()!=null;
        if(e instanceof org.slavicmyths.entity.boss.serpent.gorynych.Gorynych b)return b.state()<org.slavicmyths.gorynych.GorynychRules.EXHAUSTED&&b.getTarget()!=null;
        return e instanceof Mob m&&m.getTarget()!=null;
    }
}
