package org.slavicmyths.entity.boss.mor.higher.persistence;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.higher.HigherSnapshot;

/** Exact higher-form schema; the existing public record retains sanitization and identity. */
public final class HigherSaveData {
 private static final String P="slavicmyths:higher_";
 private HigherSaveData(){}
 public static void write(HigherSnapshot s,CompoundTag n){n.putBoolean(P+"phase",s.phase());n.putInt(P+"clock",s.clock());n.putInt(P+"wait",s.waitTicks());n.putInt(P+"beam",s.beam());n.putInt(P+"cloud",s.cloud());n.putInt(P+"ground",s.ground());n.putInt(P+"skill",s.skill());n.putDouble(P+"x",s.heading().x);n.putDouble(P+"y",s.heading().y);n.putDouble(P+"z",s.heading().z);}
 public static HigherSnapshot read(CompoundTag n){return new HigherSnapshot(n.getBoolean(P+"phase"),n.getInt(P+"clock"),n.getInt(P+"wait"),n.getInt(P+"beam"),n.getInt(P+"cloud"),n.getInt(P+"ground"),n.getInt(P+"skill"),new Vec3(n.getDouble(P+"x"),n.getDouble(P+"y"),n.getDouble(P+"z")));}
}
