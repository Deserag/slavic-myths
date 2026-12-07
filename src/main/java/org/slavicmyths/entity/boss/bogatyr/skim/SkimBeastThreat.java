package org.slavicmyths.entity.boss.bogatyr.skim;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Native target scores, taunt and adaptation timers. Public threat map remains the only score store. */
final class SkimBeastThreat {
    private final SkimBeastEntity boss;
    private final Deque<Long> misses=new ArrayDeque<>();
    private long lastTarget,adaptUntil,tauntUntil;
    private UUID taunter;
    SkimBeastThreat(SkimBeastEntity boss){this.boss=boss;}
    void decay(ServerLevel w){var list=candidates(w);boss.threat.entrySet().removeIf(e->list.stream().noneMatch(t->t.getUUID().equals(e.getKey())));boss.threat.replaceAll((id,value)->boss.getTarget()!=null&&id.equals(boss.getTarget().getUUID())?value:value*.9);}
 void addThreat(LivingEntity e,double value){if(boss.valid(e))boss.threat.merge(e.getUUID(),value,Double::sum);}
 void taunt(AlyoshaEntity h){addThreat(h,30);taunter=h.getUUID();tauntUntil=boss.level().getGameTime()+90;}
 void miss(){long now=boss.level().getGameTime();misses.add(now);while(!misses.isEmpty()&&misses.peek()<now-200)misses.remove();if(misses.size()>=2)adaptUntil=now+160;}
 private List<LivingEntity> candidates(ServerLevel w){return w.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(36),boss::valid);}
 void target(ServerLevel w){long now=w.getGameTime();var list=candidates(w);for(var e:list)boss.threat.putIfAbsent(e.getUUID(),e instanceof ServerPlayer?12D:8D);
  if(boss.valid(boss.getTarget())&&now-lastTarget<30&&boss.distanceToSqr(boss.getTarget())<=324)return;
  var next=list.stream().max(Comparator.comparingDouble(e->{double t=boss.threat.getOrDefault(e.getUUID(),1D);if(e.getUUID().equals(taunter)&&now<tauntUntil)t*=1.8;if(e instanceof ServerPlayer&&now<adaptUntil)t=1.3*(t+boss.threat.values().stream().mapToDouble(Double::doubleValue).max().orElse(0));return t;})).orElse(null);if(next!=boss.getTarget()){boss.setTarget(next);lastTarget=now;}
 }
}
