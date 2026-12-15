package org.slavicmyths.qa;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.registry.ModEffects;

@GameTestHolder("slavicmyths_temporary_qa")
@PrefixGameTestTemplate(false)
public final class EffectLoadGameTest {
    private static final int[] LEVELS = {0, 16, 64, 128};
    private static final int WARMUP = 30, SAMPLES = 40, STAGE = WARMUP + SAMPLES + 1;

    @GameTest(template = "empty", timeoutTicks = 340)
    public static void boundedEffects(GameTestHelper t) {
        List<Cow> actors = new ArrayList<>();
        double[] stats = new double[2];
        long[] started = new long[1];
        int[] samples = {0};
        t.onEachTick(() -> {
            int tick = (int)t.getTick();
            if (tick < 1 || tick > LEVELS.length * STAGE) return;
            int stage = (tick - 1) / STAGE;
            int offset = (tick - 1) % STAGE;
            try {
                if (offset == 0) {
                    actors.forEach(Cow::discard);
                    actors.clear();
                    stats[0] = stats[1] = 0;
                    samples[0] = 0;
                    for (int i = 0; i < LEVELS[stage]; i++) {
                        Cow cow = EntityType.COW.create(t.getLevel());
                        if (cow == null) throw new IllegalStateException("Cow creation failed");
                        cow.setNoAi(true);
                        cow.setNoGravity(true);
                        cow.setPersistenceRequired();
                        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
                        cow.setHealth(500);
                        cow.moveTo(t.absoluteVec(new Vec3(2 + (i % 16) * 1.5, 65, 2 + (i / 16) * 1.5)));
                        if (!t.getLevel().addFreshEntity(cow)) throw new IllegalStateException("Spawn rejected");
                        actors.add(cow);
                        cow.addEffect(new MobEffectInstance(ModEffects.CURSE, 200));
                        cow.addEffect(new MobEffectInstance(ModEffects.CUT, 200));
                        cow.addEffect(new MobEffectInstance(ModEffects.AUKA_FROST, 200));
                        t.assertTrue(cow.hasEffect(ModEffects.CURSE) && cow.hasEffect(ModEffects.CUT)
                                && cow.hasEffect(ModEffects.AUKA_FROST), "Effect application failed");
                    }
                }
                if (offset == WARMUP) started[0] = System.nanoTime();
                if (offset >= WARMUP && offset < WARMUP + SAMPLES) {
                    for (Cow cow : actors) {
                        t.assertTrue(cow.isAlive() && cow.hasEffect(ModEffects.CURSE)
                                && cow.hasEffect(ModEffects.CUT) && cow.hasEffect(ModEffects.AUKA_FROST),
                                "Actor lost or effect disappeared during sample");
                    }
                    double ms = t.getLevel().getServer().getAverageTickTimeNanos() / 1e6;
                    stats[0] += ms;
                    stats[1] = Math.max(stats[1], ms);
                    samples[0]++;
                }
                if (offset == STAGE - 1) {
                    t.assertTrue(samples[0] == SAMPLES, "Incomplete sample count");
                    System.out.printf(Locale.ROOT,
                            "QA_EFFECT_LOAD count=%d samples=%d mean_mspt=%.3f max_sample_mspt=%.3f elapsed_ms=%.3f%n",
                            actors.size(), samples[0], stats[0] / samples[0], stats[1],
                            (System.nanoTime() - started[0]) / 1e6);
                    if (stage == LEVELS.length - 1) {
                        actors.forEach(Cow::discard);
                        actors.clear();
                        t.succeed();
                    }
                }
            } catch (RuntimeException | AssertionError error) {
                actors.forEach(Cow::discard);
                actors.clear();
                throw error;
            }
        });
    }
}
