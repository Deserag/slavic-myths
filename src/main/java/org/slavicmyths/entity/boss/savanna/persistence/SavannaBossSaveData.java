package org.slavicmyths.entity.boss.savanna.persistence;

import java.util.function.IntSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.savanna.SkarapeyaRules;

/** Existing native boss NBT contracts. Entity owners retain health migration and sync/reset order. */
public final class SavannaBossSaveData {
    private SavannaBossSaveData(){}
    private static void readReady(CompoundTag n,String key,long[] ready){
        long[] a=n.getLongArray(key);System.arraycopy(a,0,ready,0,Math.min(a.length,ready.length));
    }
    public static void writeDiv(CompoundTag n,long[] ready){n.putLongArray("DivReady",ready);}
    public static void readDiv(CompoundTag n,long[] ready){readReady(n,"DivReady",ready);}
    public static void writePolkan(CompoundTag n,boolean herdCreated,long[] ready){
        n.putBoolean("HerdCreated",herdCreated);n.putLongArray("PolkanReady",ready);
    }
    public static boolean herdCreated(CompoundTag n){return n.getBoolean("HerdCreated");}
    public static void readPolkan(CompoundTag n,long[] ready){readReady(n,"PolkanReady",ready);}
    public static void writeSkarapeya(CompoundTag n,long[] ready,Vec3 home,IntSupplier phase,IntSupplier first,IntSupplier second){
        n.putLongArray("SkarapeyaReady",ready);
        if(home!=null){n.putDouble("SkarapeyaHomeX",home.x);n.putDouble("SkarapeyaHomeY",home.y);n.putDouble("SkarapeyaHomeZ",home.z);}
        n.putInt("SkarapeyaPhase",phase.getAsInt());n.putInt("SkarapeyaFirst",first.getAsInt());n.putInt("SkarapeyaSecond",second.getAsInt());
    }
    public static void readSkarapeya(CompoundTag n,long[] ready){readReady(n,"SkarapeyaReady",ready);}
    public static Vec3 home(CompoundTag n,Vec3 previous){
        return n.contains("SkarapeyaHomeX")?new Vec3(n.getDouble("SkarapeyaHomeX"),n.getDouble("SkarapeyaHomeY"),n.getDouble("SkarapeyaHomeZ")):previous;
    }
    public static int phase(CompoundTag n,float health){return Math.max(SkarapeyaRules.phase(health),Math.clamp(n.getInt("SkarapeyaPhase"),1,3));}
    public static int first(CompoundTag n){return Math.clamp(n.getInt("SkarapeyaFirst"),0,6);}
    public static int second(CompoundTag n){return n.contains("SkarapeyaSecond")?Math.clamp(n.getInt("SkarapeyaSecond"),-1,6):-1;}
}
