package org.slavicmyths.entity.boss.bogatyr.core;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Entity-local threat, taunt and pressure journals. Encounter participation remains native. */
final class IdolishcheThreat {
    private final IdolishcheEntity owner;
    private UUID taunted;
    private long tauntUntil,tauntImmune;
    IdolishcheThreat(IdolishcheEntity owner){this.owner=owner;}
    private final Map<UUID,Long> playerHits=new HashMap<>();
    private final Map<UUID,Long> rangedHits=new HashMap<>();
    private record Pressure(long tick,UUID target,float damage){}
    private final Deque<Pressure> pressure=new ArrayDeque<>();
    boolean ownerActive(UUID player){return player!=null&&owner.level().getGameTime()-playerHits.getOrDefault(player,-10000L)<=240;}
    void outgoingHit(LivingEntity target,float damage){long now=owner.level().getGameTime();while(!pressure.isEmpty()&&now-pressure.peekFirst().tick>300)pressure.removeFirst();pressure.addLast(new Pressure(now,target.getUUID(),damage));}
    private boolean staticTank(){float total=0,hero=0;long now=owner.level().getGameTime();for(var e:pressure)if(now-e.tick<=300){total+=e.damage;if(owner.level() instanceof ServerLevel w&&w.getEntity(e.target) instanceof IlyaEntity)hero+=e.damage;}return total>=40&&hero/total>.7F;}

    void taunt(IlyaEntity h,boolean crisis){long now=owner.level().getGameTime();if(now<tauntImmune&&!crisis)return;taunted=h.getUUID();tauntUntil=now+(now<tauntImmune?60:120);tauntImmune=tauntUntil+260;owner.setTarget(h);}
    void record(DamageSource s,ServerPlayer p){playerHits.put(p.getUUID(),owner.level().getGameTime());if(s.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))rangedHits.put(p.getUUID(),owner.level().getGameTime());}
    LivingEntity select(ServerLevel w){
        LivingEntity t=null;if(taunted!=null&&w.getGameTime()<tauntUntil&&w.getEntity(taunted) instanceof LivingEntity h&&owner.valid(h))t=h;
            if(t==null){rangedHits.entrySet().removeIf(x->w.getGameTime()-x.getValue()>160);t=owner.targets(36).stream().filter(e->e instanceof ServerPlayer&&rangedHits.containsKey(e.getUUID())&&owner.hasLineOfSight(e)).max(Comparator.comparingLong(e->rangedHits.get(e.getUUID()))).orElse(null);}
            if(t==null&&staticTank())t=owner.targets(36).stream().filter(e->e instanceof ServerPlayer&&owner.hasLineOfSight(e)).min(Comparator.comparingDouble(owner::distanceToSqr)).orElse(t);
            if(t==null)t=owner.targets(36).stream().filter(owner::hasLineOfSight).min(Comparator.comparingDouble(e->owner.distanceToSqr(e)+(e instanceof IlyaEntity?35:0))).orElse(null);
        return t;
    }
    void reset(){playerHits.clear();rangedHits.clear();pressure.clear();}
}
