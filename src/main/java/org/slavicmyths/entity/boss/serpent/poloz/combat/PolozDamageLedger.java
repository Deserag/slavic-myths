package org.slavicmyths.entity.boss.serpent.poloz.combat;

import java.util.*;
import java.util.function.*;

/** Transient hit deduplication and ordinary-mob damage window. No persisted state. */
public final class PolozDamageLedger {
 private final Map<UUID,Long> hitTimes=new HashMap<>();
 private final Set<UUID> projectiles=new HashSet<>();
 private long ordinaryWindow;private float ordinaryDamage;
 public boolean accept(UUID key,long now,boolean projectile,Supplier<UUID> direct){if(key==null||now-hitTimes.getOrDefault(key,-100L)<6||projectile&&projectiles.contains(direct.get()))return false;
  hitTimes.put(key,now);if(projectile)projectiles.add(direct.get());return true;}
 public float capOrdinary(long now,float amount){if(now-ordinaryWindow>=20){ordinaryWindow=now;ordinaryDamage=0;}amount=Math.min(amount,Math.min(4,Math.max(0,12-ordinaryDamage)));return amount;}
 public void recordOrdinary(float amount){ordinaryDamage+=amount;}
 public void prune(LongSupplier time){hitTimes.entrySet().removeIf(e->time.getAsLong()-e.getValue()>100);if(projectiles.size()>512)projectiles.clear();}
}
