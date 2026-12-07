package org.slavicmyths.entity.boss.serpent.gorynych.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.gorynych.GorynychPlaces;

/** Authored patrol, surface, flight cycle and loaded/bounds movement checks. */
public final class GorynychMovementAI {
 private int patrolAt,airAge;
 @FunctionalInterface public interface FlightSync {void set(boolean value);}
 public void resetAirAge(){airAge=0;}
 public void patrol(Gorynych boss,CompoundTag layout){if(boss.tickCount<patrolAt)return;patrolAt=boss.tickCount+100;int next=switch(boss.node){case 0->boss.getRandom().nextBoolean()?1:3;case 1->boss.getRandom().nextBoolean()?0:2;case 2->1;case 3->boss.getRandom().nextBoolean()?0:4;case 4->3;case 5->6;case 6->5;case 7->8;default->7;};var p=GorynychPlaces.node(layout,next);if(GorynychPlaces.safe((ServerLevel)boss.level(),boss,p)&&GorynychPlaces.loaded((ServerLevel)boss.level(),boss.getBoundingBox().inflate(40))&&boss.getNavigation().moveTo(p.x,p.y,p.z,.7))boss.node=next;}
 public boolean surface(Gorynych boss,CompoundTag layout){var w=(ServerLevel)boss.level();for(int i=0;i<3;i++){var p=GorynychPlaces.node(layout,i);if(!GorynychPlaces.safeDestination(w,boss,p))continue;boolean underground=boss.getY()<BlockPos.of(layout.getLong("Origin")).getY()+70&&!layout.getBoolean("Standalone");if(underground||boss.node>=3||!GorynychPlaces.safe(w,boss,boss.position())){boss.particle(0,boss.position(),30);boss.sound("transform_start");boss.setPos(p);boss.particle(2,p,30);}boss.node=i;return true;}return false;}
 public void flight(Gorynych boss,CompoundTag layout,FlightSync flightSync){airAge++;int cycle=airAge%400;boolean air=cycle>=200&&cycle<400;flightSync.set(air);boss.setNoGravity(air);if(!air){if(boss.getY()>GorynychPlaces.node(layout,boss.node).y+.5){var p=GorynychPlaces.node(layout,boss.node);boss.move(MoverType.SELF,new Vec3(0,-Math.min(.4,boss.getY()-p.y),0));}if(cycle==0)boss.sound("land");return;}
  boss.getNavigation().stop();var center=GorynychPlaces.node(layout,1);double a=airAge*.015;var desired=center.add(Math.cos(a)*5,boss.bodyAction()==7?3:8+Math.sin(a*.5)*2,Math.sin(a)*5);var delta=desired.subtract(boss.position());if(delta.length()>0.1){delta=delta.normalize().scale(.22);if(GorynychPlaces.loaded((ServerLevel)boss.level(),boss.getBoundingBox().move(delta))&&boss.level().noCollision(boss,boss.getBoundingBox().expandTowards(delta)))boss.move(MoverType.SELF,delta);}if(boss.tickCount%45==0)boss.sound("wings_flap");
 }
 public static Vec3 constrain(Gorynych boss,ServerLevel w,CompoundTag layout,Vec3 delta){var bounds=GorynychPlaces.bounds(layout);double r=boss.getBbWidth()/2;delta=new Vec3(Math.clamp(boss.getX()+delta.x,bounds.minX+r,bounds.maxX-r)-boss.getX(),Math.clamp(boss.getY()+delta.y,bounds.minY,bounds.maxY-boss.getBbHeight())-boss.getY(),Math.clamp(boss.getZ()+delta.z,bounds.minZ+r,bounds.maxZ-r)-boss.getZ());if(!GorynychPlaces.loaded(w,boss.getBoundingBox().expandTowards(delta).inflate(1)))delta=Vec3.ZERO;return delta;}
}
