package org.slavicmyths.refactoring;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.combat.CreatureHealthBalance;
import org.slavicmyths.entity.boss.guardians.persistence.GuardianSaveData;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;
import org.slavicmyths.guardians.GuardianRules;

public final class GuardianPersistenceOffline {
 private static int checks;
 private static void check(boolean value){checks++;if(!value)throw new AssertionError("guardian NBT check "+checks);}
 public static void main(String[] args){
  UUID id=new UUID(123,456);
  CompoundTag missing=new CompoundTag();
  check(GuardianSaveData.instance(missing)==null);
  check(GuardianSaveData.layout(missing).isEmpty());
  check(!GuardianSaveData.auditHealth(missing));
  check(GuardianSaveData.restoredState(missing)==GuardianCombatRules.IDLE);
  for(int state=-2;state<=20;state++){
   CompoundTag n=new CompoundTag(), layout=new CompoundTag();layout.putLong("SpawnAnchor",1234L);
   final int saved=state;
   GuardianSaveData.write(n,id,layout,()->saved);
   check(n.hasUUID("GuardianInstance")&&GuardianSaveData.instance(n).equals(id));
   check(n.getCompound("GuardianLayout").equals(layout));
   check(n.getInt("GuardianState")==state);
   check(GuardianSaveData.restoredState(n)==(state>=15?state:0));
   check(GuardianSaveData.auditHealth(n)&&n.getInt(CreatureHealthBalance.KEY)==CreatureHealthBalance.VERSION);
   check(GuardianSaveData.prepare(n,false)==n);
  }
  CompoundTag fresh=new CompoundTag();GuardianSaveData.write(fresh,null,new CompoundTag(),()->0);
  check(!fresh.contains("GuardianInstance"));
  fresh.putUUID("GuardianInstance",id);GuardianSaveData.write(fresh,null,new CompoundTag(),()->0);
  check(GuardianSaveData.instance(fresh).equals(id)); // Existing tag not explicitly removed by original write.
  for(boolean water:new boolean[]{false,true}){
   CompoundTag old=new CompoundTag();old.putFloat("Health",water?225f:250f);
   CompoundTag prepared=GuardianSaveData.prepare(old,water);
   check(prepared!=old);check(prepared.getFloat("Health")==500f);
   check(old.getFloat("Health")== (water?225f:250f));
   check(prepared.getInt(CreatureHealthBalance.KEY)==CreatureHealthBalance.VERSION);
   for(boolean migrated:new boolean[]{false,true})for(String stage:new String[]{"READY","PURIFICATION","CLEARED"}){
    CompoundTag row=new CompoundTag();row.putBoolean("Spring",water);row.putString("Stage",stage);
    row.putFloat("Health",migrated?(water?400f:450f):(water?225f:250f));
    if(migrated)CreatureHealthBalance.mark(row);
    check(GuardianRules.migrateRecord(row));
    float expected=stage.equals("PURIFICATION")?50f:stage.equals("CLEARED")?1000f:500f;
    check(row.getFloat("Health")==expected);check(row.getBoolean("GuardianAuditHealth"));
    check(!GuardianRules.migrateRecord(row));check(row.getFloat("Health")==expected);
   }
  }
  System.out.println("PASS "+checks+" guardian actual CompoundTag persistence and ledger health migration assertions");
 }
}
