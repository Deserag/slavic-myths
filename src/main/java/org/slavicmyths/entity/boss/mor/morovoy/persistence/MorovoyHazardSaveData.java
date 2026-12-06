package org.slavicmyths.entity.boss.mor.morovoy.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

/** Transient hazard NBT, keeping distinct spawn/reload limits and optional owner semantics. */
public final class MorovoyHazardSaveData {
 private MorovoyHazardSaveData(){}
 public static void writeElement(CompoundTag tag,int element){tag.putInt("Element",element);}
 public static int element(CompoundTag tag){return tag.getInt("Element")==0?0:1;}
 public static void writeField(CompoundTag tag,int element,int remaining,UUID owner){
  writeElement(tag,element);tag.putInt("Remaining",remaining);if(owner!=null)tag.putUUID("Owner",owner);
 }
 public static int fieldRemaining(CompoundTag tag){return Math.clamp(tag.getInt("Remaining"),0,120);}
 public static UUID owner(CompoundTag tag){return tag.hasUUID("Owner")?tag.getUUID("Owner"):null;}
 public static void writeMiasma(CompoundTag tag,int age,int life,float radius,UUID owner){
  tag.putInt("Age",age);tag.putInt("Life",life);tag.putFloat("Radius",radius);if(owner!=null)tag.putUUID("Owner",owner);
 }
 public static int miasmaAge(CompoundTag tag){return Math.clamp(tag.getInt("Age"),0,200);}
 public static int miasmaLife(CompoundTag tag){return Math.clamp(tag.getInt("Life"),1,300);}
 public static float miasmaRadius(CompoundTag tag){return Math.clamp(tag.getFloat("Radius"),1F,6F);}
}
