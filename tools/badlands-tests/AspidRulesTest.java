package org.slavicmyths.badlands;

import static org.slavicmyths.badlands.AspidRules.*;
import static org.slavicmyths.badlands.AspidRules.Attack.*;

/** Standalone Java 21 contract checks; no Minecraft dependencies. */
public final class AspidRulesTest {
    private static void check(boolean yes,String message){if(!yes)throw new AssertionError(message);}
    public static void main(String[] args){
        check(maximum(0)==1400&&maximum(1)==1400&&maximum(2)==1700&&maximum(3)==2000&&maximum(6)==2900&&maximum(20)==2900,"party HP");
        check(phase(981,1400,1)==1&&phase(980,1400,1)==2&&phase(420,1400,2)==3,"solo phase thresholds");
        check(phase(1400,2000,1)==2&&phase(600,2000,2)==3&&phase(1600,2000,3)==3,"group thresholds and no rollback");
        check(armor(1,false)==20&&armor(3,false)==14&&armor(3,true)==8,"armor");
        check(!ULTIMATE.allowed(2,true,false)&&ULTIMATE.allowed(3,true,false),"ultimate phase");
        check(!TAKEOFF.allowed(3,false,true)&&BITE.allowed(3,false,true)&&TAIL.allowed(3,false,true),"overheat controls");
        check(heat(90,20)==100&&heat(2,-4)==0,"heat bounds");
        check(remainingDamage(20,40,48)==8&&remainingDamage(5,48,48)==0,"damage cap");
        check(damageMultiplier(3,BITE)==1.2F&&damageMultiplier(3,ULTIMATE)==1,"phase damage");
        check(maxFlight(2)==500&&minGround(1)==360&&OVERHEAT_TICKS==240,"flight windows");
        for(var a:Attack.values())if(a.ground||a.air)check(a.duration>0&&a.cooldown>0&&a.cap>=a.damage,"attack contract "+a);
        System.out.println("Aspid rules passed");
    }
}
