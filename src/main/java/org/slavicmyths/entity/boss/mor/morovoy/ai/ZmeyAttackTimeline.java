package org.slavicmyths.entity.boss.mor.morovoy.ai;

import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules;
import static org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules.*;

/** Native action windows with typed callbacks. Breath remains a separately scheduled Goal. */
public final class ZmeyAttackTimeline {
 private ZmeyAttackTimeline(){}
 public interface Host<T> {
  int action();
  void bolt(T target,int element);
  boolean strike(T target,int element,boolean tail);
  void tryGrab(T target);
  void move(T target,boolean dive);
  void wingField(int element);
 }
 public static <T> void execute(Host<T> host,T target,int age){
  switch(host.action()){
   case MOR_BOLT -> {if(hitsAt(MOR_BOLT,age))host.bolt(target,0);}
   case FIRE_BOLT -> {if(hitsAt(FIRE_BOLT,age))host.bolt(target,1);}
   case DOUBLE_BOLT -> {if(age==20)host.bolt(target,0);if(age==30)host.bolt(target,1);}
   case MOR_BREATH,FIRE_BREATH -> {}
   case MOR_TAIL -> {if(hitsAt(MOR_TAIL,age))host.strike(target,0,true);}
   case FIRE_TAIL -> {if(hitsAt(FIRE_TAIL,age))host.strike(target,1,true);}
   case BITE_MOR,BITE_FIRE -> {
    if(hitsAt(BITE_MOR,age)){
     int element=host.action()==BITE_MOR?0:1;
     if(host.strike(target,element,false))host.tryGrab(target);
    }
   }
   case CLAW -> {if(hitsAt(CLAW,age))host.strike(target,1,false);}
   case DIVE -> {if(age>=12&&age<=42)host.move(target,true);if(hitsAt(DIVE,age))host.strike(target,1,false);}
   case WING_STREAK -> {if(age>=12&&age<=70){host.move(target,false);if(hitsAt(WING_STREAK,age))host.wingField((age/10)%2);}}
   default -> {}
  }
 }
}
