package org.slavicmyths.entity.boss;

import java.util.Objects;
import org.slavicmyths.entity.ai.AttackTimeline;

public final class EntityArchitectureOffline {
    private static int assertions;
    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
        assertions++;
    }

    public static void main(String[] args) {
        double[] values = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -10, -0.0, 0, .1, .49, .5, .99, 1, 1500.2, 1e30};
        for (double current : values) for (double maximum : values) {
            // Preserve the original invalid-bound behavior, including the signed-zero corner case.
            if (Double.doubleToRawLongBits(maximum) == Double.doubleToRawLongBits(-0.0)) {
                boolean rejected = false;
                try { BossHealthDisplay.direct(current, maximum); }
                catch (IllegalArgumentException expected) { rejected = true; }
                equal(true, rejected);
                continue;
            }
            double m = maximum, c = current;
            if (!Double.isFinite(m) || m < 0) m = 0;
            if (!Double.isFinite(c)) c = 0;
            equal("  " + (long)Math.ceil(Math.clamp(c,0,m)) + " / " + Math.round(m) + " HP",
                    BossHealthDisplay.direct(current, maximum));
            float progress = (float)current;
            long oldCurrent = Math.max(0, Math.round(progress * maximum));
            equal("  " + oldCurrent + " / " + Math.round(maximum) + " HP",
                    BossHealthDisplay.progress(progress, maximum));
        }
        for (int telegraph = 1; telegraph <= 12; telegraph++)
            for (int active = 1; active <= 4; active++)
                for (int recovery = 1; recovery <= 5; recovery++)
                    for (int cooldown = 1; cooldown <= 5; cooldown++) {
                        var clock = new AttackTimeline();
                        equal(true, clock.start(telegraph, active, recovery, cooldown));
                        equal(false, clock.start(1,1,1,1));
                        int duration = telegraph + active + recovery + cooldown;
                        for (int tick = 1; tick <= duration; tick++) {
                            equal(tick == telegraph, clock.tick());
                            equal(tick == duration, clock.ready());
                        }
                        equal(AttackTimeline.Phase.IDLE, clock.phase());
                        equal(0, clock.elapsed());
                        clock.start(telegraph,active,recovery,cooldown);
                        clock.cancel();
                        equal(true,clock.ready());
                        equal(false,clock.tick());
                    }
        System.out.println("PASS entity architecture: " + assertions + " assertions");
    }
}
