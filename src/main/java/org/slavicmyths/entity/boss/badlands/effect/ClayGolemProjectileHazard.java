package org.slavicmyths.entity.boss.badlands.effect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.badlands.ClayGolem;

/** Native clay projectile state, collision, splash and particle lifecycle. */
public final class ClayGolemProjectileHazard {
 private final List<Shot> shots=new ArrayList<>();
 private static final class Shot {
  Vec3 pos,velocity;int remaining=50;final float damage;
  Shot(Vec3 p,Vec3 v,float d){pos=p;velocity=v;damage=d;}
 }
 public void clear(){shots.clear();}
 public void spawn(Vec3 p,Vec3 v,float damage){shots.add(new Shot(p,v,damage));}
 public void tick(ServerLevel w,ClayGolem boss,Predicate<ServerPlayer> valid,BiConsumer<ServerLevel,Vec3> dust){
  Iterator<Shot> it=shots.iterator();while(it.hasNext()){
   Shot s=it.next();Vec3 old=s.pos,next=old.add(s.velocity);s.velocity=s.velocity.add(0,-.045,0);
   if(--s.remaining<=0||!w.hasChunkAt(BlockPos.containing(next))){it.remove();continue;}
   var block=w.clip(new ClipContext(old,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss));
   boolean impact=block.getType()!=HitResult.Type.MISS;Vec3 at=impact?block.getLocation():next;
   for(ServerPlayer p:w.players())if(valid.test(p)&&p.getBoundingBox().inflate(.5).clip(old,at).isPresent()){impact=true;at=p.position();break;}
   if(impact){dust.accept(w,at);for(ServerPlayer p:w.players())if(valid.test(p)&&p.position().distanceToSqr(at)<=9&&w.clip(new ClipContext(at.add(0,.15,0),p.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss)).getType()==HitResult.Type.MISS)p.hurt(boss.damageSources().mobAttack(boss),s.damage);it.remove();}
   else{s.pos=next;w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TERRACOTTA.defaultBlockState()),next.x,next.y,next.z,12,.28,.28,.28,.015);}
  }
 }
}
