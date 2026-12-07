package org.slavicmyths.refactoring;

import java.util.function.BooleanSupplier;
import org.slavicmyths.entity.boss.mor.higher.HigherRules;
import org.slavicmyths.entity.boss.mor.higher.MorPresenceRules;
import org.slavicmyths.entity.boss.mor.higher.ai.HigherAttackSelection;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherPresenceRules;

public final class HigherMorRulesOffline {
    private static int checks;
    private static void equal(Object expected, Object actual) {
        checks++;
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }
    private static BooleanSupplier probe(StringBuilder trace, int mask, int index) {
        return () -> { trace.append(index); return (mask & (1 << index)) != 0; };
    }
    public static void main(String[] args) {
        for (int kind = 0; kind <= 8; kind++) for (int mask = 0; mask < 16; mask++) {
            var trace = new StringBuilder();
            final int kindValue = kind;
            int expected = (mask & 1) != 0 ? 11 : (mask & 2) != 0 ? 12 :
                    (mask & 4) != 0 ? 11 : (mask & 8) != 0 ? kind == 5 ? 10 : 13 : 0;
            String expectedTrace = (mask & 1) != 0 ? "0" : (mask & 2) != 0 ? "01" :
                    (mask & 4) != 0 ? "012" : (mask & 8) != 0 ? "0123k" : "0123";
            int actual = HigherAttackSelection.choose(probe(trace,mask,0),probe(trace,mask,1),
                    probe(trace,mask,2),probe(trace,mask,3),()->{trace.append('k');return kindValue;});
            equal(expected, actual);
            equal(expectedTrace, trace.toString());
        }
        for (int kind = 0; kind < 10; kind++) for (boolean phase : new boolean[]{false,true}) {
            equal(kind==6&&phase?30:60,HigherRules.groundPeriod(kind,phase));
        }
        for (float hp : new float[]{-1,0,49.999f,50,50.001f,100,Float.NaN,Float.POSITIVE_INFINITY})
            for (float max : new float[]{-1,0,100,Float.NaN,Float.POSITIVE_INFINITY}) {
                equal(max>0&&hp<=max*.5F,HigherRules.phase2(hp,max));
            }
        for (boolean cloud : new boolean[]{false,true}) {
            equal(cloud?120:180,HigherRules.life(cloud));
            for (int i=-2;i<200;i++) equal(cloud||i>=60,HigherRules.harms(cloud,i));
        }
        for (int i=-2;i<80;i++) equal(i==24||i==29||i==34,HigherRules.ember(i));
        for (int dx=-12;dx<=12;dx++) for(int dy=-5;dy<=5;dy++) for(int dz=-12;dz<=12;dz++)
            equal(dx*dx/4.0+dz*dz/4.0<=25&&Math.abs(dy/2.0)<=1.5,
                    MorPresenceRules.near(dx/2.0,dy/2.0,dz/2.0));
        for (long now=-20;now<=60;now++) for(long previous=-20;previous<=60;previous++) {
            equal(now-previous>=20,MorPresenceRules.ready(now,previous));
            equal(now-previous<=20,MorPresenceRules.retainInAir(now,previous));
            equal(now>=previous,MorPresenceRules.mayHit(now,previous));
        }
        equal(12,HigherRules.MAX_ZONES);
        equal(12,HigherCombatRules.MAX_ZONES);
        equal(10,MorPresenceRules.SAMPLE_TICKS);equal(20,MorPresenceRules.DWELL_TICKS);
        equal(40,MorPresenceRules.PERIOD_TICKS);equal(20,MorPresenceRules.AIR_GRACE_TICKS);
        equal(5.0,HigherPresenceRules.RADIUS);equal(1.5,HigherPresenceRules.HEIGHT);
        System.out.println("PASS "+checks+" higher Mor rule and lazy priority assertions");
    }
}
