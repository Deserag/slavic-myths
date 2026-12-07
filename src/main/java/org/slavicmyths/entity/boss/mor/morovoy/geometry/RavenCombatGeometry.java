package org.slavicmyths.entity.boss.mor.morovoy.geometry;

import net.minecraft.world.phys.Vec3;

/** Shared telegraph/wing fan axes and original strict cone and fan boundaries. */
public final class RavenCombatGeometry {
 private RavenCombatGeometry(){}
 public static Vec3 horizontal(Vec3 look){
  Vec3 result=new Vec3(look.x,0,look.z);
  if(result.lengthSqr()<.0001)result=new Vec3(0,0,1);
  return result.normalize();
 }
 public static Vec3 lateral(Vec3 horizontal){return new Vec3(horizontal.z,0,-horizontal.x);}
 public static boolean cone(Vec3 diff,Vec3 facing,double reach,double minimum){return diff.lengthSqr()<reach*reach&&diff.normalize().dot(facing)>minimum;}
 public static boolean fan(Vec3 relative,Vec3 horizontal,Vec3 lateral){
  double across=Math.abs(relative.dot(lateral));double forward=relative.dot(horizontal);
  return across>=1.0&&across<=8.2&&Math.abs(forward)<=3.5&&Math.abs(relative.y)<=3.2;
 }
}
