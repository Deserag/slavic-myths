package org.slavicmyths.military;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

/** Native guard target selection, banner priority and combat action clocks. */
final class GuardCombat {
 private LivingEntity enemy,beforeBanner;
 private boolean bannerControlled;
 private long search,attack;
 void reset(){enemy=null;beforeBanner=null;bannerControlled=false;}
 void tick(ServerLevel l,Villager v,long now,GuardPatrol patrol){
  BlockPos anchor=patrol.anchor();
  var data=v.getPersistentData();
  if(enemy!=null&&(!GuardBehavior.hostile(v,enemy)||enemy.blockPosition().distSqr(anchor)>Military.RESPONSE_RADIUS*Military.RESPONSE_RADIUS)){enemy=null;patrol.clearWalk(v);}
  if(now>=search){search=now+40;var priority=org.slavicmyths.rpg.classes.ClassUltimateRuntime.priority(v);if(priority!=null){if(!bannerControlled)beforeBanner=enemy;enemy=priority;bannerControlled=true;}else{if(bannerControlled){enemy=beforeBanner!=null&&beforeBanner.isAlive()?beforeBanner:null;beforeBanner=null;bannerControlled=false;}var hurt=v.getLastHurtByMob();if(hurt!=null&&GuardBehavior.hostile(v,hurt)&&hurt.blockPosition().distSqr(anchor)<=48*48)enemy=hurt;else if(enemy==null)enemy=l.getNearestEntity(LivingEntity.class,TargetingConditions.forCombat().range(48).selector(e->GuardBehavior.hostile(v,e)&&e.blockPosition().distSqr(anchor)<=48*48),v,v.getX(),v.getY(),v.getZ(),new AABB(anchor).inflate(48));}}
  if(enemy!=null){if(v.isSleeping())v.stopSleeping();v.getLookControl().setLookAt(enemy,30,30);data.putString("GuardReason","HOSTILE");data.putUUID("GuardTarget",enemy.getUUID());int kind=v.getData(Military.ARCHETYPE);double d=v.distanceToSqr(enemy),reach=kind==0?10.24:kind==4?16:6.25;
   boolean blocking=GuardBehavior.shield(kind)&&d<36&&now%100<25;if(blocking)data.putLong("GuardBlockUntil",now+2);int action=blocking?2:1;if(v.getData(Military.ACTION)!=action)v.setData(Military.ACTION,action);
   if(kind==3){if(d<36){if(patrol.canPath(now)){Vec3 away=v.position().subtract(enemy.position()).normalize();patrol.walk(v,v.blockPosition().offset((int)(away.x*5),0,(int)(away.z*5)),now);}}else if(d>225||!v.hasLineOfSight(enemy)){if(patrol.canPath(now))patrol.walk(v,enemy.blockPosition(),now);}else if(now>=attack&&clearShot(l,v,enemy)){attack=now+50;Arrow arrow=new Arrow(l,v,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));arrow.setBaseDamage(2);Vec3 aim=enemy.getEyePosition().subtract(arrow.position());arrow.shoot(aim.x,aim.y+Math.sqrt(d)*.06,aim.z,1.6F,5);l.addFreshEntity(arrow);v.swing(InteractionHand.MAIN_HAND);}}
   else if(d<=reach&&v.hasLineOfSight(enemy)){if(now>=attack){attack=now+(kind==2?40:kind==4?32:24);v.swing(InteractionHand.MAIN_HAND);enemy.hurt(l.damageSources().mobAttack(v),kind==2?7:kind==4?6:5);}}else if(patrol.canPath(now))patrol.walk(v,enemy.blockPosition(),now);
  }else{if(v.getData(Military.ACTION)!=0)v.setData(Military.ACTION,0);data.remove("GuardTarget");data.remove("GuardBlockUntil");data.putString("GuardReason","PATROL");patrol.patrol(v,now);}
 }
 private static boolean clearShot(ServerLevel l,Villager v,LivingEntity target){Vec3 a=v.getEyePosition(),b=target.getEyePosition();for(LivingEntity e:l.getEntitiesOfClass(LivingEntity.class,new AABB(a,b).inflate(1),e->e!=v&&e!=target))if(e.getBoundingBox().inflate(.3).clip(a,b).isPresent())return false;return v.hasLineOfSight(target);}

}
