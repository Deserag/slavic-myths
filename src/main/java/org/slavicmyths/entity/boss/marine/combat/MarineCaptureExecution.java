package org.slavicmyths.entity.boss.marine.combat;

import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Native captive movement and release effects. Species retain ownership of
 * capture clocks, rescue damage, hit journals, action IDs and transitions.
 * The three collision/teleport policies are intentionally distinct.
 */
public final class MarineCaptureExecution {
    private MarineCaptureExecution() {}

    public static boolean pinSerpent(Level level, LivingEntity captive, Vec3 ringCenter) {
        Vec3 at = ringCenter.add(0, -captive.getBbHeight() * .45, 0);
        AABB moved = captive.getBoundingBox().move(at.subtract(captive.position()));
        // Solid geometry only: the serpent's own ring must not cancel the grab.
        if (!level.noBlockCollision(captive, moved)) return false;
        immobilize(captive, at.x, at.y, at.z);
        return true;
    }

    public static boolean pinPike(Level level, LivingEntity captive, Vec3 mouthCenter, Vec3 forward) {
        // Center between the articulated teeth, retaining the native full collision check.
        Vec3 center = mouthCenter.add(forward.scale(.25));
        double x = center.x, y = center.y - captive.getBbHeight() * .45, z = center.z;
        AABB desired = captive.getBoundingBox().move(x-captive.getX(), y-captive.getY(), z-captive.getZ());
        if (!level.noCollision(captive, desired)) return false;
        immobilize(captive, x, y, z);
        return true;
    }

    private static void immobilize(LivingEntity captive, double x, double y, double z) {
        captive.setPos(x, y, z);
        captive.setDeltaMovement(Vec3.ZERO);
        captive.hurtMarked = true;
        captive.fallDistance = 0;
    }

    public static void releaseSerpent(Level level, UUID victimId, Map<UUID,Long> releasedUntil, Supplier<Vec3> forward) {
        if (level instanceof ServerLevel server && server.getEntity(victimId) instanceof LivingEntity captive) {
            releasedUntil.put(victimId, level.getGameTime()+240);
            Vec3 push = forward.get().scale(.9);
            captive.push(push.x, .2, push.z);
            captive.hurtMarked = true;
        }
    }

    public static void releasePike(Level level, UUID victimId, Map<UUID,Long> releasedAt, Supplier<Vec3> forward) {
        if (victimId != null && level instanceof ServerLevel server
            && server.getEntity(victimId) instanceof LivingEntity captive && captive.isAlive()) {
            releasedAt.put(victimId, level.getGameTime()+240);
            Vec3 away = forward.get().scale(1.2);
            captive.push(away.x, .25, away.z);
            captive.hurtMarked = true;
        }
    }

    public static LivingEntity oceanVictim(Level level, UUID grabbed, Predicate<LivingEntity> attackable) {
        if (grabbed == null || !(level instanceof ServerLevel server)) return null;
        Entity entity = server.getEntity(grabbed);
        return entity instanceof LivingEntity living && attackable.test(living) ? living : null;
    }

    public static LivingEntity oceanGrabCandidate(Level level, Vec3 mouth, Predicate<LivingEntity> attackable, BooleanSupplier free) {
        for (LivingEntity captive : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(mouth, mouth).inflate(2.7, 2.5, 2.7), attackable)) {
            if (!captive.isPassenger() && free.getAsBoolean()) return captive;
        }
        return null;
    }

    public static void pinOcean(LivingEntity captive, Vec3 mouth) {
        captive.teleportTo(mouth.x, mouth.y-.7, mouth.z);
        captive.setDeltaMovement(Vec3.ZERO);
    }

    public static void releaseOcean(LivingEntity captive, Supplier<Vec3> forward) {
        if (captive != null) {
            Vec3 push = forward.get().scale(1.4);
            captive.push(push.x, .5, push.z);
        }
    }
}
