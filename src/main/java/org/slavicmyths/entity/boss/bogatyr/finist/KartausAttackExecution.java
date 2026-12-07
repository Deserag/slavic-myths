package org.slavicmyths.entity.boss.bogatyr.finist;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Native commander wave and chain state, and action impacts. */
final class KartausAttackExecution {
    private final KartausEntity boss;
    private Vec3 waveOrigin,waveDir;
    private boolean waveStopped;
    private final Set<UUID> waveHits=new HashSet<>();
    private final Map<UUID,Chain> chains=new HashMap<>();
    private record Chain(Vec3 at,long until,int pulses){}
    KartausAttackExecution(KartausEntity boss){this.boss=boss;}
    void clear(){chains.clear();}
    void startWave(){waveOrigin=boss.position();waveDir=boss.heading();waveStopped=false;waveHits.clear();}
 private void wave(){if(waveStopped||boss.age()<19||boss.age()>32||waveOrigin==null)return;int n=boss.age()-18;var last=waveOrigin.add(waveDir.scale(n-1)).add(0,.8,0);var next=waveOrigin.add(waveDir.scale(n)).add(0,.8,0);var hit=boss.level().clip(new ClipContext(last,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss));if(hit.getType()!=HitResult.Type.MISS){waveStopped=true;return;}for(var t:boss.victims(18)){var d=t.position().subtract(waveOrigin);double along=d.dot(waveDir);double side=Math.abs(d.x*waveDir.z-d.z*waveDir.x);if(along>=n-1.5&&along<=n+.6&&side<=1.5&&Math.abs(d.y)<2&&waveHits.add(t.getUUID()))boss.strike(t,"wave",6.5F);}}
 void effect(LivingEntity committed){switch(boss.action()){
 case BANNER->{if(boss.frame(32))boss.plant();}case GUARDS->{if(boss.frame(25))boss.summonGuards();}case CURSE->{if(boss.frame(27))boss.bindFalcon();}case WAVE->wave();
 case SWORD->{if(boss.frame(13))for(var t:boss.victims(4))if(boss.cone(t,3.3,100)){boss.strike(t,"melee",6);var d=t.position().subtract(boss.position()).multiply(1,0,1).normalize();t.push(d.x*.55,.15,d.z*.55);}}
 case EYE->{if(boss.frame(21)&&committed!=null)boss.setAttackAim(committed.blockPosition());if(boss.frame(42)){var at=Vec3.atBottomCenterOf(boss.aim());for(var t:boss.victims(20))if(t.position().distanceToSqr(at)<2.5*2.5)boss.strike(t,"eye",7);boss.cue("entity.kartaus.black_eye_impact");if(boss.phase==3&&boss.hero()!=null&&!boss.dispelled()){boss.recordDispel();boss.hero().dispel();}}}
 case CHAINS->{if(boss.frame(22)&&committed!=null&&committed.position().distanceToSqr(Vec3.atBottomCenterOf(boss.aim()))<2.5*2.5&&boss.hasLineOfSight(committed)&&org.slavicmyths.combat.CombatTargeting.canControl(boss,committed)){boss.strike(committed,"chains",2);committed.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,50,1));chains.put(committed.getUUID(),new Chain(committed.position(),boss.level().getGameTime()+20,3));}}
 default->{} }
 }
 void chainTicks(ServerLevel w){for(var item:new ArrayList<>(chains.entrySet())){var c=item.getValue();var t=w.getEntity(item.getKey());if(!(t instanceof LivingEntity l)||!l.isAlive()||org.slavicmyths.combat.CreatureSafety.protectedPlayer(l)||l.position().distanceToSqr(c.at)>36){chains.remove(item.getKey());continue;}if(w.getGameTime()>=c.until){boss.strike(l,"chains",1);if(c.pulses<=1)chains.remove(item.getKey());else chains.put(item.getKey(),new Chain(c.at,c.until+20,c.pulses-1));}}}
}
