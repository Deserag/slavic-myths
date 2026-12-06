package org.slavicmyths.refactoring;

import java.util.Random;
import org.slavicmyths.entity.boss.shared.DesertPhaseRules;
import org.slavicmyths.desert.HalaRules;
import org.slavicmyths.desert.IndrikRules;
import org.slavicmyths.desert.LamyaRules;
import org.slavicmyths.desert.SandKingRules;

public final class DesertPhaseOffline {
    public static void main(String[] args) {
        float[] boundaries = {Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY,
                -0F, 0F, 1F, Math.nextDown(.35F), .35F, Math.nextUp(.35F),
                Math.nextDown(.70F), .70F, Math.nextUp(.70F)};
        for (float value : boundaries) verify(value);
        Random random = new Random(0x5EED);
        for (int i = 0; i < 100000; i++) verify(Float.intBitsToFloat(random.nextInt()));
        System.out.println("PASS desert phase: 100012 input ratios, five rules per ratio");
    }

    private static void verify(float value) {
        int legacy = value > .7F ? 1 : value > .35F ? 2 : 3;
        if (DesertPhaseRules.phase(value) != legacy || HalaRules.phase(value) != legacy
                || IndrikRules.phase(value) != legacy || LamyaRules.phase(value) != legacy) {
            throw new AssertionError("strict phase mismatch: " + value);
        }
        int sandKing = value <= .35F ? 3 : value <= .70F ? 2 : 1;
        if (SandKingRules.phase(value) != sandKing) {
            throw new AssertionError("Sand King phase mismatch: " + value);
        }
    }
}
