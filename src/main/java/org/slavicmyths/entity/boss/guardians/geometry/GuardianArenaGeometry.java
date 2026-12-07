package org.slavicmyths.entity.boss.guardians.geometry;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.guardians.GuardianEntity;

/** Arena-local attack geometry, preserving coordinates, edges and collision checks. */
public final class GuardianArenaGeometry {
 private GuardianArenaGeometry(){}
 public static boolean inCrack(Vec3 origin,float slamYaw,Vec3 p){var delta=p.subtract(origin);for(int i=-1;i<=1;i++){double angle=Math.toRadians(slamYaw+i*25),x=-Math.sin(angle),z=Math.cos(angle),along=delta.x*x+delta.z*z,side=Math.abs(delta.x*z-delta.z*x);if(along>=0&&along<=6&&side<.5)return true;}return false;}
 public static AABB[] floodRegions(GuardianEntity guardian){var regions=new AABB[2];for(int i=0;i<2;i++){var b=org.slavicmyths.sanctuary.SanctuaryGeometry.box(guardian.origin(),guardian.rotation(),72,1,i==0?13:24,86,1,i==0?17:27);regions[i]=new AABB(b.minX(),b.minY(),b.minZ(),b.maxX()+1,b.maxY()+1,b.maxZ()+1);}return regions;}
 public static boolean floodDanger(GuardianEntity guardian,double x,double z){var local=new Vec3(x-guardian.origin().getX(),0,z-guardian.origin().getZ()).yRot((float)Math.toRadians(switch(guardian.rotation()){case CLOCKWISE_90->90;case CLOCKWISE_180->180;case COUNTERCLOCKWISE_90->270;default->0;}));return local.z<18||local.z>=24;}
 public static int floodRegion(AABB[] areas,Vec3 p){for(int i=0;i<areas.length;i++)if(areas[i].inflate(0,5,0).contains(p))return i;return -1;}
 public static boolean whipArc(GuardianEntity guardian,LivingEntity t,boolean second){Vec3 v=t.position().subtract(guardian.position());double length=v.horizontalDistance();if(length>6||length<.01||!guardian.hasLineOfSight(t))return false;double angle=Math.atan2(v.x,v.z)+Math.toRadians(guardian.getYRot()),center=Math.toRadians(second?-28:28);double diff=Math.atan2(Math.sin(angle-center),Math.cos(angle-center));return Math.abs(diff)<Math.toRadians(65);}
 public static boolean safePrison(GuardianEntity guardian,LivingEntity t){return guardian.arena().contains(t.position().add(-1,0,-1))&&guardian.arena().contains(t.position().add(1,2.7,1))&&guardian.level().noCollision(t,t.getBoundingBox().inflate(.6,.1,.6));}
}
