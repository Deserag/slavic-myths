package org.slavicmyths.entity.boss.sisters.effect;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.slavicmyths.entity.boss.sisters.GluheyaBoss;
import static org.slavicmyths.entity.boss.sisters.GluheyaBoss.HUNT;

/** Single transient owner of flying daggers and the four-hit lodged-blade history. */
public final class GluheyaBladeHunt {
    private final Map<UUID,ArrayDeque<Long>> lodged=new HashMap<>();
    private final List<Shot> activeShots=new ArrayList<>();
    @FunctionalInterface public interface Damage {boolean apply(LivingEntity target,float amount);}
    public void clear(){lodged.clear();activeShots.clear();}
    public void forget(UUID id){lodged.remove(id);}
    private static final class Shot {
        private Vec3 pos;
        private final Vec3 direction;
        private final UUID target;
        private int remaining=18;
        Shot(Vec3 pos,Vec3 direction,UUID target){this.pos=pos;this.direction=direction;this.target=target;}
    }
    public void launch(GluheyaBoss boss,ServerLevel world,LivingEntity target,Predicate<LivingEntity> valid){
        if(!valid.test(target))return;
        Vec3 from=boss.position().add(0,2.5,0);
        Vec3 aim=target.getEyePosition().subtract(from);
        if(aim.lengthSqr()<.001)return;
        activeShots.add(new Shot(from,aim.normalize(),target.getUUID()));
        world.sendParticles(ParticleTypes.SNOWFLAKE,from.x,from.y,from.z,9,.25,.25,.25,.08);
    }
    public void tick(GluheyaBoss boss,ServerLevel world,Predicate<LivingEntity> valid,Damage damage,Consumer<UUID> beginPull,Runnable resetHuntCooldown){
        Iterator<Shot> it=activeShots.iterator();
        while(it.hasNext()){
            Shot s=it.next();
            Vec3 next=s.pos.add(s.direction.scale(2.5));
            HitResult block=world.clip(new ClipContext(s.pos,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss));
            if(--s.remaining<=0){it.remove();continue;}
            if(block.getType()!=HitResult.Type.MISS)next=block.getLocation();
            world.sendParticles(ParticleTypes.SNOWFLAKE,next.x,next.y,next.z,4,.12,.12,.12,.02);
            var entity=world.getEntity(s.target);
            if(entity instanceof LivingEntity p&&valid.test(p)&&p.getBoundingBox().inflate(.42).clip(s.pos,next).isPresent()){
                boolean hit=damage.apply(p,5);
                if(hit&&boss.action()==HUNT){
                    long now=world.getGameTime();
                    var hits=lodged.computeIfAbsent(p.getUUID(),key->new ArrayDeque<>());
                    while(!hits.isEmpty()&&now-hits.peekFirst()>240)hits.removeFirst();
                    hits.addLast(now);
                    world.sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+p.getBbHeight()*.6,p.getZ(),8,.25,.3,.25,.03);
                    if(p instanceof net.minecraft.server.level.ServerPlayer player)player.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("message.slavicmyths.gluheya.blades","Клинки Глухеи: %s/4",Math.min(hits.size(),4)),true);
                    if(hits.size()>=4){
                        beginPull.accept(p.getUUID());
                        activeShots.clear();
                        resetHuntCooldown.run();
                        break;
                    }
                }
                it.remove();
            }else if(block.getType()!=HitResult.Type.MISS)it.remove();else s.pos=next;
        }
    }
}
