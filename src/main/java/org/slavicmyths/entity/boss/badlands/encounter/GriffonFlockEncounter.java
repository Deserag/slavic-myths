package org.slavicmyths.entity.boss.badlands.encounter;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;
import org.slavicmyths.entity.boss.badlands.GriffonBoss;
import org.slavicmyths.entity.boss.badlands.GriffonVulture;

/** Boss-bound flock membership, transactional spawning, orders and release. */
public final class GriffonFlockEncounter {
    private GriffonFlockEncounter() {}

public static List<GriffonVulture> flock(GriffonBoss boss,ServerLevel w){return w.getEntitiesOfClass(GriffonVulture.class,boss.getBoundingBox().inflate(96),v->v.isAlive()&&v.belongsTo(boss.getUUID()));}

public static void orderFlock(GriffonBoss boss,ServerLevel w,ServerPlayer p){for(var v:flock(boss,w))v.bossOrder(p,w.getGameTime()+600);}

public static boolean spawnFlock(GriffonBoss boss,ServerLevel w,int count,Vec3 home){
        if(count<=0)return true;
        List<GriffonVulture> made=new ArrayList<>();
        Vec3 center=home==null?boss.position():home;
        for(int i=0;i<36&&made.size()<count;i++){
            double a=i*Math.PI/6,rad=4+(i/12)*2;
            Vec3 pos=center.add(Math.cos(a)*rad,4+(i/12)*2,Math.sin(a)*rad);
            BlockPos bp=BlockPos.containing(pos);
            if(!w.hasChunkAt(bp)||pos.y>w.getMaxBuildHeight()-3||!w.getFluidState(bp).isEmpty())continue;
            var v=ModEntities.GRIFFON_VULTURE.get().create(w);if(v==null)continue;
            v.moveTo(pos.x,pos.y,pos.z,boss.getYRot(),0);
            if(!w.noCollision(v,v.getBoundingBox())||made.stream().anyMatch(x->x.getBoundingBox().intersects(v.getBoundingBox())))continue;
            v.bindBoss(boss);made.add(v);
        }
        if(made.size()!=count)return false;
        return addAllOrDiscard(w,made);
    }

    /** Natural flock uses its own authored candidate pattern and initialization order. */
    public static boolean spawnNaturalFlock(GriffonVulture leader,ServerLevel w,IntSupplier pendingFlock,Consumer<GriffonVulture> initialize){
        List<GriffonVulture> created=new ArrayList<>();
        for(int i=0;i<24&&created.size()<pendingFlock.getAsInt()-1;i++){
            double a=i*Math.PI/6;double radius=3+(i/12)*2;
            Vec3 at=leader.position().add(Math.cos(a)*radius,2+(i/12)*2,Math.sin(a)*radius);
            if(!w.hasChunkAt(BlockPos.containing(at))||!w.getFluidState(BlockPos.containing(at)).isEmpty())continue;
            GriffonVulture bird=ModEntities.GRIFFON_VULTURE.get().create(w);
            if(bird==null)continue;
            bird.moveTo(at.x,at.y,at.z,leader.getYRot(),0);
            if(!w.noCollision(bird,bird.getBoundingBox())||created.stream().anyMatch(v->v.getBoundingBox().intersects(bird.getBoundingBox())))continue;
            initialize.accept(bird);created.add(bird);
        }
        if(created.size()!=pendingFlock.getAsInt()-1)return false;
        return addAllOrDiscard(w,created);
    }

    private static boolean addAllOrDiscard(ServerLevel w,List<GriffonVulture> birds){
        List<GriffonVulture> added=new ArrayList<>();
        for(var v:birds){if(!w.addFreshEntity(v)){added.forEach(Entity::discard);return false;}added.add(v);}
        return true;
    }

public static void releaseFlock(GriffonBoss boss,ServerLevel w){for(var v:flock(boss,w)){if(org.slavicmyths.dungeon.DungeonGuardians.guardian(boss))v.discard();else v.releaseBoss();}}

    @FunctionalInterface public interface Anger {void apply(UUID id,long until);}
    @FunctionalInterface public interface BirdAnger {void apply(GriffonVulture bird,UUID id,long until);}

    /** Natural membership and retaliation; live readers preserve propagation and native event order. */
    public static List<GriffonVulture> naturalMembers(GriffonVulture leader,ServerLevel w,Supplier<UUID> flock,Function<GriffonVulture,UUID> memberFlock){
        return w.getEntitiesOfClass(GriffonVulture.class,leader.getBoundingBox().inflate(72),v->v.isAlive()&&flock.get()!=null&&flock.get().equals(memberFlock.apply(v)));
    }

    public static void retaliate(GriffonVulture leader,ServerLevel w,ServerPlayer p,Supplier<UUID> bossOwner,Supplier<List<GriffonVulture>> members,BirdAnger anger){
        long until=w.getGameTime()+600;
        anger.apply(leader,p.getUUID(),until);
        if(bossOwner.get()!=null&&w.getEntity(bossOwner.get()) instanceof GriffonBoss boss)boss.provoke(p);
        for(var bird:members.get())anger.apply(bird,p.getUUID(),until);
    }

    public static void propagate(ServerLevel w,Supplier<List<GriffonVulture>> members,LongSupplier angerUntil,ToLongFunction<GriffonVulture> memberUntil,Function<GriffonVulture,UUID> aggressor,Anger anger){
        for(var bird:members.get())if(memberUntil.applyAsLong(bird)>angerUntil.getAsLong()&&aggressor.apply(bird)!=null&&memberUntil.applyAsLong(bird)>w.getGameTime())anger.apply(aggressor.apply(bird),memberUntil.applyAsLong(bird));
    }
}
