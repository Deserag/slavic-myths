package org.slavicmyths.entity.boss.end.academy;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
final class StudentCombat {
    private static final DustParticleOptions MOR=new DustParticleOptions(new Vector3f(.68F,.25F,.88F),1F);
    private final MorStudent b;private final List<Shot> shots=new ArrayList<>(2);
    private record Shot(Vec3 p,Vec3 v,UUID target,int life){}
    StudentCombat(MorStudent b){this.b=b;}
    static Vec3 center(LivingEntity e){return e.position().add(0,e.getBbHeight()*.6,0);}
    void hit(LivingEntity e,float damage,boolean magic){if(b.eligible(e)&&e.hurt(magic?b.damageSources().indirectMagic(b,b):b.damageSources().mobAttack(b),damage))VoidBlight.infect(e);}
    void shoot(LivingEntity e){if(shots.size()>=2)return;Vec3 a=center(b);shots.add(new Shot(a,center(e).subtract(a).normalize().scale(.52),e.getUUID(),50));}
    void tick(ServerLevel w){for(int i=shots.size()-1;i>=0;i--){Shot s=shots.get(i);if(s.life<=0){shots.remove(i);continue;}Vec3 v=s.v;if(w.getEntity(s.target) instanceof LivingEntity e&&b.eligible(e))v=v.lerp(center(e).subtract(s.p).normalize().scale(.52),.08);Vec3 end=s.p.add(v);if(!w.hasChunkAt(BlockPos.containing(end))){shots.remove(i);continue;}Vec3 stop=w.clip(new ClipContext(s.p,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,b)).getLocation();LivingEntity victim=null;double nearest=s.p.distanceToSqr(stop);
        for(var e:w.getEntitiesOfClass(LivingEntity.class,new net.minecraft.world.phys.AABB(s.p,end).inflate(.5),b::eligible)){var x=e.getBoundingBox().inflate(.12).clip(s.p,stop);if(x.isPresent()&&s.p.distanceToSqr(x.get())<=nearest){nearest=s.p.distanceToSqr(x.get());victim=e;stop=x.get();}}
        w.sendParticles(MOR,s.p.x,s.p.y,s.p.z,3,.07,.07,.07,0);if(victim!=null){hit(victim,10,true);shots.remove(i);}else if(stop.distanceToSqr(end)>.001)shots.remove(i);else shots.set(i,new Shot(end,v,s.target,s.life-1));}}
}
