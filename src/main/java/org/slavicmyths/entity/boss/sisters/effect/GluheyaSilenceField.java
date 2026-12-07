package org.slavicmyths.entity.boss.sisters.effect;

import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;

/** Owns timed darkness field independently of the current boss action. */
public final class GluheyaSilenceField {
    private int fieldTicks=0;
    private Vec3 fieldCenter=Vec3.ZERO;
    private boolean summonedField;
    public void begin(Vec3 center){fieldCenter=center;fieldTicks=240;summonedField=true;}
    public void tick(ServerLevel world,Predicate<LivingEntity> valid){
        if(fieldTicks<=0)return;
        fieldTicks--;
        if(fieldTicks==0){summonedField=false;return;}
        if(fieldTicks%20!=0)return;
        for(int i=0;i<24;i++){
            double a=i*Math.PI/12D;
            world.sendParticles(ParticleTypes.SNOWFLAKE,fieldCenter.x+Math.cos(a)*50,fieldCenter.y+.7,
                fieldCenter.z+Math.sin(a)*50,1,0,.2,0,0);
        }
        int passed=240-fieldTicks;
        for(Player p:world.getEntitiesOfClass(Player.class,new AABB(fieldCenter,fieldCenter).inflate(50,8,50))){
            if(valid.test(p)&&p.position().distanceToSqr(fieldCenter)<=2500&&passed>=100){
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,45,0));
            }
        }
    }
}
