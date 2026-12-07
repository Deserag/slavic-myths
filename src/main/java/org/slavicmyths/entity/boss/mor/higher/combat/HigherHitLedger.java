package org.slavicmyths.entity.boss.mor.higher.combat;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import org.slavicmyths.entity.boss.mor.higher.rules.HigherPresenceRules;

/** Accepted-hit cooldown, shared by Likho aura and zones, with original weak-key lifetime. */
public final class HigherHitLedger<T> {
 private final Map<T,Long> nextHit=new WeakHashMap<>();
 public boolean tryHit(T target,long now,int cooldown,BooleanSupplier hit){
  if(!HigherPresenceRules.mayHit(now,nextHit.getOrDefault(target,Long.MIN_VALUE)))return false;
  boolean accepted=hit.getAsBoolean();
  if(accepted)nextHit.put(target,now+Math.max(HigherPresenceRules.SAMPLE_TICKS*2,cooldown));
  return accepted;
 }
}
