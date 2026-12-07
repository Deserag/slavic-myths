package org.slavicmyths.entity.boss.serpent.poloz.ai;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;

/** Whole-body target acquisition and terrain clearance for ring attacks. */
public final class PolozTargeting {
 private PolozTargeting(){}
 public static void pickTarget(GreatPoloz boss,ServerLevel w){AABB area=boss.getBoundingBox();for(var part:boss.parts)area=area.minmax(part.getBoundingBox());
  boss.setTarget(w.getEntitiesOfClass(LivingEntity.class,area.inflate(48),e->boss.validVictim(e)&&boss.nearestDistance(e.position())<=48*48&&boss.hasLineOfSight(e)).stream().min(Comparator.comparingDouble(e->boss.nearestDistance(e.position()))).orElse(null));
 }
 public static boolean ringSpace(GreatPoloz boss){if(boss.getTarget()==null||boss.isInWater())return false;Vec3 center=boss.getTarget().position();for(int i=0;i<16;i++){double a=i*Math.PI/8;BlockPos p=BlockPos.containing(center.add(Math.cos(a)*9,0,Math.sin(a)*9));if(!boss.level().hasChunkAt(p)||!boss.level().getFluidState(p).isEmpty()||Math.abs(boss.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p.getX(),p.getZ())-center.y)>2)return false;for(int y=0;y<4;y++)if(!boss.level().getBlockState(p.above(y)).getCollisionShape(boss.level(),p.above(y)).isEmpty())return false;}return true;}
}
