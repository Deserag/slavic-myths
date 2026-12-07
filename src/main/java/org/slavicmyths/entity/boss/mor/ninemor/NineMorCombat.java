package org.slavicmyths.entity.boss.mor.ninemor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.ninemor.NineMorShot;

/** Native boss-only attacks; the public elemental facade remains on the entity. */
final class NineMorCombat {
    private final NineMorSerpent boss;
    NineMorCombat(NineMorSerpent boss) { this.boss = boss; }

    void executeHead(int head, int mode, LivingEntity target) {
        if (!boss.validVictim(target)||!boss.hasLineOfSight(target)) return;
        if (mode == NineMorSerpent.GRAB) {
            if (boss.distanceToSqr(target) <= org.slavicmyths.entity.boss.mor.ninemor.rules.NineMorCombatRules.GRAB_RANGE_SQUARED && boss.hasLineOfSight(target)) {
                if (target.hurt(boss.damageSources().mobAttack(boss), 12F)) {
                    target.knockback(1.4D, boss.getX() - target.getX(), boss.getZ() - target.getZ());
                    applyElement(target, head);
                }
                boss.sound("head_predator_bite", 1.1F);
            }
            return;
        }
        if (mode == NineMorSerpent.AREA) {
            Vec3 center = boss.headMark(head)!=null?boss.headMark(head):target.position();
            boss.circle((ServerLevel) boss.level(), head, center, 6.5D, 42);
            areaDamage(center, 5.5D, head, 10F);
            boss.sound("ground_spikes_impact", 1.1F);
        } else if (mode == NineMorSerpent.BEAM) {
            Vec3 origin = boss.headMouth(head), end = target.getEyePosition();
            end=boss.level().clip(new net.minecraft.world.level.ClipContext(origin,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,boss)).getLocation();
            Vec3 delta = end.subtract(origin);
            if (delta.lengthSqr() < .1D) return;
            Vec3 direction = delta.normalize();
            Vec3 stop = origin.add(direction.scale(Math.min(42, delta.length())));
            int steps = (int)(origin.distanceTo(stop) * 3D);
            for (int n = 0; n <= steps; n += 2) {
                Vec3 point = origin.add(direction.scale(n / 3D));
                boss.coloredParticle((ServerLevel)boss.level(), head, point, 2);
            }
            for (LivingEntity victim : boss.level().getEntitiesOfClass(LivingEntity.class,
                    new AABB(origin, stop).inflate(2D), candidate ->
                    boss.validVictim(candidate))) {
                Vec3 p = victim.getBoundingBox().getCenter();
                double progress = Mth.clamp(p.subtract(origin).dot(direction), 0D, origin.distanceTo(stop));
                if (p.distanceToSqr(origin.add(direction.scale(progress))) < 2.6D) {
                    if (victim.hurt(boss.damageSources().mobAttack(boss), 9F)) applyElement(victim, head);
                }
            }
        } else {
            NineMorShot shot = new NineMorShot(boss.level(), boss, head);
            Vec3 origin = boss.headMouth(head);
            Vec3 direction = target.getEyePosition().subtract(origin).normalize();
            shot.setPos(origin.x, origin.y, origin.z);
            shot.shoot(direction.x, direction.y, direction.z, 1.32F, 1.0F);
            boss.level().addFreshEntity(shot);
            boss.coloredParticle((ServerLevel)boss.level(), head, origin, 14);
            if (head == 4) boss.sound("head_fireball", 1F);
        }
    }

    void ambientMor(ServerLevel server) {
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class,
                boss.getBoundingBox().inflate(7D), boss::validVictim)) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 90, 0));
        }
        boss.coloredParticle(server, 2, boss.position().add(0, 2D, 0), 26);
    }

    private void areaDamage(Vec3 center, double radius, int head, float damage) {
        AABB area = new AABB(center, center).inflate(radius, 3D, radius);
        for (LivingEntity e : boss.level().getEntitiesOfClass(LivingEntity.class, area,
                candidate -> boss.validVictim(candidate))) {
            if (e.distanceToSqr(center) <= radius * radius
                    && boss.hasLineOfSight(e) && e.hurt(boss.damageSources().mobAttack(boss), damage)) applyElement(e, head);
        }
    }

    public static void applyElement(LivingEntity victim, int head) {
        switch (head) {
            case 1, 6 -> victim.addEffect(new MobEffectInstance(MobEffects.POISON, 90, 0));
            case 2 -> victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 75, 0));
            case 3 -> victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 85, 1));
            case 4 -> victim.igniteForSeconds(3);
            case 5 -> victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 85, 1));
            case 7 -> victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, 155, 1));
            case 8 -> victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 65, 0));
            default -> victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 45, 0));
        }
    }

}
