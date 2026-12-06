package org.slavicmyths.entity.boss.badlands.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ObjIntConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.badlands.Basilisk;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.SPIT_STONE;

/** Native venom projectile and persistent poison puddle lifecycle. */
public final class BasiliskVenomHazards {
    public record Puddle(Vec3 position,long until){}
    private static final class Shot{Vec3 pos,vel;int life=32;Shot(Vec3 p,Vec3 v){pos=p;vel=v;}}
    private final List<Puddle> puddles=new ArrayList<>();
    private final List<Shot> shots=new ArrayList<>();

    @FunctionalInterface public interface Hurt { void apply(ServerPlayer p,float damage,double knockback); }
    @FunctionalInterface public interface Ring { void apply(ServerLevel w,Vec3 pos,double radius); }
    @FunctionalInterface public interface Sight { boolean test(ServerLevel w,Vec3 origin,ServerPlayer p); }

    /** Mutable list for the existing typed boss NBT reader/writer; runtime mutations belong here. */
    public List<Puddle> persistencePuddles(){return puddles;}

    public void clear(){puddles.clear();shots.clear();}

    public void shoot(Vec3 o,Vec3 target){Vec3 d=target.add(0,1,0).subtract(o).normalize();if(shots.size()<8)shots.add(new Shot(o,d.scale(.85)));}

    private void splash(ServerLevel w,Vec3 pos,Ring ring){if(puddles.size()>=8)puddles.removeFirst();puddles.add(new Puddle(pos,w.getGameTime()+160));ring.apply(w,pos,3);}

    private static Vec3 flat(Vec3 v){return v.multiply(1,0,1);}

    public void tick(ServerLevel w,Basilisk boss,Function<ServerLevel,List<ServerPlayer>> players,Hurt hurt,ObjIntConsumer<ServerPlayer> poison,ObjDoubleConsumer<ServerPlayer> expose,Ring ring,Sight los){
        var iterator=shots.iterator();while(iterator.hasNext()){Shot s=iterator.next();Vec3 end=s.pos.add(s.vel);
            if(!w.hasChunkAt(BlockPos.containing(end))){iterator.remove();continue;}
            var block=w.clip(new ClipContext(s.pos,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss));double distance=block.getType()==HitResult.Type.MISS?Double.POSITIVE_INFINITY:s.pos.distanceToSqr(block.getLocation());ServerPlayer hit=null;
            for(var p:players.apply(w)){var clip=p.getBoundingBox().inflate(.3).clip(s.pos,end);if(clip.isPresent()&&s.pos.distanceToSqr(clip.get())<distance){hit=p;distance=s.pos.distanceToSqr(clip.get());}}
            if(hit!=null){hurt.apply(hit,14,0);poison.accept(hit,100);expose.accept(hit,SPIT_STONE);splash(w,hit.position(),ring);iterator.remove();continue;}
            if(block.getType()!=HitResult.Type.MISS){splash(w,block.getLocation(),ring);iterator.remove();continue;}
            w.sendParticles(ParticleTypes.HAPPY_VILLAGER,end.x,end.y,end.z,4,.1,.1,.1,.01);s.pos=end;s.vel=s.vel.add(0,-.015,0);if(--s.life<=0)iterator.remove();
        }
        puddles.removeIf(p->w.getGameTime()>=p.until);
        if(boss.tickCount%10==0)for(Puddle q:puddles){ring.apply(w,q.position,3);for(var p:players.apply(w))if(flat(p.position().subtract(q.position)).lengthSqr()<9&&Math.abs(p.getY()-q.position.y)<2&&los.test(w,q.position.add(0,.15,0),p))poison.accept(p,60);}
    }
}
