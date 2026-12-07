package org.slavicmyths.entity.boss.sisters.rules;

import java.util.function.*;
import static org.slavicmyths.entity.boss.sisters.SisterBoss.*;

/** Paired selection and frame rules; lazy callbacks preserve reads and counter order. */
public final class SisterAttackRules {
    private SisterAttackRules(){}
    public static int choose(BooleanSupplier tryaseya,IntSupplier counter,BooleanSupplier hasAlly,IntSupplier allyAction,double d){
        int next = tryaseya.getAsBoolean()?new int[]{FEVER,SPIRITS,FLASH,ZONE,EVADE}[counter.getAsInt()%5]:new int[]{HEAVY,WALL,SLAM,PULL,SPIKES}[counter.getAsInt()%5];
        if (tryaseya.getAsBoolean() && hasAlly.getAsBoolean() && allyAction.getAsInt()==WALL) next=FEVER;
        if (!tryaseya.getAsBoolean() && hasAlly.getAsBoolean() && allyAction.getAsInt()==SPIRITS) next=HEAVY;
        if(tryaseya.getAsBoolean()){if(next==EVADE&&!hasAlly.getAsBoolean())next=d<64?FLASH:ZONE;else if(next==FLASH&&d>36)next=FEVER;}
        else if((next==HEAVY||next==SLAM)&&d>36)next=d<=100?PULL:SPIKES;else if(next==PULL&&d>100)next=SPIKES;
        return next;
    }
    public static int impactFrame(IntSupplier action){return action.getAsInt()==WALL?30:action.getAsInt()==SPIRITS?27:action.getAsInt()==SLAM?32:action.getAsInt()==EVADE?20:26;}
    public static int length(int next){return next==WALL||next==SPIRITS?54:next==SLAM?46:next==EVADE?34:42;}
}
