package org.slavicmyths.entity.boss.savanna;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.savanna.SkarapeyaRules.*;

/** Poison mode rotation, musical timing and passive venom trail. */
final class SkarapeyaPoisonCycle {
 private final Skarapeya owner;
 private Vec3 lastTrail;
 private long nextMode,trailAt;
 private int melodyStep;
 SkarapeyaPoisonCycle(Skarapeya owner){this.owner=owner;}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 private void melody(ServerLevel w,int a,int step){if(a<0)return;int[][] notes={{12,16,19,16},{0,3,0,5},{12,12,7,12},{7,5,3,0},{11,18,10,17},{2,2,9,2},{0,7,0,7}};int n=notes[a][step%4];float pitch=(float)Math.pow(2,(n-12)/12D);w.playSound(null,owner.blockPosition(),SoundEvents.NOTE_BLOCK_HARP.value(),SoundSource.HOSTILE,1.8F,pitch);}
 void switchPoisons(ServerLevel w,boolean pair){int a=(owner.first()+1+owner.getRandom().nextInt(6))%7,b=-1;if(pair){do{b=owner.getRandom().nextInt(7);}while(!compatible(a,b));}owner.attackFirst(a);owner.attackSecond(b);melodyStep=0;nextMode=w.getGameTime()+(owner.phase()==3?120:240);}
 void note(ServerLevel w){melody(w,owner.first(),melodyStep);if(owner.second()>=0)melody(w,owner.second(),melodyStep);melodyStep++;}
 void tick(ServerLevel w,LivingEntity t){
  if(owner.phase()==1&&t!=null&&w.getGameTime()>=trailAt&&(lastTrail==null||horizontal(lastTrail,owner.position())>=1.5)){lastTrail=owner.position();trailAt=w.getGameTime()+10;owner.zone(w,owner.position(),1.5,160,0,-1,0);}
  if(owner.phase()>1&&t!=null&&owner.action()!=ULTIMATE){if(w.getGameTime()>=nextMode&&owner.action()==IDLE)switchPoisons(w,owner.phase()==3||owner.getRandom().nextBoolean());if((owner.phase()==3||owner.action()>=HOROVOD||blade(owner.action())&&owner.age()<20)&&owner.tickCount%8==0)note(w);}
 }
}
