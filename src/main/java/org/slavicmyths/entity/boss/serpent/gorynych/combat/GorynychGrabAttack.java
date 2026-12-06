package org.slavicmyths.entity.boss.serpent.gorynych.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.entity.boss.serpent.gorynych.rules.GorynychRules;

/** Single transient victim and resistance/escape state; native head arrays remain root-owned. */
public final class GorynychGrabAttack {
 private ServerPlayer grabbed;private int grabAge,grabHits;
 @FunctionalInterface public interface Sight {boolean test(Vec3 from,Vec3 to);}
 @FunctionalInterface public interface Hit {boolean apply(LivingEntity target,float damage,int type);}
 public boolean holding(){return grabbed!=null;}
 public boolean holds(Player p){return grabbed==p;}
 public void grab(Gorynych boss,ServerPlayer p,int[] headAction,int[] headAge){if(p.isBlocking()||!org.slavicmyths.combat.CombatTargeting.canControl(boss,p))return;release(boss,headAction,headAge);grabbed=p;headAction[2]=3;headAge[2]=0;grabAge=grabHits=0;boss.sound("head_predator_grab");}
 public void resist(Gorynych boss,int[] headAction,int[] headAge){if(grabbed!=null&&++grabHits>=3)release(boss,headAction,headAge);}
 public void tick(Gorynych boss,int[] headAction,int[] headAge,Sight visible,Hit hit){if(grabbed==null)return;if(!boss.candidate(grabbed)||grabbed.hasDisconnected()||grabbed.distanceToSqr(boss)>225||++grabAge>GorynychRules.GRAB_MAX){release(boss,headAction,headAge);return;}var p=boss.parts[2].position();if(!visible.test(grabbed.position(),p)||!boss.level().noCollision(grabbed,grabbed.getBoundingBox().move(p.subtract(grabbed.position())))){release(boss,headAction,headAge);return;}else{grabbed.connection.teleport(p.x,p.y,p.z,grabbed.getYRot(),grabbed.getXRot());grabbed.setDeltaMovement(Vec3.ZERO);grabbed.fallDistance=0;}if(grabAge%20==0)hit.apply(grabbed,3,2);}
 public void release(Gorynych boss,int[] headAction,int[] headAge){if(grabbed!=null){grabbed.getPersistentData().putLong("GorynychGrabUntil",boss.level().getGameTime()+GorynychRules.GRAB_IMMUNITY);grabbed.fallDistance=0;grabbed=null;headAction[2]=4;headAge[2]=0;}grabAge=grabHits=0;}
}
