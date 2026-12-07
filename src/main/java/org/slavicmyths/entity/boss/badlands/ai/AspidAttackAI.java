package org.slavicmyths.entity.boss.badlands.ai;

import java.util.function.*;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack.*;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.*;

 /** Pure attack selection; the native entity owns execution and encounter state. */
public final class AspidAttackAI {
    private AspidAttackAI() {}
    public record Choice(Attack attack, int advance) {}
public static Choice choose(int sequence, long[] ready, int airTicks, int groundTicks, BooleanSupplier airborne, IntSupplier phase, IntSupplier cooling, LongSupplier now, DoubleSupplier heat, DoubleSupplier distance, DoubleSupplier tailDistance){
        Attack[] choices=airborne.getAsBoolean()?new Attack[]{DIVE,WING_PASS,SKY_WHIP,COPPER_DUST,BLADE_RAIN,VORTEX,ULTIMATE,LAND}:
            new Attack[]{BITE,TAIL,BODY_WAVE,SLAM,COILS,COPPER_DUST,TAKEOFF};
        double d=distance.getAsDouble();
        for(int i=0;i<choices.length;i++){Attack a=choices[Math.floorMod(sequence+i,choices.length)];
            if(!a.allowed(phase.getAsInt(),airborne.getAsBoolean(),cooling.getAsInt()>0)||ready[a.ordinal()]>now.getAsLong())continue;
            if(airborne.getAsBoolean()&&a!=LAND&&a!=ULTIMATE&&airTicks+a.duration>maxFlight(phase.getAsInt()))continue;
            if(a==COILS&&phase.getAsInt()==2||a==TAKEOFF&&groundTicks<minGround(phase.getAsInt())||a==ULTIMATE&&heat.getAsDouble()>75||a==LAND&&airTicks<100)continue;
            double range=switch(a){case BITE->7;case TAIL,SLAM,BODY_WAVE->30;case COILS->7;case COPPER_DUST->18;case TAKEOFF,LAND->96;default->48;};
            if(d>range)continue;if(a==COILS&&d<2.8)continue;if(a==TAIL&&tailDistance.getAsDouble()>15)continue;
            return new Choice(a,i+1);
        }
        return new Choice(IDLE,0);
    }
}
