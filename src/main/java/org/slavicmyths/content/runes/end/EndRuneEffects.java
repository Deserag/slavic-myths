package org.slavicmyths.content.runes.end;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.content.weapons.academy.AcademyMor;
import org.slavicmyths.combat.WeaponInputHandler.Action;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.content.weapons.end.*;
import org.slavicmyths.content.weapons.academy.AcademyRewards;
import org.slavicmyths.rpg.PathData;

@EventBusSubscriber(modid="slavicmyths")
public final class EndRuneEffects {
    private static final String KEY="EndRuneV";
    private static final ResourceLocation SPEED=ResourceLocation.fromNamespaceAndPath("slavicmyths","end_rune_phase_speed");
    private static final ThreadLocal<Boolean> SECONDARY=ThreadLocal.withInitial(()->false);
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof FakePlayer);}
    private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
    private static CompoundTag state(ServerPlayer p){var root=PathData.data(p);if(!root.contains(KEY,10))root.put(KEY,new CompoundTag());return root.getCompound(KEY);}
    private static boolean has(ItemStack s,String id){return Runes.has(s,id)&&EndRunes.supports(s,id);}
    private static boolean armor(ServerPlayer p,String id,EquipmentSlot slot){return has(p.getItemBySlot(slot),id);}
    private static boolean enemy(ServerPlayer p,LivingEntity t){
        return t!=p&&t.isAlive()&&!(t instanceof Player)&&p.level()==t.level()&&CombatTargeting.canAttack(p,t)&&CombatTargeting.isHostileTo(p,t)&&!CombatTargeting.sceneProtected(t)&&CombatTargeting.affiliation(t)==null;
    }
    private static boolean control(ServerPlayer p,LivingEntity t){return enemy(p,t)&&!CombatTargeting.bossMode(t)&&!t.getType().is(CombatTargeting.BOSS)&&!CombatTargeting.controlResistant(t)&&CombatTargeting.canControl(p,t);}
    private static ItemStack weapon(ServerPlayer p,DamageSource source){
        if(source.getDirectEntity() instanceof WeaponProjectile thrown)return thrown.getPickupItemStackOrigin();
        if(source.getDirectEntity() instanceof AbstractArrow arrow){
            var snap=org.slavicmyths.item.ItemState.snapshot(p.registryAccess(),arrow.getPersistentData().getCompound("SlavicBow"));
            return !snap.isEmpty()?snap:arrow.getWeaponItem()==null?ItemStack.EMPTY:arrow.getWeaponItem();
        }
        if(source.is(DamageTypeTags.IS_PROJECTILE))return ItemStack.EMPTY;
        return source.getDirectEntity()==p?p.getMainHandItem():ItemStack.EMPTY;
    }
    private static boolean primary(DamageSource s,ItemStack w){
        return s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypeTags.IS_PROJECTILE)
            ||s.getMsgId().equals("reward_sweep")&&(EndWeapons.spec(w)!=null||AcademyRewards.spec(w)!=null)
            ||s.is(DamageTypes.INDIRECT_MAGIC)&&AcademyRewards.spec(w)!=null;
    }
    private static boolean ready(ServerPlayer p,String id){return state(p).getLong(id+"_ready")<=now(p);}
    private static void cooldown(ServerPlayer p,String id,int ticks){state(p).putLong(id+"_ready",now(p)+ticks);}
    private static boolean count(ServerPlayer p,LivingEntity t,ItemStack w,String id){
        var root=state(p);var series=root.getCompound(id+"_series");long time=now(p);
        String weapon=BuiltInRegistries.ITEM.getKey(w.getItem()).toString();
        int n=series.hasUUID("target")&&series.getUUID("target").equals(t.getUUID())&&series.getString("weapon").equals(weapon)&&series.getString("world").equals(p.level().dimension().location().toString())&&time-series.getLong("last")<=200?series.getInt("count"):0;
        series.putUUID("target",t.getUUID());series.putString("weapon",weapon);series.putString("world",p.level().dimension().location().toString());series.putLong("last",time);
        boolean proc=++n>=EndRuneRules.threshold(id);series.putInt("count",proc?0:n);root.put(id+"_series",series);return proc;
    }
    private static void fx(ServerPlayer p,LivingEntity t,net.minecraft.core.particles.SimpleParticleType type,int count){p.serverLevel().sendParticles(type,t.getX(),t.getY()+t.getBbHeight()*.5,t.getZ(),count,.5,.5,.5,.04);}
    private static boolean secondary(DamageSource s){return s.getMsgId().equals("end_rune_bonus")||s.getMsgId().equals("end_rune_oblivion")||s.getMsgId().equals("end_dragon_flame");}
    private static void bonus(ServerPlayer p,LivingEntity t,float damage){bonus(p,t,damage,"end_rune_bonus");}
    private static void bonus(ServerPlayer p,LivingEntity t,float damage,String type){
        if(damage<=0||!enemy(p,t)||SECONDARY.get())return;
        SECONDARY.set(true);try{t.hurt(MythDamageSources.periodic(type,p),damage);}finally{SECONDARY.remove();}
    }
    private static List<LivingEntity> around(ServerPlayer p,LivingEntity center,double radius){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,center.getBoundingBox().inflate(radius),t->enemy(p,t)&&t.distanceToSqr(center)<=radius*radius).stream().sorted(Comparator.comparingDouble(t->t.distanceToSqr(center))).limit(16).toList();
    }
    private static void displacement(ServerPlayer p,LivingEntity t){
        if(!control(p,t)||t.isPassenger()||t.isVehicle()||!ready(p,"displacement_v"))return;
        var level=p.serverLevel();double y=t.getY()+EndRuneRules.TELEPORT_HEIGHT;
        if(y+t.getBbHeight()>level.getMaxBuildHeight()||!level.hasChunkAt(BlockPos.containing(t.getX(),y,t.getZ()))||!level.noCollision(t,t.getBoundingBox().move(0,EndRuneRules.TELEPORT_HEIGHT,0)))return;
        fx(p,t,ParticleTypes.PORTAL,36);
        t.teleportTo(t.getX(),y,t.getZ());t.setDeltaMovement(Vec3.ZERO);t.fallDistance=0;t.hurtMarked=true;
        fx(p,t,ParticleTypes.REVERSE_PORTAL,36);level.playSound(null,t.blockPosition(),SoundEvents.ENDERMAN_TELEPORT,SoundSource.PLAYERS,1F,1F);
        cooldown(p,"displacement_v",EndRuneRules.TELEPORT_CD);
    }
    private static void scheduleRift(ServerPlayer p,LivingEntity t,float damage){
        var root=state(p);if(root.contains("rift_pending",10))return;
        var tag=new CompoundTag();tag.putUUID("target",t.getUUID());tag.putString("world",p.level().dimension().location().toString());tag.putLong("due",now(p)+EndRuneRules.RIFT_DELAY);tag.putFloat("damage",damage*.6F);root.put("rift_pending",tag);fx(p,t,ParticleTypes.REVERSE_PORTAL,24);
    }
    private static void stars(ServerPlayer p,LivingEntity t,float damage){
        var root=state(p);if(root.contains("stars_pending",10))return;
        var q=new CompoundTag();q.putUUID("target",t.getUUID());q.putString("world",p.level().dimension().location().toString());q.putLong("expires",now(p)+40);q.putFloat("damage",damage*.3F);
        for(int i=0;i<2;i++){var pos=t.position().add(i==0?-2.5:2.5,t.getBbHeight()+1.5,0);var v=new CompoundTag();v.putDouble("x",pos.x);v.putDouble("y",pos.y);v.putDouble("z",pos.z);q.put("star"+i,v);}
        root.put("stars_pending",q);
    }
    private static void tickStars(ServerPlayer p,CompoundTag root,long time){
        if(!root.contains("stars_pending",10))return;
        var q=root.getCompound("stars_pending");var w=p.serverLevel();
        if(!eligible(p)||time>q.getLong("expires")||!q.hasUUID("target")||!q.getString("world").equals(p.level().dimension().location().toString())||!(w.getEntity(q.getUUID("target")) instanceof LivingEntity t)||!enemy(p,t)||p.distanceToSqr(t)>4096){root.remove("stars_pending");return;}
        for(int i=0;i<2;i++){String key="star"+i;if(!q.contains(key,10))continue;var v=q.getCompound(key);var pos=new Vec3(v.getDouble("x"),v.getDouble("y"),v.getDouble("z"));var delta=t.position().add(0,t.getBbHeight()*.5,0).subtract(pos);var next=pos.add(delta.normalize().scale(Math.min(.8,delta.length())));
            if(!w.hasChunkAt(BlockPos.containing(pos))||!w.hasChunkAt(BlockPos.containing(next))||w.clip(new net.minecraft.world.level.ClipContext(pos,next,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p)).getType()!=net.minecraft.world.phys.HitResult.Type.MISS){q.remove(key);continue;}
            w.sendParticles(ParticleTypes.END_ROD,next.x,next.y,next.z,3,.06,.06,.06,.01);
            if(delta.length()<=.8){q.remove(key);bonus(p,t,q.getFloat("damage"));}else{v.putDouble("x",next.x);v.putDouble("y",next.y);v.putDouble("z",next.z);}
        }
        if(!q.contains("star0",10)&&!q.contains("star1",10))root.remove("stars_pending");
    }
    private static boolean boss(LivingEntity t){return CombatTargeting.bossMode(t)||t.getType().is(CombatTargeting.BOSS);}
    private static void sleep(ServerPlayer p,LivingEntity t,ItemStack w,float damage){
        var tag=t.getPersistentData();if(tag.getLong("EndRuneSleepReady")>now(p))return;
        boolean third=count(p,t,w,"eternal_sleep_v");
        if(third){
            tag.putLong("EndRuneSleepReady",now(p)+300);
            if(control(p,t)){t.removeEffect(ModEffects.DROWSINESS);t.addEffect(new MobEffectInstance(ModEffects.DROWSINESS,60,2),p);}
            else if(boss(t))bonus(p,t,damage*.4F);
        }else if(control(p,t)){
            var old=t.getEffect(ModEffects.DROWSINESS);if(old==null||old.getAmplifier()<2)t.addEffect(new MobEffectInstance(ModEffects.DROWSINESS,100,old==null?0:1),p);
        }
    }
    private static void dragon(ServerPlayer p,LivingEntity t,ItemStack w,float damage){
        EndRuneStatus.flame(p,t);
        if(!count(p,t,w,"dragon_heritage_v"))return;
        Vec3 dir=t.position().subtract(p.position()).normalize();
        for(var v:around(p,t,5)){
            Vec3 delta=v.position().subtract(p.position());
            if(v==t||delta.lengthSqr()<=100&&delta.normalize().dot(dir)>=.65){bonus(p,v,damage*.6F);EndRuneStatus.flame(p,v);}
        }
        fx(p,t,ParticleTypes.DRAGON_BREATH,36);
    }
    private static void oblivion(ServerPlayer p,LivingEntity t,ItemStack w,float damage){
        var old=t.getEffect(ModEffects.END_OBLIVION);int offset=boss(t)?5:0;
        int amp=old==null?offset:Math.min(offset+4,Math.max(offset,old.getAmplifier()+1));
        t.addEffect(new MobEffectInstance(ModEffects.END_OBLIVION,100,amp),p);
        if(count(p,t,w,"oblivion_v")){fx(p,t,ParticleTypes.SOUL,16);bonus(p,t,damage*.4F,"end_rune_oblivion");}
    }
    public static void skillUsed(ServerPlayer p,ItemStack w,Action action){
        if(!eligible(p)||action==Action.LEFT_CLICK||!has(w,"constellations_v")||!ready(p,"constellations_v"))return;
        if(EndWeapons.spec(w)==null&&AcademyRewards.spec(w)==null)return;
        var root=state(p);String id=BuiltInRegistries.ITEM.getKey(w.getItem()).toString();
        int mask=root.getString("constellation_weapon").equals(id)&&now(p)-root.getLong("constellation_last")<=600?root.getInt("constellation_mask"):0;
        mask|=1<<action.ordinal();root.putString("constellation_weapon",id);root.putLong("constellation_last",now(p));root.putInt("constellation_mask",mask);
        if(Integer.bitCount(mask)<3)return;
        var targets=around(p,p,12);if(targets.isEmpty())return;
        var target=targets.getFirst();var q=new CompoundTag();q.putUUID("target",target.getUUID());q.putString("world",p.level().dimension().location().toString());q.putLong("due",now(p)+1);q.putInt("left",3);
        root.put("constellation_rain",q);root.putInt("constellation_mask",0);cooldown(p,"constellations_v",400);
    }
    private static void rain(ServerPlayer p,CompoundTag root,long time){
        if(!root.contains("constellation_rain",10))return;
        var q=root.getCompound("constellation_rain");long due=q.getLong("due");if(time<due)return;
        if(!eligible(p)||time-due>40||!q.hasUUID("target")||!q.getString("world").equals(p.level().dimension().location().toString())||!(p.serverLevel().getEntity(q.getUUID("target")) instanceof LivingEntity target)||!enemy(p,target)||p.distanceToSqr(target)>4096){root.remove("constellation_rain");return;}
        for(int i=1;i<=6;i++)p.serverLevel().sendParticles(ParticleTypes.END_ROD,target.getX(),target.getY()+i,target.getZ(),3,.4,.15,.4,.01);
        for(var v:around(p,target,3))bonus(p,v,12F);
        int left=q.getInt("left")-1;if(left<=0)root.remove("constellation_rain");else{q.putInt("left",left);q.putLong("due",time+10);}
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e){
        if(e.getNewDamage()<=0||SECONDARY.get()||secondary(e.getSource()))return;
        if(e.getEntity() instanceof ServerPlayer p&&eligible(p)&&armor(p,"eternal_light_v",EquipmentSlot.CHEST)
           &&(e.getSource().is(DamageTypes.MAGIC)||e.getSource().is(DamageTypes.INDIRECT_MAGIC))
           &&(e.getSource().getEntity() instanceof org.slavicmyths.entity.boss.end.chernorizets.Chernorizets||e.getSource().getEntity() instanceof org.slavicmyths.entity.boss.end.lighthouse.LighthouseGuardian))
            e.setNewDamage(e.getNewDamage()*.75F);
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||!enemy(p,e.getEntity()))return;
        var w=weapon(p,e.getSource());var spec=EndWeapons.spec(w);
        if(e.getSource().getMsgId().equals("gorynych_fire")&&has(p.getMainHandItem(),"dragon_heritage_v"))e.setNewDamage(e.getNewDamage()*1.4F);
        if(!e.getSource().getMsgId().equals("reward_sweep"))return;
        if(spec==EndWeaponSpec.ASTROLABE&&has(w,"constellations_v"))e.setNewDamage(e.getNewDamage()*1.3F);
        if(spec==EndWeaponSpec.ORGAN&&has(w,"sky_resonance_v"))e.setNewDamage(e.getNewDamage()*1.5F);
        if((spec==EndWeaponSpec.RINGS||spec==EndWeaponSpec.GAUNTLET)&&has(w,"rift_v"))e.setNewDamage(e.getNewDamage()*1.25F);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hit(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0||SECONDARY.get()||secondary(e.getSource()))return;
        if(e.getEntity() instanceof ServerPlayer p&&eligible(p)&&e.getSource().getEntity() instanceof LivingEntity attacker&&attacker!=p&&CombatTargeting.canAttack(attacker,p)){
            if(armor(p,"phase_trail_v",EquipmentSlot.FEET)&&ready(p,"phase_trail_v")){
                cooldown(p,"phase_trail_v",EndRuneRules.PHASE_CD);state(p).putLong("phase_until",now(p)+EndRuneRules.PHASE_TIME);p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);fx(p,p,ParticleTypes.PORTAL,24);
            }
            if(e.getNewDamage()>=8&&armor(p,"eternal_light_v",EquipmentSlot.CHEST)&&ready(p,"eternal_light_v")){
                cooldown(p,"eternal_light_v",EndRuneRules.LIGHT_CD);
                for(var t:around(p,p,6))if(control(p,t)){t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,60),p);t.addEffect(new MobEffectInstance(MobEffects.GLOWING,100),p);}
                fx(p,p,ParticleTypes.FLASH,12);
            }
        }
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!eligible(p)||e.getEntity() instanceof Player||!enemy(p,e.getEntity()))return;
        var t=e.getEntity();var w=weapon(p,e.getSource());if(!primary(e.getSource(),w))return;
        float damage=e.getNewDamage();
        if(has(w,"pursuing_star_v")&&count(p,t,w,"pursuing_star_v"))stars(p,t,damage);
        if(has(w,"dragon_heritage_v"))dragon(p,t,w,damage);
        if(has(w,"eternal_sleep_v"))sleep(p,t,w,damage);
        if(has(w,"oblivion_v"))oblivion(p,t,w,damage);
        if(has(w,"primordial_mor_v")){AcademyMor.infectRune(p,t);if(count(p,t,w,"primordial_mor_v"))around(p,t,6).stream().filter(v->v!=t).limit(5).forEach(v->AcademyMor.infectRune(p,v));}
        if(has(w,"stolen_soul_v")){p.heal(EndRuneRules.leech(damage));if(count(p,t,w,"stolen_soul_v")){fx(p,t,ParticleTypes.SOUL,16);bonus(p,t,damage*.8F);}}
        if(has(w,"displacement_v")&&control(p,t)&&ready(p,"displacement_v")&&count(p,t,w,"displacement_v"))displacement(p,t);
        if(has(w,"rift_v")&&count(p,t,w,"rift_v"))scheduleRift(p,t,damage);
        if(has(w,"sky_resonance_v")&&count(p,t,w,"sky_resonance_v")){
            fx(p,t,ParticleTypes.SONIC_BOOM,1);for(var v:around(p,t,5))bonus(p,v,damage*.7F);
        }
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var root=state(p);long time=now(p);
        boolean phase=eligible(p)&&armor(p,"phase_trail_v",EquipmentSlot.FEET);
        double speed=phase?(root.getLong("phase_until")>time?.75:.15):0;
        var a=p.getAttribute(Attributes.MOVEMENT_SPEED);if(a!=null){var old=a.getModifier(SPEED);if(old==null||old.amount()!=speed){if(old!=null)a.removeModifier(SPEED);if(speed!=0)a.addTransientModifier(new AttributeModifier(SPEED,speed,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}}
        if(!phase)root.remove("phase_until");
        rain(p,root,time);tickStars(p,root,time);
        if(root.contains("rift_pending",10)){var tag=root.getCompound("rift_pending");long due=tag.getLong("due");if(time<due)return;root.remove("rift_pending");
            if(!eligible(p)||time-due>40||!tag.hasUUID("target")||!tag.getString("world").equals(p.level().dimension().location().toString()))return;
            if(p.serverLevel().getEntity(tag.getUUID("target")) instanceof LivingEntity t&&enemy(p,t)&&p.distanceToSqr(t)<=4096){fx(p,t,ParticleTypes.REVERSE_PORTAL,40);for(var v:around(p,t,4))bonus(p,v,tag.getFloat("damage"));}
        }
    }
    private EndRuneEffects(){}
}
