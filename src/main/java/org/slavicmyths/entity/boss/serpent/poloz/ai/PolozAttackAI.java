package org.slavicmyths.entity.boss.serpent.poloz.ai;

import java.util.function.*;

/** Stateless attack selection; suppliers preserve the original lazy reads and RNG order. */
public final class PolozAttackAI {
 private PolozAttackAI(){}
 public static int choose(IntSupplier phase, IntUnaryOperator random, int[] cooldowns, DoubleSupplier headDistance, DoubleSupplier tailDistance, BooleanSupplier ringSpace, DoubleSupplier targetDistance, IntSupplier minions){int pool=phase.getAsInt()==1?4:6,start=random.applyAsInt(pool);for(int k=0;k<pool;k++){int skill=1+(start+k)%pool;if(cooldowns[skill-1]>0)continue;if(skill==1&&headDistance.getAsDouble()>36)continue;if(skill==4&&tailDistance.getAsDouble()>81)continue;if(skill==5&&(!ringSpace.getAsBoolean()||targetDistance.getAsDouble()>20))continue;if(skill==6&&minions.getAsInt()+(phase.getAsInt()==3?6:4)>8)continue;return skill;}return 0;}
 public static int windup(int skill){return switch(skill){case 1->30;case 2,3,5->40;default->24;};}
}
