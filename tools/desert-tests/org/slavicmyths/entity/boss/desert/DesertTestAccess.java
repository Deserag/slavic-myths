package org.slavicmyths.entity.boss.desert;

import net.minecraft.world.entity.LivingEntity;

/** Test-only access after entity relocation; no public production setters are added. */
public final class DesertTestAccess {
    private DesertTestAccess() {}

    public static void action(AntQueenEntity entity, int action) {
        entity.action(action);
    }

    public static void action(HalaEntity entity, int action) {
        entity.action(action);
    }

    public static void begin(HalaEntity entity, int action, LivingEntity target) {
        entity.begin(action, target);
    }

    public static void begin(IndrikEntity entity, int action, LivingEntity target) {
        entity.begin(action, target);
    }

    public static void begin(StormIdolEntity entity, int action, LivingEntity target) {
        entity.begin(action, target);
    }

    public static void begin(LamyaEntity entity, int action, LivingEntity target) {
        entity.begin(action, target);
    }
}
