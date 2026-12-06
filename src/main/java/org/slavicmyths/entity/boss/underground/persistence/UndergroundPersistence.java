package org.slavicmyths.entity.boss.underground.persistence;

import java.util.Map;
import java.util.UUID;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;

/** Native encounter NBT schema; bind, rage sync and recovery remain root-owned. */
public final class UndergroundPersistence {
 private UndergroundPersistence(){}
 public static void write(CompoundTag n,BlockPos home,String encounterKey,BooleanSupplier rage,Map<Action,Integer> cooldowns,Supplier<Action> action){if(home!=null)n.putLong("EncounterHome",home.asLong());n.putString("EncounterKey",encounterKey);n.putBoolean("EncounterRage",rage.getAsBoolean());var c=new CompoundTag();cooldowns.forEach((a,v)->c.putInt(a.name(),v));n.put("EncounterCooldowns",c);n.putString("EncounterAction",action.get().name());}
 public static void read(CompoundTag n,BiConsumer<BlockPos,String> bind,Consumer<Boolean> rage,Map<Action,Integer> cooldowns){if(n.contains("EncounterHome"))bind.accept(BlockPos.of(n.getLong("EncounterHome")),n.getString("EncounterKey"));rage.accept(n.getBoolean("EncounterRage"));for(Action a:Action.values())cooldowns.put(a,Math.max(0,n.getCompound("EncounterCooldowns").getInt(a.name())));if(!n.getString("EncounterAction").equals("IDLE")){for(Action a:Action.values())cooldowns.merge(a,200,Math::max);}}
 public static void writeVariant(CompoundTag n,int variant){n.putInt("Variant",variant);}
 public static int readVariant(CompoundTag n){return n.getInt("Variant");}
 public static float savedHealth(CompoundTag n){return n.contains("Health",99)?n.getFloat("Health"):Float.NaN;}
 public static void writeSpikeOwner(CompoundTag n,UUID owner){if(owner!=null)n.putUUID("Owner",owner);}
 public static UUID readSpikeOwner(CompoundTag n,UUID previous){return n.hasUUID("Owner")?n.getUUID("Owner"):previous;}
}
