package org.slavicmyths.verify;

import java.util.*;
import java.util.function.*;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import static org.slavicmyths.entity.boss.underground.EncounterMob.Action.*;
import org.slavicmyths.entity.boss.underground.ai.UndergroundAttackSelection;

public final class UndergroundAttackSelectionOffline {
 private static int assertions;
 private static void check(boolean value){assertions++;if(!value)throw new AssertionError("Underground selector "+assertions);}
 private static final class Trace {
  final Set<Action> available;final List<String> calls=new ArrayList<>();final int variant;final boolean safe,knocked;Action chosen=IDLE;int duration;
  Trace(Set<Action> a,int v,boolean s,boolean k){available=a;variant=v;safe=s;knocked=k;}
  boolean ready(Action a){calls.add("ready:"+a);return available.contains(a);}
  int variant(){calls.add("variant");return variant;}
  boolean safe(){calls.add("safe");return safe;}
  boolean knocked(){calls.add("knocked");return knocked;}
  void begin(Action a,int t){calls.add("begin:"+a+":"+t);chosen=a;duration=t;}
 }
 private static void pod(double d,Trace t){if(t.variant()==1&&d<2.8&&t.ready(MINER_HEAVY))t.begin(MINER_HEAVY,34);else if(d<2.4&&t.ready(MELEE))t.begin(MELEE,t.variant()==1?28:25);else if(t.variant()==0&&d>=3&&d<=5&&t.ready(LUNGE)&&t.safe())t.begin(LUNGE,22);}
 private static Action klad(double d,Trace t){if(d<4&&t.ready(COIN_WAVE))return COIN_WAVE;else if(d>=2&&d<=9&&t.ready(SPIKES))return SPIKES;else if(d>=3&&d<=12&&t.ready(BURROW))return BURROW;else if(d>=5&&d<=16&&t.ready(THROW))return THROW;else if(d<2.5&&t.ready(MELEE))return MELEE;return IDLE;}
 private static Action large(double d,Trace t){if(d>=5&&d<=12&&t.ready(CHARGE)&&t.safe())return CHARGE;else if(d>=2&&d<=9&&t.ready(TREMOR))return TREMOR;else if(d<3.1&&t.ready(HEAVY)&&!t.knocked())return HEAVY;else if(d<3&&t.ready(MELEE))return MELEE;return IDLE;}
 public static void main(String[] args){
  var actions=List.of(MINER_HEAVY,MELEE,LUNGE,COIN_WAVE,SPIKES,BURROW,THROW,CHARGE,TREMOR,HEAVY);
  var distances=new ArrayList<Double>(List.of(0d,Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY));for(double d:new double[]{2,2.4,2.5,2.8,3,3.1,4,5,9,12,16}){distances.add(Math.nextDown(d));distances.add(d);distances.add(Math.nextUp(d));}
  for(int mask=0;mask<(1<<actions.size());mask++){var set=EnumSet.noneOf(Action.class);for(int i=0;i<actions.size();i++)if((mask&(1<<i))!=0)set.add(actions.get(i));for(double d:distances)for(int variant=0;variant<2;variant++)for(boolean safe:new boolean[]{false,true})for(boolean knocked:new boolean[]{false,true}){
    var a=new Trace(set,variant,safe,knocked);var b=new Trace(set,variant,safe,knocked);pod(d,a);UndergroundAttackSelection.podzemnik(d,b::variant,b::ready,b::safe,b::begin);check(a.chosen==b.chosen&&a.duration==b.duration&&a.calls.equals(b.calls));
    a.calls.clear();b.calls.clear();check(klad(d,a)==UndergroundAttackSelection.kladovik(d,b::ready)&&a.calls.equals(b.calls));
    a.calls.clear();b.calls.clear();check(large(d,a)==UndergroundAttackSelection.large(d,b::ready,b::safe,b::knocked)&&a.calls.equals(b.calls));
  }}System.out.println("PASS underground attack selection "+assertions+" decisions and callback traces");
 }
}
