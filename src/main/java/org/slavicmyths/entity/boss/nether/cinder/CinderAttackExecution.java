package org.slavicmyths.entity.boss.nether.cinder;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.blackcinder.CinderContent.Kind;
import org.slavicmyths.blackcinder.CinderDamage;
import org.slavicmyths.blackcinder.CinderSounds;
import org.slavicmyths.blackcinder.CinderWorldgen;
import org.slavicmyths.entity.boss.nether.cinder.CinderMob.Action;
import static org.slavicmyths.entity.boss.nether.cinder.rules.CinderActionRules.*;

/** Authoritative transient attack age, aim, hit journal and smoke velocity. */
final class CinderAttackExecution {
 private final CinderMob owner;
 private int age;
 private Vec3 aim=Vec3.ZERO,smokeVelocity=Vec3.ZERO;
 private final Set<UUID> struck=new HashSet<>();
 CinderAttackExecution(CinderMob owner){this.owner=owner;}
 void begin(Action a){age=0;struck.clear();owner.setDeltaMovement(Vec3.ZERO);smokeVelocity=Vec3.ZERO;aim=owner.getTarget()==null?owner.position():owner.kind==Kind.ZHARENITSA&&a==Action.COAL?owner.getTarget().getEyePosition():owner.getTarget().position();}
 void clearSmoke(){smokeVelocity=Vec3.ZERO;}
 void tick(){
   owner.getNavigation().stop();age++;telegraph();
   if(age==windup(owner.action()))impact();
   if(owner.action()==Action.RING&&age>=windup(owner.action()))ring();
   if(owner.action()==Action.VORTEX&&age>=windup(owner.action())&&age%10==0)vortex();
   if(owner.action()==Action.BITE&&age>windup(owner.action())&&age<windup(owner.action())+8){if(owner.horizontalCollision||!owner.safe(owner.position().add(owner.getDeltaMovement()),true))owner.setDeltaMovement(Vec3.ZERO);else bite();}
   if(owner.action()==Action.SMOKE&&age>windup(owner.action())){if(age<windup(owner.action())+8&&owner.safe(owner.position().add(smokeVelocity),false)){owner.setDeltaMovement(smokeVelocity);owner.hurtMarked=true;}else owner.setDeltaMovement(Vec3.ZERO);}
   if(age>=duration(owner.action())){owner.completeAttack();}
 }
 private void telegraph(){if(!(owner.level() instanceof ServerLevel s)||age%4!=0||age>windup(owner.action()))return;
  if(owner.action()==Action.SPIKES)for(int i=0;i<6;i++){Vec3 p=spikePoint(i);s.sendParticles(ParticleTypes.ASH,p.x,p.y+.15,p.z,5,.25,.05,.25,.01);}
  else if(owner.action()==Action.RING)for(int i=0;i<24;i++){double a=i*Math.PI/12;s.sendParticles(ParticleTypes.SMALL_FLAME,owner.getX()+Math.cos(a)*2,owner.floorY()+.1,owner.getZ()+Math.sin(a)*2,1,0,0,0,0);}
  else s.sendParticles(ParticleTypes.ASH,owner.getX(),owner.getY()+1,owner.getZ(),5,.5,.5,.5,.02);
 }
 private void shift(){for(int i=0;i<8;i++){var p=owner.position().add(owner.getRandom().nextInt(11)-5,0,owner.getRandom().nextInt(11)-5);if(owner.kind==Kind.ZHARENITSA){var b=BlockPos.containing(p);if(!owner.level().hasChunkAt(b))continue;for(int d=0;d<7;d++)if(owner.level().getBlockState(b.below(d+1)).isFaceSturdy(owner.level(),b.below(d+1),Direction.UP)){p=new Vec3(p.x,b.getY()-d,p.z);break;}}if((owner.homePosition()==null||p.distanceToSqr(Vec3.atCenterOf(owner.homePosition()))<24*24)&&owner.safe(p,owner.kind==Kind.ZHARENITSA)&&owner.pathClear(p)){if(owner.action()==Action.SMOKE){smokeVelocity=p.subtract(owner.position()).normalize().scale(.65);owner.setDeltaMovement(smokeVelocity);owner.hurtMarked=true;}else owner.teleportTo(p.x,p.y,p.z);return;}}}
 private Vec3 spikePoint(int i){if(i==0)return aim;double a=(i-1)*Math.PI*2/5;return aim.add(Math.cos(a)*3,0,Math.sin(a)*3);}
 private void impact(){if(owner.runeSilenceBlocks(owner.action()))return;switch(owner.action()){
  case BITE->{var direction=aim.subtract(owner.position()).multiply(1,0,1).normalize().scale(.85);if(owner.safe(owner.position().add(direction),true))owner.setDeltaMovement(direction.add(0,.08,0));bite();}
  case CLAW->area(owner.position(),3.2,11,true);
  case PULSE->{area(owner.position(),3.5,6,false);owner.playSound(CinderSounds.get("spirit_pulse"),.6F,1);}
  case SMOKE,SHIFT->shift();
  case COAL->{if(owner.getTarget()!=null&&owner.hasLineOfSight(owner.getTarget())&&owner.level() instanceof ServerLevel s){var shot=new CinderCoal(CinderWorldgen.COAL.get(),s);shot.setOwner(owner);shot.setPos(owner.getX(),owner.getEyeY()-.2,owner.getZ());var d=(owner.kind==Kind.ZHARENITSA?aim:owner.getTarget().getEyePosition()).subtract(shot.position());shot.shoot(d.x,d.y,d.z,.85F,0);s.addFreshEntity(shot);owner.playSound(CinderSounds.get("pekelnik_throw"),.7F,1);}}
  case SPIKES->{if(owner.level() instanceof ServerLevel s)for(int i=0;i<6;i++){var p=spikePoint(i);var b=BlockPos.containing(p);if(!s.hasChunkAt(b))continue;for(int dy=2;dy>=-3;dy--){var q=b.above(dy);if(s.isEmptyBlock(q)&&s.getBlockState(q.below()).isFaceSturdy(s,q.below(),Direction.UP)){var spike=new CinderSpike(CinderWorldgen.SPIKE.get(),s);spike.owner=owner.getUUID();spike.setPos(q.getX()+.5,q.getY(),q.getZ()+.5);s.addFreshEntity(spike);break;}}}}
  default->{}
 }}
 private void bite(){if(age==windup(Action.BITE))owner.playSound(CinderSounds.get("crawler_hit"),.55F,1);area(owner.position().add(owner.getLookAngle().multiply(1,0,1).normalize().scale(1.1)),1.8,9,true);}
 private void area(Vec3 center,double radius,float damage,boolean front){for(LivingEntity e:owner.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius,1,radius),this::validVictim)){var d=e.position().subtract(owner.position());if(e.position().distanceToSqr(center)>radius*radius||front&&owner.getLookAngle().multiply(1,0,1).normalize().dot(d.multiply(1,0,1).normalize())<.1)continue;if(struck.add(e.getUUID())&&e.hurt(owner.damageSources().mobAttack(owner),damage))e.knockback(.5,-d.x,-d.z);}}
 private boolean validVictim(LivingEntity e){return e!=owner&&owner.canAttack(e)&&!owner.isAlliedTo(e)&&owner.hasLineOfSight(e)&&!(e instanceof Player p&&(p.isCreative()||p.isSpectator()));}
 private void ring(){double radius=2+(age-windup(Action.RING))*.42;if(owner.level() instanceof ServerLevel s){for(int i=0;i<40;i++){double a=i*Math.PI/20;s.sendParticles(ParticleTypes.FLAME,owner.getX()+Math.cos(a)*radius,owner.floorY()+.15,owner.getZ()+Math.sin(a)*radius,1,0,0,0,0);}for(LivingEntity e:s.getEntitiesOfClass(LivingEntity.class,new AABB(owner.getX()-17,owner.floorY()-1,owner.getZ()-17,owner.getX()+17,owner.floorY()+2,owner.getZ()+17),this::validVictim)){double d=e.position().subtract(owner.position()).horizontalDistance();if(Math.abs(d-radius)<.7&&Math.abs(e.getY()-owner.floorY())<.65&&struck.add(e.getUUID()))e.hurt(CinderDamage.heat(owner,owner),15);}}}
 private void vortex(){if(!(owner.level() instanceof ServerLevel s)||!owner.second())return;for(int i=0;i<24;i++){double a=i*.8+age*.2;double r=2+i*.25;s.sendParticles(ParticleTypes.ASH,owner.getX()+Math.cos(a)*r,owner.getY()+i*.12,owner.getZ()+Math.sin(a)*r,1,0,0,0,0);}for(LivingEntity e:s.getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(8,3,8),this::validVictim)){var d=owner.position().subtract(e.position());if(d.lengthSqr()>64)continue;e.push(d.normalize().x*.06,0,d.normalize().z*.06);e.hurt(CinderDamage.heat(owner,owner),3.75F);}}
}
