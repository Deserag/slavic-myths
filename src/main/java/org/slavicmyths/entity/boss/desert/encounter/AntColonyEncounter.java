package org.slavicmyths.entity.boss.desert.encounter;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.desert.AntContent;
import org.slavicmyths.entity.boss.desert.AntMinionEntity;
import org.slavicmyths.entity.boss.desert.AntQueenEntity;
import org.slavicmyths.entity.boss.desert.sound.AntSounds;
import static org.slavicmyths.entity.boss.desert.rules.AntRules.*;

/** Colony ownership, member query and summon lifecycle. Entity attack callbacks remain native. */
public final class AntColonyEncounter {
    private AntColonyEncounter() {}

 public static List<AntMinionEntity> colony(AntQueenEntity queen,ServerLevel w){return w.getEntitiesOfClass(AntMinionEntity.class,queen.getBoundingBox().inflate(64),a->a.isAlive()&&queen.getUUID().equals(a.ownerId())&&!a.dispersing());}

 public static void summon(AntQueenEntity queen,ServerLevel w,boolean flying,Supplier<UUID> lockedTarget){int p=queen.battlePhase();long existing=colony(queen,w).stream().filter(a->a.kind()==(flying?FLYING:WORKER)).count();int wanted=Math.min(count(flying,p),Math.max(0,cap(flying,p)-(int)existing));int spawned=0;
  for(int i=0;i<wanted*6&&spawned<wanted;i++){double angle=i*2.399963229728653;double r=3.1+(i%4)*.65;Vec3 at=queen.position().add(Math.cos(angle)*r,0,Math.sin(angle)*r);BlockPos pos=BlockPos.containing(at);if(!w.isLoaded(pos))continue;for(int j=0;j<3&&!w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),net.minecraft.core.Direction.UP);j++)pos=pos.below();
   if(!w.getBlockState(pos.below()).isFaceSturdy(w,pos.below(),net.minecraft.core.Direction.UP))continue;
   AntMinionEntity ant=(flying?AntContent.FLYING.get():AntContent.WORKER.get()).create(w);if(ant==null)continue;ant.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);if(!w.noCollision(ant,ant.getBoundingBox()))continue;ant.bind(queen.getUUID(),spawned,lockedTarget.get());if(w.addFreshEntity(ant)){spawned++;w.sendParticles(ParticleTypes.POOF,ant.getX(),ant.getY()+.2,ant.getZ(),10,.25,.1,.25,.02);}
  }queen.playSound(AntSounds.CALL.get(),1.5F,flying?1.2F:.8F);
 }
}
