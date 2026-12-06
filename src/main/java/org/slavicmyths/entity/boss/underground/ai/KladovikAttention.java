package org.slavicmyths.entity.boss.underground.ai;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.slavicmyths.entity.boss.underground.Kladovik;
import org.slavicmyths.entity.boss.underground.EncounterMob.Action;

/** Neutral alert and lost-target return-home state. Native super tick stays between these hooks. */
public final class KladovikAttention {
 private int lost;
 public void beforeTick(Kladovik boss,Supplier<BlockPos> home,BiConsumer<Action,Integer> begin){if(!boss.level().isClientSide&&home.get()!=null&&boss.action()==Action.IDLE&&boss.getTarget()==null&&boss.tickCount%20==0){var t=boss.level().getNearestPlayer(boss.getX(),boss.getY(),boss.getZ(),7,p->p instanceof Player player&&!player.isCreative()&&!p.isSpectator()&&p.isAlive()&&Math.abs(p.getY()-home.get().getY())<1.5&&boss.hasLineOfSight(p));if(t!=null){boss.setTarget(t);begin.accept(Action.ALERT,20);}}}
 public void afterTick(Kladovik boss,Supplier<BlockPos> home){if(boss.getTarget()==null||!boss.hasLineOfSight(boss.getTarget()))lost++;else lost=0;if(lost>=300){boss.setTarget(null);if(home.get()!=null)boss.getNavigation().moveTo(home.get().getX()+.5,home.get().getY(),home.get().getZ()+.5,.8);}}
}
