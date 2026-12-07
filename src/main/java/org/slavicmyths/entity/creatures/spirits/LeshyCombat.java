package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.slavicmyths.entity.creatures.spirits.LeshyEntity.Behavior;

/** Native Leshy ability timeline and transient execution state. */
final class LeshyCombat {
    private final LeshyEntity spirit;
    private final AttackTimeline attack=new AttackTimeline();
    private int vanished;private long nextEscape;private boolean roots;
    LeshyCombat(LeshyEntity spirit){this.spirit=spirit;}
    AttackTimeline timeline(){return attack;}
    boolean vanished(){return vanished>0;}
    long nextEscape(){return nextEscape;}
    void restore(long value){nextEscape=value;attack.cancel();vanished=0;spirit.setInvisible(false);}
 void tick(){
  if(vanished>0){spirit.getNavigation().stop();if(--vanished==0){spirit.setInvisible(false);spirit.setBehavior(Behavior.REPOSITION);}return;}
  if(spirit.getTarget()==null){attack.cancel();spirit.setInvisible(false);return;}
  if(attack.ready()){
   if(spirit.level().getGameTime()>=nextEscape&&spirit.attackable(spirit.getTarget(),20)){
    roots=true;attack.start(16,1,20,40);spirit.setBehavior(Behavior.ROOT_SNARE);spirit.voice("angry",.6F);spirit.particles(ParticleTypes.HAPPY_VILLAGER,10);nextEscape=spirit.level().getGameTime()+280;
   }else if(spirit.attackable(spirit.getTarget(),3)){roots=false;attack.start(18,1,20,35);spirit.setBehavior(Behavior.WOODLAND_STRIKE);spirit.voice("angry",.55F);}
   else{spirit.setBehavior(Behavior.CHASE);spirit.chase(1.05);return;}
  }
  if(attack.phase()==AttackTimeline.Phase.TELEGRAPH){spirit.faceTarget();spirit.getNavigation().stop();
   if(roots&&spirit.level() instanceof net.minecraft.server.level.ServerLevel server&&spirit.tickCount%4==0)server.sendParticles(ParticleTypes.COMPOSTER,spirit.getTarget().getX(),spirit.getTarget().getY()+.1,spirit.getTarget().getZ(),4,.6,.05,.6,0);
  }
  if(attack.tick()){
   if(roots&&spirit.attackable(spirit.getTarget(),20)){spirit.getTarget().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40));spirit.setBehavior(Behavior.FALSE_PRESENCE);
    // Two brief positional sound/particle decoys, no helper entities to leak.
    for(int i=0;i<2;i++){var p=spirit.getTarget().blockPosition().offset(i==0?-4:4,0,i==0?3:-3);if(spirit.level().hasChunkAt(p)){spirit.level().playSound(null,p,org.slavicmyths.registry.ModSounds.LESHY_AMBIENT.get(),net.minecraft.sounds.SoundSource.HOSTILE,.45F,.8F);if(spirit.level() instanceof net.minecraft.server.level.ServerLevel server)server.sendParticles(ParticleTypes.POOF,p.getX()+.5,p.getY()+1,p.getZ()+.5,8,.3,.6,.3,0);}}
   }else if(!roots)spirit.strikeTarget(8,3,.5F);
  }
  if(roots&&attack.phase()==AttackTimeline.Phase.RECOVERY&&attack.elapsed()==0){
   spirit.setBehavior(Behavior.VANISH);spirit.particles(ParticleTypes.POOF,12);spirit.setInvisible(true);vanished=16;
   for(int i=0;i<8;i++){double angle=spirit.getRandom().nextDouble()*Math.PI*2;int radius=8+spirit.getRandom().nextInt(9);var p=spirit.blockPosition().offset((int)(Math.cos(angle)*radius),0,(int)(Math.sin(angle)*radius));
    if(!spirit.level().hasChunkAt(p)||!spirit.level().getFluidState(p).isEmpty()||!spirit.level().getBlockState(p.below()).isSolid()||spirit.home!=null&&spirit.home.distSqr(p)>24*24)continue;
    if(spirit.randomTeleport(p.getX()+.5,p.getY(),p.getZ()+.5,true))break;
   }
  }
  if(attack.phase()==AttackTimeline.Phase.RECOVERY)spirit.getNavigation().stop();
 }
}
