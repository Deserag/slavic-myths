package org.slavicmyths.entity.boss.mor.higher.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

/** Native zone schema, independent of higher-controller and ordinary-spirit state. */
public final class HigherZoneSaveData {
    private HigherZoneSaveData() {}
    public static void write(CompoundTag n,int style,int age,UUID owner) {
        n.putInt("Style",style);
        n.putInt("Age",age);
        if(owner!=null)n.putUUID("Owner",owner);
    }
    public static int style(CompoundTag n){return Math.clamp(n.getInt("Style"),0,3);}
    public static int age(CompoundTag n){return Math.clamp(n.getInt("Age"),0,180);}
    public static UUID owner(CompoundTag n){return n.hasUUID("Owner")?n.getUUID("Owner"):null;}
}
