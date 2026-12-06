package org.slavicmyths.entity.boss.mor.higher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
/** Actual persisted greater-form arena state; legacy mobs stay normal in MorSnapshot. */
public record HigherSnapshot(boolean phase,int clock,int waitTicks,int beam,int cloud,int ground,int skill,Vec3 heading){
 public HigherSnapshot{clock=Math.clamp(clock,0,48);waitTicks=Math.clamp(waitTicks,0,40);beam=Math.clamp(beam,0,190);cloud=Math.clamp(cloud,0,240);ground=Math.clamp(ground,0,60);if(!org.slavicmyths.entity.boss.mor.higher.rules.HigherCombatRules.validSkill(skill))skill=0;if(!Double.isFinite(heading.x)||!Double.isFinite(heading.y)||!Double.isFinite(heading.z)||heading.lengthSqr()>1.01)heading=Vec3.ZERO;}
 public void write(CompoundTag n){org.slavicmyths.entity.boss.mor.higher.persistence.HigherSaveData.write(this,n);}
 public static HigherSnapshot read(CompoundTag n){return org.slavicmyths.entity.boss.mor.higher.persistence.HigherSaveData.read(n);}
}
