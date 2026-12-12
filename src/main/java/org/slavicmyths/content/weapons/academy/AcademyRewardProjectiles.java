package org.slavicmyths.content.weapons.academy;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyRewardProjectiles {
 public enum Kind { MOR, DREAM, RUNE, QUILL, FLASK, DAGGER, WAVE, AXE, SPEAR, HOMING }
 private static final Map<ServerPlayer,List<Bolt>> ACTIVE=new WeakHashMap<>();
 private static final class Bolt {
  final ServerLevel world;final AcademyRewardMode mode;final Kind kind;final float damage;final UUID target;final double speed;
  Vec3 pos,velocity;int remaining,delay;boolean returning;
  Bolt(ServerPlayer p,AcademyRewardMode mode,Kind kind,float damage,double speed,int life,int delay,Vec3 pos,Vec3 velocity,UUID target){
   world=p.serverLevel();this.mode=mode;this.kind=kind;this.damage=damage;this.speed=speed;remaining=life;this.delay=delay;this.pos=pos;this.velocity=velocity;this.target=target;
  }
 }
 public static boolean launch(ServerPlayer p,AcademyRewardMode mode,Kind kind,float damage,int range,int count,boolean homing){
  var bolts=ACTIVE.computeIfAbsent(p,k->new ArrayList<>());if(bolts.size()+count>32)return false;
  var target=homing?AcademyRewardCombat.aim(p,range):null;Vec3 a=p.getEyePosition();double speed=switch(kind){case FLASK->1.05;case HOMING->1.3;case AXE->1.35;case WAVE->1.5;default->1.9;};
  for(int i=0;i<count;i++){
   double spread=count==1?0:(i-(count-1)/2D)*(homing?.10:.115);
   Vec3 direction=p.getLookAngle().yRot((float)spread).normalize();
   if(kind==Kind.FLASK)direction=direction.add(0,.12,0).normalize();
   var start=a.add(direction.scale(.25));
   int delay=homing?i*5:0;bolts.add(new Bolt(p,mode,kind,damage,speed,(int)Math.ceil(range/speed)+2,delay,start,direction.scale(speed),target==null?null:target.getUUID()));
  }return true;
 }
 private static void particles(ServerPlayer p,Bolt b,Vec3 a,Vec3 z){
  int steps=Math.max(2,Math.min(7,(int)Math.ceil(a.distanceTo(z)*3)));
  for(int i=0;i<=steps;i++){Vec3 v=a.lerp(z,i/(double)steps);p.serverLevel().sendParticles(ParticleTypes.WITCH,v.x,v.y,v.z,1,.04,.04,.04,0);}
  var v=z;p.serverLevel().sendParticles(ParticleTypes.CRIT,v.x,v.y,v.z,b.kind==Kind.WAVE?5:2,.1,.1,.1,0);
  if(b.kind==Kind.MOR||b.kind==Kind.HOMING)p.serverLevel().sendParticles(ParticleTypes.DRAGON_BREATH,v.x,v.y,v.z,3,.12,.12,.12,.02);
  else if(b.kind==Kind.DREAM)p.serverLevel().sendParticles(ParticleTypes.ENCHANT,v.x,v.y,v.z,2,.15,.15,.15,0);
  else if(b.kind==Kind.RUNE)p.serverLevel().sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,2,.05,.05,.05,0);
  else if(b.kind==Kind.FLASK)p.serverLevel().sendParticles(ParticleTypes.ITEM_SLIME,v.x,v.y,v.z,2,.06,.06,.06,0);
 }
 private static void impact(ServerPlayer p,Bolt b,LivingEntity t,Vec3 at){
  if(b.kind==Kind.FLASK){AcademyRewardCombat.area(p,at,2.8,b.damage,0,false);return;}
  if(t==null)return;
  boolean landed=AcademyRewardCombat.hit(p,t,b.damage,b.mode);
  if(landed&&b.kind==Kind.DREAM&&AcademyRewardCombat.control(p,t))org.slavicmyths.entity.boss.end.academy.Drowsiness.accumulate(t);
 }
 private static boolean returning(Bolt b,Vec3 at){if(b.kind!=Kind.AXE||b.returning)return false;b.returning=true;b.remaining=36;b.pos=at;b.velocity=Vec3.ZERO;return true;}
 private static boolean tick(ServerPlayer p,Bolt b){
  if(!p.isAlive()||p.serverLevel()!=b.world||AcademyRewardState.active(p)!=b.mode)return false;
  if(b.delay>0){b.delay--;b.pos=p.getEyePosition();return true;}
  if(b.remaining--<=0){if(b.kind==Kind.FLASK)impact(p,b,null,b.pos);return returning(b,b.pos);}
  if(b.returning){
   Vec3 d=p.getEyePosition().subtract(b.pos);if(d.length()<1.25)return false;b.velocity=d.normalize().scale(1.7);
  }else if(b.kind==Kind.HOMING&&b.target!=null&&b.world.getEntity(b.target) instanceof LivingEntity t&&AcademyRewardCombat.enemy(p,t)){
   Vec3 d=t.getBoundingBox().getCenter().subtract(b.pos);if(d.lengthSqr()>.001)b.velocity=b.velocity.lerp(d.normalize().scale(b.speed),.28).normalize().scale(b.speed);
  }else if(b.kind==Kind.FLASK)b.velocity=b.velocity.add(0,-.035,0);
  Vec3 end=b.pos.add(b.velocity);if(!b.world.hasChunkAt(BlockPos.containing(end))||!b.world.getWorldBorder().isWithinBounds(BlockPos.containing(end)))return false;
  var block=b.world.clip(new ClipContext(b.pos,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));Vec3 stop=block.getLocation();LivingEntity victim=null;double best=b.pos.distanceToSqr(stop);
  for(var t:b.world.getEntitiesOfClass(LivingEntity.class,new AABB(b.pos,stop).inflate(.65),e->AcademyRewardCombat.enemy(p,e))){
   var h=t.getBoundingBox().inflate(b.kind==Kind.WAVE?.6:.22).clip(b.pos,stop);
   if(h.isPresent()&&b.pos.distanceToSqr(h.get())<=best){victim=t;best=b.pos.distanceToSqr(h.get());}
  }
  if(victim!=null){Vec3 contact=b.pos.add(b.velocity.normalize().scale(Math.sqrt(best)));particles(p,b,b.pos,contact);impact(p,b,victim,contact);return returning(b,contact);}
  particles(p,b,b.pos,stop);
  if(block.getType()!=HitResult.Type.MISS){if(b.kind==Kind.FLASK)impact(p,b,null,stop);return returning(b,stop);}
  b.pos=end;return true;
 }
 @SubscribeEvent public static void playerTick(PlayerTickEvent.Post e){if(e.getEntity() instanceof ServerPlayer p){var list=ACTIVE.get(p);if(list!=null){list.removeIf(b->!tick(p,b));if(list.isEmpty())ACTIVE.remove(p);}}}
 private AcademyRewardProjectiles(){}
}
