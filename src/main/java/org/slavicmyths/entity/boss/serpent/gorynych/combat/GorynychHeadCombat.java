package org.slavicmyths.entity.boss.serpent.gorynych.combat;

import java.util.List;
import java.util.function.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;
import org.slavicmyths.entity.boss.serpent.gorynych.geometry.GorynychPose;

/** Three head channels; the native root owns the arrays, grab and synchronized slots. */
public final class GorynychHeadCombat {
 private GorynychHeadCombat(){}
 @FunctionalInterface public interface Shot {void fire(int type,Vec3 aim,Vec3 from);}
 public static void tick(Gorynych boss,int[] headAge,int[] headAction,int[] headRest,LivingEntity[] headTarget,float[] yaw,float[] pitch,Supplier<List<LivingEntity>> targets,IntSupplier danger,BooleanSupplier holding,Runnable positionHeads,Shot shot,GorynychGrabAttack.Sight visible,GorynychGrabAttack.Hit hit,Consumer<ServerPlayer> grab){var ts=targets.get().stream().filter(boss::hasLineOfSight).toList();for(int h=0;h<3;h++){if(headRest[h]>0)headRest[h]--;var t=headTarget[h];if(!boss.candidate(t)||!boss.hasLineOfSight(t)){headTarget[h]=ts.isEmpty()?null:ts.get(Math.floorMod(h+boss.tickCount/100,ts.size()));t=headTarget[h];}if(t!=null){var d=t.getEyePosition().subtract(boss.parts[h].position());float target=(float)Math.toDegrees(Math.atan2(-d.x,d.z));target=boss.getYRot()+GorynychPose.lane(h,Mth.wrapDegrees(target-boss.getYRot()));yaw[h]=Mth.approachDegrees(yaw[h],target,3);pitch[h]=Mth.approachDegrees(pitch[h],(float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())),2);}
   if(headAction[h]==0&&headRest[h]==0&&t!=null&&danger.getAsInt()<2){if(h==2&&boss.distanceToSqr(t)>120)continue;headAction[h]=h==2?(boss.getRandom().nextBoolean()?1:2):(boss.getRandom().nextBoolean()?1:2);headAge[h]=0;boss.sound(h==0?"head_mor_charge":h==1?"head_fire_charge":"head_predator_bite");}
   if(h==2&&headAction[h]==3){if(!holding.getAsBoolean()){headAction[h]=4;headAge[h]=0;}continue;}if(h==2&&headAction[h]==4){if(++headAge[h]>=18){headAction[h]=0;headAge[h]=0;headRest[h]=100;}continue;}
   if(headAction[h]>0){headAge[h]++;positionHeads.run();int warning=h==2?32:headAction[h]==1?24:36;if(headAge[h]<warning&&boss.tickCount%4==0)boss.particle(h,boss.parts[h].position().add(0,1,0),4);if(headAge[h]==warning&&t!=null&&boss.candidate(t)&&boss.hasLineOfSight(t)){if(h<2&&headAction[h]==1){shot.fire(h,t.getEyePosition(),boss.parts[h].position().add(0,1,0));boss.sound(h==0?"head_mor_shot":"head_fireball");}else if(h==2&&GorynychPose.contact(headAction[h],headAge[h])&&boss.parts[h].getBoundingBox().inflate(.35).intersects(t.getBoundingBox())&&visible.test(boss.parts[h].position(),t.getEyePosition())){if(hit.apply(t,11,2)&&headAction[h]==2&&t instanceof ServerPlayer p&&boss.level().getGameTime()>=p.getPersistentData().getLong("GorynychGrabUntil"))grab.accept(p);}}
    if(h<2&&headAction[h]==2&&headAge[h]>=warning&&headAge[h]<warning+60){Vec3 from=boss.parts[h].position().add(0,1,0);double ry=Math.toRadians(yaw[h]);Vec3 direction=new Vec3(-Math.sin(ry),0,Math.cos(ry));if(boss.tickCount%4==0)for(int i=1;i<=18;i++)boss.particle(h,from.add(direction.scale(i)),2);if(boss.tickCount%10==0)for(var target:ts){var d=target.getEyePosition().subtract(from);double dot=d.normalize().dot(direction);if(d.length()<22&&dot>(h==0?.98:.88)&&visible.test(from,target.getEyePosition()))hit.apply(target,4,h);}if(headAge[h]==warning){boss.sound(h==0?"head_mor_shot":"head_fire_breath");if(t!=null)boss.cloud(h,t.position(),3);}}
    if(headAge[h]>warning+(h<2&&headAction[h]==2?75:22)&&headAction[h]!=3){headAction[h]=0;headRest[h]=h==2?100:h==0?400:480;headAge[h]=0;}
   }
  }}
}
