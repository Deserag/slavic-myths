package org.slavicmyths.entity.boss.nether.islands;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.burningislands.IslandsContent.Kind;
import org.slavicmyths.burningislands.MagmaCombat.Action;

/** Authoritative retaliation and participant membership, including bounded nonrecursive alarms. */
final class IslandsThreat {
 private final IslandsMob owner;
 private int anger,alarmCooldown;
 private UUID provoker;
 private final Set<UUID> participants=new HashSet<>();
 IslandsThreat(IslandsMob owner){this.owner=owner;}
 int anger(){return anger;}
 int alarmCooldown(){return alarmCooldown;}
 UUID provoker(){return provoker;}
 Iterable<UUID> participantIds(){return participants;}
 void restore(int anger,int alarmCooldown,UUID provoker){
  this.anger=anger;this.alarmCooldown=alarmCooldown;this.provoker=provoker;if(provoker!=null)participants.add(provoker);
 }
 void tickAlarm(){if(alarmCooldown>0)alarmCooldown--;}
 void remember(LivingEntity attacker){provoker=attacker.getUUID();anger=600;if(participants.size()<16)participants.add(provoker);owner.setTarget(attacker);}
 void alarm(LivingEntity attacker){
  if((owner.kind==Kind.HEAT_SALAMANDER||owner.kind==Kind.SLAG_CRAB)&&alarmCooldown==0){
   alarmCooldown=200;
   // A loaded-entity query only. Recipients never call hurt()/alarm: no recursive cascade.
   int accepted=0;
   for(var neighbor:owner.level().getEntitiesOfClass(IslandsMob.class,owner.getBoundingBox().inflate(16),m->m!=owner&&m.getType()==owner.getType()&&m.isAlive()&&m.distanceToSqr(owner)<=256&&m.canAttack(attacker)&&!m.isAlliedTo(attacker))){
    if(accepted++>=32)break;
    if(neighbor.threat().anger==0){neighbor.threat().remember(attacker);neighbor.threat().alarmCooldown=200;neighbor.begin(Action.WARN);}
   }
  }

 }
 LivingEntity tickTarget(){
  if(anger>0)anger--;
  if(owner.boss()&&anger>0&&owner.getTarget()!=null&&owner.getTarget().isAlive()&&owner.canAttack(owner.getTarget())&&owner.distanceToSqr(owner.getTarget())<=128*128&&loadedSight(owner.getTarget()))anger=Math.max(anger,100);
  if(anger==0){owner.setTarget(null);provoker=null;participants.clear();}
  if(owner.getTarget()==null&&anger>0&&provoker!=null&&owner.level() instanceof ServerLevel s&&s.getEntity(provoker) instanceof LivingEntity a&&a.isAlive()&&owner.distanceToSqr(a)<=(owner.boss()?128*128:32*32)&&owner.canAttack(a))owner.setTarget(a);
  var target=owner.getTarget();
  if(target!=null&&(!target.isAlive()||!owner.canAttack(target)||owner.distanceToSqr(target)>(owner.boss()?128*128:32*32))){owner.setTarget(null);target=null;}

  return target;
 }
 boolean castVictim(LivingEntity e){return e!=owner&&e.isAlive()&&participants.contains(e.getUUID())&&owner.canAttack(e)&&!owner.isAlliedTo(e)&&loadedSight(e);}
 boolean loadedSight(LivingEntity target){
  double distance=owner.distanceTo(target);if(distance>128)return false;
  // Conservative loaded rectangle includes every ray voxel, including diagonal chunk corners.
  for(int cx=net.minecraft.util.Mth.floor(Math.min(owner.getX(),target.getX()))>>4;cx<=(net.minecraft.util.Mth.floor(Math.max(owner.getX(),target.getX()))>>4);cx++)
   for(int cz=net.minecraft.util.Mth.floor(Math.min(owner.getZ(),target.getZ()))>>4;cz<=(net.minecraft.util.Mth.floor(Math.max(owner.getZ(),target.getZ()))>>4);cz++)if(!owner.level().hasChunk(cx,cz))return false;
  return owner.hasLineOfSight(target);
 }
}
