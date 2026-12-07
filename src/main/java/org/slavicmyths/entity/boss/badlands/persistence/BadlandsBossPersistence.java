package org.slavicmyths.entity.boss.badlands.persistence;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.badlands.ClayGolemBurialPlan;
import static org.slavicmyths.entity.boss.badlands.rules.AspidRules.MAX_PLAYERS;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.MAX_REBUILDS;
import static org.slavicmyths.entity.boss.badlands.rules.GriffonBossRules.REINFORCEMENTS;

/** Existing boss save schemas; native health, phase, motion and action callbacks stay in entity facades. */
public final class BadlandsBossPersistence {
    private BadlandsBossPersistence() {}

    public record AspidState(boolean overheatPending,int airTicks,int groundTicks,Vec3 home) {}
    public record GriffonState(int flockSize,boolean flockCreated,boolean callUsed,int reinforcements,float leftDamage,float rightDamage,int groundWindow,Vec3 home) {}
    public record BasiliskState(Vec3 home,int sequence) {}
    public record ClayState(int rebuilds,Vec3 home) {}
    @FunctionalInterface public interface TrapFactory<R> {
        R create(ClayGolemBurialPlan plan,long expires,int phase);
    }

    public static void saveAspid(CompoundTag n,int phase,float heat,int cooling,boolean airborne,boolean overheatPending,int airTicks,int groundTicks,long[] ready,Set<UUID> participants,Vec3 home){n.putInt("AspidPhase",phase);n.putFloat("AspidHeat",heat);n.putInt("AspidCooling",cooling);n.putBoolean("AspidAir",airborne);n.putBoolean("AspidOverheat",overheatPending);n.putInt("AspidAirTicks",airTicks);n.putInt("AspidGroundTicks",groundTicks);
        n.putLongArray("AspidReady",ready);ListTag list=new ListTag();for(UUID id:participants){CompoundTag t=new CompoundTag();t.putUUID("Id",id);list.add(t);}n.put("AspidPlayers",list);
        if(home!=null){n.putDouble("AspidHomeX",home.x);n.putDouble("AspidHomeY",home.y);n.putDouble("AspidHomeZ",home.z);}
    }

    public static void readAspidParticipants(CompoundTag n,Set<UUID> participants){participants.clear();for(var v:n.getList("AspidPlayers",10)){CompoundTag t=(CompoundTag)v;if(t.hasUUID("Id")&&participants.size()<MAX_PLAYERS)participants.add(t.getUUID("Id"));}}

    public static AspidState readAspidState(CompoundTag n,long[] ready,Vec3 home){boolean overheatPending;int airTicks,groundTicks;overheatPending=n.getBoolean("AspidOverheat");
        airTicks=Math.clamp(n.getInt("AspidAirTicks"),0,600);groundTicks=Math.clamp(n.getInt("AspidGroundTicks"),0,600);
        long[] cd=n.getLongArray("AspidReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));
        if(n.contains("AspidHomeX"))home=new Vec3(n.getDouble("AspidHomeX"),n.getDouble("AspidHomeY"),n.getDouble("AspidHomeZ"));return new AspidState(overheatPending,airTicks,groundTicks,home);}

    public static void saveGoldLizard(CompoundTag n,int phase,long[] ready,Vec3 home){n.putInt("GoldLizardPhase",phase);n.putLongArray("GoldLizardReady",ready);if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}}

