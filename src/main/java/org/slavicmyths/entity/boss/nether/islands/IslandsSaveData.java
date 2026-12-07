package org.slavicmyths.entity.boss.nether.islands;

import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Original Magma save schema. Native health migration and sync/reset order stay on the entity. */
final class IslandsSaveData {
 private IslandsSaveData(){}
 static void write(CompoundTag t,boolean second,boolean rewarded,int anger,int alarm,int sequence,int cooldown,UUID provoker,UUID lastPlayer,BlockPos home){
  t.putBoolean("MagmaSecond",second);t.putBoolean("MagmaRewarded",rewarded);t.putInt("MagmaAnger",anger);t.putInt("MagmaAlarm",alarm);t.putInt("MagmaSequence",sequence);t.putInt("MagmaCooldown",cooldown);
  if(provoker!=null)t.putUUID("MagmaProvoker",provoker);if(lastPlayer!=null)t.putUUID("MagmaLastPlayer",lastPlayer);if(home!=null)t.putLong("MagmaHome",home.asLong());
 }
 static boolean second(CompoundTag t,BooleanSupplier fallback){return t.getBoolean("MagmaSecond")||fallback.getAsBoolean();}
 static boolean rewarded(CompoundTag t){return t.getBoolean("MagmaRewarded");}
 static int anger(CompoundTag t){return Math.clamp(t.getInt("MagmaAnger"),0,600);}
 static int alarm(CompoundTag t){return Math.clamp(t.getInt("MagmaAlarm"),0,200);}
 static int sequence(CompoundTag t){return Math.max(0,t.getInt("MagmaSequence"));}
 static int cooldown(CompoundTag t){return Math.max(40,Math.clamp(t.getInt("MagmaCooldown"),0,200));}
 static UUID lastPlayer(CompoundTag t){return t.hasUUID("MagmaLastPlayer")?t.getUUID("MagmaLastPlayer"):null;}
 static UUID provoker(CompoundTag t){return t.hasUUID("MagmaProvoker")?t.getUUID("MagmaProvoker"):null;}
 static BlockPos home(CompoundTag t){return t.contains("MagmaHome")?BlockPos.of(t.getLong("MagmaHome")):null;}
}
