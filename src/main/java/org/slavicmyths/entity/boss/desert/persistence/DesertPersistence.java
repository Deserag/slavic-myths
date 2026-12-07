package org.slavicmyths.entity.boss.desert.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.phys.Vec3;

/**
 * Existing desert encounter save schemas. The entity applies the returned state
 * and performs its original post-load action reset. Mutable cooldown arrays are
 * passed in explicitly to preserve partial legacy loads and allocation behavior.
 */
public final class DesertPersistence {
    private DesertPersistence() {}

    public record HomeSequence(Vec3 home, int sequence) {}
    public record LamyaState(Vec3 home, int sequence, int seenPhase) {}
    public record AntMinionState(UUID owner, int slot, boolean dispersing, int flee,
                                 boolean playerBound, boolean accessoryBound, long playerUntil) {}

    public static void saveAntQueen(CompoundTag n, int[] cd, Vec3 home){n.putIntArray("AntCooldowns",cd);if(home!=null){n.putDouble("AntHomeX",home.x);n.putDouble("AntHomeY",home.y);n.putDouble("AntHomeZ",home.z);}}

    public static Vec3 readAntQueen(CompoundTag n, int[] cd, Vec3 home){int[] c=n.getIntArray("AntCooldowns");for(int i=0;i<Math.min(c.length,cd.length);i++)cd[i]=Math.max(0,c[i]);if(n.contains("AntHomeX"))home=new Vec3(n.getDouble("AntHomeX"),n.getDouble("AntHomeY"),n.getDouble("AntHomeZ"));return home;}

    public static void saveAntMinion(CompoundTag n, UUID owner, int slot, boolean dispersing, int flee, boolean playerBound, boolean accessoryBound, long playerUntil){if(owner!=null)n.putUUID("AntOwner",owner);n.putInt("AntSlot",slot);n.putBoolean("AntDispersing",dispersing);n.putInt("AntFlee",flee);n.putBoolean("AntPlayerBound",playerBound);n.putBoolean("AntAccessoryBound",accessoryBound);n.putLong("AntPlayerUntil",playerUntil);}

    public static AntMinionState readAntMinion(CompoundTag n){UUID owner;int slot,flee;boolean dispersing,playerBound,accessoryBound;long playerUntil;owner=n.hasUUID("AntOwner")?n.getUUID("AntOwner"):null;slot=Math.max(0,n.getInt("AntSlot"));dispersing=n.getBoolean("AntDispersing");flee=n.getInt("AntFlee");playerBound=n.getBoolean("AntPlayerBound");accessoryBound=n.getBoolean("AntAccessoryBound");playerUntil=n.getLong("AntPlayerUntil");return new AntMinionState(owner,slot,dispersing,flee,playerBound,accessoryBound,playerUntil);}

    public static void saveHala(CompoundTag n, int[] cd, int sequence, Vec3 home){n.putIntArray("HalaCooldowns",cd);n.putInt("HalaSequence",sequence);if(home!=null){n.putDouble("HalaHomeX",home.x);n.putDouble("HalaHomeY",home.y);n.putDouble("HalaHomeZ",home.z);}}

    public static HomeSequence readHala(CompoundTag n, AttributeInstance armor, int[] cd, Vec3 home){int sequence;if(armor!=null&&armor.getBaseValue()==16D)armor.setBaseValue(14D);int[] old=n.getIntArray("HalaCooldowns");for(int i=0;i<Math.min(old.length,cd.length);i++)cd[i]=Math.max(0,old[i]);sequence=n.getInt("HalaSequence");if(n.contains("HalaHomeX"))home=new Vec3(n.getDouble("HalaHomeX"),n.getDouble("HalaHomeY"),n.getDouble("HalaHomeZ"));return new HomeSequence(home,sequence);}

