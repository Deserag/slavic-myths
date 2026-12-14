package org.slavicmyths.content.armor.end;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;
import static org.slavicmyths.content.armor.end.EndArmorDefinition.*;
import static org.slavicmyths.content.armor.end.EndArmorState.*;

@EventBusSubscriber(modid="slavicmyths")
public final class EndArmorEffects {
    private static final String SHIELD_HIT="ShieldHit",BURST_HIT="BurstHit",REFLECT="Reflect",RESONANCE="Resonance",MAGIC_HITS="MagicHits",LAST_MAGIC_HIT="LastMagicHit";
    private static final ThreadLocal<Boolean> SECONDARY=ThreadLocal.withInitial(()->false);
    private record Reflection(ServerLevel level,UUID target,Vec3 pos,float damage,long until){}
    private static final Map<ServerPlayer,Reflection> REFLECTIONS=new WeakHashMap<>();
    private static boolean wears(LivingEntity p,EndArmorDefinition d,EquipmentSlot s){return EndArmor.worn(p,d,s);}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator();}
    public static boolean magic(DamageSource s){return s.is(DamageTypes.MAGIC)||s.is(DamageTypes.INDIRECT_MAGIC)||s.is(DamageTypes.DRAGON_BREATH);}
    public static int weaponCooldown(LivingEntity p,int ticks){return ticks>0&&wears(p,MAGISTER,EquipmentSlot.LEGS)?Math.max(1,(int)Math.ceil(ticks*.9)):ticks;}
    private static boolean target(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!t.isSpectator()&&CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)&&p.hasLineOfSight(t);}
    private static void sphere(ServerPlayer p,boolean broken){
        var w=p.serverLevel();double cx=p.getX(),cy=p.getY()+.95,cz=p.getZ();
        for(int q=0;q<5;q++){double phi=(q+1)*Math.PI/6;for(int k=0;k<12;k++){double a=k*Math.PI/6;w.sendParticles(broken?ParticleTypes.PORTAL:ParticleTypes.REVERSE_PORTAL,cx+.92*Math.sin(phi)*Math.cos(a),cy+1.12*Math.cos(phi),cz+.92*Math.sin(phi)*Math.sin(a),1,.02,.02,.02,0);}}
    }
    private static void trail(ServerPlayer p,Vec3 a,Vec3 b){
        for(int i=0;i<=16;i++){Vec3 v=a.lerp(b,i/16D);p.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,v.x,v.y,v.z,2,.08,.08,.08,0);}
    }
    private static void launchReflection(ServerPlayer p,LivingEntity t,float damage){
        if(p.distanceToSqr(t)>1600)return;
        REFLECTIONS.put(p,new Reflection(p.serverLevel(),t.getUUID(),p.getEyePosition(),damage,now(p)+60));
    }
    private static void reflectionTick(ServerPlayer p){
        var shot=REFLECTIONS.get(p);if(shot==null)return;
        if(!eligible(p)||shot.level()!=p.serverLevel()||now(p)>shot.until()||!(shot.level().getEntity(shot.target()) instanceof LivingEntity t)||!t.isAlive()||!CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)){REFLECTIONS.remove(p);return;}
        Vec3 dest=t.getBoundingBox().getCenter(),d=dest.subtract(shot.pos()),next=shot.pos().add(d.normalize().scale(Math.min(1.05,d.length())));
        if(!shot.level().hasChunkAt(BlockPos.containing(next))||shot.level().clip(new ClipContext(shot.pos(),next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS){REFLECTIONS.remove(p);return;}
        shot.level().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,next.x,next.y,next.z,3,.04,.04,.04,.01);
        shot.level().sendParticles(ParticleTypes.ENCHANT,next.x,next.y,next.z,5,.12,.12,.12,.07);
        if(d.lengthSqr()<=1.05*1.05){
            REFLECTIONS.remove(p);SECONDARY.set(true);try{t.hurt(p.damageSources().indirectMagic(p,p),shot.damage());}finally{SECONDARY.remove();}
        }else REFLECTIONS.put(p,new Reflection(shot.level(),shot.target(),next,shot.damage(),shot.until()));
    }
    public static boolean canStep(LivingEntity p){return EndArmor.full(p,LORD)&&p.getMainHandItem().isEmpty();}
    public static boolean step(ServerPlayer p){
        if(!eligible(p)||!canStep(p)||p.isShiftKeyDown()||p.isUsingItem()||p.isPassenger()||p.containerMenu!=p.inventoryMenu)return false;
        var d=data(p);long n=now(p);if(d.getLong(STEP)>n)return false;
        Vec3 a=p.position(),end=a,dir=p.getLookAngle();var w=p.serverLevel();
        for(double dist=.25;dist<=STEP_RANGE;dist+=.25){
            Vec3 v=a.add(dir.scale(dist));var box=p.getBoundingBox().move(v.subtract(a));var pos=BlockPos.containing(v);
            if(!w.hasChunkAt(pos)||!w.getWorldBorder().isWithinBounds(box)||v.y<w.getMinBuildHeight()||v.y+2>w.getMaxBuildHeight()||!w.noCollision(p,box))break;
            end=v;
        }
        if(end.distanceToSqr(a)<.0625)return false;
        p.teleportTo(end.x,end.y,end.z);p.fallDistance=0;d.putLong(STEP,n+LORD_STEP_TICKS);trail(p,a.add(0,.8,0),end.add(0,.8,0));sync(p);return true;
    }
    private static boolean rescue(ServerPlayer p){
        if(!EndArmor.full(p,WANDERER)||p.isPassenger())return false;
        var d=data(p);long n=now(p);if(d.getLong(RESCUE)>n||d.getLong("RescueAttempt")>n)return false;
        d.putLong("RescueAttempt",n+20);
        Vec3 at=anchor(p);if(at==null)return false;
        p.teleportTo(at.x,at.y,at.z);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
        d.putLong(RESCUE,n+VOID_RESCUE_TICKS);sphere(p,false);sync(p);return true;
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        reflectionTick(p);if(!eligible(p))return;
        if(wears(p,WANDERER,EquipmentSlot.HEAD)&&p.tickCount%40==0){
            var v=p.getEffect(MobEffects.NIGHT_VISION);
            if(v==null||v.getDuration()<240)p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,320,0,false,false,false));
        }
        if(EndArmor.full(p,WANDERER)){
            if(p.tickCount%5==0)remember(p);
            if(p.getY()<p.serverLevel().getMinBuildHeight()-16)rescue(p);
        }
        if(wears(p,LORD,EquipmentSlot.HEAD)){
            var d=data(p);long n=now(p);float amount=shield(p);
            if(amount<SHIELD_MAX&&n-d.getLong(SHIELD_HIT)>=SHIELD_DELAY&&n%SHIELD_INTERVAL==0){float next=Math.min(SHIELD_MAX,amount+SHIELD_REGEN);d.putFloat(SHIELD,next);if(next==SHIELD_MAX)sphere(p,false);}
        }
        if(p.tickCount%5==0)sync(p);
    }
    @SubscribeEvent public static void voidDamage(LivingIncomingDamageEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)&&rescue(p))e.setCanceled(true);
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||e.getEntity().level().isClientSide||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var s=e.getSource();float amount=e.getNewDamage();
        if(!SECONDARY.get()&&s.getEntity() instanceof ServerPlayer attacker&&target(attacker,e.getEntity())){
            if(magic(s)&&wears(attacker,MAGISTER,EquipmentSlot.HEAD))amount*=1.15F;
            if(wears(attacker,LORD,EquipmentSlot.CHEST)&&data(attacker).getInt(CHARGE)>=LORD_CHARGES&&(!data(attacker).contains(BURST_HIT)||data(attacker).getLong(BURST_HIT)!=now(attacker)))amount+=BURST_DAMAGE;
        }
        if(e.getEntity() instanceof ServerPlayer p&&eligible(p)){
            if(EndArmor.anyFull(p)&&s.is(DamageTypes.FALL)){e.setNewDamage(0);return;}
            if(wears(p,WANDERER,EquipmentSlot.CHEST)&&s.is(DamageTypeTags.IS_PROJECTILE))amount*=.85F;
            if(wears(p,LORD,EquipmentSlot.HEAD)&&amount>0){
                var d=data(p);d.putLong(SHIELD_HIT,now(p));float before=shield(p),used=Math.min(before,amount);
                if(used>0){amount-=used;d.putFloat(SHIELD,before-used);sphere(p,before-used<=0);sync(p);}
            }
            if(!SECONDARY.get()&&wears(p,MAGISTER,EquipmentSlot.CHEST)&&magic(s)&&amount>0){
                var d=data(p);long n=now(p);
                if(d.getLong(REFLECT)<=n){
                    float reflected=amount*.25F;amount-=reflected;d.putLong(REFLECT,n+REFLECT_TICKS);
                    if(s.getEntity() instanceof LivingEntity attacker&&target(p,attacker)){
                        launchReflection(p,attacker,reflected);
                    }else sphere(p,false);
                }
            }
        }
        e.setNewDamage(Math.max(0,amount));
    }
    @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
        if(SECONDARY.get()||e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!target(p,e.getEntity()))return;
        var d=data(p);long n=now(p);
        if(wears(p,LORD,EquipmentSlot.CHEST)&&(!d.contains(BURST_HIT)||d.getLong(BURST_HIT)!=n)){
            d.putLong(BURST_HIT,n);int count=d.getInt(CHARGE);
            if(count<LORD_CHARGES)d.putInt(CHARGE,count+1);
            else{
                d.putInt(CHARGE,0);Vec3 at=e.getEntity().getBoundingBox().getCenter();
                p.serverLevel().sendParticles(ParticleTypes.PORTAL,at.x,at.y,at.z,60,1.3,1.3,1.3,.15);
                SECONDARY.set(true);
                try{for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,e.getEntity().getBoundingBox().inflate(BURST_RADIUS),v->v!=e.getEntity()&&target(p,v)&&v.getBoundingBox().getCenter().distanceToSqr(at)<=BURST_RADIUS*BURST_RADIUS).stream().limit(16).toList())t.hurt(p.damageSources().indirectMagic(p,p),BURST_DAMAGE);}
                finally{SECONDARY.remove();}
            }
            sync(p);
        }
        if(EndArmor.full(p,MAGISTER)&&magic(e.getSource())&&(!d.contains(LAST_MAGIC_HIT)||d.getLong(LAST_MAGIC_HIT)!=n)){
            d.putLong(LAST_MAGIC_HIT,n);int count=Math.min(5,d.getInt(MAGIC_HITS)+1);
            if(count>=5&&d.getLong(RESONANCE)<=n){p.heal(4);d.putLong(RESONANCE,n+RESONANCE_TICKS);count=0;p.serverLevel().sendParticles(ParticleTypes.ENCHANT,p.getX(),p.getY()+1,p.getZ(),30,.5,.5,.5,.2);}
            d.putInt(MAGIC_HITS,count);
        }
    }
    private EndArmorEffects(){}
}
