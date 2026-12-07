package org.slavicmyths.entity.boss.hunt;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.hunt.ElementRules;
import org.slavicmyths.registry.ModEntities;

/** Native vortex, deflection, fire traces and projection lifetime. Shared trace/vortex hit journal retained. */
final class ElementHuntHazards {
 private final ElementHuntMob mob;
 private final Map<UUID,Long> hits=new HashMap<>();
 private final Set<UUID> deflected=new HashSet<>();
 private final List<Trace> traces=new ArrayList<>();
 private static final class Trace{Vec3 p;long until;Trace(Vec3 p,long t){this.p=p;until=t;}}
 private long copiesUntil;
 ElementHuntHazards(ElementHuntMob mob){this.mob=mob;}
 int traceCount(){return traces.size();}
 void addTrace(Vec3 p,long until){traces.add(new Trace(p,until));}
 void clearDeflected(){deflected.clear();}
 long copiesUntil(){return copiesUntil;}
 void restoreCopies(long until){copiesUntil=until;}
 void tick(){
  if(mob.tickCount%5==0){long now=mob.level().getGameTime();traces.removeIf(t->t.until<=now);hits.entrySet().removeIf(e->e.getValue()+40<now);for(Trace tr:traces){((ServerLevel)mob.level()).sendParticles(ParticleTypes.FLAME,tr.p.x,tr.p.y,tr.p.z,1,.2,.1,.2,.01);for(Player p:mob.level().getEntitiesOfClass(Player.class,new AABB(tr.p.x-.7,tr.p.y-.6,tr.p.z-.7,tr.p.x+.7,tr.p.y+.7,tr.p.z+.7),mob::valid))if(now>=hits.getOrDefault(p.getUUID(),0L)&&mob.clearLine(tr.p,p.getEyePosition(1))){p.hurt(org.slavicmyths.combat.MythDamageSources.caused("serpent_trail",mob),mob.fireDamage(2));hits.put(p.getUUID(),now+20);}}}
 }
 void vortex(int ticks){if(ticks%4==0)mob.ring(mob.position(),7,false,18);for(Player p:mob.players(7)){double d=mob.distanceTo(p);Vec3 pull=mob.position().subtract(p.position()).multiply(1,0,1).normalize().scale(ElementRules.pull(d));Vec3 v=p.getDeltaMovement().add(pull);double h=Math.sqrt(v.x*v.x+v.z*v.z);if(h>.45)v=new Vec3(v.x*.45/h,v.y,v.z*.45/h);p.setDeltaMovement(v);p.hurtMarked=true;
   if(d<1.5&&mob.level().getGameTime()>=hits.getOrDefault(p.getUUID(),0L)){p.hurt(mob.damageSources().mobAttack(mob),6);p.setDeltaMovement(p.position().subtract(mob.position()).multiply(1,0,1).normalize().scale(.65).add(0,.5,0));p.hurtMarked=true;hits.put(p.getUUID(),mob.level().getGameTime()+30);}}
  if(ticks%2==0)for(Projectile e:mob.level().getEntitiesOfClass(Projectile.class,mob.getBoundingBox().inflate(5),e->e.getOwner()!=mob&&(e instanceof AbstractArrow||e instanceof Snowball||e instanceof ThrownEgg)&&mob.distanceTo(e)<5))if(!deflected.contains(e.getUUID())&&mob.clearLine(mob.position().add(0,1,0),e.position())){Vec3 radial=e.position().subtract(mob.position()).multiply(1,0,1).normalize(),v=e.getDeltaMovement();if(v.dot(radial)>=0)continue;Vec3 side=new Vec3(-radial.z,v.y*.25,radial.x).normalize().scale(Math.max(.35,v.length()*.85));e.setDeltaMovement(side);e.hasImpulse=true;deflected.add(e.getUUID());}
 }
 void projections(){if(copiesUntil>mob.level().getGameTime())return;copiesUntil=mob.level().getGameTime()+70;for(int i=0;i<2;i++){SerpentProjection e=ModEntities.SERPENT_PROJECTION.get().create(mob.level());Vec3 offset=new Vec3(i==0?-2:2,0,1);if(e!=null&&mob.level().hasChunkAt(BlockPos.containing(mob.position().add(offset)))&&mob.level().noCollision(e,mob.getBoundingBox().move(offset))){e.parent=mob.getUUID();e.until=copiesUntil;e.drift=new Vec3(i==0?-.08:.08,.025,.04);e.moveTo(mob.getX()+offset.x,mob.getY(),mob.getZ()+1,mob.getYRot(),0);mob.level().addFreshEntity(e);}}mob.hazardParticles(ParticleTypes.FLAME,10);}
}
