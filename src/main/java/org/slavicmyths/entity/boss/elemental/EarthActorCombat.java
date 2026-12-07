package org.slavicmyths.entity.boss.elemental;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.earth.EarthArena;
import org.slavicmyths.earth.EarthContent;
import org.slavicmyths.earth.EarthRules;
import static org.slavicmyths.entity.boss.elemental.EarthActor.*;

/** Native bounded sweeps, hit journal and impact effects for temporary actors. */
final class EarthActorCombat {
    private final EarthActor owner;
    private final Set<UUID> hit=new HashSet<>();
    EarthActorCombat(EarthActor owner){this.owner=owner;}
    private static boolean sight(ServerLevel w,Vec3 from,Vec3 to,Entity context){return w.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,context)).getType()==HitResult.Type.MISS;}
    private boolean damage(ServerLevel w,EarthSpirit b,net.minecraft.world.entity.LivingEntity p,float raw,double force,Vec3 center){boolean landed=hit.add(p.getUUID())&&p.hurt(b.attackSource(owner),raw);if(landed&&force>0){var v=p.position().subtract(center).multiply(1,0,1).normalize();p.knockback(force,-v.x,-v.z);p.hurtMarked=true;}return landed;}
    void waveTick(ServerLevel w,EarthSpirit b,Vec3 origin){if(b==null)return;int travel=owner.kind()==TREMOR?16:9;if(owner.tickCount>travel)return;double previous=1.5+(owner.radius()-1.5)*(owner.tickCount-1)/travel,current=1.5+(owner.radius()-1.5)*owner.tickCount/travel;
        for(var p:w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(origin,origin).inflate(owner.radius()+1,2,owner.radius()+1),b::valid)){double d=p.position().subtract(origin).horizontalDistance();double feet=p.getY()-origin.y;double half=p.getBbWidth()/2;if(d+half<previous-.55||d-half>current+.55||feet<-.4||feet>(owner.kind()==TREMOR?.9:1.5)||hit.contains(p.getUUID()))continue;if(sight(w,origin.add(0,.3,0),p.position().add(0,.3,0),owner)){boolean landed=damage(w,b,p,EarthRules.WAVE_RAW,owner.kind()==TREMOR?.35:1.5,origin);if(landed&&owner.kind()==TREMOR){p.addEffect(new net.minecraft.world.effect.MobEffectInstance(EarthContent.IMBALANCE,13,0,false,false,true));}}}
    }
    void spikeTick(ServerLevel w,EarthSpirit b,Vec3 origin,Vec3 axis){if(b==null)return;for(int i=0;i<3;i++)if(owner.tickCount==1+i*2){double start=1+i*4,end=start+4;for(var p:w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(origin,origin.add(axis.scale(13))).inflate(2,1.4,2),b::valid)){Vec3 v=p.position().subtract(origin);double along=v.dot(axis),side=Math.abs(v.x*axis.z-v.z*axis.x);if(along>=start&&along<=end&&side<=1+p.getBbWidth()/2&&Math.abs(v.y)<1.2&&sight(w,origin.add(0,.3,0),p.position().add(0,.3,0),owner))damage(w,b,p,EarthRules.SPIKE_RAW,.25,origin);}}}
    private boolean solid(ServerLevel w,Vec3 sample,double r){var box=new AABB(sample,sample).inflate(r);for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){if(!w.hasChunkAt(at))return true;var shape=w.getBlockState(at).getCollisionShape(w,at);for(var part:shape.toAabbs())if(part.move(at).intersects(box))return true;}return false;}
    void projectileTick(ServerLevel w,EarthSpirit b,Vec3 axis){if(b==null){owner.discard();return;}Vec3 velocity=owner.getDeltaMovement(),from=owner.position();int steps=Math.max(1,(int)Math.ceil(velocity.length()/.2));double length=owner.kind()==PILLAR?5.5:0,r=owner.kind()==PILLAR?.78:.25;
        for(int s=1;s<=steps;s++){Vec3 center=from.add(velocity.scale(s/(double)steps));boolean wall=false;Vec3 impact=center;for(double a=-length/2;a<=length/2+.001;a+=length==0?1:.35){Vec3 sample=center.add(axis.scale(a));if(solid(w,sample,r)){wall=true;impact=sample;break;}}if(wall){impact(w,b,impact);return;}
            var candidates=w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(center,center).inflate(length/2+r,2+r,length/2+r),b::valid);
            for(var p:candidates){Vec3 lo=center.subtract(axis.scale(length/2)),hi=center.add(axis.scale(length/2));if(p.getBoundingBox().inflate(r).contains(lo)||p.getBoundingBox().inflate(r).clip(lo,hi).isPresent()){long until=p.getPersistentData().getLong("EarthVolleyHitUntil");if(owner.kind()!=STONE||w.getGameTime()>=until){damage(w,b,p,owner.kind()==PILLAR?EarthRules.PILLAR_RAW:EarthRules.STONE_RAW,owner.kind()==PILLAR?.9:.35,center);if(owner.kind()==STONE)p.getPersistentData().putLong("EarthVolleyHitUntil",w.getGameTime()+8);}impact(w,b,center);return;}}
        }
        owner.setPos(from.add(velocity));owner.setDeltaMovement(velocity.add(0,-.012,0));
    }
    private void impact(ServerLevel w,EarthSpirit b,Vec3 at){EarthArena.cue(w,BlockPos.containing(at),owner.kind()==PILLAR?"pillar_impact":"volley_impact",owner.kind()==PILLAR?1:.6F);if(owner.kind()==PILLAR)for(var p:w.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,new AABB(at,at).inflate(3.5,1.5,3.5),b::valid))if(!hit.contains(p.getUUID())&&p.position().distanceToSqr(at)<3.5*3.5&&sight(w,at.add(0,.1,0),p.position().add(0,.6,0),owner))damage(w,b,p,EarthRules.SPLASH_RAW,.6,at);
        EarthActor.debris(w,at,b,owner.kind()==PILLAR?7:4);w.sendParticles(ParticleTypes.POOF,at.x,at.y,at.z,owner.kind()==PILLAR?20:5,.5,.3,.5,.02);owner.discard();
    }
}
