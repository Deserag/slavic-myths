package org.slavicmyths.kurgan;

import java.util.*;

/** Stable per-layout selection independent of chunk order. Five-slot coffins are excluded to
 * avoid losing guaranteed jewelry when the original loot table fills them. */
public final class EarlyKurganLoot {
 public static List<Integer> selected(KurganPlan plan){
  List<Integer> candidates=new ArrayList<>();
  for(var r:plan.rooms)for(int index=0;index<KurganLayout.rewards(r);index++){
   boolean coffin=index==0&&(r.archetype==KurganPlan.Archetype.BURIAL||r.archetype==KurganPlan.Archetype.WARRIOR||r.archetype==KurganPlan.Archetype.DEEP);
   if(!coffin)candidates.add(r.id*16+index);
  }
  Collections.shuffle(candidates,new Random(plan.seed^0x7F13A882L));
  int wanted=plan.tier==0?2:3;
  // Current v2 layout always contains at least two small / three higher-tier barrels.
  if(candidates.size()<wanted)throw new IllegalStateException("Kurgan v2 jewelry requires "+wanted+" barrels, found "+candidates.size());
  return List.copyOf(candidates.subList(0,wanted));
 }
 public static String table(KurganPlan plan,KurganPlan.Room room,int index){
  String base=org.slavicmyths.loot.StructureRewards276.kurgan(plan.tier,room.id==plan.finalRoom,index,room.loot);
  return selected(plan).contains(room.id*16+index)?"early_accessories/kurgan"+(plan.tier+1)+"/"+base.replace('/','_')+"_1":base;
 }
 private EarlyKurganLoot(){}
}
