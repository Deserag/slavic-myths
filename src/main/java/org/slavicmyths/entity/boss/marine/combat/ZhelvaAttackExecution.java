package org.slavicmyths.entity.boss.marine.combat;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.boss.marine.rules.ZhelvaRules.*;

/** Native Zhelva attack timeline; callbacks retain entity-owned clocks, world effects and hit journal. */
public final class ZhelvaAttackExecution {
    private ZhelvaAttackExecution() {}

    @FunctionalInterface
    public interface Impact {
        void apply(Vec3 center, double horizontal, double height, float damage, double directionalDot, int direction);
    }

    public static void execute(int state, int ticks, Supplier<Vec3> position, Supplier<Vec3> forward,
            Supplier<Vec3> lockedPoint, BiConsumer<Integer,Integer> warning, Impact impact,
            Runnable waveImpact, BiFunction<Vec3,Integer,Vec3> vortexCenter, BiConsumer<Vec3,Double> swim) {
        if (state == IDLE || state == SWIM) return;
        warning.accept(ticks, state);
        if (state == BITE && ticks == 21)
            impact.apply(position.get().add(forward.get().scale(3.6)).add(0, 1.4, 0), 3.4, 2.9, 16F, -.2, 1);
        if ((state == SWEEP_LEFT || state == SWEEP_RIGHT) && ticks == 25)
            impact.apply(position.get().add(0, 1, 0), 5.4, 2.6, 13F, .0, state == SWEEP_LEFT ? 0 : 2);
        if (state == PRESSURE_RING && ticks == 32) waveImpact.run();
        if (state == WHIRLPOOL && ticks == 36) {
            Vec3 at = position.get();
            for (int i = 0; i < 3; i++)
                impact.apply(vortexCenter.apply(at, i), 2.6, 5.5, 11F, -1, 1);
        }
        if ((state == SILT && ticks == 36) || (state == PRESSURE_LANCE && ticks == 30)) {
            if (lockedPoint.get() != null)
                impact.apply(lockedPoint.get(), state == SILT ? 3.8 : 2.8,
                    state == SILT ? 5.0 : 17, state == SILT ? 12F : 10F, -1, 1);
        }
        if (state == CHARGE) {
            if (ticks >= 19 && ticks <= 38 && lockedPoint.get() != null)
                swim.accept(lockedPoint.get(), .31);
            if (ticks == 39)
                impact.apply(position.get().add(forward.get().scale(2.8)), 4.2, 3.1, 17F, -.1, 1);
        }
        if (state == SHELL_SLAM && ticks == 41)
            impact.apply(position.get().add(0, 1.4, 0), 5.7, 3.6, 19F, -1, 1);
    }
}
