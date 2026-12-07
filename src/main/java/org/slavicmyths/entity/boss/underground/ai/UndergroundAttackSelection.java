package org.slavicmyths.entity.boss.underground.ai;

import java.util.function.*;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;

/** Distinct original attack priorities; expensive checks stay lazy and ordered. */
public final class UndergroundAttackSelection {
 private UndergroundAttackSelection(){}
 public static void podzemnik(double d,IntSupplier variant,Predicate<Action> ready,BooleanSupplier safe,BiConsumer<Action,Integer> begin){if(variant.getAsInt()==1&&d<2.8&&ready.test(Action.MINER_HEAVY))begin.accept(Action.MINER_HEAVY,34);else if(d<2.4&&ready.test(Action.MELEE))begin.accept(Action.MELEE,variant.getAsInt()==1?28:25);else if(variant.getAsInt()==0&&d>=3&&d<=5&&ready.test(Action.LUNGE)&&safe.getAsBoolean())begin.accept(Action.LUNGE,22);}
 public static Action kladovik(double d,Predicate<Action> ready){if(d<4&&ready.test(Action.COIN_WAVE))return Action.COIN_WAVE;else if(d>=2&&d<=9&&ready.test(Action.SPIKES))return Action.SPIKES;else if(d>=3&&d<=12&&ready.test(Action.BURROW))return Action.BURROW;else if(d>=5&&d<=16&&ready.test(Action.THROW))return Action.THROW;else if(d<2.5&&ready.test(Action.MELEE))return Action.MELEE;return Action.IDLE;}
 public static Action large(double d,Predicate<Action> ready,BooleanSupplier clearCharge,BooleanSupplier knocked){if(d>=5&&d<=12&&ready.test(Action.CHARGE)&&clearCharge.getAsBoolean())return Action.CHARGE;else if(d>=2&&d<=9&&ready.test(Action.TREMOR))return Action.TREMOR;else if(d<3.1&&ready.test(Action.HEAVY)&&!knocked.getAsBoolean())return Action.HEAVY;else if(d<3&&ready.test(Action.MELEE))return Action.MELEE;return Action.IDLE;}
}
