package org.slavicmyths.entity.boss.guardians.persistence;

import java.util.UUID;
import java.util.function.IntSupplier;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;

/** Entity-local NBT schema. Ledger records and vanilla load ordering remain native. */
public final class GuardianSaveData {
 private GuardianSaveData(){}
 public static void write(CompoundTag n,UUID instance,CompoundTag layout,IntSupplier state){
  n.putBoolean("GuardianAuditHealth",true);
  CreatureHealthBalance.mark(n);
  if(instance!=null)n.putUUID("GuardianInstance",instance);
  n.put("GuardianLayout",layout);
  n.putInt("GuardianState",state.getAsInt());
 }
 public static CompoundTag prepare(CompoundTag n,boolean water){return CreatureHealthBalance.prepare(n,GuardianCombatRules.maximum(water),water?450:500,false);}
 public static boolean auditHealth(CompoundTag n){return n.getBoolean("GuardianAuditHealth");}
 public static UUID instance(CompoundTag n){return n.hasUUID("GuardianInstance")?n.getUUID("GuardianInstance"):null;}
 public static CompoundTag layout(CompoundTag n){return n.getCompound("GuardianLayout");}
 public static int restoredState(CompoundTag n){int saved=n.getInt("GuardianState");return saved>=GuardianCombatRules.PURIFY?saved:GuardianCombatRules.IDLE;}
}
