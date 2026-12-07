package org.slavicmyths.entity.boss.marine.persistence;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Original species-local native keys. No shared new save schema or implicit migrations. */
public final class MarineBossSaveData {
    private MarineBossSaveData() {}
    public record Serpent(int bite,int grab,int vortex){}
    public record Pike(int bite,int grab,int tail,int leap){}
    public record Zmey(int bite,int tail,int grab,int storm,int flight,Vec3 home){}
    public record Pharaohka(int dry,int melee,int shield,UUID summoner,int life,int dash,int summon,int current){}
    public record Turtle(int recovery,int selection,Vec3 home){}
    private static void writeHome(CompoundTag tag,Vec3 home){
        if(home!=null){tag.putDouble("HomeX",home.x);tag.putDouble("HomeY",home.y);tag.putDouble("HomeZ",home.z);}
    }
    private static Vec3 readHome(CompoundTag tag,Vec3 previous){
        return tag.contains("HomeX")?new Vec3(tag.getDouble("HomeX"),tag.getDouble("HomeY"),tag.getDouble("HomeZ")):previous;
    }
    public static void writeSerpent(CompoundTag tag,int bite,int grab,int vortex){
        tag.putInt("BiteCd",bite);tag.putInt("GrabCd",grab);tag.putInt("VortexCd",vortex);
    }
    public static Serpent readSerpent(CompoundTag tag){
        return new Serpent(Math.max(0,tag.getInt("BiteCd")),Math.max(0,tag.getInt("GrabCd")),Math.max(0,tag.getInt("VortexCd")));
    }
    public static void writePike(CompoundTag tag,int bite,int grab,int tail,int leap){
        tag.putInt("BiteCd",bite);tag.putInt("GrabCd",grab);tag.putInt("TailCd",tail);tag.putInt("LeapCd",leap);
    }
    public static Pike readPike(CompoundTag tag){
        return new Pike(Math.max(0,tag.getInt("BiteCd")),Math.max(0,tag.getInt("GrabCd")),Math.max(0,tag.getInt("TailCd")),Math.max(0,tag.getInt("LeapCd")));
    }
    public static void writeZmey(CompoundTag tag,int bite,int tail,int grab,int storm,int flight,Vec3 home){
        tag.putInt("BiteCooldown",bite);tag.putInt("TailCooldown",tail);
        tag.putInt("GrabCooldown",grab);tag.putInt("StormCooldown",storm);tag.putInt("FlightCooldown",flight);
        writeHome(tag,home);
    }
    public static Zmey readZmey(CompoundTag tag,Vec3 previous){
        return new Zmey(tag.getInt("BiteCooldown"),tag.getInt("TailCooldown"),tag.getInt("GrabCooldown"),
            tag.getInt("StormCooldown"),tag.getInt("FlightCooldown"),readHome(tag,previous));
    }
    public static void writePharaohka(CompoundTag tag,int dry,int melee,int shield,UUID summoner,int life,int dash,int summon,int current){
        tag.putInt("DryTicks",dry);tag.putInt("MeleeCooldown",melee);tag.putInt("ShieldCooldown",shield);
        if(summoner!=null){tag.putUUID("Summoner",summoner);tag.putInt("MinionLife",life);}
        tag.putInt("DashCooldown",dash);tag.putInt("SummonCooldown",summon);tag.putInt("CurrentCooldown",current);
    }
    public static Pharaohka readPharaohka(CompoundTag tag){
        return new Pharaohka(tag.getInt("DryTicks"),Math.max(0,tag.getInt("MeleeCooldown")),
            Math.max(0,tag.getInt("ShieldCooldown")),tag.hasUUID("Summoner")?tag.getUUID("Summoner"):null,
            Math.max(0,tag.getInt("MinionLife")),Math.max(0,tag.getInt("DashCooldown")),
            Math.max(0,tag.getInt("SummonCooldown")),Math.max(0,tag.getInt("CurrentCooldown")));
    }
    public static void writeTurtle(CompoundTag tag,int recovery,int selection,Vec3 home){
        tag.putInt("Recovery",recovery);tag.putInt("AttackSelection",selection);writeHome(tag,home);
    }
    public static Turtle readTurtle(CompoundTag tag,Vec3 previous){
        return new Turtle(Mth.clamp(tag.getInt("Recovery"),0,21),Math.max(0,tag.getInt("AttackSelection")),readHome(tag,previous));
    }
}
