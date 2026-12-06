package org.slavicmyths.entity.boss.sisters.encounter;

import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.sisters.*;

/** Servant caps, placement, owner binding and commanded focus. */
public final class ViyServantEncounter {
    private ViyServantEncounter(){}
    public static void summon(ViyBoss boss,ServerLevel world,LivingEntity target){
        int alive=world.getEntitiesOfClass(ViyServant.class,boss.getBoundingBox().inflate(64,20,64),
            s->s.isAlive()&&boss.getUUID().equals(s.ownerId())).size();
        if(alive>=4)return;
        EntityType<? extends ViyServant>[] types=new EntityType[]{
            org.slavicmyths.viy.ViyContent.VIY_UPYR.get(),org.slavicmyths.viy.ViyContent.VIY_NAV.get(),
            org.slavicmyths.viy.ViyContent.VIY_KORNELAP.get(),org.slavicmyths.viy.ViyContent.VIY_KORNELAP.get()};
        for(int i=0;i<Math.min(4-alive,types.length);i++){
            ViyServant servant=types[i].create(world);
            if(servant==null)continue;
            double a=i*1.57+boss.getYRot()*Math.PI/180;
            Vec3 point=boss.position().add(Math.cos(a)*4.6,0,Math.sin(a)*4.6);
            servant.setPos(point.x,boss.getY(),point.z);
            if(!world.noCollision(servant))continue;
            servant.link(boss,target);
            world.addFreshEntity(servant);
            world.sendParticles(ParticleTypes.SOUL,point.x,point.y+.6,point.z,12,.6,.4,.6,.03);
        }
    }
    public static void finger(ViyBoss boss,ServerLevel world,LivingEntity target,Predicate<LivingEntity> valid){
        if(!valid.test(target))return;
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING,120,0));
        for(ViyServant s:world.getEntitiesOfClass(ViyServant.class,boss.getBoundingBox().inflate(64),v->boss.getUUID().equals(v.ownerId())))
            s.setTarget(target);
    }
}
