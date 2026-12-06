package org.slavicmyths.entity.boss.serpent.poloz.persistence;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.Vec3;

/** Stable NBT collection schema; synchronized scalar reads remain ordered in the entity. */
public final class PolozPersistence {
 private PolozPersistence(){}
 public static void writeCollections(CompoundTag n,ArrayDeque<Vec3> history,Set<UUID> minions,Map<UUID,Long> participants){var list=new ListTag();for(var at:history){var t=new CompoundTag();t.putDouble("X",at.x);t.putDouble("Y",at.y);t.putDouble("Z",at.z);list.add(t);}n.put("PolozHistory",list);var ms=new ListTag();for(UUID id:minions)ms.add(StringTag.valueOf(id.toString()));n.put("PolozMinions",ms);var ps=new CompoundTag();participants.forEach((id,t)->ps.putLong(id.toString(),t));n.put("PolozParticipants",ps);}
 public static void readCollections(CompoundTag n,ArrayDeque<Vec3> history,Set<UUID> minions,Map<UUID,Long> participants){history.clear();for(var tag:n.getList("PolozHistory",Tag.TAG_COMPOUND)){if(history.size()>=600)break;var t=(CompoundTag)tag;Vec3 v=new Vec3(t.getDouble("X"),t.getDouble("Y"),t.getDouble("Z"));if(Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z))history.add(v);}minions.clear();for(var tag:n.getList("PolozMinions",Tag.TAG_STRING))if(minions.size()<8)try{minions.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}participants.clear();var ps=n.getCompound("PolozParticipants");for(String id:ps.getAllKeys())try{participants.put(UUID.fromString(id),ps.getLong(id));}catch(IllegalArgumentException ignored){}}
 public static void readCooldowns(CompoundTag n,int[] cooldowns){int[] cds=n.getIntArray("PolozCooldowns");for(int i=0;i<Math.min(6,cds.length);i++)cooldowns[i]=Math.clamp(cds[i],0,1100);}
}
