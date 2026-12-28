package org.slavicmyths.combat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.ai.EntityCombatOwnership;
import org.slavicmyths.entity.boss.shared.EntityEncounterPolicy;
import org.slavicmyths.village.SettlementCombatPolicy;

/** Local combat/control policy. No faction manager or global entity scans. */
public final class CombatTargeting {
    private static TagKey<EntityType<?>> tag(String id){return TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("slavicmyths",id));}
    public static final TagKey<EntityType<?>> HOSTILE=tag("village_hostiles"),PROTECTED=tag("combat_protected"),CONTROL_IMMUNE=CombatEntityTags.CONTROL_IMMUNE,BOSS=tag("trait_boss"),PROXY=tag("combat_proxy"),STORY=tag("trait_story_protected");
    public static final TagKey<EntityType<?>> RUNE_DEATH_IMMUNE=tag("rune_death_immune");
    private static boolean physical(LivingEntity owner,LivingEntity target,Context context){return CombatAdmissionPolicy.physical(owner,target,context);}
    public enum Context { DIRECT, ACQUIRE, RETALIATION, SETTLEMENT, PROJECTILE, AREA, CONTROL, NATIVE_HUNT, NATIVE_DAMAGE }
    public enum Relation { FORBIDDEN, ALLY, NEUTRAL, ENEMY }
    public enum Intent { PEACEFUL, NEUTRAL, HOSTILE, DEFENDER }
    public static java.util.UUID affiliation(LivingEntity e){return EntityCombatOwnership.affiliation(e);}
    private static boolean allied(LivingEntity a,LivingEntity b){return CombatAlliancePolicy.allied(a,b);}
    /** Explicit dynamic gates precede static hostile tags. No target selectors are added here. */
    public static boolean sceneProtected(LivingEntity e){return EntityEncounterPolicy.sceneProtected(e,STORY);}
    public static boolean bossMode(LivingEntity e){return EntityEncounterPolicy.bossMode(e);}
    public static Intent intent(LivingEntity e){
        if(e.getPersistentData().hasUUID("AcademyRewardOwner")||e.getPersistentData().hasUUID("SeaRelicSummonOwner")||e.getPersistentData().hasUUID("MageSummonOwner")||e.getPersistentData().hasUUID("BadlandsPlayerOwner"))return Intent.DEFENDER;
        if(e instanceof NativeSpiritCombatState s&&s.morState()!=0)return s.morState()==2?Intent.HOSTILE:Intent.NEUTRAL;
        if(e instanceof NativeEncounterCombatIntent encounter)return encounter.encounterCombatIntent();
        if(e.getType().is(PROXY))return Intent.NEUTRAL;
        // Explicit biome roles precede Enemy/tag fallbacks. Traits must not provoke neutrals.
        if(e instanceof NativeBiomeCombatIntent nativeRole)return nativeRole.biomeCombatIntent();
        Intent settlementRole=SettlementCombatPolicy.intent(e);
        if(settlementRole!=null)return settlementRole;
        if(e instanceof NativeIdleNeutralIntent m&&m.hasIdleNeutralIntent())return Intent.NEUTRAL;
        if(e instanceof net.minecraft.world.entity.animal.IronGolem)return Intent.DEFENDER;
        if(e instanceof NeutralMob n)return n.getRemainingPersistentAngerTime()>0?Intent.HOSTILE:Intent.NEUTRAL;
        if(bossMode(e)&&e.getType().is(BOSS))return Intent.HOSTILE;
        if(sceneProtected(e))return Intent.NEUTRAL;
        if(org.slavicmyths.kalin.KalinParty.owner(e)!=null)return Intent.DEFENDER;
        if(e instanceof NativeAlliedDefenderIntent r&&r.hasAlliedDefenderIntent())return Intent.DEFENDER;
        if(e instanceof NativeSpiritCombatState spirit && CreatureProperties.nature(e)==CreatureProperties.Nature.SPIRIT && spirit.usesOrdinarySpiritIntent())return e instanceof Mob m&&m.getTarget()!=null?Intent.HOSTILE:Intent.NEUTRAL;
        if(e.getType().is(HOSTILE)||e instanceof Enemy)return Intent.HOSTILE;
        return Intent.NEUTRAL;
    }
    private static boolean threatening(LivingEntity observer,LivingEntity target){
        if(SettlementCombatPolicy.recordedAggressor(observer,target))return true;
        if(target instanceof Mob m&&m.getTarget()!=null){var victim=m.getTarget();if(victim==observer||allied(observer,victim))return true;
            Boolean settlementThreat=SettlementCombatPolicy.threatToResident(observer,victim);
            if(settlementThreat!=null)return settlementThreat;
        }
        return observer.getLastHurtByMob()==target&&observer.tickCount-observer.getLastHurtByMobTimestamp()<=1200;
    }
    public static Relation relation(LivingEntity actor,LivingEntity target,Context context){
        if(actor==null||target==null)return Relation.FORBIDDEN;
        boolean nativePlayerDuel=context==Context.NATIVE_DAMAGE&&actor instanceof Player a&&target instanceof Player b
                &&a!=b&&a.getTeam()!=null&&a.getTeam()==b.getTeam()&&a.getTeam().isAllowFriendlyFire();
        if(allied(actor,target)&&!nativePlayerDuel)return Relation.ALLY;
        if(!physical(actor,target,context))return Relation.FORBIDDEN;
        if(context==Context.NATIVE_DAMAGE&&(org.slavicmyths.kalin.KalinParty.recovering(target)||target.getPersistentData().getBoolean("HeroSpent")||target.getPersistentData().getBoolean("HeroRecalling")))return Relation.FORBIDDEN;
        // STORY_PROTECTED controls acquisition/intervention. Player damage retains the entity's own hurt contract.
        if(context!=Context.NATIVE_DAMAGE&&!(actor instanceof Player)&&sceneProtected(target))return Relation.FORBIDDEN;
        if((context==Context.ACQUIRE||context==Context.SETTLEMENT)
                &&actor.getType()==net.minecraft.world.entity.EntityType.IRON_GOLEM
                &&org.slavicmyths.mor.MorRejection.arenaThreat(target))return Relation.ENEMY;
        var targetIntent=intent(target);
        // An angry neutral spirit is not a settlement-wide enemy merely for fighting somebody else.
        if((context==Context.SETTLEMENT||context==Context.ACQUIRE)&&target instanceof NeutralMob&&!(target instanceof NativeSpiritCombatState s&&s.morState()==2))targetIntent=Intent.NEUTRAL;
        if((context==Context.ACQUIRE||context==Context.SETTLEMENT)&&target instanceof NativeSpiritCombatState s&&s.morState()==2)return Relation.ENEMY;
        if(context==Context.SETTLEMENT&&target instanceof NativeSpiritCombatState s&&s.morState()==0&&CreatureProperties.nature(target)==CreatureProperties.Nature.SPIRIT)targetIntent=Intent.NEUTRAL;
        return decide(context,intent(actor),targetIntent,actor instanceof Player,target instanceof Player,threatening(actor,target));
    }
    /** Legal-entity adapters above feed this single directed intent rule; useful without a game world. */
    public static Relation decide(Context context,Intent actor,Intent target,boolean actorPlayer,boolean targetPlayer,boolean threat){
        if(context==Context.NATIVE_DAMAGE||context==Context.NATIVE_HUNT||context==Context.DIRECT||context==Context.PROJECTILE||context==Context.AREA||context==Context.CONTROL)return Relation.NEUTRAL;
        if(threat)return Relation.ENEMY;
        if(targetPlayer)return actor==Intent.HOSTILE&&context==Context.ACQUIRE?Relation.ENEMY:Relation.NEUTRAL;
        return (context==Context.SETTLEMENT||actorPlayer||actor==Intent.DEFENDER)&&target==Intent.HOSTILE?Relation.ENEMY:Relation.NEUTRAL;
    }
    public static boolean canAttack(LivingEntity owner,LivingEntity target){return canAttack(owner,target,Context.DIRECT);}
    public static boolean canAttack(LivingEntity owner,LivingEntity target,Context context){var r=relation(owner,target,context);return r==Relation.ENEMY||r==Relation.NEUTRAL&&(context==Context.NATIVE_DAMAGE||context==Context.NATIVE_HUNT||context==Context.DIRECT||context==Context.PROJECTILE||context==Context.AREA||context==Context.CONTROL);}
    public static boolean canControl(LivingEntity owner,LivingEntity target){return canAttack(owner,target,Context.CONTROL)&&!target.getType().is(CONTROL_IMMUNE);}
    public static boolean isEnemy(LivingEntity actor,LivingEntity target,Context context){return relation(actor,target,context)==Relation.ENEMY;}
    public static boolean isThreatToSettlement(LivingEntity defender,LivingEntity target){return isEnemy(defender,target,Context.SETTLEMENT);}
    public static boolean isHostileCombatTarget(LivingEntity owner,LivingEntity target){return isHostileTo(owner,target);}
    public static boolean isHostileTo(LivingEntity owner,LivingEntity target){return isEnemy(owner,target,Context.ACQUIRE);}
    public static boolean controlResistant(LivingEntity target){return org.slavicmyths.rpg.classes.ClassControl.resistant(target)||target.getType().is(RUNE_DEATH_IMMUNE);}
    private CombatTargeting(){}
}
