package org.slavicmyths.entity.boss.badlands.ai;

import java.util.function.*;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.*;

 /** Pure attack selection; the native entity owns execution and encounter state. */
public final class GriffonBossAttackAI {
    private GriffonBossAttackAI() {}

    public static BadlandsAttackChoice choose(int sequence, IntSupplier phase, int groundWindow, boolean callUsed, double d, IntPredicate available, DoubleSupplier height, BooleanSupplier sight) {
        int[] options=phase.getAsInt()==1?new int[]{PECK,WING,CALL,GRAB,DIVE}:new int[]{PECK,WING,DUST,CHARGE};
        for(int i=0;i<options.length;i++){
            int a=options[Math.floorMod(sequence+i,options.length)];
            if(!available.test(a)||a==CALL&&callUsed||groundWindow>0&&(a==DIVE||a==GRAB))continue;
            boolean close=a==PECK?d<=4.2:a==WING?d<=6:a==GRAB?d<=14:a==DUST?d<=8:a==CHARGE?d<=18:a==DIVE?d<=30:d<=26;
            if(close&&height.getAsDouble()<12&&sight.getAsBoolean()){return new BadlandsAttackChoice(a,i+1);}
        }
        return new BadlandsAttackChoice(REST,0);
    }
}
