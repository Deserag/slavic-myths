package org.slavicmyths.entity.boss.savanna;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.CreatureHealthBalance;

import java.util.function.*;
import static org.slavicmyths.entity.boss.savanna.Div.*;

/** Per-instance transient shots, ground zones and curse deadlines.
 * Hit acceptance, native action transitions and particles remain owner callbacks.
 */
final class DivHazards {
    @FunctionalInterface interface Hit { boolean apply(LivingEntity x,float damage,boolean curse,double kb); }
    @FunctionalInterface interface Range { boolean test(LivingEntity x,double radius); }
    @FunctionalInterface interface Line { void draw(ServerLevel w,Vec3 a,Vec3 b); }
    @FunctionalInterface interface Ring { void draw(ServerLevel w,Vec3 at,double radius); }
    private final Div owner;
    private final Predicate<LivingEntity> valid;
    private final Supplier<Vec3> mouth;
    private final UnaryOperator<Float> damage;
    private final BiFunction<ServerLevel,UUID,LivingEntity> lookup;
    private final Range inRange;
    private final Hit hit;
    private final Line line;
    private final Ring ring;
    private final BiConsumer<Integer,LivingEntity> start;
    private final List<Shot> shots=new ArrayList<>();
    private final List<Zone> zones=new ArrayList<>();
    private record Doom(long due,Vec3 at){}
    private final Map<UUID,Doom> doomed=new HashMap<>();
    private record Shot(Vec3 pos,Vec3 velocity,float damage,int life,boolean curse){}
    private record Zone(Vec3 pos,long start,long end){}
    DivHazards(Div owner,Predicate<LivingEntity> valid,Supplier<Vec3> mouth,UnaryOperator<Float> damage,
          BiFunction<ServerLevel,UUID,LivingEntity> lookup,Range inRange,Hit hit,Line line,Ring ring,BiConsumer<Integer,LivingEntity> start){
        this.owner=owner;this.valid=valid;this.mouth=mouth;this.damage=damage;this.lookup=lookup;
        this.inRange=inRange;this.hit=hit;this.line=line;this.ring=ring;this.start=start;
    }
    void mark(LivingEntity x){if(doomed.containsKey(x.getUUID()))return;int n=DivCurse.add(x,owner.getUUID());if(n==4)doomed.put(x.getUUID(),new Doom(owner.level().getGameTime()+40,x.position()));}
    void shoot(LivingEntity t,int count,float dmg,boolean curse){Vec3 origin=mouth.get(),v=t.getBoundingBox().getCenter().subtract(origin).normalize();for(int i=0;i<count;i++){double a=(i-(count-1)*.5)*.12;shots.add(new Shot(origin,v.yRot((float)a).scale(1.6),damage.apply(dmg),45,curse));}}
    void tickShots(ServerLevel w){List<Shot> next=new ArrayList<>();for(Shot shot:shots){Vec3 from=shot.pos,to=from.add(shot.velocity);if(!w.hasChunkAt(BlockPos.containing(to)))continue;HitResult block=w.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,owner));Vec3 limit=block.getType()==HitResult.Type.MISS?to:block.getLocation();LivingEntity target=null;double best=from.distanceToSqr(limit);
        for(LivingEntity x:w.getEntitiesOfClass(LivingEntity.class,new AABB(from,limit).inflate(.5),valid)){var p=x.getBoundingBox().inflate(.2).clip(from,limit);if(p.isPresent()&&from.distanceToSqr(p.get())<best){best=from.distanceToSqr(p.get());target=x;}}
        line.draw(w,from,limit);if(target!=null){if(target.hurt(owner.damageSources().mobAttack(owner),shot.damage)&&shot.curse)mark(target);}else if(block.getType()==HitResult.Type.MISS&&shot.life>1)next.add(new Shot(to,shot.velocity,shot.damage,shot.life-1,shot.curse));}shots.clear();shots.addAll(next);}
    void tickZones(ServerLevel w,List<LivingEntity> xs){long now=w.getGameTime();zones.removeIf(z->now>=z.end);for(Zone z:zones){if(now%10==0)ring.draw(w,z.pos,4);if(now>=z.start&&(now-z.start)%20==0)for(LivingEntity x:xs)if(x.position().distanceToSqr(z.pos)<=16)hit.apply(x,4,false,0);}}
    void tickDoom(ServerLevel w){long now=w.getGameTime();var it=doomed.entrySet().iterator();while(it.hasNext()){var row=it.next();LivingEntity x=lookup.apply(w,row.getKey());if(x==null||!DivCurse.owned(x,owner.getUUID())){it.remove();continue;}if(now>=row.getValue().due){DivCurse.clear(x);it.remove();Vec3 at=row.getValue().at;ring.draw(w,at,3);line.draw(w,at.add(0,8,0),at);if(x.position().distanceToSqr(at)<=9&&inRange.test(x,42))hit.apply(x,60,false,1.2);}else {if(now%5==0)ring.draw(w,row.getValue().at,3);if(owner.action()==IDLE){start.accept(FATE,x);}}}}

    void ground(ServerLevel w,Vec3 aim){zones.add(new Zone(aim,w.getGameTime()+20,w.getGameTime()+180));ring.draw(w,aim,4);}
    int fateCharge(ServerLevel w){return (int)doomed.values().stream().mapToLong(v->Math.max(0,v.due-w.getGameTime())).min().orElse(0);}
    void clear(){shots.clear();zones.clear();doomed.clear();}
}