    public static Vec3 readGoldLizard(CompoundTag n,long[] ready,Vec3 home){long[] cd=n.getLongArray("GoldLizardReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));return home;}

    public static void saveGriffonBoss(CompoundTag n,int phase,int flockSize,boolean flockCreated,boolean callUsed,int reinforcements,long[] ready,float leftDamage,float rightDamage,int groundWindow,Vec3 home,Map<UUID,Long> threats){n.putInt("GriffonPhase",phase);n.putInt("FlockSize",flockSize);n.putBoolean("FlockCreated",flockCreated);n.putBoolean("CallUsed",callUsed);n.putInt("Reinforcements",reinforcements);n.putLongArray("Ready",ready);n.putFloat("LeftWing",leftDamage);n.putFloat("RightWing",rightDamage);n.putInt("GroundWindow",groundWindow);
        if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
        ListTag list=new ListTag();threats.forEach((id,until)->{CompoundTag t=new CompoundTag();t.putUUID("Player",id);t.putLong("Until",until);list.add(t);});n.put("Threats",list);
    }

    public static GriffonState readGriffon(CompoundTag n,long[] ready,Vec3 home,Map<UUID,Long> threats){int flockSize,reinforcements,groundWindow;boolean flockCreated,callUsed;float leftDamage,rightDamage;flockSize=n.getInt("FlockSize");flockCreated=n.getBoolean("FlockCreated");callUsed=n.getBoolean("CallUsed");reinforcements=n.contains("Reinforcements")?Math.clamp(n.getInt("Reinforcements"),0,REINFORCEMENTS):REINFORCEMENTS;long[] cd=n.getLongArray("Ready");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));leftDamage=n.getFloat("LeftWing");rightDamage=n.getFloat("RightWing");groundWindow=n.getInt("GroundWindow");
        if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));
        threats.clear();for(var v:n.getList("Threats",10)){CompoundTag t=(CompoundTag)v;if(t.hasUUID("Player"))threats.put(t.getUUID("Player"),t.getLong("Until"));}return new GriffonState(flockSize,flockCreated,callUsed,reinforcements,leftDamage,rightDamage,groundWindow,home);}

    public static <P> void saveBasilisk(CompoundTag n,boolean scaled,int phase,long[] ready,Vec3 home,List<P> puddles,Function<P,Vec3> position,ToLongFunction<P> until,int sequence){n.putBoolean("BasiliskScaled",scaled);n.putInt("BasiliskPhase",phase);n.putLongArray("BasiliskReady",ready);
  if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
  ListTag zones=new ListTag();for(P p:puddles){CompoundTag t=new CompoundTag();t.putDouble("X",position.apply(p).x);t.putDouble("Y",position.apply(p).y);t.putDouble("Z",position.apply(p).z);t.putLong("Until",until.applyAsLong(p));zones.add(t);}n.put("BasiliskPuddles",zones);n.putInt("BasiliskSequence",sequence);
 }

    public static <P> BasiliskState readBasilisk(CompoundTag n,long[] ready,Vec3 home,List<P> puddles,BiFunction<Vec3,Long,P> newPuddle){int sequence;long[] data=n.getLongArray("BasiliskReady");System.arraycopy(data,0,ready,0,Math.min(data.length,ready.length));if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));puddles.clear();for(var v:n.getList("BasiliskPuddles",10)){CompoundTag t=(CompoundTag)v;if(puddles.size()<8)puddles.add(newPuddle.apply(new Vec3(t.getDouble("X"),t.getDouble("Y"),t.getDouble("Z")),t.getLong("Until")));}sequence=n.getInt("BasiliskSequence");return new BasiliskState(home,sequence);}

    public static <T,R> void saveClayGolem(CompoundTag n,int mask,int phase,int rebuilds,long[] ready,float[] partDamage,Vec3 home,List<T> placed,Function<T,BlockPos> pos,ToLongFunction<T> expires,List<R> traps,Function<R,ClayGolemBurialPlan> plan,ToLongFunction<R> trapExpires,ToIntFunction<R> trapPhase){n.putInt("ClayMask",mask);n.putInt("ClayPhase",phase);n.putInt("ClayRebuilds",rebuilds);n.putLongArray("ClayReady",ready);
  ListTag ds=new ListTag();for(float d:partDamage)ds.add(FloatTag.valueOf(d));n.put("ClayDamage",ds);
  if(home!=null){n.putDouble("HomeX",home.x);n.putDouble("HomeY",home.y);n.putDouble("HomeZ",home.z);}
  ListTag blocks=new ListTag();for(T t:placed){CompoundTag q=new CompoundTag();q.putLong("Pos",pos.apply(t).asLong());q.putLong("Until",expires.applyAsLong(t));blocks.add(q);}n.put("ClayBlocks",blocks);
  ListTag ts=new ListTag();for(R t:traps){CompoundTag q=new CompoundTag();q.putIntArray("Plan",new int[]{plan.apply(t).minX(),plan.apply(t).maxX(),plan.apply(t).minZ(),plan.apply(t).maxZ(),plan.apply(t).y()});q.putLong("Until",trapExpires.applyAsLong(t));q.putInt("Phase",trapPhase.applyAsInt(t));ts.add(q);}n.put("ClayTraps",ts);
 }

    public static <T,R> ClayState readClay(CompoundTag n,long[] ready,float[] partDamage,Vec3 home,List<T> placed,List<R> traps,LongSupplier now,BiFunction<BlockPos,Long,T> newTemporary,TrapFactory<R> newTrap){int rebuilds;rebuilds=Math.clamp(n.getInt("ClayRebuilds"),0,MAX_REBUILDS);
  long[] cd=n.getLongArray("ClayReady");System.arraycopy(cd,0,ready,0,Math.min(cd.length,ready.length));
  ListTag ds=n.getList("ClayDamage",5);for(int i=0;i<Math.min(7,ds.size());i++)partDamage[i]=((FloatTag)ds.get(i)).getAsFloat();
  if(n.contains("HomeX"))home=new Vec3(n.getDouble("HomeX"),n.getDouble("HomeY"),n.getDouble("HomeZ"));
  placed.clear();for(var v:n.getList("ClayBlocks",10)){CompoundTag q=(CompoundTag)v;if(q.getLong("Until")>now.getAsLong())placed.add(newTemporary.apply(BlockPos.of(q.getLong("Pos")),q.getLong("Until")));}
  traps.clear();for(var v:n.getList("ClayTraps",10)){CompoundTag q=(CompoundTag)v;int[] a=q.getIntArray("Plan");if(a.length==5&&q.getLong("Until")>now.getAsLong()){var p=new ClayGolemBurialPlan(a[0],a[1],a[2],a[3],a[4]);if(p.valid())traps.add(newTrap.create(p,q.getLong("Until"),Math.clamp(q.getInt("Phase"),1,2)));}}return new ClayState(rebuilds,home);}

    public static void saveCopperMistress(CompoundTag n,boolean passed,boolean fighting,Vec3 home,long[] ready,Set<UUID> participants,Set<UUID> rewardClaims){n.putBoolean("CopperPassed",passed);n.putBoolean("CopperActive",fighting);if(home!=null)n.putLong("CopperHome",BlockPos.containing(home).asLong());
        n.putLongArray("CopperReady",ready);
        net.minecraft.nbt.ListTag ids=new net.minecraft.nbt.ListTag();for(UUID id:participants)ids.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));n.put("CopperParticipants",ids);
        net.minecraft.nbt.ListTag claims=new net.minecraft.nbt.ListTag();for(UUID id:rewardClaims)claims.add(net.minecraft.nbt.StringTag.valueOf(id.toString()));n.put("CopperRewardClaims",claims);
    }

    public static Vec3 readCopperHome(CompoundTag n,Vec3 home){if(n.contains("CopperHome"))home=Vec3.atBottomCenterOf(BlockPos.of(n.getLong("CopperHome")));return home;}

    public static void readCopperClaims(CompoundTag n,long[] ready,Set<UUID> participants,Set<UUID> rewardClaims){long[] old=n.getLongArray("CopperReady");System.arraycopy(old,0,ready,0,Math.min(old.length,ready.length));
        for(var tag:n.getList("CopperParticipants",8))try{participants.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}
        rewardClaims.clear();for(var tag:n.getList("CopperRewardClaims",8))try{rewardClaims.add(UUID.fromString(tag.getAsString()));}catch(IllegalArgumentException ignored){}}
}
