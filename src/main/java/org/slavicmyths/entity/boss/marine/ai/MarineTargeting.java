package org.slavicmyths.entity.boss.marine.ai;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

/** Native target selection, retaining each species' priority, retention and LOS policy. */
public final class MarineTargeting {
    private MarineTargeting() {}

    public static boolean aquaticPrey(Monster owner,LivingEntity e) {
        return e!=owner && e.isAlive() && !e.isSpectator()
            && !(e instanceof Player p && p.isCreative()) && !e.isInvulnerable()
            && !e.isRemoved() && e.level()==owner.level();
    }

    public static void serpentSelect(Monster owner,Predicate<LivingEntity> prey) {
        if (org.slavicmyths.combat.BossRetaliation.select(owner, 64)) return;
        if(owner.tickCount%15!=0)return;
        LivingEntity old=owner.getTarget();
        if(old!=null && (!prey.test(old)||owner.distanceToSqr(old)>64*64)){old=null;owner.setTarget(null);}
        LivingEntity best=null;
        double dist=48*48;
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(48),prey)){
            double d=owner.distanceToSqr(e);
            if(d>=dist || !owner.hasLineOfSight(e))continue;
            if(!e.isInWaterOrBubble() && (d>144 || Math.abs(e.getY()-owner.getY())>4))continue;
            best=e;dist=d;
        }
        if(best!=null && (old==null || best==old || dist<owner.distanceToSqr(old)*.55))
            owner.setTarget(best);
    }

    public static void oceanSelect(Monster owner,Predicate<LivingEntity> attackable,Predicate<LivingEntity> sameSpecies) {
        if (org.slavicmyths.combat.BossRetaliation.select(owner, 80)) return;
        if(owner.tickCount%12!=0)return;
        LivingEntity previous=owner.getTarget();
        if(previous!=null&&(!attackable.test(previous)||owner.distanceToSqr(previous)>80*80))
            owner.setTarget(null);
        Player nearest=null;double nearestDistance=64*64;
        // Track survival players in the air, not just targets submerged in water.
        for(Player player:owner.level().getEntitiesOfClass(Player.class,
            owner.getBoundingBox().inflate(64,48,64),attackable)){
            double distance=owner.distanceToSqr(player);
            if(distance<nearestDistance&&(owner.hasLineOfSight(player)||distance<14*14)){
                nearest=player;nearestDistance=distance;
            }
        }
        if(nearest!=null){owner.setTarget(nearest);return;}
        if(previous instanceof Player&&attackable.test(previous))return;
        LivingEntity closest=null;double distance=48*48;
        for(LivingEntity mob:owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(48,20,48),attackable)){
            if(mob instanceof Player||sameSpecies.test(mob))continue;
            double d=owner.distanceToSqr(mob);
            if(d<distance&&(mob.isInWaterOrBubble()||d<14*14)
                &&(owner.hasLineOfSight(mob)||d<10*10)){closest=mob;distance=d;}
        }
        if(closest!=null)owner.setTarget(closest);
    }

    public static void stratimSelect(Monster owner,Predicate<LivingEntity> prey) {
        if (org.slavicmyths.combat.BossRetaliation.select(owner, 80)) return;
        LivingEntity old=owner.getTarget();
        if(old!=null && (!prey.test(old)||owner.distanceToSqr(old)>80*80)){
            owner.setTarget(null);old=null;
        }
        if(owner.tickCount%20!=0 || old!=null)return;
        LivingEntity best=null;double near=64*64;
        for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(64),prey)){
            // The bird pursues players aboard ships and creatures at the water surface.
            if(!(e instanceof Player) && !e.isInWaterOrBubble())continue;
            double d=owner.distanceToSqr(e);
            if(d<near && owner.hasLineOfSight(e)){near=d;best=e;}
        }
        if(best!=null)owner.setTarget(best);
    }

    public static void zhelvaSelect(Monster owner,Predicate<LivingEntity> valid) {
        if (org.slavicmyths.combat.BossRetaliation.select(owner, 60)) return;
        if (owner.tickCount % 12 != 0) return;
        LivingEntity old = owner.getTarget();
        if (old != null && (!valid.test(old) || owner.distanceToSqr(old) > 60 * 60)) owner.setTarget(null);
        Player player = null;
        double best = 48 * 48;
        // Aerial players remain legitimate targets even if no water path exists.
        for (Player candidate : owner.level().getEntitiesOfClass(Player.class,
            owner.getBoundingBox().inflate(48, 32, 48), valid)) {
            double distance = owner.distanceToSqr(candidate);
            if (distance < best && (owner.hasLineOfSight(candidate) || distance < 14 * 14)) {
                player = candidate;
                best = distance;
            }
        }
        if (player != null) { owner.setTarget(player); return; }
        if (owner.getTarget() != null) return;
        LivingEntity aquatic = null;
        best = 25 * 25;
        for (LivingEntity candidate : owner.level().getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(25, 9, 25), valid)) {
            if (candidate instanceof Player || !candidate.isInWaterOrBubble()) continue;
            double distance = owner.distanceToSqr(candidate);
            if (distance < best && owner.hasLineOfSight(candidate)) {
                best = distance; aquatic = candidate;
            }
        }
        if (aquatic != null) owner.setTarget(aquatic);
    }

    public static void pikeSelect(Monster owner,Predicate<LivingEntity> prey) {
        if (org.slavicmyths.combat.BossRetaliation.select(owner, 48)) return;
        if (owner.tickCount%12!=0) return;
        LivingEntity current=owner.getTarget();
        if (current!=null && (!prey.test(current)||owner.distanceToSqr(current)>48*48)) {
            current=null;owner.setTarget(null);
        }
        LivingEntity nearest=null;
        double best=32*32;
        for (LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,
                owner.getBoundingBox().inflate(32),prey)) {
            double distance=owner.distanceToSqr(e);
            if (distance>=best || !owner.hasLineOfSight(e)) continue;
            // A player on the nearby bank is reachable only if it is close to the surface.
            if (!e.isInWaterOrBubble() &&
                (distance>100 || Math.abs(e.getY()-owner.getY())>4.0)) continue;
            nearest=e;best=distance;
        }
        if (nearest==null) {if(current==null)owner.setTarget(null);return;}
        if (current==null || !owner.hasLineOfSight(current)
                || (nearest!=current && best<owner.distanceToSqr(current)*.55))
            owner.setTarget(nearest);
    }

    public static boolean pharaohkaValid(Monster owner,LivingEntity candidate,Predicate<LivingEntity> inWater) {
        return candidate.isAlive() && !candidate.isSpectator()
            && !(candidate instanceof Player player && player.isCreative())
            && (candidate == owner.getLastHurtByMob() && org.slavicmyths.combat.CombatTargeting.canAttack(owner,candidate,org.slavicmyths.combat.CombatTargeting.Context.ACQUIRE)
                || inWater.test(candidate)
                || candidate instanceof Player
                    && owner.distanceToSqr(candidate)<144
                    && Math.abs(candidate.getY()-owner.getY())<5);
    }
}
