package org.slavicmyths.entity.boss.savanna;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.registry.ModEntities;
import static org.slavicmyths.entity.boss.savanna.Polkan.*;

/** Native attack sequence, charge journal, command deadline and returning spear state. */
final class PolkanAttackExecution {
    private final Polkan owner;
    private final Set<UUID> chargeHits=new HashSet<>();
    private UUID spearId;
    private int throwsDone,spearWait;
    private long commandUntil;
    private Vec3 chargeDirection=Vec3.ZERO;
    PolkanAttackExecution(Polkan owner){this.owner=owner;}
    void reset(){chargeHits.clear();throwsDone=0;spearWait=0;}
    void clearAttempt(){reset();spearId=null;commandUntil=0;chargeDirection=Vec3.ZERO;}
    void aimCharge(LivingEntity target){chargeDirection=flat(target.position().subtract(owner.position()));}
    long commandDeadline(){return commandUntil;}
    boolean ownsSpear(UUID id){return id.equals(spearId)&&owner.action()==THROW;}
    void spearReturned(){spearId=null;owner.attackSpear(false);spearWait=0;owner.attackAge(0);}
    void advance(ServerLevel w,LivingEntity t,List<LivingEntity> xs){
        int a=owner.action(),n=owner.actionAge()+1;owner.attackAge(n);if(t==null&&a!=THROW){owner.end();return;}
        if(t!=null&&a!=CHARGE&&a!=KICK){owner.face(t);owner.getLookControl().setLookAt(t,45,30);}
        switch(a){
            case THRUST->{if(n==12&&owner.distanceTo(t)<=5)owner.hit(t,20,0,0,.7);if(n>=24)owner.end();}
            case SWEEP->{if(n==16)owner.area(xs,5,0,24,0,0,1.5);if(n>=30)owner.end();}
            case STOMP->{if(n==23){owner.area(xs,5,-1,22,0,100,1);w.sendParticles(ParticleTypes.CLOUD,owner.getX(),owner.getY()+.2,owner.getZ(),45,2,.15,2,.04);}if(n>=36)owner.end();}
            case KICK->{if(n==12)for(LivingEntity x:xs)if(owner.distanceToSqr(x)<=16&&owner.forward().dot(flat(x.position().subtract(owner.position())))<-.25)owner.hit(x,24,0,0,1.7);if(n>=25)owner.end();}
            case CHARGE->{if(n>=12&&n<=35){if(owner.horizontalCollision||!owner.onGround()){owner.end();return;}owner.setDeltaMovement(chargeDirection.x*.76,owner.getDeltaMovement().y,chargeDirection.z*.76);for(LivingEntity x:xs)if(owner.distanceToSqr(x)<16&&chargeDirection.dot(flat(x.position().subtract(owner.position())))>-.1&&chargeHits.add(x.getUUID()))owner.hit(x,26,60,0,1.7);}if(n>=43)owner.end();}
            case BOW,VOLLEY,RUNE_BOW->{if(owner.phase()>=2&&n%5==1&&owner.distanceTo(t)<18){Vec3 away=flat(owner.position().subtract(t.position()));Vec3 side=new Vec3(-away.z,0,away.x);owner.getNavigation().moveTo(owner.getX()+away.x*5+side.x*3,owner.getY(),owner.getZ()+away.z*5+side.z*3,1.45);owner.attackRun(true);}if(n==22||(a==VOLLEY&&(n==39||n==56)))launch(w,t,a==RUNE_BOW?24:16,false);if(n>=(a==VOLLEY?68:34))owner.end();}
            case THROW->{if(spearId!=null){if(w.getEntity(spearId) instanceof PolkanMissile m&&m.isAlive()){if(++spearWait>90){m.discard();spearReturned();}return;}if(++spearWait>90)spearReturned();else return;}
                if(throwsDone>=3||t==null){if(n>=12)owner.end();return;}if(n>=16){LivingEntity next=xs.isEmpty()?t:xs.get(throwsDone%xs.size());if(owner.distanceTo(next)<=48&&owner.hasLineOfSight(next)&&launch(w,next,34,true)){throwsDone++;spearWait=0;owner.attackAge(0);}else owner.end();}}
            case COMMAND->{if(n==20){commandUntil=w.getGameTime()+160;for(SavannaAnimal g:owner.guards(w)){g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,160,0));g.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,160,0));}}if(n>=35)owner.end();}
            case GUARD->{if(n==16)owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120,0));if(n>=30)owner.end();}
            default->owner.end();
        }
    }
    private boolean launch(ServerLevel w,LivingEntity t,float damage,boolean spear){
        if(t==null||!owner.hostileTo(t)||!owner.hasLineOfSight(t))return false;PolkanMissile m=ModEntities.POLKAN_MISSILE.get().create(w);if(m==null)return false;
        Vec3 origin=owner.handPosition();Vec3 delta=t.getBoundingBox().getCenter().subtract(origin);double flight=delta.length()/2.9;Vec3 aim=spear?delta:delta.add(0,.5*.035*flight*flight,0);m.init(owner,spear,damage*(owner.phase()==3?1.2F:1F),origin,aim.normalize().scale(spear?2.1:2.9));
        if(!w.addFreshEntity(m))return false;if(spear){spearId=m.getUUID();owner.attackSpear(true);}owner.playSound(spear?SoundEvents.TRIDENT_THROW.value():SoundEvents.ARROW_SHOOT,1,.85F);return true;
    }
}
