package org.slavicmyths.entity.boss.badlands.ai;

import java.util.ArrayList;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.LongSupplier;
import java.util.function.ToIntFunction;

/** Copper trial selection policy. The native Skill enum remains the sole ordinal owner. */
public final class CopperMistressAttackAI {
    private CopperMistressAttackAI() {}

    public static <S extends Enum<S>> S choose(S[] skills,S idle,S yield,S link,S pick,S repel,S golems,
            ToIntFunction<S> minimumPhase,IntSupplier phase,long[] ready,LongSupplier time,
            IntSupplier targetCount,DoubleSupplier distance,IntSupplier summons,IntUnaryOperator roll) {
        var options=new ArrayList<S>();
        int count=targetCount.getAsInt();
        for(S s:skills){
            if(s==idle||s==yield||minimumPhase.applyAsInt(s)>phase.getAsInt()||ready[s.ordinal()]>time.getAsLong())continue;
            if(s==link&&count<2||s==pick&&distance.getAsDouble()>9*9||s==repel&&distance.getAsDouble()>6*6)continue;
            if(s==golems&&summons.getAsInt()>=4)continue;
            options.add(s);
        }
        return options.isEmpty()?null:options.get(roll.applyAsInt(options.size()));
    }

    public static <S extends Enum<S>> boolean canQueue(S next,S pick,S golems,long[] ready,
            LongSupplier time,DoubleSupplier distance,IntSupplier summons) {
        return next!=null&&ready[next.ordinal()]<=time.getAsLong()&&(next!=pick||distance.getAsDouble()<=81)&&(next!=golems||summons.getAsInt()<4);
    }
}
