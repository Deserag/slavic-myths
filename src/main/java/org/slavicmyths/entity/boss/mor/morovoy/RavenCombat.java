package org.slavicmyths.entity.boss.mor.morovoy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.morovoy.MorovoyRavenContent;

/** Per-raven strike state, native attacks and bounded hazard/summon creation. */
final class RavenCombat {
    private final MorovoyRaven boss;
    private boolean strikeDone;
    RavenCombat(MorovoyRaven boss) { this.boss=boss; }
    void resetStrike() { strikeDone=false; }
    boolean strikeDone() { return strikeDone; }
    void hit(LivingEntity victim, float damage, float knockback) {
        strikeDone = true;
        if (!boss.valid(victim) || !boss.hasLineOfSight(victim)) return;
        if (victim.hurt(boss.damageSources().mobAttack(boss), damage)) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0));
            if(org.slavicmyths.combat.CombatTargeting.canControl(boss,victim))victim.knockback(knockback, boss.getX()-victim.getX(), boss.getZ()-victim.getZ());
        }
    }
    void hitCone(LivingEntity target, double reach, double dotMinimum, float damage, float knockback) {
        Vec3 diff = target.getBoundingBox().getCenter().subtract(boss.position());
        Vec3 facing = boss.getLookAngle();
        if (!strikeDone && diff.lengthSqr() < reach * reach && diff.normalize().dot(facing) > dotMinimum) hit(target, damage, knockback);
    }
    void wingTelegraph(ServerLevel world) {
        Vec3 facing = boss.getLookAngle();
        Vec3 forward = new Vec3(facing.x, 0, facing.z);
        if (forward.lengthSqr() < .0001) forward = new Vec3(0, 0, 1);
        forward = forward.normalize();
        Vec3 lateral = new Vec3(forward.z, 0, -forward.x);
        // A visible warning follows the feather span; geometry and hit sector use the same lateral axis.
        for (int side : new int[]{-1, 1}) for (int segment = 2; segment <= 8; segment += 2) {
            Vec3 point = boss.getBoundingBox().getCenter().add(lateral.scale(side * segment)).add(forward.scale(.35 + segment * .08));
            world.sendParticles(org.slavicmyths.mor.MorContent.SPARK.get(), point.x, point.y, point.z, 2, .18, .12, .18, .01);
        }
    }
    void wingSweep(ServerLevel world) {
        strikeDone = true;
        Vec3 look = boss.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0, look.z);
        if (horizontal.lengthSqr() < .0001) horizontal = new Vec3(0, 0, 1);
        horizontal = horizontal.normalize();
        Vec3 lateral = new Vec3(horizontal.z, 0, -horizontal.x);
        // The strike runs along the two feather fans, not an invisible 360-degree cube.
        for (ServerPlayer player : world.getEntitiesOfClass(ServerPlayer.class, boss.getBoundingBox().inflate(8.0, 3.2, 8.0), boss::valid)) {
            Vec3 relative = player.getBoundingBox().getCenter().subtract(boss.getBoundingBox().getCenter());
            double across = Math.abs(relative.dot(lateral));
            double forward = relative.dot(horizontal);
            if (across >= 1.0 && across <= 8.2 && Math.abs(forward) <= 3.5 && Math.abs(relative.y) <= 3.2 && boss.hasLineOfSight(player)) hit(player, 11, 1.5F);
        }
    }
    void shoot(ServerLevel world, LivingEntity target) {
        if (!boss.valid(target) || !boss.hasLineOfSight(target)) return;
        RavenBlightBolt bolt = MorovoyRavenContent.BOLT.get().create(world);
        if (bolt == null) return;
        Vec3 origin = boss.position().add(boss.getLookAngle().scale(2)).add(0, 1, 0);
        bolt.setPos(origin.x, origin.y, origin.z);
        bolt.configure(boss, 8);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(origin);
        bolt.shoot(direction.x, direction.y, direction.z, 1.25F, .8F);
        world.addFreshEntity(bolt);
        boss.playSound(SoundEvents.WITHER_SHOOT, 2.4F, .82F);
    }
    void summon(ServerLevel world) {
        int existing = world.getEntitiesOfClass(MorovoyRaven.class, boss.getBoundingBox().inflate(42), bird -> bird.minion() && boss.getUUID().equals(bird.parent())).size();
        for (int slot = existing; slot < Math.min(4, existing + 2); slot++) {
            MorovoyRaven bird = MorovoyRavenContent.MINION.get().create(world);
            if (bird == null) break;
            Vec3 offset = boss.position().add(Math.cos(slot * 2.1) * 3, -1, Math.sin(slot * 2.1) * 3);
            if (!world.hasChunkAt(BlockPos.containing(offset)) || !world.noCollision(bird.getBoundingBox().move(offset.subtract(bird.position())))) continue;
            bird.setPos(offset);
            bird.attach(boss, slot);
            world.addFreshEntity(bird);
        }
    }
    void placeMiasma(ServerLevel world, Vec3 sample, float radius, int life) {
        BlockPos pos = BlockPos.containing(sample);
        if (!world.hasChunkAt(pos)) return;
        // Nether heightmaps point to the BEDROCK ROOF, not the arena floor.
        // Raycast downward inside the already-loaded arena instead.
        Vec3 lower = sample.add(0, -22, 0);
        if (!world.hasChunkAt(BlockPos.containing(lower))) return;
        HitResult groundHit = world.clip(new ClipContext(sample, lower, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss));
        if (groundHit.getType() != HitResult.Type.BLOCK) return;
        BlockPos ground = BlockPos.containing(groundHit.getLocation().add(0, .2, 0));
        if (ground.distSqr(boss.blockPosition()) > 45 * 45 || Math.abs(ground.getY() - boss.getY()) > 32) return;
        RavenMiasma zone = MorovoyRavenContent.MIASMA.get().create(world);
        if (zone != null) { zone.setPos(ground.getX() + .5, ground.getY() + .05, ground.getZ() + .5); zone.configure(boss, radius, life); world.addFreshEntity(zone); }
    }
}
