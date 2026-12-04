package org.slavicmyths.kurgan;
import java.util.*;
/** Stable per-layout selection, independent of chunk order. Final room is always selected. */
final class EarlyKurganLoot {
 static String table(KurganPlan plan,KurganPlan.Room room,int index){
  String base=org.slavicmyths.loot.StructureRewards276.kurgan(plan.tier,room.id==plan.finalRoom,index,room.loot);
  int wanted=plan.tier==0?2:3;
  List<Integer> others=new ArrayList<>();
  for(var r:plan.rooms)for(int i=0;i<KurganLayout.rewards(r);i++)if(r.id!=plan.finalRoom||i!=0)others.add(r.id*16+i);
  Collections.shuffle(others,new Random(plan.seed^0x7F13A882L));
  int count=room.id==plan.finalRoom&&index==0?Math.max(1,wanted-others.size()):others.subList(0,Math.min(wanted-1,others.size())).contains(room.id*16+index)?1:0;
  return count==0?base:"early_accessories/kurgan"+(plan.tier+1)+"/"+base.replace('/','_')+"_"+count;
 }
 private EarlyKurganLoot(){}
}
