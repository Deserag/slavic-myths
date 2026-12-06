package org.slavicmyths.entity.boss.sisters.ai;

import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.SisterBoss;
import org.slavicmyths.entity.boss.sisters.FeverSpirit;

/** Pair-aware acquisition, partner identity and ranged/melee positioning. */
public final class SisterPairTargeting {
    private SisterPairTargeting(){}
    public static SisterBoss loadedPartner(ServerLevel world,UUID partner,UUID encounter) {
        if (partner==null) return null;
        return world.getEntity(partner) instanceof SisterBoss sister && sister.isAlive() && encounter!=null && encounter.equals(sister.encounterId()) ? sister : null;
    }
    public static boolean valid(SisterBoss boss,LivingEntity p){return p!=null && p!=boss && !(p instanceof SisterBoss) && !(p instanceof FeverSpirit) && p.isAlive() && org.slavicmyths.combat.CombatTargeting.canAttack(boss,p,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE); }
    public static LivingEntity primary(SisterBoss boss,SisterBoss ally,Predicate<LivingEntity> valid){
        LivingEntity victim=valid.test(boss.getTarget())?boss.getTarget():null;
        if(victim==null&&ally!=null&&valid.test(ally.getTarget())){victim=ally.getTarget();boss.setTarget(victim);}
        return victim;
    }
    public static LivingEntity closer(SisterBoss boss,SisterBoss ally,LivingEntity victim,Predicate<LivingEntity> valid){
        if (ally!=null && valid.test(ally.getTarget()) && boss.distanceToSqr(ally.getTarget())<boss.distanceToSqr(victim)) victim=ally.getTarget();
        return victim;
    }
    public static void positionForAttack(SisterBoss boss,ServerLevel world,SisterBoss ally,LivingEntity victim,Predicate<LivingEntity> valid){
        if (boss.isTryaseya()) {
            // RangedAttackGoal owns approach/aiming; retreat at 12 blocks and
            // keep a preferred annulus of 12-20 blocks without melee pursuit.
            double horizontal=boss.position().subtract(victim.position()).multiply(1,0,1).length();
            if (horizontal<12) {
                Vec3 away=boss.position().subtract(victim.position()).multiply(1,0,1).normalize();
                if (away.lengthSqr()>.001) {
                    Vec3 retreat=boss.position().add(away.scale(6));
                    if (world.hasChunkAt(BlockPos.containing(retreat))) boss.getNavigation().moveTo(retreat.x,Math.max(victim.getY()+1.5,boss.getY()),retreat.z,1.4);
                }
            } else if (horizontal<=20) boss.getNavigation().stop();
        } else {
            // MeleeAttackGoal handles charging and melee hits.
            if (ally!=null && ally.isTryaseya() && valid.test(ally.getTarget()) && boss.distanceToSqr(ally.getTarget())<900 && !(boss.getLastHurtByMob()==victim)) boss.setTarget(ally.getTarget());
        }
    }
}