    public static void saveIndrik(CompoundTag n, int[] cd, int sequence, Vec3 home){n.putIntArray("IndrikCooldowns",cd);n.putInt("IndrikSequence",sequence);if(home!=null){n.putDouble("IndrikHomeX",home.x);n.putDouble("IndrikHomeY",home.y);n.putDouble("IndrikHomeZ",home.z);}}

    public static HomeSequence readIndrik(CompoundTag n, AttributeInstance armor, int[] cd, Vec3 home){int sequence;if(armor!=null&&armor.getBaseValue()==18D)armor.setBaseValue(16D);int[] saved=n.getIntArray("IndrikCooldowns");for(int i=0;i<Math.min(saved.length,cd.length);i++)cd[i]=Math.max(0,saved[i]);sequence=n.getInt("IndrikSequence");if(n.contains("IndrikHomeX"))home=new Vec3(n.getDouble("IndrikHomeX"),n.getDouble("IndrikHomeY"),n.getDouble("IndrikHomeZ"));return new HomeSequence(home,sequence);}

    public static void saveLamya(CompoundTag n, int[] cooldown, int[] stun, int sequence, int seenPhase, Vec3 home){n.putIntArray("LamyaCooldown",cooldown);n.putIntArray("LamyaStun",stun);n.putInt("LamyaSequence",sequence);n.putInt("LamyaPhase",seenPhase);if(home!=null){n.putDouble("LamyaX",home.x);n.putDouble("LamyaY",home.y);n.putDouble("LamyaZ",home.z);}}

    public static LamyaState readLamya(CompoundTag n, AttributeInstance armor, int[] cooldown, int[] stun, Vec3 home){int sequence,seenPhase;if(armor!=null&&armor.getBaseValue()==28D)armor.setBaseValue(20D);int[] a=n.getIntArray("LamyaCooldown"),b=n.getIntArray("LamyaStun");for(int i=0;i<Math.min(a.length,cooldown.length);i++)cooldown[i]=Math.max(0,a[i]);for(int i=0;i<Math.min(b.length,3);i++)stun[i]=Math.clamp(b[i],0,100);sequence=Math.max(0,n.getInt("LamyaSequence"));seenPhase=Math.clamp(n.getInt("LamyaPhase"),1,3);if(n.contains("LamyaX"))home=new Vec3(n.getDouble("LamyaX"),n.getDouble("LamyaY"),n.getDouble("LamyaZ"));return new LamyaState(home,sequence,seenPhase);}

    public static void saveSandKing(CompoundTag n, int[] cooldowns, Vec3 home){if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}n.putIntArray("SandKingCooldowns",cooldowns);}

    public static Vec3 readSandKing(CompoundTag n, AttributeInstance armor, int[] cooldowns, Vec3 home){if(armor!=null&&armor.getBaseValue()==20D)armor.setBaseValue(14D);if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));int[] saved=n.getIntArray("SandKingCooldowns");for(int i=0;i<Math.min(saved.length,cooldowns.length);i++)cooldowns[i]=Math.max(0,saved[i]);return home;}

    public static void saveStormIdol(CompoundTag n, int[] cooldown, int sequence, Vec3 home){n.putIntArray("StormCooldown",cooldown);n.putInt("StormSequence",sequence);if(home!=null){n.putDouble("StormX",home.x);n.putDouble("StormY",home.y);n.putDouble("StormZ",home.z);}}

    public static HomeSequence readStormIdol(CompoundTag n, AttributeInstance armor, int[] cooldown, Vec3 home){int sequence;if(armor!=null&&armor.getBaseValue()==24D)armor.setBaseValue(18D);int[] saved=n.getIntArray("StormCooldown");for(int i=0;i<Math.min(saved.length,cooldown.length);i++)cooldown[i]=Math.max(0,saved[i]);sequence=n.getInt("StormSequence");if(n.contains("StormX"))home=new Vec3(n.getDouble("StormX"),n.getDouble("StormY"),n.getDouble("StormZ"));return new HomeSequence(home,sequence);}
}
