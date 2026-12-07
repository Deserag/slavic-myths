package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.poloz.persistence.PolozPersistence;

/** Native CompoundTag entity schema fixtures; does not initialize entities or launch Minecraft. */
public final class PolozPersistenceOffline {
 private static int checks;
 private static void need(boolean value,String what){checks++;if(!value)throw new AssertionError(what);}
 public static void main(String[] args){
  CompoundTag n=new CompoundTag();UUID id=new UUID(1,2);PolozPersistence.writeState(n,id,()->2,()->4,23,48,new int[]{1,2,3,4,5,6},17.5f,()->123L,true);PolozPersistence.writeAim(n,new Vec3(3,0,4),new Vec3(5,6,7));var s=new PolozPersistence.EntityTag(n);need(id.equals(s.focus())&&s.phase(()->3000)==2&&s.phase(()->600)==3,"target and monotonic phase");need(s.action()==4&&s.attackAge()==23&&s.rest()==48&&s.heading()==17.5f&&s.phaseStart()==123&&s.finished(),"scalar round trip");need(s.aim().distanceToSqr(new Vec3(.6,0,.8))<1e-12&&s.mark().equals(new Vec3(5,6,7)),"aim and mark");
  n.putInt("PolozAction",99);n.putInt("PolozAttackAge",-1);n.putInt("PolozRest",2000);need(s.action()==6&&s.attackAge()==0&&s.rest()==1100,"bounds");n.putIntArray("PolozCooldowns",new int[]{-1,2000});int[] cds={9,9,9,9,9,9};PolozPersistence.readCooldowns(n,cds);need(Arrays.equals(cds,new int[]{0,1100,9,9,9,9}),"partial cooldown update");
  ArrayDeque<Vec3> history=new ArrayDeque<>();Set<UUID> minions=new LinkedHashSet<>();Map<UUID,Long> participants=new LinkedHashMap<>();for(int i=0;i<605;i++)history.add(new Vec3(i,2,3));for(int i=0;i<10;i++)minions.add(new UUID(2,i));participants.put(id,77L);PolozPersistence.writeCollections(n,history,minions,participants);n.getCompound("PolozParticipants").putLong("invalid-uuid",99);PolozPersistence.readCollections(n,history,minions,participants);need(history.size()==600&&history.getFirst().x==0&&history.getLast().x==599,"ordered capped history");need(minions.size()==8&&participants.equals(Map.of(id,77L)),"minion cap and invalid participant");var empty=new PolozPersistence.EntityTag(new CompoundTag());need(empty.focus()==null&&empty.phase(()->3000)==1&&empty.action()==0&&empty.aim().equals(Vec3.ZERO)&&!empty.finished(),"missing fields");
  System.out.println("PASS Poloz native CompoundTag scalar and collection schema "+checks+" assertions");
 }
}
