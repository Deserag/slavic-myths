package org.slavicmyths.entity.boss.serpent.poloz.persistence;

import java.util.*;
import java.util.function.*;
import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.Vec3;

/** Stable entity NBT schema; native synchronized setter order remains in the entity. */
public final class PolozPersistence {
 private PolozPersistence(){}
 public static void writeCollections(CompoundTag n,ArrayDeque<Vec3> history,Set<UUID> minions,Map<UUID,Long> participants){var list=new ListTag();for(var at:history){var t=new CompoundTag();t.putDouble("X",at.x);t.putDouble("Y",at.y);t.putDouble("Z",at.z);list.add(t);}n.put("PolozHistory",list);var ms=new ListTag();for(UUID id:minions)ms.add(StringTag.valueOf(id.toString()));n.put("PolozMinions",ms);var ps=new CompoundTag();participants.forEach((id,t)->ps.putLong(id.toString(),t));n.put("PolozParticipants",ps);}
 public static void readCollections(CompoundTag n,ArrayDeque<Vec3> history,Set<UUID> minions,Map<UUID,Long> participants){history.clear();for(var tag:n.getList("PolozHistory",Tag.TAG_COMPOUND)){if(history.size()>=600)break;var t=(CompoundTag)tag;Vec3 v=new Vec3(t.getDouble("X"),t.getDouble("Y"),t.getDouble("Z"));if(Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z))history.add(v);}minions.clear();for(var tag:n.getList("PolozMinions",Tag.TAG_STRING))if(minions.size()<8)try{minions.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}participants.clear();var ps=n.getCompound("PolozParticipants");for(String id:ps.getAllKeys())try{participants.put(UUID.fromString(id),ps.getLong(id));}catch(IllegalArgumentException ignored){}}
 public static void readCooldowns(CompoundTag n,int[] cooldowns){int[] cds=n.getIntArray("PolozCooldowns");for(int i=0;i<Math.min(6,cds.length);i++)cooldowns[i]=Math.clamp(cds[i],0,1100);}
 public static void writeState(CompoundTag n,UUID focus,IntSupplier phase,IntSupplier action,int attackAge,int rest,int[] cooldowns,float heading,LongSupplier phaseStart,boolean finished){if(focus!=null)n.putUUID("PolozTarget",focus);n.putInt("PolozPhase",phase.getAsInt());n.putInt("PolozAction",action.getAsInt());n.putInt("PolozAttackAge",attackAge);n.putInt("PolozRest",rest);n.putIntArray("PolozCooldowns",cooldowns);n.putFloat("PolozHeading",heading);n.putLong("PolozPhaseStart",phaseStart.getAsLong());n.putBoolean("PolozFinished",finished);}
 public static void writeAim(CompoundTag n,Vec3 aim,Vec3 mark){n.putDouble("AimX",aim.x);n.putDouble("AimZ",aim.z);n.putDouble("MarkX",mark.x);n.putDouble("MarkY",mark.y);n.putDouble("MarkZ",mark.z);}
 public record EntityTag(CompoundTag tag){
  public UUID focus(){return tag.hasUUID("PolozTarget")?tag.getUUID("PolozTarget"):null;}
  public int phase(DoubleSupplier health){return Math.max(Math.clamp(tag.getInt("PolozPhase"),1,3),PolozRules.phase((float)health.getAsDouble()));}
  public int action(){return Math.clamp(tag.getInt("PolozAction"),0,6);}
  public int attackAge(){return Math.clamp(tag.getInt("PolozAttackAge"),0,150);}
  public int rest(){return Math.clamp(tag.getInt("PolozRest"),0,1100);}
  public float heading(){return tag.getFloat("PolozHeading");}
  public long phaseStart(){return tag.getLong("PolozPhaseStart");}
  public boolean finished(){return tag.getBoolean("PolozFinished");}
  public Vec3 aim(){return new Vec3(tag.getDouble("AimX"),0,tag.getDouble("AimZ")).normalize();}
  public Vec3 mark(){return new Vec3(tag.getDouble("MarkX"),tag.getDouble("MarkY"),tag.getDouble("MarkZ"));}
 }
}
