package org.slavicmyths.entity.boss.nether.cinder;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.slavicmyths.blackcinder.CinderContent.Kind;

/** Native Ash Spirit provocation and expiring retaliation, with original persisted state. */
final class CinderThreat {
 private final CinderMob owner;
 private int anger;
 private UUID provoker;
 CinderThreat(CinderMob owner){this.owner=owner;}
 void provoke(LivingEntity attacker){anger=400;provoker=attacker.getUUID();owner.setTarget(attacker);}
 int anger(){return anger;}
 UUID provoker(){return provoker;}
 void restore(int anger,UUID provoker){this.anger=anger;this.provoker=provoker;}
 void tick(){
  if(owner.kind==Kind.ASH_SPIRIT&&anger>0&&--anger==0)owner.setTarget(null);
  if(owner.kind==Kind.ASH_SPIRIT&&anger==0)owner.setTarget(null);
  if(owner.kind==Kind.ASH_SPIRIT&&anger>0&&owner.getTarget()==null&&provoker!=null&&owner.level() instanceof ServerLevel server&&server.getEntity(provoker) instanceof LivingEntity attacker&&attacker.isAlive()&&owner.distanceToSqr(attacker)<32*32&&owner.canAttack(attacker))owner.setTarget(attacker);
 }
}
