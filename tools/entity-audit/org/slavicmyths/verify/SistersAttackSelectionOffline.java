package org.slavicmyths.verify;

import java.util.*;
import org.slavicmyths.entity.boss.sisters.ai.SistersAttackSelection;
import org.slavicmyths.entity.boss.sisters.rules.SisterAttackRules;
import org.slavicmyths.entity.boss.sisters.rules.GluheyaAttackRules;
import org.slavicmyths.entity.boss.sisters.rules.ViyAttackRules;
import org.slavicmyths.entity.boss.sisters.*;

/** Independent literal baseline and lazy callback trace tests. */
public final class SistersAttackSelectionOffline {
 private static int checks;
 private static void need(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
 public static void main(String[] args){
  int[] viy1={1,2,4,3},viy2={1,2,4,3,8,7,4},neveya1={1,3,2,5,7},neveya2={1,3,4,6,8,2,5};
  for(boolean phase:new boolean[]{false,true})for(int count=0;count<70;count++){
   final int c=count;List<String> trace=new ArrayList<>();int result=SistersAttackSelection.viyClose(()->{trace.add("phase");return phase;},()->{trace.add("counter");return c;});need(result==(phase?viy2[c%7]:viy1[c%4])&&trace.equals(List.of("counter","phase","phase")),"Viy close and trace");
   trace.clear();result=SistersAttackSelection.neveyaClose(()->{trace.add("phase");return phase;},()->{trace.add("counter");return c;});need(result==(phase?neveya2[c%7]:neveya1[c%5])&&trace.equals(List.of("counter","phase","phase")),"Neveya close and trace");
   need(SistersAttackSelection.viyRanged(c)==(c%2==0?7:8)&&SistersAttackSelection.neveyaRanged(c)==(c%2==0?7:5),"ranged alternation");
   for(int choice=0;choice<3;choice++)for(double reach:new double[]{0,12.96,Math.nextUp(12.96),14.44,Math.nextUp(14.44),25,50,Double.NaN}){int expected=phase?(choice==2&&reach<=12.96?2:5):(choice==0&&reach<=14.44?1:choice==1&&reach<=12.96?2:3);need(SistersAttackSelection.lomeya(phase,choice,reach)==expected,"Lomeya reach");}
  }
  int[] t={6,8,7,9,10},g={1,3,2,4,5};for(boolean tryaseya:new boolean[]{false,true})for(boolean ally:new boolean[]{false,true})for(int counter=0;counter<10;counter++)for(int action=0;action<=10;action++)for(double d:new double[]{0,36,Math.nextUp(36.),64,100,Math.nextUp(100.),900,Double.NaN}){
   int expected=(tryaseya?t:g)[counter%5];if(tryaseya&&ally&&action==3)expected=6;if(!tryaseya&&ally&&action==8)expected=1;if(tryaseya){if(expected==10&&!ally)expected=d<64?7:9;else if(expected==7&&d>36)expected=6;}else if((expected==1||expected==2)&&d>36)expected=d<=100?4:5;else if(expected==4&&d>100)expected=5;
   final int c=counter,a=action;int[] calls={0};int actual=SisterAttackRules.choose(()->tryaseya,()->{calls[0]++;return c;},()->ally,()->{if(!ally)throw new AssertionError("absent ally");return a;},d);need(actual==expected&&calls[0]==1,"pair selection");
  }
  int[] viyDur={0,40,54,60,90,42,70,42,65,120};for(int i=0;i<viyDur.length;i++)need(ViyAttackRules.duration(i)==viyDur[i],"Viy duration");
  int[] gluDur={0,35,72,38,36,220,65,46,34,50,245,55};for(int i=0;i<gluDur.length;i++)need(GluheyaAttackRules.length(i)==gluDur[i],"Gluheya duration");
  System.out.println("PASS sisters and Viy attack selection "+checks+" assertions");
 }
}
