package org.slavicmyths.entity.boss.mor.morovoy.geometry;

import net.minecraft.world.phys.Vec3;

/** Existing physical mouth and tail contact positions, independent of client model loading. */
public final class ZmeyCombatGeometry {
 private ZmeyCombatGeometry(){}
 public static Vec3 mouth(float yaw,Vec3 position,int element){
  float a=yaw*(float)Math.PI/180f;double right=element==0?-1.15:1.15;
  return position.add(-Math.sin(a)*2+Math.cos(a)*right,2.1,-Math.cos(a)*2-Math.sin(a)*right);
 }
 public static Vec3 tail(float yawRadians,Vec3 position,int element){
  return position.add(Math.sin(yawRadians)*3+Math.cos(yawRadians)*(element==0?-1:1),1.1,Math.cos(yawRadians)*3-Math.sin(yawRadians)*(element==0?-1:1));
 }
}
