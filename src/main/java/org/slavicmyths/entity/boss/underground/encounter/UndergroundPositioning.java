package org.slavicmyths.entity.boss.underground.encounter;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import org.slavicmyths.entity.boss.underground.EncounterMob;

/** Loaded-only, leash-limited position checks used by native movement and attacks. */
public final class UndergroundPositioning {
 private UndergroundPositioning(){}
 public static boolean safe(EncounterMob mob,BlockPos p,Supplier<BlockPos> home,IntSupplier leash){if(!mob.level().hasChunkAt(p)||home.get()!=null&&p.distSqr(home.get())>leash.getAsInt()*leash.getAsInt())return false;for(int y=0;y<Math.ceil(mob.getBbHeight());y++)if(!mob.level().getBlockState(p.above(y)).isAir())return false;return mob.level().getFluidState(p).isEmpty()&&mob.level().getBlockState(p.below()).isCollisionShapeFullBlock(mob.level(),p.below())&&mob.level().noCollision(mob,mob.getBoundingBox().move(p.getX()+.5-mob.getX(),p.getY()-mob.getY(),p.getZ()+.5-mob.getZ()));}
}
