package org.slavicmyths.entity.boss.mor.morovoy;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/** Distinct staff-aligned and boss-owned minion policies; native owner/clock fields remain on Raven. */
final class RavenMinionAI {
    private RavenMinionAI(){}
    static void tickStaff(MorovoyRaven host,ServerLevel world) {
        if(host.staffOwner()==null||!(world.getEntity(host.staffOwner()) instanceof ServerPlayer player)||!player.isAlive()
                ||player.isSpectator()||host.decrementMinionLife()<=0||host.distanceToSqr(player)>48*48){host.discard();return;}
        LivingEntity target=host.staffTarget()==null?null:world.getEntity(host.staffTarget()) instanceof LivingEntity mob?mob:null;
        if(target==null||!target.isAlive()||target.distanceToSqr(player)>32*32||player.isAlliedTo(target)
                ||!org.slavicmyths.rpg.Abilities.canHit(player,target)) {
            target=player.getLastHurtMob();
            if(target==null||!target.isAlive()||target.distanceToSqr(player)>32*32||player.isAlliedTo(target)
                    ||!org.slavicmyths.rpg.Abilities.canHit(player,target)) {
                target=world.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,player.getBoundingBox().inflate(25),
                    mob->mob.isAlive()&&!player.isAlliedTo(mob)&&org.slavicmyths.rpg.Abilities.canHit(player,mob))
                    .stream().min(java.util.Comparator.comparingDouble(mob->mob.distanceToSqr(player))).orElse(null);
            }
            host.setStaffTarget(target==null?null:target.getUUID());
        }
        LivingEntity chased=target;
        double theta=world.getGameTime()*.1+(host.getUUID().getLeastSignificantBits()&15);
        if(chased!=null) {
            Vec3 at=chased.position().add(Math.sin(theta)*2.2,1.8+Math.sin(theta*.5)*.4,Math.cos(theta)*2.2);
            host.steer(world,at,.58);
            if(host.distanceToSqr(chased)<12.25&&world.getGameTime()>=host.minionNextAttack()&&host.hasLineOfSight(chased)){
                if(chased.hurt(player.damageSources().playerAttack(player),8F))
                    chased.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,45,0),player);
                host.setMinionNextAttack(world.getGameTime()+35);
            }
        }else host.steer(world,player.position().add(Math.sin(theta)*2.5,2.4,Math.cos(theta)*2.5),.48);
    }
    static void tickBoss(MorovoyRaven host,ServerLevel world) {
        if (host.parent() == null || !(world.getEntity(host.parent()) instanceof MorovoyRaven boss) || !boss.isAlive() || (host.decrementMinionLife() <= 0) || host.distanceToSqr(boss) > 90 * 90) { host.discard(); return; }
        if (host.tickCount % 15 == 0) host.setTarget(host.valid(boss.getTarget()) ? boss.getTarget() : null);
        LivingEntity target = host.getTarget();
        if (host.valid(target)) {
            double angle = world.getGameTime() * .085 + (host.getUUID().getLeastSignificantBits() & 15);
            Vec3 at = target.position().add(Math.sin(angle) * 4, 3.2 + Math.sin(angle * .3), Math.cos(angle) * 4);
            host.steer(world, at, .54);
            if (host.distanceToSqr(target) < 5 && world.getGameTime() >= host.minionNextAttack() && host.hasLineOfSight(target)) {
                if (target.hurt(host.damageSources().mobAttack(host), 4)) target.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
                host.setMinionNextAttack(world.getGameTime()+40);
            }
        } else {
            double angle = world.getGameTime() * .045 + (host.getUUID().getLeastSignificantBits() & 15);
            host.steer(world, boss.position().add(Math.sin(angle) * 8, 3, Math.cos(angle) * 8), .4);
        }
    }
}
