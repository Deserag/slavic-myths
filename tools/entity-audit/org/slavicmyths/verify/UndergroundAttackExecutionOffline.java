package org.slavicmyths.verify;

import java.util.ArrayList;
import java.util.List;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import org.slavicmyths.entity.boss.underground.combat.*;
import org.slavicmyths.entity.boss.underground.rules.UndergroundAttackRules;
import org.slavicmyths.underground.EncounterRules;
import static org.slavicmyths.entity.boss.underground.combat.UndergroundAttackHooks.*;

public final class UndergroundAttackExecutionOffline {
 private static int checks;
 private static void need(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
 private static AssertionError unexpected(){return new AssertionError("Unexpected native callback");}
 public static void main(String[] args){
  List<String> trace=new ArrayList<>();int[] frame={7},duration={7};
  Melee melee=(damage,reach)->{trace.add("melee:"+damage+":"+reach);frame[0]=0;duration[0]=20;};
  Finish finish=(action,cd,recovery)->trace.add("finish:"+action+":"+cd+":"+recovery);
  KladovikCombat k=new KladovikCombat();
  k.execute(null,Action.MELEE,()->frame[0],()->duration[0],t->{throw unexpected();},melee,(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},finish,v->{throw unexpected();});
  need(trace.equals(List.of("melee:6.0:2.5")),"Kladovik observes changed native clock after hit");
  trace.clear();frame[0]=duration[0]=24;
  k.execute(null,Action.MELEE,()->frame[0],()->duration[0],t->{throw unexpected();},melee,(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},finish,v->{throw unexpected();});
  need(trace.equals(List.of("finish:MELEE:8:8")),"Kladovik melee completion");
  trace.clear();k.prepare(null,Action.COIN_WAVE,p->{throw unexpected();},(a,d)->trace.add(a+":"+d),()->{throw unexpected();});need(trace.equals(List.of("COIN_WAVE:25")),"No geometry or RNG on coin selection");
  trace.clear();frame[0]=duration[0]=10;
  new LargePodzemnikCombat().execute(null,Action.MELEE,()->frame[0],()->duration[0],()->{throw unexpected();},v->{throw unexpected();},t->{throw unexpected();},p->{throw unexpected();},melee,(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},(x,y)->{throw unexpected();},finish);
  need(trace.equals(List.of("melee:10.0:3.0")),"Large Podzemnik observes changed native clock after hit");
  trace.clear();frame[0]=duration[0]=28;
  PodzemnikCombat.execute(null,Action.MINER_HEAVY,()->frame[0],()->duration[0],t->{throw unexpected();},p->{throw unexpected();},melee,(x,y)->{throw unexpected();},finish);
  need(trace.equals(List.of("finish:MINER_HEAVY:160:12")),"Miner completion");
  double threshold=Math.cos(Math.toRadians(55));
  for(double dot:new double[]{Double.NaN,-1,0,Math.nextDown(threshold),threshold,Math.nextUp(threshold),1})
   for(double distance:new double[]{Double.NaN,-1,0,Math.nextDown(3.1),3.1,Math.nextUp(3.1),10})
    for(boolean controlled:new boolean[]{false,true}){
     boolean expected=distance<=3.1&&dot>=Math.cos(Math.toRadians(55))&&!controlled;
     need(UndergroundAttackRules.inCone(dot,distance,controlled)==expected,"canonical cone");
     need(EncounterRules.inCone(dot,distance,controlled)==expected,"legacy cone facade");
    }
  need(UndergroundAttackRules.HEAVY_DAMAGE==32&&UndergroundAttackRules.STONE_DAMAGE==5.5f&&EncounterRules.HEAVY_DAMAGE==32&&EncounterRules.STONE_DAMAGE==5.5f,"damage constants");
  System.out.println("PASS underground attack execution callbacks and cone rules "+checks+" assertions");
 }
}
