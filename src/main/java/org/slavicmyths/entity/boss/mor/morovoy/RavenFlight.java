package org.slavicmyths.entity.boss.mor.morovoy;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.mor.morovoy.MorovoyRaven.LANDING;

/** Loaded-only flight envelope, landing ray and steering. Tracked bank stays native. */
final class RavenFlight {
    private final MorovoyRaven boss;
    RavenFlight(MorovoyRaven boss) { this.boss=boss; }
    Vec3 landingSpot(ServerLevel world) {
        if (boss.flightHome() == null || !world.hasChunkAt(boss.flightHome())) return null;
        Vec3 center = Vec3.atCenterOf(boss.flightHome());
        Vec3 top = center.add(0, 14, 0), bottom = center.add(0, -29, 0);
        if (!world.hasChunkAt(BlockPos.containing(bottom))) return null;
        net.minecraft.world.phys.BlockHitResult hit = world.clip(new ClipContext(top, bottom, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss));
        return hit.getType() == HitResult.Type.BLOCK ? new Vec3(center.x, hit.getLocation().y + .05, center.z) : null;
    }
    void steer(ServerLevel world, Vec3 goal, double speed) {
        Vec3 difference = goal.subtract(boss.position());
        if (difference.lengthSqr() < .16) { brake(); return; }
        Vec3 forward = difference.normalize().scale(Math.min(speed, difference.length() * .18));
        Vec3 chosen = safe(world, forward) ? forward : null;
        if (chosen == null) {
            Vec3 lateral = new Vec3(-forward.z, 0, forward.x);
            Vec3[] alternatives = { forward.add(0, .5, 0), forward.add(0, -.45, 0), lateral.add(0, .18, 0), lateral.scale(-1).add(0, .18, 0) };
            for (Vec3 alternative : alternatives) if (safe(world, alternative)) { chosen = alternative; break; }
        }
        if (chosen == null) { brake(); return; }
        Vec3 movement = boss.getDeltaMovement().scale(.52).add(chosen.scale(.48));
        if (safe(world, movement)) boss.setDeltaMovement(movement);
        else boss.setDeltaMovement(chosen.scale(.35));
        // Bank from the actual signed yaw change: chosen and difference are
        // parallel when unobstructed, so their cross-product is always zero.
        float desiredYaw = (float)Math.toDegrees(Math.atan2(-chosen.x, chosen.z));
        float turn = Math.clamp(net.minecraft.util.Mth.wrapDegrees(desiredYaw - boss.getYRot()), -9F, 9F);
        float newYaw = boss.getYRot() + turn;
        boss.applyFlightYaw(newYaw);
        float oldBank = boss.bank();
        float nextBank = oldBank * .72F + Math.clamp(turn * .038F, -.40F, .40F) * .28F;
        if (Math.abs(nextBank - oldBank) > .002F) boss.setFlightBank(nextBank);
    }
    private boolean safe(ServerLevel world, Vec3 step) {
        // Predicts the broad four-wing flight envelope, not just the body hitbox.
        if (!world.hasChunkAt(BlockPos.containing(boss.position().add(step.scale(3)))) || !world.getWorldBorder().isWithinBounds(BlockPos.containing(boss.position().add(step.scale(3))))) return false;
        boolean landing = boss.pose() == LANDING;
        // Expanded feather fans reach almost nine blocks horizontally. Takeoff also has opened wings.
        double reach = boss.minion() ? 2.4 : landing ? 5.5 : 9.0;
        // A landing envelope must not dip into the legitimate floor by artificial vertical inflation.
        AABB envelope = boss.getBoundingBox().expandTowards(step.scale(3)).inflate(reach, boss.minion() ? .15 : landing ? 0 : .2, reach);
        if (!boss.minion() && !landing) envelope = envelope.expandTowards(0, 2.7, 0);
        if (!world.hasChunkAt(BlockPos.containing(envelope.minX, boss.getY(), envelope.minZ)) || !world.hasChunkAt(BlockPos.containing(envelope.maxX, boss.getY(), envelope.maxZ)) || !world.hasChunkAt(BlockPos.containing(envelope.maxX, boss.getY(), envelope.minZ)) || !world.hasChunkAt(BlockPos.containing(envelope.minX, boss.getY(), envelope.maxZ))) return false;
        return world.noCollision(boss, envelope) && world.clip(new ClipContext(boss.position(), boss.position().add(step.scale(3)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss)).getType() == HitResult.Type.MISS;
    }
    void brake() {
        boss.setDeltaMovement(boss.getDeltaMovement().scale(.68));
        float oldBank = boss.bank();
        if (Math.abs(oldBank) > .002F) boss.setFlightBank(oldBank * .78F);
    }
}
