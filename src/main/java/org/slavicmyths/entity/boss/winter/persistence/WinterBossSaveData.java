package org.slavicmyths.entity.boss.winter.persistence;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.winterboss.ShipCaptainCombat;

/** Native per-family NBT keys; no shared synthetic schema or lifecycle changes. */
public final class WinterBossSaveData {
    private WinterBossSaveData(){}
    public static void writeCaptain(CompoundTag tag,ShipCaptainCombat combat){
        for(var a:ShipCaptainCombat.Attack.values())tag.putInt("CaptainCooldown_"+a.name(),combat.cooldown(a));
    }
    public static void readCaptain(CompoundTag tag,ShipCaptainCombat combat){
        for(var a:ShipCaptainCombat.Attack.values())combat.restoreCooldown(a,tag.getInt("CaptainCooldown_"+a.name()));
    }
    public static void writeWolverine(CompoundTag n,int roar,int buff,int attack,boolean phase){
        n.putInt("WolverineRoar",roar);n.putInt("WolverineBuff",buff);n.putInt("WolverineAttack",attack);n.putBoolean("WolverinePhaseTwo",phase);
    }
    public static int wolverineRoar(CompoundTag n){return Math.max(0,n.getInt("WolverineRoar"));}
    public static int wolverineBuff(CompoundTag n){return Math.max(0,n.getInt("WolverineBuff"));}
    public static int wolverineAttack(CompoundTag n){return Math.max(0,n.getInt("WolverineAttack"));}
    public static boolean wolverinePhase(CompoundTag n){return n.getBoolean("WolverinePhaseTwo");}
    public static void writeOwl(CompoundTag n,int cursor,boolean phase){n.putInt("OwlCursor",cursor);n.putBoolean("OwlSecondPhase",phase);}
    public static int owlCursor(CompoundTag n){return n.getInt("OwlCursor");}
    public static boolean owlPhase(CompoundTag n){return n.getBoolean("OwlSecondPhase");}
    public static void writeQueen(CompoundTag n,long readyAt,boolean interrupted){n.putLong("QueenReadyAt",readyAt);n.putBoolean("QueenInterrupted",interrupted);}
    public static long queenReadyAt(CompoundTag n){return n.getLong("QueenReadyAt");}
    public static boolean queenInterrupted(CompoundTag n){return n.getBoolean("QueenInterrupted");}
    public static void writeFrost(CompoundTag n,UUID session,UUID owner,Vec3 anchor){
        if(session!=null)n.putUUID("FrostSession",session);
        if(owner!=null)n.putUUID("FrostOwner",owner);
        n.putLong("FrostAnchor",BlockPos.containing(anchor).asLong());
    }
    public static UUID frostSession(CompoundTag n,UUID previous){return n.hasUUID("FrostSession")?n.getUUID("FrostSession"):previous;}
    public static UUID frostOwner(CompoundTag n,UUID previous){return n.hasUUID("FrostOwner")?n.getUUID("FrostOwner"):previous;}
    public static Vec3 frostAnchor(CompoundTag n){return Vec3.atBottomCenterOf(BlockPos.of(n.getLong("FrostAnchor")));}
}
