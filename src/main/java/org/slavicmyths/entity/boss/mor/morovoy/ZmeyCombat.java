package org.slavicmyths.entity.boss.mor.morovoy;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.mor.morovoy.ai.ZmeyAttackTimeline;
import org.slavicmyths.entity.boss.mor.morovoy.geometry.ZmeyCombatGeometry;
import org.slavicmyths.morovoy.MorovoyFireZmeyContent;

/** Per-Zmey native combat executor; the entity retains synced state and flight callbacks. */
final class ZmeyCombat implements ZmeyAttackTimeline.Host<LivingEntity> {
 private final MorovoyFireZmey boss;
 private UUID grabbed;
 private int grabTicks;
 ZmeyCombat(MorovoyFireZmey boss){this.boss=boss;}
 void clearGrab(){grabbed=null;grabTicks=0;}
 boolean grabbing(){return grabTicks>0;}
 void execute(LivingEntity target,int age){ZmeyAttackTimeline.execute(this,target,age);}
 @Override public int action(){return boss.action();}
 @Override public void move(LivingEntity target,boolean dive){boss.moveInAir(target,dive);}
 @Override public void wingField(int element){MorovoyZmeyField.spawn((ServerLevel)boss.level(),boss,element,boss.position().add(0,-Math.min(6,boss.getY()-boss.anchor().y),0),50);}
 @Override public void tryGrab(LivingEntity target){if(org.slavicmyths.combat.CombatTargeting.canControl(boss,target)&&!target.isBlocking()&&target.distanceToSqr(boss)<=18&&boss.hasLineOfSight(target)&&boss.canDamage(target)){grabbed=target.getUUID();grabTicks=14;}}
 @Override public void bolt(LivingEntity target,int element){if(!boss.hasLineOfSight(target)||!(boss.level() instanceof ServerLevel world))return;MorovoyZmeyBolt bolt=MorovoyFireZmeyContent.BOLT.get().create(world);if(bolt==null)return;Vec3 from=boss.mouth(element),aim=target.getEyePosition().subtract(from).normalize();bolt.configure(boss,element);bolt.setPos(from);bolt.shoot(aim.x,aim.y,aim.z,element==0?1.1f:1.4f,.6f);world.addFreshEntity(bolt);boss.particles(element,from,15);}
 @Override public boolean strike(LivingEntity target,int element,boolean tail){if(!boss.hasLineOfSight(target))return false;float yaw=boss.getYRot()*(float)Math.PI/180f;Vec3 center=tail?ZmeyCombatGeometry.tail(yaw,boss.position(),element):boss.mouth(element);double range=tail?6.5:3.5;if(target.distanceToSqr(center)>range*range)return false;boolean hit=target.hurt(boss.damageSources().mobAttack(boss),tail?26:32);if(hit){if(tail)target.knockback(1.15D,boss.getX()-target.getX(),boss.getZ()-target.getZ());if(element==0)target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,75));else target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,35));}return hit;}
 void tickGrab(){grabTicks--;if(!(boss.level() instanceof ServerLevel world)||grabbed==null)return;net.minecraft.world.entity.Entity entity=world.getEntity(grabbed);if(!(entity instanceof LivingEntity victim)||!boss.canDamage(victim)||victim.isBlocking()||!org.slavicmyths.combat.CombatTargeting.canControl(boss,victim)||!boss.hasLineOfSight(victim)||boss.distanceToSqr(victim)>36){grabTicks=0;grabbed=null;return;}if(grabTicks%5==0){Vec3 pull=boss.mouth(boss.action()==MorovoyFireZmey.BITE_MOR?0:1).subtract(victim.position());victim.setDeltaMovement(victim.getDeltaMovement().add(pull.normalize().scale(.22)));victim.hurt(boss.damageSources().mobAttack(boss),4);}}
}
