package org.slavicmyths.entity.boss.nether.islands;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.burningislands.IslandsSounds;
import org.slavicmyths.burningislands.MagmaCombat;
import org.slavicmyths.burningislands.MagmaCombat.Action;

/** Native cast timing, hit journal and spatial effects. Encounter and participant ownership stay native. */
final class MagmaAttackExecution {
 private final IslandsMob owner;
 private int age;
 private double castReach=18;
 private Vec3 origin=Vec3.ZERO,forward=new Vec3(0,0,1);
 private final Set<UUID> struck=new HashSet<>();
 MagmaAttackExecution(IslandsMob owner){this.owner=owner;}
 void begin(){age=0;struck.clear();origin=owner.position();castReach=owner.getTarget()==null?18:Math.clamp(owner.distanceTo(owner.getTarget()),18,128);forward=owner.getTarget()==null?owner.getLookAngle().multiply(1,0,1).normalize():owner.getTarget().position().subtract(origin).multiply(1,0,1).normalize();}
 void clear(){age=0;struck.clear();}
 void tick(LivingEntity target){
   owner.getNavigation().stop();age++;
   telegraph();
   // Loss of target cancels hostile casts; phase/warning poses may finish harmlessly.
   if(target==null&&owner.action()!=Action.PHASE&&owner.action()!=Action.WARN){owner.cancelCast();return;}
   if(owner.boss()&&age==owner.action().release&&owner.action()!=Action.PHASE&&owner.action()!=Action.WARN&&owner.action()!=Action.WAKE&&owner.action()!=Action.IDLE)owner.playSound(IslandsSounds.get(owner.action().name().toLowerCase(java.util.Locale.ROOT)+"_release"),.75F,1);
   perform();
   if(age>=owner.action().duration){boolean heavy=owner.action().heavy();owner.cancelCast();owner.finishCast(heavy);}
 }
 private Vec3 point(double f,double side){return origin.add(forward.scale(f)).add(-forward.z*side,0,forward.x*side);}
 private void mark(ServerLevel s,Vec3 p){BlockPos b=BlockPos.containing(p);if(s.hasChunkAt(b))s.sendParticles(ParticleTypes.SMALL_FLAME,p.x,p.y+.1,p.z,1,0,0,0,0);}
 private void telegraph(){
  if(!(owner.level() instanceof ServerLevel s)||age%4!=0)return;
  if(owner.action()==Action.RING&&age>=37&&age<=68){for(int i=0;i<48;i++){double a=i*Math.PI/24;double r=MagmaCombat.ring(age+4);mark(s,origin.add(Math.cos(a)*r,0,Math.sin(a)*r));}return;}
  if(age>=owner.action().release)return;
  switch(owner.action()){
   case FRACTURE->{for(double a:new double[]{-.35,0,.35})for(int f=2;f<=22;f+=2)mark(s,point(f,Math.tan(a)*f));}
   case ERUPTION->{for(int pulse=0;pulse<3;pulse++)for(int i=0;i<12;i++){double a=i*Math.PI/6;mark(s,point(5+6*pulse+Math.cos(a)*2.2,Math.sin(a)*2.2));}}
   case RING->{for(int i=0;i<32;i++){double a=i*Math.PI/16;mark(s,origin.add(Math.cos(a)*2,0,Math.sin(a)*2));}}
   case PULL->{for(int i=0;i<16;i++){double a=i*Math.PI/8;mark(s,origin.add(Math.cos(a)*10,0,Math.sin(a)*10));}}
   case HANDS->{for(int f=2;f<=castReach;f+=2)mark(s,point(f,0));}
   case CLAWS,WARN,WAKE,PHASE->s.sendParticles(ParticleTypes.ASH,owner.getX(),owner.getY()+owner.getBbHeight()*.65,owner.getZ(),4,.6,.3,.6,.01);
   default->{}
  }
 }
 private List<LivingEntity> castVictims(){
  var result=new ArrayList<LivingEntity>();if(!(owner.level() instanceof ServerLevel server))return result;
  double radius=owner.boss()?128:5;
  for(UUID id:owner.participantIds())if(server.getEntity(id) instanceof LivingEntity e&&e.position().distanceToSqr(origin)<=radius*radius&&owner.castVictim(e))result.add(e);
  return result;
 }
 private void perform(){
  Action a=owner.action();boolean hit=age==a.release||a==Action.ERUPTION&&(age==39||age==47)||a==Action.RING&&age>=37&&age<=68;
  if(a==Action.PULL&&age>=27&&age<=34){pull();return;}
  if(!hit||a.damage==0)return;
  for(var e:castVictims()){
   Vec3 d=e.position().subtract(origin);double f=d.dot(forward),side=d.x*(-forward.z)+d.z*forward.x;
   if(Math.abs(d.y)>2.5)continue;
   boolean in=switch(a){
    case CLAWS->d.horizontalDistance()<(owner.boss()?5:owner.getBbWidth()+e.getBbWidth()+1)&&f>0;
    case FRACTURE->MagmaCombat.fracture(f,side);
    case HANDS->f>1&&f<castReach+1&&Math.abs(side)<1;
    case ERUPTION->MagmaCombat.eruption(f,side,(age-31)/8);
    case RING->Math.abs(d.horizontalDistance()-MagmaCombat.ring(age))<.7&&Math.abs(d.y)<.65;
    default->false;
   };
   // Each cast can hit a participant once, including the three eruption pulses.
   if(in&&struck.add(e.getUUID())){
    float raw=owner.boss()?a.damage:(float)owner.getAttributeValue(Attributes.ATTACK_DAMAGE);
    // Vanilla mobAttack scales difficulty once in Player.hurt, then applies armor.
    e.hurt(owner.damageSources().mobAttack(owner),raw);
   }
  }
 }
 private void pull(){for(var e:owner.level().getEntitiesOfClass(LivingEntity.class,owner.getBoundingBox().inflate(10,2,10),owner::castVictim)){
  Vec3 delta=origin.subtract(e.position()).multiply(1,0,1);if(delta.lengthSqr()<9||delta.lengthSqr()>100)continue;
  Vec3 force=delta.normalize().scale(.04),next=e.position().add(e.getDeltaMovement().multiply(6,0,6)).add(force.scale(6));BlockPos b=BlockPos.containing(next);
  // Check every traversed quarter-block, not only an endpoint across a lava gap.
  boolean safe=true;for(int i=1;i<=4;i++){BlockPos q=BlockPos.containing(e.position().lerp(next,i/4.0));if(!owner.level().hasChunkAt(q)||!owner.level().getWorldBorder().isWithinBounds(q)||!owner.level().getFluidState(q).isEmpty()||!owner.level().getFluidState(q.below()).isEmpty()||!owner.level().getBlockState(q.below()).isFaceSturdy(owner.level(),q.below(),Direction.UP)){safe=false;break;}}
  if(safe){for(int dx=-2;dx<=2&&safe;dx++)for(int dz=-2;dz<=2;dz++){var q=b.offset(dx,0,dz);if(!owner.level().hasChunkAt(q)||!owner.level().getFluidState(q.below()).isEmpty()||!owner.level().getBlockState(q.below()).isFaceSturdy(owner.level(),q.below(),Direction.UP)){safe=false;break;}}}
  if(safe&&owner.level().noCollision(e,e.getBoundingBox().move(next.subtract(e.position()))))e.push(force.x,0,force.z);
 }}
}
