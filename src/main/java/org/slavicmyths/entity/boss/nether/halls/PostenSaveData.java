package org.slavicmyths.entity.boss.nether.halls;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Exact native Posten identity and terminal animation fields. */
final class PostenSaveData {
 private PostenSaveData(){}
 static void write(CompoundTag t,boolean manual,UUID arena,UUID body,BlockPos home,UUID winner,int clone,int mask,int ending){
  t.putBoolean("PostenManual",manual);if(arena!=null)t.putUUID("PostenArena",arena);if(body!=null)t.putUUID("PostenBody",body);if(home!=null)t.putLong("PostenHome",home.asLong());if(winner!=null)t.putUUID("PostenWinner",winner);t.putInt("PostenClone",clone);t.putInt("PostenMask",mask);t.putInt("PostenEnding",ending);
 }
 static boolean manual(CompoundTag t){return t.getBoolean("PostenManual");}
 static UUID arena(CompoundTag t){return t.hasUUID("PostenArena")?t.getUUID("PostenArena"):null;}
 static UUID body(CompoundTag t){return t.hasUUID("PostenBody")?t.getUUID("PostenBody"):null;}
 static BlockPos home(CompoundTag t){return t.contains("PostenHome")?BlockPos.of(t.getLong("PostenHome")):null;}
 static UUID winner(CompoundTag t){return t.hasUUID("PostenWinner")?t.getUUID("PostenWinner"):null;}
 static int copy(CompoundTag t){return t.contains("PostenClone")?Math.clamp(t.getInt("PostenClone"),-1,3):-1;}
 static int mask(CompoundTag t){return Math.clamp(t.getInt("PostenMask"),0,3);}
 static int ending(CompoundTag t){return Math.clamp(t.getInt("PostenEnding"),0,80);}
}
