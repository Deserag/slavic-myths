package org.slavicmyths.entity.boss.winter.captain;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.wolf.WolfBleeding;
import org.slavicmyths.winterboss.ShipCaptainCombat;
import org.slavicmyths.winterboss.ShipCaptainContent;
import static org.slavicmyths.entity.boss.winter.captain.rules.CaptainRules.*;

/** Native combat execution and per-instance axe/dash state; timeline remains ShipCaptainCombat. */
final class CaptainAttackExecution {
    private final ShipCaptain boss;
    private final UUID[] flying=new UUID[2];
    private final int[] timeout=new int[2];
    private final Set<UUID> dashHits=new HashSet<>();
    private Vec3 direction=new Vec3(0,0,1);
    private boolean dashing;
    private Vec3 aimPoint=Vec3.ZERO;
    CaptainAttackExecution(ShipCaptain boss){this.boss=boss;}

    void tickAxes(){
        for(int s=0;s<2;s++)if(flying[s]!=null&&--timeout[s]<=0){flying[s]=null;boss.setAxes(boss.axes()|(1<<s));boss.cue("axe_return");}
    }
    void aimAt(LivingEntity target){
        direction=target.position().subtract(boss.position()).multiply(1,0,1).normalize();
        if(direction.lengthSqr()<.01)direction=boss.getLookAngle().multiply(1,0,1).normalize();
        float aim=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
        boss.setAttackAim(aim);aimPoint=target.getBoundingBox().getCenter();dashHits.clear();
    }
    void tickActive(ServerLevel world,ShipCaptainCombat.Attack attack,ShipCaptainCombat combat,boolean valid,LivingEntity target){
        boss.getNavigation().stop();
        boss.setYRot(boss.attackYaw());boss.setYBodyRot(boss.attackYaw());
        if(dashing){
            boss.setDeltaMovement(direction.scale(.78).add(0,boss.getDeltaMovement().y,0));
            for(var p:players(world,2.1,false))if(dashHits.add(p.getUUID())&&hit(p,DASH_DAMAGE,false,false)){p.push(direction.x*.7,.25,direction.z*.7);p.hurtMarked=true;}
            if(boss.horizontalCollision)stopMotion();
            world.sendParticles(ParticleTypes.SNOWFLAKE,boss.getX(),boss.getY()+.2,boss.getZ(),9,.5,.15,.5,.02);
        }else if(attack==ShipCaptainCombat.Attack.AXE_SPIN&&combat.frame()>=10&&combat.frame()<50){
            Vec3 move=valid?target.position().subtract(boss.position()).multiply(1,0,1).normalize():Vec3.ZERO;
            boss.setDeltaMovement(move.scale(.14).add(0,boss.getDeltaMovement().y,0));
            if(combat.frame()%4==0)ring(world,4.3,1.2,24);
        }else stopMotion();
        if(combat.frame()%4==0&&combat.frame()<12)ring(world,attack.maxRange<=7?attack.maxRange:1.2,.1,20);
    }
    private void stopMotion(){boss.setDeltaMovement(0,boss.getDeltaMovement().y,0);}
    private List<ServerPlayer> players(ServerLevel w,double radius,boolean cone){
        return w.getEntitiesOfClass(ServerPlayer.class,boss.getBoundingBox().inflate(radius,1,radius),
            p->boss.eligible(p)&&boss.distanceToSqr(p)<=radius*radius&&boss.hasLineOfSight(p)&&(!cone||p.position().subtract(boss.position()).multiply(1,0,1).normalize().dot(direction)>=.35));
    }
    private boolean hit(ServerPlayer p,float damage,boolean bleed,boolean fracture){
        if(!boss.eligible(p)||!p.hurt(boss.damageSources().mobAttack(boss),damage))return false;
        if(bleed&&boss.getRandom().nextFloat()<.35F)WolfBleeding.apply(boss,p);
        if(fracture&&boss.getRandom().nextFloat()<.65F)p.addEffect(new MobEffectInstance(ModEffects.FRACTURE,160,0),boss);
        return true;
    }
    boolean projectileHit(ShipCaptainAxe axe,ServerPlayer p,boolean volley){
        boolean ok=boss.eligible(p)&&p.hurt(boss.damageSources().thrown(axe,boss),volley?VOLLEY_DAMAGE:THROW_DAMAGE);
        if(ok){if(boss.getRandom().nextFloat()<.35F)WolfBleeding.apply(boss,p);boss.cue("throw_hit");}return ok;
    }
    private void ring(ServerLevel w,double radius,double y,int count){
        for(int i=0;i<count;i++){double a=2*Math.PI*i/count;w.sendParticles(ParticleTypes.SNOWFLAKE,boss.getX()+Math.cos(a)*radius,boss.getY()+y,boss.getZ()+Math.sin(a)*radius,1,0,0,0,0);}
    }
    void resolve(ServerLevel w,ShipCaptainCombat.Event event){
        switch(event.kind()){
            case SOUND -> boss.cue(event.soundKey());
            case MELEE -> {boolean landed=false;for(var p:players(w,3.5,true))landed|=hit(p,AXE_DAMAGE,true,false);if(landed)boss.cue(event.soundKey());}
            case DOUBLE_MELEE -> {boolean landed=false;for(var p:players(w,3.5,true))landed|=hit(p,DOUBLE_DAMAGE,false,true);if(landed)boss.cue(event.soundKey());}
            case THROW -> {int slot=(boss.axes()&1)!=0?0:1;if((boss.axes()&(1<<slot))!=0)launch(w,slot,direction,false);boss.cue(event.soundKey());}
            case SPIN_HIT -> {boss.cue(event.soundKey());for(var p:players(w,5,false))hit(p,SPIN_DAMAGE,true,false);ring(w,4.5,1.1,36);}
            case SLAM -> {boss.cue(event.soundKey());for(var p:players(w,7,false))if(hit(p,SLAM_DAMAGE,false,true)){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),boss);p.push(0,.35,0);p.hurtMarked=true;}for(int i=2;i<=6;i+=2)ring(w,i,.2,28);}
            case VOLLEY -> {boss.cue(event.soundKey());for(int i=-2;i<=2;i++)launch(w,-1,direction.yRot((float)(i*Math.PI/8)),true);}
            case GRASP -> {boss.cue(event.soundKey());for(var p:players(w,12,true)){Vec3 v=boss.position().subtract(p.position()).multiply(1,0,1).normalize();p.push(v.x*1.35,.15,v.z*1.35);p.hurtMarked=true;p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),boss);}}
            case DASH_START -> {boss.cue(event.soundKey());dashing=true;dashHits.clear();}
            case DASH_END, COMPLETE -> {dashing=false;stopMotion();}
        }
    }
    Vec3 hand(int slot){Vec3 forward=direction;if(boss.action()==0)forward=boss.getLookAngle().multiply(1,0,1).normalize();Vec3 side=new Vec3(forward.z,0,-forward.x);boolean release=slot==0&&boss.action()==3&&boss.actionFrame()>=12&&boss.actionFrame()<=16;return boss.position().add(0,release?2.5:1.4,0).add(side.scale(slot==0?(release?-.52:-.65):.65)).add(forward.scale(release?.55:.06));}
    private void launch(ServerLevel w,int slot,Vec3 heading,boolean volley){
        var axe=ShipCaptainContent.AXE.get().create(w);if(axe==null)return;
        Vec3 start=hand(slot<0?0:slot);axe.setPos(start);double horizontal=Math.max(1,aimPoint.subtract(start).horizontalDistance());double slope=Math.clamp((aimPoint.y-start.y)/horizontal,-.65,.65);axe.launch(boss,slot,new Vec3(heading.x,slope,heading.z).normalize().scale(1.15),volley);
        if(w.addFreshEntity(axe)&&slot>=0){flying[slot]=axe.getUUID();timeout[slot]=100;boss.setAxes(boss.axes()&~(1<<slot));}
    }
    boolean ownsAxe(int slot,UUID id){return slot>=0&&slot<2&&id.equals(flying[slot]);}
    void returnAxe(int slot,UUID id){if(ownsAxe(slot,id)){flying[slot]=null;timeout[slot]=0;boss.setAxes(boss.axes()|(1<<slot));boss.cue("axe_return");}}
}
