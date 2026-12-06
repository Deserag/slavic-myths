package org.slavicmyths.entity.boss.badlands.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperMistress.Skill;
import org.slavicmyths.entity.boss.badlands.kingdom.CopperTrialVisual;

/** Delayed strikes, ore projectiles and their linked native visuals. */
public final class CopperTrialHazards {
    private final List<Strike> strikes=new ArrayList<>();
    private final List<Shot> shots=new ArrayList<>();
    private record Strike(Vec3 pos,long due,Skill kind,UUID visual){}
    private static final class Shot {
        Vec3 pos; final Vec3 velocity; final UUID visual; final BlockParticleOption ore; int life=35;
        Shot(Vec3 p,Vec3 v,UUID visual,BlockParticleOption ore){pos=p;velocity=v;this.visual=visual;this.ore=ore;}
    }

    @FunctionalInterface public interface Ring {void apply(ServerLevel w,Vec3 p,double radius,ParticleOptions type);}
    @FunctionalInterface public interface Fx {void apply(ServerLevel w,ParticleOptions type,Vec3 p,int count,double spread);}
    @FunctionalInterface public interface Area {void apply(ServerLevel w,Vec3 p,double radius,float damage,Skill kind);}
    @FunctionalInterface public interface Clear {boolean test(ServerLevel w,Vec3 from,Vec3 to);}
    @FunctionalInterface public interface Hit {void apply(ServerPlayer p,float damage);}
    private static BlockParticleOption ore(){return new BlockParticleOption(ParticleTypes.BLOCK,Blocks.COPPER_ORE.defaultBlockState());}
    public int shotCount(){return shots.size();}
    public void spawnShot(Vec3 from,Vec3 velocity,UUID visual,BlockParticleOption ore){shots.add(new Shot(from,velocity,visual,ore));}
    public void mark(ServerLevel w,CopperMistress boss,Vec3 pos,Skill kind,int delay,Predicate<Vec3> inArena){
        if(strikes.size()>=24||!w.hasChunkAt(BlockPos.containing(pos)))return;
        if(boss.getPersistentData().contains("SlavicMalachiteOrigin")&&!inArena.test(pos))return;
        UUID visual=null;
        if(kind==Skill.RISE||kind==Skill.FALL){
            float height=0;
            if(kind==Skill.FALL){
                for(int i=1;i<=8;i++){
                    BlockPos b=BlockPos.containing(pos.add(0,i,0));
                    if(!w.hasChunkAt(b)||!w.getBlockState(b).getCollisionShape(w,b).isEmpty())break;
                    height=i-.25F;
                }
                if(height<1.6F)return;
            }
            visual=CopperTrialVisual.spawn(boss,pos,kind==Skill.RISE?0:1,delay,height,0);
        }
        strikes.add(new Strike(pos,w.getGameTime()+delay,kind,visual));
    }
    public void strikeTick(ServerLevel w,Ring ring,Fx fx,Area area){
        for(var it=strikes.iterator();it.hasNext();){
            Strike s=it.next();Vec3 p=s.pos();long left=s.due()-w.getGameTime();
            if(left>0){
                if(left%5==0)ring.apply(w,p,s.kind()==Skill.HAMMERS?1.5:1.9,ParticleTypes.HAPPY_VILLAGER);
                continue;
            }
            switch(s.kind()){
                case HAMMERS -> {for(int i=-2;i<=2;i++)fx.apply(w,ore(),p.add(i*.25,.65,0),4,.12);area.apply(w,p,1.5,14,Skill.HAMMERS);}
                case RISE -> {for(int i=0;i<6;i++)fx.apply(w,ore(),p.add(0,i*.38,0),5,.18);area.apply(w,p,1.9,16,Skill.RISE);}
                case FALL -> {fx.apply(w,ore(),p.add(0,.6,0),24,.55);area.apply(w,p,1.9,20,Skill.FALL);}
                case WATER -> {fx.apply(w,ParticleTypes.SPLASH,p.add(0,.5,0),24,.7);area.apply(w,p,2.4,6,Skill.WATER);}
                case FIRE -> {for(int i=0;i<5;i++)fx.apply(w,ParticleTypes.FLAME,p.add(0,i*.6,0),8,.35);area.apply(w,p,1.9,16,Skill.FIRE);}
                default -> {}
            }
            it.remove();
        }
    }
    public void shotTick(ServerLevel w,CopperMistress boss,Clear clear,Function<ServerLevel,List<ServerPlayer>> targets,Hit hit,Fx fx){
        for(var it=shots.iterator();it.hasNext();){
            Shot s=it.next();Vec3 next=s.pos.add(s.velocity);
            if(--s.life<=0||!w.hasChunkAt(BlockPos.containing(next))||!clear.test(w,s.pos,next)){removeVisual(w,s.visual);it.remove();continue;}
            boolean impact=false;
            for(ServerPlayer p:targets.apply(w))if(p.getBoundingBox().inflate(.25).clip(s.pos,next).isPresent()){hit.apply(p,8);impact=true;break;}
            if(impact){fx.apply(w,s.ore,next,8,.2);removeVisual(w,s.visual);it.remove();continue;}
            s.pos=next;if(s.visual!=null&&w.getEntity(s.visual) instanceof CopperTrialVisual v)v.setPos(next);if(boss.tickCount%3==0)fx.apply(w,s.ore,next,1,.08);
        }
    }
    private static void removeVisual(ServerLevel w,UUID id){if(id!=null&&w.getEntity(id) instanceof CopperTrialVisual v)v.discard();}

    public void clear(ServerLevel w){
        for(var s:strikes)removeVisual(w,s.visual());for(var s:shots)removeVisual(w,s.visual);
        strikes.clear();shots.clear();
    }
}
