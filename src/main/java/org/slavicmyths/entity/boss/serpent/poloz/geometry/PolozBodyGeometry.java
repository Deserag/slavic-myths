package org.slavicmyths.entity.boss.serpent.poloz.geometry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules;

/** Multipart shape and history sampling; the entity remains the owner of the track. */
public final class PolozBodyGeometry {
 private PolozBodyGeometry(){}
 public static void headBox(GreatPoloz boss){double a=Math.toRadians(boss.getYRot()),sx=Math.abs(Math.cos(a)),sz=Math.abs(Math.sin(a));Vec3 forward=Vec3.directionFromRotation(0,boss.getYRot());Vec3 center=boss.position().add(forward.scale(.5625)).add(0,boss.headLift(0),0);double x=(3.5*sx+5.625*sz)/2,z=(3.5*sz+5.625*sx)/2;boss.setBoundingBox(new AABB(center.x-x,center.y,center.z-z,center.x+x,center.y+3,center.z+z));}
 public static double nearestDistance(GreatPoloz boss, Vec3 point){double d=boss.getBoundingBox().distanceToSqr(point);for(var part:boss.parts)d=Math.min(d,part.getBoundingBox().distanceToSqr(point));return d;}
 public static void updateParts(GreatPoloz boss, ArrayDeque<Vec3> history){if(history.isEmpty())return;var points=new ArrayList<>(history);for(int i=0;i<24;i++){double remaining=PolozRules.offset(i);Vec3 at=points.getLast();for(int j=1;j<points.size();j++){double length=points.get(j-1).distanceTo(points.get(j));if(length>=remaining&&length>0){at=points.get(j-1).lerp(points.get(j),remaining/length);break;}remaining-=length;}var p=boss.parts[i];p.setPos(at);Vec3 tangent=(i==0?boss.position():boss.parts[i-1].position()).subtract(at).multiply(1,0,1).normalize();double width=PolozRules.width(i),length=i<20?1.5:1;double x=(Math.abs(tangent.z)*width+Math.abs(tangent.x)*length)/2,z=(Math.abs(tangent.x)*width+Math.abs(tangent.z)*length)/2;double h=i<20?3:1.4;p.setBoundingBox(new AABB(at.x-x,at.y,at.z-z,at.x+x,at.y+h,at.z+z));}
  for(int i=0;i<3;i++){var scar=boss.parts[24+i];var body=boss.parts[scar.segment];Vec3 tangent=(scar.segment==0?boss.position():boss.parts[scar.segment-1].position()).subtract(body.position()).normalize();Vec3 side=new Vec3(-tangent.z,0,tangent.x).scale(i==0?-1:1);Vec3 at=body.position().add(i==1?Vec3.ZERO:side.scale(PolozRules.width(scar.segment)/2+.15)).add(0,i==1?2.85:1.4,0);scar.setPos(at);}
 }
 public static void initializeHistory(GreatPoloz boss, ArrayDeque<Vec3> history){history.clear();Vec3 forward=Vec3.directionFromRotation(0,boss.getYRot());for(int i=0;i<=240;i++)history.add(boss.position().subtract(forward.scale(i*.2)));}
}
