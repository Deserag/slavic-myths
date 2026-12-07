package org.slavicmyths.morozko;

import org.slavicmyths.entity.boss.winter.morozko.PlayerDouble;


import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.equipment.mixin.FrostDamageWindowAccessor;

/** Collision policy and independent hit window for actual ice-copy arrows, not ordinary weapons. */
public final class FrostMirrorProjectiles {
    public static boolean canCollide(Projectile shot,Entity target){
        Entity shooter=shot.getOwner();
        if(shooter==null)return true;
        if(target instanceof PlayerDouble copy&&copy.owner()!=null){
            if(copy.owner().equals(shooter.getUUID()))return false;
            if(shooter instanceof PlayerDouble other&&copy.owner().equals(other.owner()))return false;
            if(!shot.level().isClientSide&&shooter instanceof LivingEntity living&&CombatTargeting.relation(living,copy,CombatTargeting.Context.PROJECTILE)==CombatTargeting.Relation.ALLY)return false;
        }
        if(shooter instanceof PlayerDouble copy){
            if(target.getUUID().equals(copy.owner()))return false;
            if(!shot.level().isClientSide&&target instanceof LivingEntity living&&!copy.allowedTarget(living))return false;
        }
        return true;
    }
    public static boolean hurt(AbstractArrow arrow,Entity entity,DamageSource source,float amount){
        if(arrow.level().isClientSide||!(arrow.getOwner() instanceof PlayerDouble copy)||!(entity instanceof LivingEntity target))
            return entity.hurt(source,amount);
        if(!copy.allowedTarget(target))return false;
        // The player's hit and both independently fired copies may reach the victim in the same tick.
        // Preserve the victim's previous native hit window; do not make unrelated attacks bypass it.
        int previous=target.invulnerableTime;
        var accessor=(FrostDamageWindowAccessor)target;
        float last=accessor.slavicmyths$getLastHurt();
        var independent=new DamageSource(source.typeHolder(),arrow,copy){
            @Override public boolean is(TagKey<DamageType> tag){return tag==DamageTypeTags.BYPASSES_COOLDOWN||super.is(tag);}
        };
        try{return target.hurt(independent,amount);}
        finally{target.invulnerableTime=previous;accessor.slavicmyths$setLastHurt(last);}
    }
    /** Low-arc solution with vanilla arrow drag/gravity, falls back to a straight aim if out of range. */
    public static Vec3 aim(Vec3 origin,Vec3 target,double speed){
        Vec3 delta=target.subtract(origin);double horizontal=delta.horizontalDistance();
        if(horizontal<1e-5||speed<.1)return delta;
        double best=Double.POSITIVE_INFINITY,bestAngle=Math.atan2(delta.y,horizontal);
        for(int i=-24;i<=80;i++){
            double angle=Math.toRadians(i);double vx=Math.cos(angle)*speed,vy=Math.sin(angle)*speed,x=0,y=0;
            for(int t=0;t<100;t++){
                double nx=x+vx,ny=y+vy;
                if(nx>=horizontal&&vx>0){
                    double height=y+(ny-y)*(horizontal-x)/(nx-x);double error=Math.abs(height-delta.y);
                    if(error<best){best=error;bestAngle=angle;}break;
                }
                x=nx;y=ny;vx*=.99;vy=vy*.99-.05;
                if(vx<.02)break;
            }
        }
        return new Vec3(delta.x/horizontal*Math.cos(bestAngle),Math.sin(bestAngle),delta.z/horizontal*Math.cos(bestAngle));
    }
    private FrostMirrorProjectiles(){}
}
