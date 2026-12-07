package org.slavicmyths.entity.boss.serpent.gorynych.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules;

/** Entity and world-ledger schemas; readers retain original lazy tag semantics. */
public final class GorynychPersistence {
 private GorynychPersistence(){}
 public static void writeLedger(CompoundTag n,Gorynych boss){n.putUUID("Boss",boss.getUUID());n.putLong("LastPosition",boss.blockPosition().asLong());n.putFloat("HP",boss.logicalHealth());n.putInt(GorynychRules.BALANCE,GorynychRules.BALANCE_VERSION);n.putInt("State",boss.state());n.putInt("Age",boss.age());n.putInt("Clean",boss.cleanMask());n.putBoolean("Wings",boss.wings());n.putInt("Node",boss.node);}
 public static void writeEntity(CompoundTag n,Gorynych boss,CompoundTag layout){n.put("GorynychLayout",layout);n.putFloat("GorynychHP",boss.logicalHealth());n.putInt(GorynychRules.BALANCE,GorynychRules.BALANCE_VERSION);n.putInt("GorynychState",boss.state());n.putInt("GorynychClean",boss.cleanMask());n.putInt("GorynychAge",boss.age());n.putBoolean("GorynychWings",boss.wings());n.putInt("GorynychNode",boss.node);}
 public static boolean migrateLedger(CompoundTag n){return GorynychRules.migrate(n,"HP","State");}
 public static boolean migrateEntity(CompoundTag n){return GorynychRules.migrate(n,"GorynychHP","GorynychState");}
 public static void writeInstance(CompoundTag n,UUID instance){n.putUUID("GorynychInstance",instance);}
 public record LedgerTag(CompoundTag tag){
  public int node(){return tag.getInt("Node");}
  public float health(){return Math.clamp(tag.getFloat("HP"),GorynychRules.FLOOR,GorynychRules.HP);}
  public int clean(){return tag.getInt("Clean")&7;}
  public boolean wings(){return tag.getBoolean("Wings")||tag.getInt("State")>=GorynychRules.AIR;}
  public int state(){return tag.getInt("State");}
  public int age(){return tag.getInt("Age");}
 }
 public record EntityTag(CompoundTag tag){
  public UUID instance(){return tag.hasUUID("GorynychInstance")?tag.getUUID("GorynychInstance"):null;}
  public CompoundTag layout(){return tag.getCompound("GorynychLayout");}
  public int node(){return tag.getInt("GorynychNode");}
  public float health(){return tag.contains("GorynychHP")?Math.clamp(tag.getFloat("GorynychHP"),GorynychRules.FLOOR,GorynychRules.HP):GorynychRules.HP;}
  public int clean(){return tag.getInt("GorynychClean")&7;}
  public boolean wings(){return tag.getBoolean("GorynychWings")||tag.getInt("GorynychState")>=GorynychRules.AIR;}
  public int state(){return tag.getInt("GorynychState");}
  public int age(){return tag.getInt("GorynychAge");}
 }
}
