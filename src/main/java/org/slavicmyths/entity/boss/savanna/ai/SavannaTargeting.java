package org.slavicmyths.entity.boss.savanna.ai;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** Common native admission and resolution. Species-specific exclusions and threat history remain on owners. */
public final class SavannaTargeting {
 private SavannaTargeting(){}
 public static boolean ordinary(Mob owner,LivingEntity x,Predicate<LivingEntity> species){
  return x!=null&&x!=owner&&x.isAlive()&&x.level()==owner.level()&&species.test(x)
      &&(!(x instanceof Player p)||!p.isCreative()&&!p.isSpectator())&&!owner.isAlliedTo(x)&&owner.canAttack(x);
 }
 public static boolean poisonTarget(Mob owner,LivingEntity x,Predicate<LivingEntity> poison){
  return x!=null&&x!=owner&&x.level()==owner.level()&&poison.test(x)&&!owner.isAlliedTo(x)&&owner.canAttack(x);
 }
 public static List<LivingEntity> nearby(Mob owner,ServerLevel w,Predicate<LivingEntity> valid){
  return w.getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(64),
      x->valid.test(x)&&(x instanceof Player||x==owner.getTarget())&&owner.distanceToSqr(x)<=4096);
 }
 public static LivingEntity resolve(ServerLevel w,UUID id,Predicate<LivingEntity> valid){
  return id!=null&&w.getEntity(id) instanceof LivingEntity x&&valid.test(x)?x:null;
 }
}
