package org.slavicmyths.entity.boss.nether.cinder.rules;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.blackcinder.CinderContent.Kind;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob.Action;

/** Authoritative Cinder windup, duration and selection. Sequence advancement remains native. */
public final class CinderActionRules {
 private CinderActionRules(){}
 public static int windup(Action a){return switch(a){case RING,SPIKES,VORTEX->36;case PHASE->40;case BITE->22;case CLAW,COAL->26;case SHIFT,SMOKE->16;case PULSE->24;default->0;};}
 public static int duration(Action a){return windup(a)+switch(a){case RING->34;case VORTEX->70;case BITE->15;default->18;};}
 public static Action select(Kind kind,double d,LivingEntity target,DoubleSupplier floorY,BooleanSupplier second,IntSupplier sequence){
  return switch(kind){
   case COAL_CRAWLER->d<100?Action.BITE:null;
   case ASH_SPIRIT->sequence.getAsInt()%2==0?Action.SMOKE:Action.PULSE;
   case PEKELNIK->d<12?Action.CLAW:Action.COAL;
   case ZHARENITSA->{
    if(d>15*15||target.getY()>floorY.getAsDouble()+3)yield Action.COAL;
    Action[] cycle=second.getAsBoolean()?new Action[]{Action.RING,Action.SPIKES,Action.COAL,Action.VORTEX,Action.SHIFT}:new Action[]{Action.RING,Action.SPIKES,Action.COAL,Action.SHIFT};
    Action chosen=cycle[Math.floorMod(sequence.getAsInt(),cycle.length)];
    if(chosen==Action.VORTEX&&d>8*8)chosen=Action.COAL;
    if(chosen==Action.SHIFT&&d>6*6)chosen=Action.SPIKES;
    yield chosen;
   }
   default->null;
  };
 }
}
