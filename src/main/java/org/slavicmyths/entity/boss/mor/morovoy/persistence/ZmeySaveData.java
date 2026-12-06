package org.slavicmyths.entity.boss.mor.morovoy.persistence;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.morovoy.rules.MorovoyZmeyCombatRules;

/** Native Zmey schema; missing anchor retains the current entity value. */
public record ZmeySaveData(int state,int stateAge,int action,int actionAge,int turn,int rest,int orbit,Vec3 anchor) {
 public void write(CompoundTag tag){
  tag.putInt("BossState",state);tag.putInt("StateAge",stateAge);tag.putInt("Action",action);tag.putInt("ActionAge",actionAge);
  tag.putInt("Turn",turn);tag.putInt("Rest",rest);tag.putInt("Orbit",orbit);
  if(anchor!=null){tag.putDouble("AnchorX",anchor.x);tag.putDouble("AnchorY",anchor.y);tag.putDouble("AnchorZ",anchor.z);}
 }
 public static ZmeySaveData read(CompoundTag tag,Vec3 existingAnchor){
  return new ZmeySaveData(Math.clamp(tag.getInt("BossState"),MorovoyZmeyCombatRules.SLEEPING,MorovoyZmeyCombatRules.DYING),
   Math.max(0,tag.getInt("StateAge")),Math.clamp(tag.getInt("Action"),MorovoyZmeyCombatRules.IDLE,MorovoyZmeyCombatRules.WING_STREAK),
   Math.max(0,tag.getInt("ActionAge")),Math.max(0,tag.getInt("Turn")),Math.max(10,tag.getInt("Rest")),Math.max(0,tag.getInt("Orbit")),
   tag.contains("AnchorX")?new Vec3(tag.getDouble("AnchorX"),tag.getDouble("AnchorY"),tag.getDouble("AnchorZ")):existingAnchor);
 }
}
