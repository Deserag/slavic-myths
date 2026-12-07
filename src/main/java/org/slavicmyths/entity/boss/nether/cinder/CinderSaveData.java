package org.slavicmyths.entity.boss.nether.cinder;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Exact native save keys, default values and bounds. Health migration remains native. */
final class CinderSaveData {
 private CinderSaveData(){}
 static void write(CompoundTag t,boolean second,boolean rewarded,int sequence,int anger,UUID provoker,BlockPos home){
  t.putBoolean("CinderSecond",second);t.putBoolean("CinderRewarded",rewarded);t.putInt("CinderSequence",sequence);t.putInt("CinderAnger",anger);
  if(provoker!=null)t.putUUID("CinderProvoker",provoker);
  if(home!=null)t.putLong("CinderHome",home.asLong());
 }
 static boolean second(CompoundTag t,BooleanSupplier healthPhase){return t.getBoolean("CinderSecond")||healthPhase.getAsBoolean();}
 static boolean rewarded(CompoundTag t){return t.getBoolean("CinderRewarded");}
 static int sequence(CompoundTag t){return Math.max(0,t.getInt("CinderSequence"));}
 static int anger(CompoundTag t){return Math.clamp(t.getInt("CinderAnger"),0,400);}
 static UUID provoker(CompoundTag t){return t.hasUUID("CinderProvoker")?t.getUUID("CinderProvoker"):null;}
 static BlockPos home(CompoundTag t,BlockPos previous){return t.contains("CinderHome")?BlockPos.of(t.getLong("CinderHome")):previous;}
}
