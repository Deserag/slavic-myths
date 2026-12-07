package org.slavicmyths.entity.boss.savanna.rules;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.slavicmyths.entity.boss.savanna.Polkan;

/** Canonical native phase and cooldown policies. Health thresholds intentionally differ by species. */
public final class SavannaBossRules {
    private SavannaBossRules(){}
    private static final int[] COOLDOWN={0,60,140,180,500,160,240,80,200,320,400,480,440,0};
    private static final int[] DURATION={0,26,40,34,72,30,30,30,38,44,48,36,90,54};
    public static int divPhase(float hp){return hp<=560?3:hp<=1120?2:1;}
    public static int divDuration(int a){return a>=0&&a<DURATION.length?DURATION[a]:1;}
    public static int divCooldown(int a,int phase){return phase==3?(int)(COOLDOWN[a]*.75):COOLDOWN[a];}
    public static int polkanPhase(Supplier<Float> health,Supplier<Float> maxHealth,IntSupplier losses){
        return health.get()<=maxHealth.get()*.35F||losses.getAsInt()>=6?3:health.get()<=maxHealth.get()*.7F?2:1;
    }
    public static int polkanCooldown(int a,int cooldown,IntSupplier phase){
        return a==Polkan.THROW?cooldown:phase.getAsInt()==3?(int)(cooldown*.75):cooldown;
    }
}
