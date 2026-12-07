package org.slavicmyths.entity.boss.mor.morovoy.persistence;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyRavenRules;

/** Native Raven schema, including independently owned boss and staff minions. */
public record RavenSaveData(BlockPos home,UUID parent,UUID staffOwner,UUID staffTarget,int pose,int phaseTicks,int attackIndex,int minionLife,long nextAttack,double orbitAngle) {
 public void write(CompoundTag tag){
  if(home!=null){tag.putInt("HomeX",home.getX());tag.putInt("HomeY",home.getY());tag.putInt("HomeZ",home.getZ());tag.putBoolean("HasHome",true);}
  if(parent!=null)tag.putUUID("Parent",parent);
  if(staffOwner!=null)tag.putUUID("StaffOwner",staffOwner);
  if(staffTarget!=null)tag.putUUID("StaffTarget",staffTarget);
  tag.putInt("Pose",pose);tag.putInt("PhaseTicks",phaseTicks);tag.putInt("AttackIndex",attackIndex);
  tag.putInt("MinionLife",minionLife);tag.putLong("NextAttack",nextAttack);tag.putDouble("OrbitAngle",orbitAngle);
 }
 public static RavenSaveData read(CompoundTag tag){
  return new RavenSaveData(tag.getBoolean("HasHome")?new BlockPos(tag.getInt("HomeX"),tag.getInt("HomeY"),tag.getInt("HomeZ")):null,
   tag.hasUUID("Parent")?tag.getUUID("Parent"):null,tag.hasUUID("StaffOwner")?tag.getUUID("StaffOwner"):null,
   tag.hasUUID("StaffTarget")?tag.getUUID("StaffTarget"):null,
   Math.clamp(tag.getInt("Pose"),MorovoyRavenRules.CIRCLE,MorovoyRavenRules.TAKEOFF),Math.clamp(tag.getInt("PhaseTicks"),0,800),
   tag.getInt("AttackIndex"),tag.getInt("MinionLife"),tag.getLong("NextAttack"),
   tag.contains("OrbitAngle")?tag.getDouble("OrbitAngle")%(Math.PI*2):0);
 }
}
