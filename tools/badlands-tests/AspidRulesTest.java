package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.geometry.AspidCombatPose;

import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.*;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.Attack.*;

/** Standalone Java 21 contract checks; no Minecraft dependencies. */
public final class AspidRulesTest {
    private static void check(boolean yes,String message){if(!yes)throw new AssertionError(message);}
    public static void main(String[] args){
        check(maximum(0)==2200&&maximum(1)==2200&&maximum(2)==2400&&maximum(3)==2600&&maximum(6)==3200&&maximum(20)==3200,"party HP");
        check(phase(1541,2200,1)==1&&phase(1540,2200,1)==2&&phase(660,2200,2)==3,"solo phase thresholds");
        check(phase(1400,2000,1)==2&&phase(600,2000,2)==3&&phase(1600,2000,3)==3,"group thresholds and no rollback");
        check(armor(1,false)==20&&armor(3,false)==14&&armor(3,true)==8,"armor");
        check(!ULTIMATE.allowed(2,true,false)&&ULTIMATE.allowed(3,true,false),"ultimate phase");
        check(!TAKEOFF.allowed(3,false,true)&&BITE.allowed(3,false,true)&&TAIL.allowed(3,false,true),"overheat controls");
        check(heat(90,20)==100&&heat(2,-4)==0,"heat bounds");
        check(remainingDamage(20,40,48)==8&&remainingDamage(5,48,48)==0,"damage cap");
        check(damageMultiplier(3,BITE)==1.2F&&damageMultiplier(3,ULTIMATE)==1,"phase damage");
        check(maxFlight(2)==500&&minGround(1)==360&&OVERHEAT_TICKS==240,"flight windows");
        for(var a:Attack.values())if(a.ground||a.air)check(a.duration>0&&a.cooldown>0&&a.cap>=a.damage,"attack contract "+a);
        for(boolean air:new boolean[]{false,true})for(var action:Attack.values())for(int age:new int[]{0,16,32,55,80,110,150}){
            var p=AspidCombatPose.line(air,action,age,1);
            check(p.length==65,"V2 links");
            for(int i=1;i<p.length;i++)check(Math.abs(p[i].sub(p[i-1]).length()-AspidCombatPose.LINK)<1e-8,"constant segment length "+action);
            check(Double.isFinite(AspidCombatPose.tail(p).length()),"finite tail");
            var l=AspidCombatPose.wing(p,1,7,1,.9,air,action,age);
            var r=AspidCombatPose.wing(p,-1,7,1,.9,air,action,age);
            check(l.sub(r).length()>4,"two separated wings "+action);
        }
        System.out.println("Aspid rules and V2 sockets passed");
    }
}
