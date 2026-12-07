package org.slavicmyths.entity.boss.underground.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import org.slavicmyths.entity.boss.underground.*;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;
import org.slavicmyths.underground.UndergroundMobs;
import static org.slavicmyths.entity.boss.underground.combat.UndergroundAttackHooks.*;

/** Owns Kladovik's attack-specific state, preparation and effects. Native clocks and recovery stay in the entity. */
public final class KladovikCombat {
 private Vec3 emerge,start;
 private boolean safeEmerge,doubleThrow;
 private final List<BlockPos> spikePoints=new ArrayList<>();
 public void prepare(Kladovik boss,Action selected,Predicate<BlockPos> safe,BiConsumer<Action,Integer> begin,DoubleSupplier random){if(selected==Action.COIN_WAVE)begin.accept(Action.COIN_WAVE,25);else if(selected==Action.SPIKES){spikePoints.clear();var dir=aimDirection(boss,boss.getTarget().position());for(int n=2;n<=6;n+=2){var p=BlockPos.containing(boss.position().add(dir.scale(n)));if(safe.test(p)&&hasClearLine(boss,boss.position().add(0,.5,0),p.getCenter()))spikePoints.add(p);}if(!spikePoints.isEmpty())begin.accept(Action.SPIKES,38);}
  else if(selected==Action.BURROW){start=boss.position();emerge=start;safeEmerge=false;for(int i=0;i<12;i++){double angle=i*Math.PI/6;var p=BlockPos.containing(boss.getTarget().position().add(Math.cos(angle)*2.5,0,Math.sin(angle)*2.5));var path=boss.getNavigation().createPath(p,0);if(safe.test(p)&&Math.abs(p.getY()-boss.getY())<.6&&hasClearLine(boss,boss.position().add(0,.8,0),p.getCenter())&&path!=null&&path.canReach()){emerge=new Vec3(p.getX()+.5,p.getY(),p.getZ()+.5);safeEmerge=true;break;}}begin.accept(Action.BURROW,90);}
  else if(selected==Action.THROW){doubleThrow=boss.raged()&&(float)random.getAsDouble()<.25;begin.accept(Action.THROW,doubleThrow?38:28);}else if(selected==Action.MELEE)begin.accept(Action.MELEE,24);
 }
 private static Vec3 aimDirection(Kladovik boss,Vec3 p){return new Vec3(p.x-boss.getX(),0,p.z-boss.getZ()).normalize();}
 private static boolean hasClearLine(Kladovik boss,Vec3 a,Vec3 b){return boss.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getType()==HitResult.Type.MISS;}
 public void execute(Kladovik boss,Action action,IntSupplier elapsed,IntSupplier duration,Predicate<LivingEntity> valid,Melee melee,Sound sound,BiConsumer<Vec3,Integer> dust,Ring ring,Victims victims,Finish finish,Consumer<Boolean> physics){switch(action){
  case MELEE->{if(elapsed.getAsInt()==7)melee.apply(6,2.5);if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.MELEE,8,8);}
  case THROW->{if(elapsed.getAsInt()==16||doubleThrow&&elapsed.getAsInt()==24){throwStone(boss,valid);sound.play("stone",1);}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.THROW,100,10);}
  case BURROW->{if(elapsed.getAsInt()==1)sound.play("burrow",1);if(elapsed.getAsInt()<20&&elapsed.getAsInt()%5==0)dust.accept(boss.position(),2);if(elapsed.getAsInt()==20)physics.accept(true);if(elapsed.getAsInt()>=20&&elapsed.getAsInt()<60){if(safeEmerge){Vec3 p=start.lerp(emerge,Math.min(1,(elapsed.getAsInt()-20)/30.0));boss.setPos(p.x,p.y,p.z);}if(elapsed.getAsInt()%5==0)dust.accept(boss.position(),2);}if(elapsed.getAsInt()>=60&&elapsed.getAsInt()<75&&elapsed.getAsInt()%5==0)dust.accept(boss.position(),4);if(elapsed.getAsInt()==75){physics.accept(false);sound.play("impact",1);}if(elapsed.getAsInt()==80&&safeEmerge){for(var t:victims.find(boss.position(),1.6)){if(t.hurt(boss.damageSources().mobAttack(boss),9))t.push(0,.28,0);}dust.accept(boss.position(),8);}if(elapsed.getAsInt()==duration.getAsInt()){physics.accept(false);finish.apply(Action.BURROW,boss.raged()?200:270,20);}}
  case SPIKES->{if(elapsed.getAsInt()>=8&&elapsed.getAsInt()<26&&elapsed.getAsInt()%6==0)for(var p:spikePoints)dust.accept(p.getCenter().add(0,-.5,0),2);if(elapsed.getAsInt()==26){Set<UUID> hit=new HashSet<>();for(var p:spikePoints){var fx=UndergroundMobs.SPIKE.get().create(boss.level());if(fx!=null){fx.owner=boss.getUUID();fx.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);boss.level().addFreshEntity(fx);}for(var t:victims.find(new Vec3(p.getX()+.5,p.getY(),p.getZ()+.5),.85))if(hit.add(t.getUUID())){t.hurt(boss.damageSources().mobAttack(boss),6);t.push(0,.2,0);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,0));}}sound.play("impact",1);}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.SPIKES,250,16);}
  case COIN_WAVE->{if(elapsed.getAsInt()==1){sound.play("coins",.8F);ring.apply(4,20);}if(elapsed.getAsInt()==20){for(var t:victims.find(boss.position(),4)){t.hurt(boss.damageSources().mobAttack(boss),1);Vec3 v=t.position().subtract(boss.position()).normalize();t.push(v.x*.8,.15,v.z*.8);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0));}dust.accept(boss.position(),24);}if(elapsed.getAsInt()==duration.getAsInt())finish.apply(Action.COIN_WAVE,boss.raged()?240:320,16);}
  default->{}
 }}
 private static void throwStone(Kladovik boss,Predicate<LivingEntity> valid){var t=boss.getTarget();if(!valid.test(t)||!boss.hasLineOfSight(t))return;var stone=new ThrownStone(boss.level(),boss);Vec3 from=boss.position().add(boss.getLookAngle().scale(.55)).add(0,boss.getBbHeight()*.72,0);stone.setPos(from);Vec3 v=t.getEyePosition().subtract(from);stone.shoot(v.x,v.y+v.length()*.035,v.z,.9F,1);boss.level().addFreshEntity(stone);}
 public void restorePosition(Kladovik boss,Predicate<BlockPos> safe){if(start!=null&&safe.test(BlockPos.containing(start)))boss.setPos(start);}
 public void discardOwned(Kladovik boss){if(!boss.level().isClientSide){for(var s:boss.level().getEntitiesOfClass(ThrownStone.class,boss.getBoundingBox().inflate(40),s->s.getOwner()==boss))s.discard();for(var s:boss.level().getEntitiesOfClass(StoneSpike.class,boss.getBoundingBox().inflate(40),s->boss.getUUID().equals(s.owner)))s.discard();}}
}
