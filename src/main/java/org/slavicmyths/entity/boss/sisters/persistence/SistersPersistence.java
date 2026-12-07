package org.slavicmyths.entity.boss.sisters.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/** Stable family NBT schemas. Native lifecycle, superclass calls and synchronized assignments stay in entities. */
public final class SistersPersistence {
    private SistersPersistence(){}
    public static void writePair(CompoundTag tag,UUID encounter,UUID partner,boolean rage,int action,int frame,int actionLength,int cooldown,int attackNumber,boolean impactDone,boolean deathRecorded,Vec3 lockedTarget){
        if(encounter!=null)tag.putUUID("SistersEncounter",encounter);
        if(partner!=null)tag.putUUID("SistersPartner",partner);
        tag.putBoolean("SistersRage",rage);tag.putInt("SistersAction",action);tag.putInt("SistersFrame",frame);
        tag.putInt("SistersLength",actionLength);tag.putInt("SistersCooldown",cooldown);tag.putInt("SistersCounter",attackNumber);
        tag.putBoolean("SistersHit",impactDone);tag.putBoolean("SistersDeath",deathRecorded);
        tag.putDouble("SistersTargetX",lockedTarget.x);tag.putDouble("SistersTargetY",lockedTarget.y);tag.putDouble("SistersTargetZ",lockedTarget.z);
    }
    public record PairTag(CompoundTag tag){
        public UUID encounter(){return uuid(tag,"SistersEncounter");}
        public UUID partner(){return uuid(tag,"SistersPartner");}
        public boolean rage(){return tag.getBoolean("SistersRage");}
        public int action(){return Math.clamp(tag.getInt("SistersAction"),0,10);}
        public int frame(){return Math.clamp(tag.getInt("SistersFrame"),0,54);}
        public int length(){return Math.clamp(tag.getInt("SistersLength"),0,54);}
        public int cooldown(){return Math.clamp(tag.getInt("SistersCooldown"),0,200);}
        public int counter(){return Math.max(0,tag.getInt("SistersCounter"));}
        public boolean hit(){return tag.getBoolean("SistersHit");}
        public boolean death(){return tag.getBoolean("SistersDeath");}
        public Vec3 target(){return new Vec3(tag.getDouble("SistersTargetX"),tag.getDouble("SistersTargetY"),tag.getDouble("SistersTargetZ"));}
    }
    public static void writeGluheya(CompoundTag tag,boolean second,int huntCooldown){tag.putBoolean("GluheyaSecond",second);tag.putInt("GluheyaHuntCooldown",huntCooldown);}
    public static boolean gluheyaSecond(CompoundTag tag){return tag.getBoolean("GluheyaSecond");}
    public static int gluheyaHuntCooldown(CompoundTag tag){return Math.max(0,tag.getInt("GluheyaHuntCooldown"));}
    public static void writeSpirit(CompoundTag tag,int life,UUID owner){tag.putInt("Remaining",life);writeOwner(tag,owner);}
    public static int spiritLife(CompoundTag tag){return Math.clamp(tag.getInt("Remaining"),0,20*30);}
    public static void writeBarrier(CompoundTag tag,int remaining,int warningTicks,boolean placed,UUID owner){tag.putInt("Remaining",remaining);tag.putInt("WarningTicks",warningTicks);tag.putBoolean("Placed",placed);writeOwner(tag,owner);}
    public static int barrierLife(CompoundTag tag){return Math.clamp(tag.getInt("Remaining"),0,20*10);}
    public static int barrierWarning(CompoundTag tag){return Math.clamp(tag.getInt("WarningTicks"),0,40);}
    public static boolean barrierPlaced(CompoundTag tag){return tag.getBoolean("Placed");}
    public static void writeZone(CompoundTag tag,int age,int duration,UUID owner){tag.putInt("Age",age);tag.putInt("Life",duration);writeOwner(tag,owner);}
    public static int zoneAge(CompoundTag tag){return Math.clamp(tag.getInt("Age"),0,150);}
    public static int zoneLife(CompoundTag tag){return Math.clamp(tag.getInt("Life"),1,150);}
    public static void writeServant(CompoundTag tag,UUID owner,int life){if(owner!=null)tag.putUUID("ViyOwner",owner);tag.putInt("ViyServantLife",life);}
    public static UUID servantOwner(CompoundTag tag,UUID previous){return tag.hasUUID("ViyOwner")?tag.getUUID("ViyOwner"):previous;}
    public static int servantLife(CompoundTag tag,int previous){return tag.contains("ViyServantLife",3)?tag.getInt("ViyServantLife"):previous;}
    public static void writeNeveyaBolt(CompoundTag tag,float damage){tag.putFloat("Damage",damage);}
    public static float neveyaBoltDamage(CompoundTag tag){return tag.getFloat("Damage");}
    public static void writeSisterBolt(CompoundTag tag,float damage){tag.putFloat("ImpactDamage",damage);}
    public static float sisterBoltDamage(CompoundTag tag){return tag.getFloat("ImpactDamage");}
    private static UUID uuid(CompoundTag tag,String key){return tag.hasUUID(key)?tag.getUUID(key):null;}
    private static void writeOwner(CompoundTag tag,UUID owner){if(owner!=null)tag.putUUID("Owner",owner);}
    public static UUID owner(CompoundTag tag){return uuid(tag,"Owner");}
}
