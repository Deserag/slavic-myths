package org.slavicmyths.rpg.classes;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.morozko.FrostWorld;

/** Temporary hunter-owned wolves. Equipment companions are never selected by these keys. */
@EventBusSubscriber(modid="slavicmyths")
public final class HunterPack {
    private static final String OWNER="HunterPackOwner",UNTIL="HunterPackUntil",CLASS="HunterPackClass",MOR="HunterPackMor";
    static List<Wolf> members(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(Wolf.class,p.getBoundingBox().inflate(48),w->w.getPersistentData().hasUUID(OWNER)&&p.getUUID().equals(w.getPersistentData().getUUID(OWNER)));}
    static boolean spawn(ServerPlayer p,int count,int duration,boolean mor){
        if(members(p).size()+count>3)return false;
        List<Wolf> pending=new ArrayList<>();
        for(int i=0;i<count;i++){
            double angle=2*Math.PI*i/count;
            Vec3 at=FrostWorld.safe(p.serverLevel(),p.position().add(2*Math.cos(angle),0,2*Math.sin(angle)),.6f,.85f,2);
            if(at==null)return false;
            Wolf w=EntityType.WOLF.create(p.serverLevel());if(w==null)return false;
            w.tame(p);w.setOrderedToSit(false);w.setPos(at);w.setPersistenceRequired();
            var d=w.getPersistentData();d.putUUID(OWNER,p.getUUID());d.putLong(UNTIL,ClassState.now(p)+duration);d.putString(CLASS,HunterCombat.id(p));d.putBoolean(MOR,mor);
            pending.add(w);
        }
        List<Wolf> added=new ArrayList<>();
        for(var w:pending){if(!p.serverLevel().addFreshEntity(w)){added.forEach(Entity::discard);return false;}added.add(w);}return true;
    }
    static void focus(ServerPlayer p,LivingEntity t){if(t!=null&&CombatTargeting.canAttack(p,t)&&!CombatTargeting.sceneProtected(t))for(var w:members(p))w.setTarget(t);}
    static void extend(ServerPlayer p,int ticks){for(var w:members(p)){var d=w.getPersistentData();d.putLong(UNTIL,Math.max(d.getLong(UNTIL),Math.min(ClassState.now(p)+600,d.getLong(UNTIL)+ticks)));}}
    static boolean isPack(LivingEntity e){return e instanceof Wolf&&e.getPersistentData().hasUUID(OWNER);}
    @SubscribeEvent public static void tick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof Wolf w)||w.level().isClientSide||!isPack(w))return;
        var d=w.getPersistentData();var owner=w.getOwner();
        if(!(owner instanceof ServerPlayer p)||!p.isAlive()||p.level()!=w.level()||d.getLong(UNTIL)<=ClassState.now(p)||!d.getString(CLASS).equals(HunterCombat.id(p))){w.discard();return;}
        if(w.getTarget()!=null&&(!CombatTargeting.canAttack(p,w.getTarget())||CombatTargeting.sceneProtected(w.getTarget())))w.setTarget(null);
        if(d.getBoolean(MOR)&&w.tickCount%10==0)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,w.getX(),w.getY()+.5,w.getZ(),2,.2,.2,.2,.01);
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent e){
        if(!(e.getSource().getEntity() instanceof Wolf w)||!isPack(w)||!(w.getOwner() instanceof ServerPlayer p))return;
        if(!CombatTargeting.canAttack(p,e.getEntity())||CombatTargeting.sceneProtected(e.getEntity())){e.setCanceled(true);return;}
        e.setAmount(e.getAmount()*(float)(1+HunterCombat.packBoost(p,e.getEntity())));
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof Wolf w)||!isPack(w)||!(w.getOwner() instanceof ServerPlayer p))return;
        if(w.getPersistentData().getBoolean(MOR))HunterEffects.mor(p,e.getEntity(),160,20);
        HunterCombat.packHit(p,w,e.getEntity(),e.getNewDamage());
    }
    @SubscribeEvent public static void drops(LivingDropsEvent e){if(isPack(e.getEntity()))e.getDrops().clear();}
    private HunterPack(){}
}
