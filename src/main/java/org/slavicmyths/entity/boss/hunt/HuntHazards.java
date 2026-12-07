package org.slavicmyths.entity.boss.hunt;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;

/** Native Ovinnik trail and Volkolak prey marks; clocks and damage admission unchanged. */
final class HuntHazards {
 private final HuntMob mob;
 private final Map<UUID,Long> prey=new HashMap<>(),trailHits=new HashMap<>();
 private final List<Trail> trail=new ArrayList<>();
 private static final class Trail{final Vec3 pos;final long until;Trail(Vec3 p,long until){pos=p;this.until=until;}}
 HuntHazards(HuntMob mob){this.mob=mob;}
 void mark(UUID id,long until){prey.put(id,until);}
 boolean marked(UUID id){return prey.containsKey(id);}
 void addTrail(Vec3 p,long until){trail.add(new Trail(p,until));}
 void tick(){
  if(mob.tickCount%5==0){prey.entrySet().removeIf(e->e.getValue()<=mob.level().getGameTime());trail.removeIf(t->t.until<=mob.level().getGameTime());trailHits.entrySet().removeIf(e->e.getValue()+40<mob.level().getGameTime());
   for(Trail t:trail){((ServerLevel)mob.level()).sendParticles(ParticleTypes.SMOKE,t.pos.x,t.pos.y+.1,t.pos.z,1,.1,0,.1,.01);for(Player p:mob.level().getEntitiesOfClass(Player.class,new AABB(t.pos.x-.6,t.pos.y-.2,t.pos.z-.6,t.pos.x+.6,t.pos.y+.5,t.pos.z+.6)))if(!p.isCreative()&&!p.isSpectator()&&mob.level().getGameTime()>=trailHits.getOrDefault(p.getUUID(),0L)&&mob.clearLine(t.pos.add(0,.2,0),p.position().add(0,.2,0))){p.hurt(org.slavicmyths.combat.MythDamageSources.caused("ovinnik_trail",mob),mob.wetRain()?1.7F:2);trailHits.put(p.getUUID(),mob.level().getGameTime()+20);}}
  }
 }
}
