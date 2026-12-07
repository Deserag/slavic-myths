package org.slavicmyths.entity.boss.winter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.winter.rules.WolverineRules;

/** Native strike/roar/burrow execution and captured burrow destination. */
final class WolverineCombat {
    private final NorthernWolverine boss;
    private Vec3 burrowDestination=Vec3.ZERO;
    WolverineCombat(NorthernWolverine boss){this.boss=boss;}
    void strike(float amount,double reach,double arc,float knock){
        if(!(boss.level() instanceof ServerLevel world))return;
        Vec3 facing=boss.getLookAngle().multiply(1,0,1).normalize();
        for(LivingEntity victim:world.getEntitiesOfClass(LivingEntity.class,boss.getBoundingBox().inflate(reach), e->e!=boss&&e.isAlive()&&!(e instanceof Player p&&(p.isCreative()||p.isSpectator())))){
            Vec3 to=victim.position().subtract(boss.position()).multiply(1,0,1);
            if(to.lengthSqr()>reach*reach||to.lengthSqr()<.001||facing.dot(to.normalize())<arc||!boss.getSensing().hasLineOfSight(victim))continue;
            if(victim.hurt(boss.damageSources().mobAttack(boss),boss.strength(amount))&&knock>0)victim.knockback(knock,boss.getX()-victim.getX(),boss.getZ()-victim.getZ());
        }
    }
    void roar(){
        if(!(boss.level() instanceof ServerLevel world))return;
        world.sendParticles(ParticleTypes.SNOWFLAKE,boss.getX(),boss.getY()+1.4,boss.getZ(),120,4.5,1.1,4.5,.18);
        for(Player p:world.getEntitiesOfClass(Player.class,boss.getBoundingBox().inflate(12),e->!e.isCreative()&&!e.isSpectator())){
            double distance=Math.sqrt(boss.distanceToSqr(p));
            if(distance>12||!boss.getSensing().hasLineOfSight(p))continue;
            float damage=WolverineRules.roarDamage(distance);
            p.hurt(boss.damageSources().mobAttack(boss),damage);
            if(distance<=6)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,distance<=3?70:60,1),boss);
            else p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,distance<=9?80:40,0),boss);
        }
        boss.roarCompleted();
    }
    void burrow(int age){
        if(age==15&&boss.getTarget()!=null)burrowDestination=boss.getTarget().position();
        if(age==24&&boss.level() instanceof ServerLevel world&&burrowDestination!=Vec3.ZERO){
            Vec3 target=burrowDestination;
            double phase=boss.getRandom().nextDouble()*Math.PI*2;
            for(int i=0;i<8;i++){
                double angle=phase+i*Math.PI/4;
                Vec3 landing=new Vec3(target.x+Math.cos(angle)*3.1,target.y,target.z+Math.sin(angle)*3.1);
                BlockPos feet=BlockPos.containing(landing);
                if(!world.hasChunkAt(feet)||!world.getWorldBorder().isWithinBounds(feet))continue;
                if(!world.getBlockState(feet.below()).isSolid())continue;
                if(!world.noCollision(boss,boss.getBoundingBox().move(landing.subtract(boss.position()))))continue;
                boss.teleportTo(landing.x,landing.y,landing.z);
                world.sendParticles(ParticleTypes.SNOWFLAKE,boss.getX(),boss.getY()+.4,boss.getZ(),70,1.6,.5,1.6,.08);
                break;
            }
        }
        if(age==30)strike(15,3.6,-.2F,.8F);
    }
}
