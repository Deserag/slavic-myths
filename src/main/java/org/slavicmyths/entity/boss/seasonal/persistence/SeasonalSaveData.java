package org.slavicmyths.entity.boss.seasonal.persistence;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.kupala.KupalaRules;
import org.slavicmyths.maslenitsa.MaslenitsaRules;

/** Existing NBT schemas; native entities retain load ordering, callbacks and transient reset. */
public final class SeasonalSaveData {
    private SeasonalSaveData() {}

    private static void writeAnchor(CompoundTag tag,String prefix,Vec3 anchor){
        if(anchor!=null){
            tag.putDouble(prefix+"X",anchor.x);
            tag.putDouble(prefix+"Y",anchor.y);
            tag.putDouble(prefix+"Z",anchor.z);
        }
    }

    private static Vec3 readAnchor(CompoundTag tag,String prefix,Vec3 previous){
        return tag.contains(prefix+"X")
            ?new Vec3(tag.getDouble(prefix+"X"),tag.getDouble(prefix+"Y"),tag.getDouble(prefix+"Z"))
            :previous;
    }

    public static void writeDozhinnik(CompoundTag tag,int phase,int growth,Vec3 anchor){
        tag.putInt("DozhinnikPhase",phase);
        tag.putInt("DozhinnikGrowth",growth);
        writeAnchor(tag,"Anchor",anchor);
    }
    public static int dozhinnikPhase(CompoundTag tag){return Math.clamp(tag.getInt("DozhinnikPhase"),1,3);}
    public static int dozhinnikGrowth(CompoundTag tag){return Math.clamp(tag.getInt("DozhinnikGrowth"),0,DozhinnikRules.TRANSFORM);}
    public static Vec3 dozhinnikAnchor(CompoundTag tag,Vec3 previous){return readAnchor(tag,"Anchor",previous);}

    public static void writeKupala(CompoundTag tag,int phase,Vec3 anchor){
        tag.putInt("KupalaPhase",phase);
        writeAnchor(tag,"KupalaAnchor",anchor);
    }
    public static int kupalaPhase(CompoundTag tag,float health){return Math.max(KupalaRules.phase(health),Math.clamp(tag.getInt("KupalaPhase"),1,3));}
    public static Vec3 kupalaAnchor(CompoundTag tag,Vec3 previous){return readAnchor(tag,"KupalaAnchor",previous);}

    public static void writeMaslenitsa(CompoundTag tag,int phase,int thirdIndex,Vec3 anchor){
        tag.putInt("MaslenitsaPhase",phase);
        tag.putInt("ThirdIndex",thirdIndex);
        writeAnchor(tag,"Ritual",anchor);
    }
    public static int maslenitsaPhase(CompoundTag tag,float health){return Math.max(MaslenitsaRules.phase(health),Math.clamp(tag.getInt("MaslenitsaPhase"),1,3));}
    public static int maslenitsaThirdIndex(CompoundTag tag){return Math.floorMod(tag.getInt("ThirdIndex"),4);}
    public static Vec3 maslenitsaAnchor(CompoundTag tag,Vec3 previous){return readAnchor(tag,"Ritual",previous);}
}
