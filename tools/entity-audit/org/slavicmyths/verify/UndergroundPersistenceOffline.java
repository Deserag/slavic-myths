package org.slavicmyths.verify;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import org.slavicmyths.entity.boss.underground.persistence.UndergroundPersistence;

public final class UndergroundPersistenceOffline {
 private static int assertions;
 private static void check(boolean value){assertions++;if(!value)throw new AssertionError("Underground NBT assertion "+assertions);}
 public static void main(String[] args){
  var home=new BlockPos(-17,42,19);var source=new EnumMap<Action,Integer>(Action.class);source.put(Action.THROW,321);source.put(Action.MELEE,-5);
  var tag=new CompoundTag();var trace=new ArrayList<String>();
  UndergroundPersistence.write(tag,home,"room:1",()->{trace.add("rage");return true;},source,()->{trace.add("action");return Action.IDLE;});
  check(trace.equals(List.of("rage","action")));check(tag.getLong("EncounterHome")==home.asLong());check(tag.getString("EncounterKey").equals("room:1"));check(tag.getBoolean("EncounterRage"));check(tag.getString("EncounterAction").equals("IDLE"));
  var read=new EnumMap<Action,Integer>(Action.class);trace.clear();
  UndergroundPersistence.read(tag,(p,k)->{check(p.equals(home)&&k.equals("room:1"));trace.add("bind");},r->{check(r);trace.add("rage");},read);
  check(trace.equals(List.of("bind","rage")));check(read.size()==Action.values().length);check(read.get(Action.THROW)==321&&read.get(Action.MELEE)==0&&read.get(Action.CHARGE)==0);
  tag.putString("EncounterAction","BURROW");UndergroundPersistence.read(tag,(p,k)->{},r->{},read);check(read.get(Action.THROW)==321&&read.get(Action.MELEE)==200&&read.get(Action.CHARGE)==200);
  UndergroundPersistence.read(new CompoundTag(),(p,k)->{throw new AssertionError("Unexpected home bind");},r->check(!r),read);check(read.values().stream().allMatch(v->v==200));
  var noHome=new CompoundTag();UndergroundPersistence.write(noHome,null,"",()->false,new EnumMap<Action,Integer>(Action.class),()->Action.IDLE);check(!noHome.contains("EncounterHome"));check(noHome.getCompound("EncounterCooldowns").isEmpty());
  var v=new CompoundTag();check(Float.isNaN(UndergroundPersistence.savedHealth(v)));check(UndergroundPersistence.readVariant(v)==0);
  UndergroundPersistence.writeVariant(v,1);v.putFloat("Health",17.25f);check(UndergroundPersistence.readVariant(v)==1);check(UndergroundPersistence.savedHealth(v)==17.25f);
  UUID owner=new UUID(1,2),previous=new UUID(3,4);check(UndergroundPersistence.readSpikeOwner(v,previous).equals(previous));UndergroundPersistence.writeSpikeOwner(v,owner);check(UndergroundPersistence.readSpikeOwner(v,previous).equals(owner));
  check(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikHealth(0)==28&&org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikHealth(1)==40);
  check(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikSpeed(0)==.25&&org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikSpeed(1)==.24);
  check(org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikDamage(0)==5&&org.slavicmyths.entity.boss.underground.rules.UndergroundAttributes.podzemnikDamage(1)==6.5);
  System.out.println("PASS underground native encounter/variant NBT and stats "+assertions+" assertions");
 }
}
