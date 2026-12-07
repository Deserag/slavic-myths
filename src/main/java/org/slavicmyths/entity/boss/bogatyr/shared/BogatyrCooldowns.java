package org.slavicmyths.entity.boss.bogatyr.shared;

import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/** Native per-instance absolute deadline maps and their existing family-specific NBT keys. */
public final class BogatyrCooldowns {
    private BogatyrCooldowns(){}
    public static boolean ready(Map<String,Long> deadlines,String key,long now){return now>=deadlines.getOrDefault(key,0L);}
    public static void set(Map<String,Long> deadlines,String key,long now,int ticks){deadlines.put(key,now+ticks);}
    public static void write(CompoundTag root,String key,Map<String,Long> deadlines){
        var saved=new CompoundTag();deadlines.forEach(saved::putLong);root.put(key,saved);
    }
    public static void read(CompoundTag root,String key,Map<String,Long> deadlines,boolean clear){
        if(clear)deadlines.clear();
        var saved=root.getCompound(key);for(String k:saved.getAllKeys())deadlines.put(k,saved.getLong(k));
    }
}
