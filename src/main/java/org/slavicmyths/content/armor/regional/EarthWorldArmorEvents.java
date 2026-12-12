package org.slavicmyths.content.armor.regional;
import org.slavicmyths.content.armor.regional.RegionalArmor;
import org.slavicmyths.content.armor.regional.*;

import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.equipment.mixin.GorynychEffectDuration;
import org.slavicmyths.rpg.PathData;
import org.slavicmyths.content.armor.sisters.SistersArmor;
import org.slavicmyths.content.armor.sisters.SistersArmorEvents;
import static org.slavicmyths.content.armor.regional.RegionalArmor.*;
import static org.slavicmyths.content.armor.regional.RegionalArmor.SetKind.EARTH_WORLD;

/** Server-owned set lease and bounded, non-recursive area attack. */
@EventBusSubscriber(modid="slavicmyths")
public final class EarthWorldArmorEvents {
    public static final int DURATION=400, COOLDOWN=1800;
    private static final String UNTIL="EarthWorldArmorUntil", READY="CD_earth_world_armor",
        LEASE="EarthWorldArmorFlightLease", BASE="EarthWorldArmorFlightBaseline";
    private static final ThreadLocal<Boolean> BURST=ThreadLocal.withInitial(()->false);
    private static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
    public static boolean active(ServerPlayer p){return full(p,EARTH_WORLD)&&p.getPersistentData().getLong(UNTIL)>now(p);}
    public static boolean granted(ServerPlayer p){return p.getPersistentData().getBoolean(LEASE)&&!p.getPersistentData().getBoolean(BASE);}
    private static boolean piece(LivingEntity p,EquipmentSlot slot){return worn(p,EARTH_WORLD,slot);}
    private static boolean otherFlight(ServerPlayer p){return SistersArmorEvents.runeFlight(p)||SistersArmor.full(p)||org.slavicmyths.content.weapons.academy.AcademyRewardState.creatorFlight(p);}
    private static void flight(ServerPlayer p,boolean enabled){
        var state=p.getPersistentData();var a=p.getAbilities();
        if(enabled&&!p.isCreative()&&!p.isSpectator()){
            if(!state.getBoolean(LEASE)){
                state.putBoolean(BASE,a.mayfly&&!otherFlight(p)&&!state.getBoolean("Sisters25FlightGranted")&&!org.slavicmyths.content.weapons.academy.AcademyRewardState.granted(p));
                state.putBoolean(LEASE,true);
            }
            if(!a.mayfly){a.mayfly=true;p.onUpdateAbilities();}
        }else if(state.getBoolean(LEASE)){
            boolean baseline=state.getBoolean(BASE);
            state.remove(LEASE);state.remove(BASE);
            if(!p.isCreative()&&!p.isSpectator()){
                boolean wasFlying=a.flying;
                a.mayfly=baseline||otherFlight(p);
                if(!a.mayfly)a.flying=false;
                if(wasFlying&&!a.flying&&p.isAlive())p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,100,0,false,false,true));
                p.onUpdateAbilities();
            }
        }
    }
    private static void stop(ServerPlayer p){p.getPersistentData().remove(UNTIL);flight(p,false);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(active(p)){
            flight(p,true);
            if(p.tickCount%3==0){
                double a=(now(p)%100)*Math.PI/50;
                var w=p.serverLevel();
                for(int i=0;i<5;i++){
                    double t=a-i*.24,r=1.5;
                    w.sendParticles(i==0?ParticleTypes.ENCHANT:ParticleTypes.SOUL_FIRE_FLAME,
                        p.getX()+r*Math.cos(t),p.getY()+.8+.55*Math.sin(t*2),p.getZ()+r*Math.sin(t),1,0,0,0,.005);
                }
            }
        }else stop(p);
        if(p.isAlive()&&!p.isSpectator()&&piece(p,EquipmentSlot.FEET)&&p.isShiftKeyDown()&&!p.onGround()&&!p.getAbilities().flying&&p.getDeltaMovement().y<0&&!p.hasEffect(MobEffects.SLOW_FALLING))
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,25,0,false,false,true));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void equipment(LivingEquipmentChangeEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&!full(p,EARTH_WORLD))stop(p);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p);}
    @SubscribeEvent public static void death(LivingDeathEvent e){if(e.getEntity() instanceof ServerPlayer p)stop(p);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void poison(MobEffectEvent.Applicable e){
        if(e.getEntity() instanceof ServerPlayer p&&piece(p,EquipmentSlot.HEAD)&&e.getEffectInstance().is(MobEffects.POISON))
            e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
    @SubscribeEvent public static void duration(MobEffectEvent.Added e){
        var effect=e.getEffectInstance();
        if(e.getEntity() instanceof ServerPlayer p&&piece(p,EquipmentSlot.HEAD)&&effect!=null&&!effect.isInfiniteDuration()&&effect.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)
            ((GorynychEffectDuration)effect).slavicmyths$gorynychDuration(Math.max(1,(int)Math.ceil(effect.getDuration()*.65)));
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var source=e.getSource();float amount=e.getNewDamage();
        if(e.getEntity() instanceof ServerPlayer p){
            if(piece(p,EquipmentSlot.CHEST))amount*=.80F;
            if(piece(p,EquipmentSlot.HEAD)&&(source.is(DamageTypes.MAGIC)||source.is(DamageTypes.INDIRECT_MAGIC)||source.is(DamageTypes.WITHER)||source.is(DamageTypes.DRAGON_BREATH)))amount*=.85F;
            if(piece(p,EquipmentSlot.FEET)&&source.is(DamageTypes.FALL))amount*=.20F;
            if(active(p))amount*=.75F;
        }
        if(!BURST.get()&&source.getEntity() instanceof ServerPlayer p&&source.getDirectEntity()!=null&&CombatTargeting.canAttack(p,e.getEntity())){
            if(piece(p,EquipmentSlot.LEGS))amount*=1.20F;
            if(active(p))amount=amount*1.35F+4F;
        }
        e.setNewDamage(amount);
    }
    @SubscribeEvent public static void elemental(LivingDamageEvent.Post e){
        if(!BURST.get()&&e.getNewDamage()>0&&e.getSource().getEntity() instanceof ServerPlayer p&&e.getSource().getDirectEntity()!=null&&active(p)&&CombatTargeting.canAttack(p,e.getEntity()))
            e.getEntity().setRemainingFireTicks(Math.max(e.getEntity().getRemainingFireTicks(),60));
    }
    @SubscribeEvent public static void activate(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p)||e.getHand()!=InteractionHand.MAIN_HAND||!p.isShiftKeyDown()||!p.getMainHandItem().isEmpty()||!p.getOffhandItem().isEmpty()||p.containerMenu!=p.inventoryMenu||!full(p,EARTH_WORLD))return;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        var saved=PathData.data(p);long tick=now(p);
        if(saved.getLong(READY)>tick){
            p.displayClientMessage(Component.translatable("armor.slavicmyths.regional.cooldown",(saved.getLong(READY)-tick+19)/20),true);return;
        }
        saved.putLong(READY,tick+COOLDOWN);p.getPersistentData().putLong(UNTIL,tick+DURATION);flight(p,true);
        p.displayClientMessage(Component.translatable("armor.slavicmyths.earth_world.active"),true);
        var world=p.serverLevel();
        var targets=world.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),t->t!=p&&t.distanceToSqr(p)<=36&&p.hasLineOfSight(t)&&CombatTargeting.isEnemy(p,t,CombatTargeting.Context.AREA));
        targets.sort(Comparator.comparingDouble(t->t.distanceToSqr(p)));
        BURST.set(true);
        try{
            for(var target:targets.stream().limit(10).toList()){
                target.hurt(p.damageSources().indirectMagic(p,p),35F);
                world.sendParticles(ParticleTypes.DRAGON_BREATH,target.getX(),target.getY()+.6,target.getZ(),16,.4,.5,.4,.05);
            }
        }finally{BURST.remove();}
        for(int i=0;i<48;i++){
            double a=i*Math.PI/24,r=3.5+1.6*i/47.0;
            world.sendParticles(i%3==0?ParticleTypes.ENCHANT:ParticleTypes.SOUL_FIRE_FLAME,p.getX()+r*Math.cos(a),p.getY()+.6+.4*Math.sin(a*2),p.getZ()+r*Math.sin(a),2,.08,.08,.08,.01);
        }
    }
    private EarthWorldArmorEvents(){}
}
