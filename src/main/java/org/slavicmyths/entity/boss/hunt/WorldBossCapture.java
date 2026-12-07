package org.slavicmyths.entity.boss.hunt;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.hunt.BossKind;
import org.slavicmyths.hunt.LikhoTargets;

/** Native Likho hold identity, hold clock, release and recovery admission. */
final class WorldBossCapture {
 private final WorldBoss boss;
 private UUID held;
 private int holdTicks;
 WorldBossCapture(WorldBoss boss){this.boss=boss;}
 void start(LivingEntity target){held=target.getUUID();holdTicks=0;}
 boolean tick(Vec3 heading){
  LivingEntity victim=heldEntity();
  if(victim==null||!LikhoTargets.allowed(boss,victim)||!victim.isAlive()||org.slavicmyths.combat.CreatureSafety.protectedPlayer(victim)||boss.distanceTo(victim)>5)return true;
  boss.getNavigation().stop();Vec3 desired=boss.position().add(heading.scale(1.4)).add(0,1.2,0);victim.setDeltaMovement(desired.subtract(victim.position()).scale(.25));victim.fallDistance=0;victim.hurtMarked=true;
  if(++holdTicks>=20){releaseHeld(true,heading);return true;}return false;
 }
 LivingEntity heldEntity(){if(held==null||boss.level().isClientSide)return null;Entity e=((ServerLevel)boss.level()).getEntity(held);return e instanceof LivingEntity?(LivingEntity)e:null;}
 void releaseHeld(boolean toss,Vec3 heading){LivingEntity p=heldEntity();held=null;holdTicks=0;if(p==null)return;p.fallDistance=0;p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,60,0,false,false));if(toss&&p.isAlive()&&(boss.kind()!=BossKind.LIKHO||LikhoTargets.allowed(boss,p))){p.hurt(boss.damageSources().mobAttack(boss),6);p.setDeltaMovement(heading.scale(.72).add(0,.35,0));p.hurtMarked=true;}}
}
