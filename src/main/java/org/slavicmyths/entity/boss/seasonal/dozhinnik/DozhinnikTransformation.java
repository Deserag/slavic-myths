package org.slavicmyths.entity.boss.seasonal.dozhinnik;

import java.util.function.IntConsumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import org.slavicmyths.dozhinnik.DozhinnikTerrain;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

/** Native growth sequence; original sync writes and phase reset are owner callbacks. */
final class DozhinnikTransformation {
 private final DozhinnikBoss owner;
 private final Runnable clear,stats,finish;
 private final IntConsumer growth,phase;
 DozhinnikTransformation(DozhinnikBoss owner,Runnable clear,Runnable stats,Runnable finish,IntConsumer growth,IntConsumer phase){
  this.owner=owner;this.clear=clear;this.stats=stats;this.finish=finish;this.growth=growth;this.phase=phase;
 }
 void transform(ServerLevel w){
  int g=owner.growth();
  if(g==0&&owner.skill()!=Skill.NONE)clear.run();
  if(!org.slavicmyths.entity.boss.seasonal.ai.SeasonalMovement.fullSizeSpace(owner,w,owner.position())){
   if(g>0){growth.accept(0);DozhinnikTerrain.get(w).end(w,owner.getUUID());}
   // Do not stop a previously accepted path each tick. No wall destruction or forced teleport.
   if(owner.tickCount%10==0)org.slavicmyths.entity.boss.seasonal.ai.SeasonalMovement.seekClearance(owner,w);
   return;
  }
  owner.getNavigation().stop();owner.setDeltaMovement(0,owner.getDeltaMovement().y,0);
  if(g==0){clear.run();DozhinnikTerrain.get(w).end(w,owner.getUUID());growth.accept(1);return;}
  if(g<TRANSFORM){growth.accept(g+1);if(g%5==0){w.sendParticles(ParticleTypes.POOF,owner.getX(),owner.getY()+g*.08,owner.getZ(),24,1.2,1.1,1.2,.055);if(g%15==0)owner.playSound(SoundEvents.WOOD_BREAK,1.4F,.7F);}return;}
  phase.accept(2);growth.accept(0);stats.run();finish.run();owner.playSound(SoundEvents.STONE_BREAK,2.4F,.5F);
  w.sendParticles(ParticleTypes.POOF,owner.getX(),owner.getY()+3,owner.getZ(),70,2,2.3,2,.07);
 }
}
