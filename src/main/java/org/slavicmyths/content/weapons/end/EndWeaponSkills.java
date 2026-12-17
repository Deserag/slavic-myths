package org.slavicmyths.content.weapons.end;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.*;
import org.slavicmyths.combat.WeaponInputHandler.Action;

@EventBusSubscriber(modid="slavicmyths")
public final class EndWeaponSkills {
    private static long now(ServerPlayer p){return p.serverLevel().getGameTime();}
    private static CompoundTag ledger(ServerPlayer p){
        var data=p.getPersistentData();
        if(!data.contains(Player.PERSISTED_NBT_TAG,10))data.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        var root=data.getCompound(Player.PERSISTED_NBT_TAG);
        if(!root.contains("EndWeaponCooldowns",10))root.put("EndWeaponCooldowns",new CompoundTag());
        return root.getCompound("EndWeaponCooldowns");
    }
    private static void sync(ServerPlayer p,ItemStack stack,EndWeaponSpec spec){
        var tag=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();boolean changed=false;
        for(var a:Action.values())if(spec.intercepts(a)){String key=spec.key(a);long value=ledger(p).getLong(key);if(tag.getLong(key)!=value){tag.putLong(key,value);changed=true;}}
        if(changed)stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }
    private static boolean enemy(ServerPlayer p,LivingEntity t){
        return p!=t&&t.isAlive()&&!t.isSpectator()&&CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)&&p.hasLineOfSight(t);
    }
    private static boolean ally(ServerPlayer p,LivingEntity t){
        return t.isAlive()&&!t.isSpectator()&&(p==t||!t.getType().is(CombatTargeting.BOSS)&&CombatTargeting.relation(p,t,CombatTargeting.Context.AREA)==CombatTargeting.Relation.ALLY);
    }
    private static List<LivingEntity> around(ServerPlayer p,Vec3 at,double r,boolean friendly){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(r),e->e.getBoundingBox().getCenter().distanceToSqr(at)<=r*r&&(friendly?ally(p,e):enemy(p,e)))
            .stream().sorted(Comparator.comparingDouble(e->e.distanceToSqr(at))).limit(32).toList();
    }
    private static LivingEntity aim(ServerPlayer p,double r){
        Vec3 start=p.getEyePosition(),end=start.add(p.getLookAngle().scale(r));LivingEntity target=null;double best=r*r;
        for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(1),e->enemy(p,e))){
            var hit=t.getBoundingBox().inflate(.35).clip(start,end);
            if(hit.isPresent()&&start.distanceToSqr(hit.get())<best){best=start.distanceToSqr(hit.get());target=t;}
        }return target;
    }
    private static boolean hurt(ServerPlayer p,LivingEntity t,float damage){
        if(!enemy(p,t)||!t.hurt(MythDamageSources.caused("reward_sweep",p),damage))return false;p.setLastHurtMob(t);return true;
    }
    private static boolean controlled(ServerPlayer p,LivingEntity t){
        return !t.getType().is(CombatTargeting.BOSS)&&!CombatTargeting.controlResistant(t)&&CombatTargeting.canControl(p,t);
    }
    private static void effect(LivingEntity t,Holder<MobEffect> e,int ticks,int amp,ServerPlayer p){t.addEffect(new MobEffectInstance(e,ticks,amp),p);}
    private static void move(ServerPlayer p,LivingEntity t,Vec3 origin,double strength){
        if(!controlled(p,t))return;Vec3 d=origin.subtract(t.getBoundingBox().getCenter());if(d.lengthSqr()<.04)return;
        t.setDeltaMovement(t.getDeltaMovement().scale(.35).add(d.normalize().scale(strength)));t.hurtMarked=true;
    }
    private static void ring(ServerPlayer p,Vec3 at,double r,SimpleParticleType type){
        for(int i=0;i<28;i++){double a=i*Math.PI/14;p.serverLevel().sendParticles(type,at.x+Math.cos(a)*r,at.y,at.z+Math.sin(a)*r,1,.05,.05,.05,0);}
    }
    private static void beam(ServerPlayer p,LivingEntity t,SimpleParticleType type){
        Vec3 a=p.getEyePosition(),b=t.getBoundingBox().getCenter();for(int i=0;i<=24;i++){Vec3 v=a.lerp(b,i/24D);p.serverLevel().sendParticles(type,v.x,v.y,v.z,1,0,0,0,0);}
    }
    private static boolean shot(ServerPlayer p,float damage,int range,SimpleParticleType particles,Holder<MobEffect> debuff,int ticks){
        var t=aim(p,range);if(t==null)return false;beam(p,t,particles);
        if(hurt(p,t,damage)&&debuff!=null&&controlled(p,t))effect(t,debuff,ticks,0,p);return true;
    }
    private static boolean wave(ServerPlayer p,Vec3 at,double radius,float damage,SimpleParticleType particles,Holder<MobEffect> debuff,int ticks,double force){
        var list=around(p,at,radius,false);if(list.isEmpty())return false;
        for(var t:list)if(hurt(p,t,damage)&&controlled(p,t)){if(debuff!=null)effect(t,debuff,ticks,0,p);if(force!=0)move(p,t,at,force);}
        ring(p,at,radius,particles);return true;
    }
    private static boolean cleave(ServerPlayer p,double radius,float damage,SimpleParticleType particles,boolean leech){
        boolean hit=false;for(var t:around(p,p.getEyePosition(),radius,false)){
            Vec3 delta=t.getBoundingBox().getCenter().subtract(p.getEyePosition());if(p.getLookAngle().dot(delta.normalize())<.2)continue;
            if(hurt(p,t,damage)){hit=true;if(leech)p.heal(2F);beam(p,t,particles);}
        }return hit;
    }
    private static boolean healGroup(ServerPlayer p,double radius,float amount,boolean emergency){
        boolean healed=false;for(var t:around(p,p.position().add(0,1,0),radius,true)){
            if(t.getHealth()>=t.getMaxHealth()||emergency&&t.getHealth()>t.getMaxHealth()*.4F)continue;
            t.heal(amount);healed=true;
        }if(healed)ring(p,p.position().add(0,1,0),radius,ParticleTypes.HEART);return healed;
    }
    private static boolean buff(ServerPlayer p,double radius,Holder<MobEffect> effect,int ticks,int amp,SimpleParticleType particle){
        for(var t:around(p,p.position().add(0,1,0),radius,true))effect(t,effect,ticks,amp,p);
        ring(p,p.position().add(0,1,0),radius,particle);return true;
    }
    private static boolean cleanse(ServerPlayer p){
        boolean removed=false;
        for(var t:around(p,p.position().add(0,1,0),9,true))
            for(var e:new ArrayList<>(t.getActiveEffects()))if(e.getEffect().value().getCategory()==MobEffectCategory.HARMFUL)removed|=t.removeEffect(e.getEffect());
        if(removed)ring(p,p.position().add(0,1,0),9,ParticleTypes.END_ROD);return removed;
    }
    private static boolean step(ServerPlayer p,double range){
        Vec3 start=p.position(),end=start,dir=p.getLookAngle();
        for(double d=.5;d<=range;d+=.5){Vec3 candidate=start.add(dir.scale(d));BlockPos pos=BlockPos.containing(candidate);
            if(!p.serverLevel().hasChunkAt(pos)||!p.serverLevel().getWorldBorder().isWithinBounds(pos)||!p.serverLevel().noCollision(p.getBoundingBox().move(candidate.subtract(start))))break;
            end=candidate;
        }
        if(end.distanceToSqr(start)<1)return false;
        ring(p,start.add(0,1,0),1.5,ParticleTypes.PORTAL);p.teleportTo(end.x,end.y,end.z);p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;
        ring(p,end.add(0,1,0),1.5,ParticleTypes.REVERSE_PORTAL);return true;
    }
    private static boolean castSkill(ServerPlayer p,EndWeaponSpec s,Action a){
        Vec3 at=p.position().add(0,1,0);int slot=s.slot(a);
        return switch(s){
            case KLADENETS->switch(slot){
                case 0->cleave(p,4.5F,s.damage,ParticleTypes.SWEEP_ATTACK,false);
                case 1->cleave(p,7,82,ParticleTypes.SWEEP_ATTACK,false);
                case 2->{var t=aim(p,8);if(t==null)yield false;boolean hit=hurt(p,t,72);if(hit)p.heal(12);beam(p,t,ParticleTypes.SOUL);yield hit;}
                case 3->{var t=aim(p,12);if(t==null)yield false;float dmg=t.getHealth()<=t.getMaxHealth()*.25F?150:92;beam(p,t,ParticleTypes.SOUL_FIRE_FLAME);yield hurt(p,t,dmg);}
                default->false;
            };
            case LANTERN->switch(slot){
                case 0->shot(p,32,28,ParticleTypes.END_ROD,null,0);
                case 1->wave(p,at,8,35,ParticleTypes.FLASH,MobEffects.BLINDNESS,100,0);
                case 2->wave(p,at,10,42,ParticleTypes.SMOKE,MobEffects.DARKNESS,140,0);
                case 3->{buff(p,10,MobEffects.NIGHT_VISION,400,0,ParticleTypes.END_ROD);wave(p,at,10,62,ParticleTypes.END_ROD,MobEffects.GLOWING,200,0);yield true;}
                default->false;
            };
            case GRIMOIRE->switch(slot){
                case 0->shot(p,28,25,ParticleTypes.WITCH,MobEffects.WEAKNESS,60);
                case 1->shot(p,42,24,ParticleTypes.REVERSE_PORTAL,MobEffects.MOVEMENT_SLOWDOWN,120);
                case 2->wave(p,at,9,24,ParticleTypes.WITCH,MobEffects.MOVEMENT_SLOWDOWN,160,0);
                case 3->wave(p,at,12,70,ParticleTypes.REVERSE_PORTAL,MobEffects.WEAKNESS,200,0);
                default->false;
            };
            case BONE->switch(slot){
                case 1->shot(p,62,13,ParticleTypes.CRIT,MobEffects.MOVEMENT_SLOWDOWN,100);
                case 2->{effect(p,MobEffects.DAMAGE_RESISTANCE,180,1,p);ring(p,at,3,ParticleTypes.CRIT);yield true;}
                case 3->wave(p,at,8,85,ParticleTypes.EXPLOSION,MobEffects.WEAKNESS,120,-1.2);
                default->false;
            };
            case ORGAN->switch(slot){
                case 0->shot(p,31,32,ParticleTypes.NOTE,null,0);
                case 1->wave(p,at,10,44,ParticleTypes.NOTE,MobEffects.WEAKNESS,100,0);
                case 2->wave(p,at,12,35,ParticleTypes.CLOUD,null,0,-1.4);
                case 3->wave(p,at,16,75,ParticleTypes.SONIC_BOOM,MobEffects.MOVEMENT_SLOWDOWN,120,-1);
                default->false;
            };
            case ASTROLABE->switch(slot){
                case 0->shot(p,35,30,ParticleTypes.END_ROD,null,0);
                case 1->{var t=aim(p,24);yield t!=null&&wave(p,t.getBoundingBox().getCenter(),6,36,ParticleTypes.PORTAL,MobEffects.MOVEMENT_SLOWDOWN,120,1.4);}
                case 2->{var t=aim(p,24);if(t==null)yield false;beam(p,t,ParticleTypes.REVERSE_PORTAL);yield hurt(p,t,68);}
                case 3->{var t=aim(p,30);yield t!=null&&wave(p,t.getBoundingBox().getCenter(),9,90,ParticleTypes.END_ROD,null,0,0);}
                default->false;
            };
            case CHAIN->switch(slot){
                case 1->{var t=aim(p,18);if(t==null)yield false;beam(p,t,ParticleTypes.SOUL);boolean hit=hurt(p,t,38);if(hit)move(p,t,at,1.6);yield hit;}
                case 2->wave(p,at,7,57,ParticleTypes.SOUL,MobEffects.MOVEMENT_SLOWDOWN,100,0);
                case 3->wave(p,at,10,66,ParticleTypes.SOUL_FIRE_FLAME,MobEffects.WEAKNESS,240,0);
                default->false;
            };
            case CHALICE->switch(slot){
                case 0->{if(p.getHealth()>=p.getMaxHealth())yield false;p.heal(12F);ring(p,at,2,ParticleTypes.HEART);yield true;}
                case 1->healGroup(p,9,14F,false);
                case 2->healGroup(p,12,26F,true);
                case 3->buff(p,12,MobEffects.REGENERATION,260,1,ParticleTypes.HEART);
                default->false;
            };
            case RINGS->switch(slot){
                case 0->shot(p,34,26,ParticleTypes.REVERSE_PORTAL,null,0);
                case 1->{var t=aim(p,24);yield t!=null&&wave(p,t.getBoundingBox().getCenter(),7,42,ParticleTypes.PORTAL,null,0,1.7);}
                case 2->step(p,9);
                case 3->{var t=aim(p,24);yield t!=null&&wave(p,t.getBoundingBox().getCenter(),9,87,ParticleTypes.REVERSE_PORTAL,MobEffects.WEAKNESS,100,1.4);}
                default->false;
            };
            case GAUNTLET->switch(slot){
                case 1->{var t=aim(p,14);if(t==null)yield false;boolean hit=hurt(p,t,48);if(hit)move(p,t,at,1.6);beam(p,t,ParticleTypes.PORTAL);yield hit;}
                case 2->wave(p,at,7,45,ParticleTypes.REVERSE_PORTAL,MobEffects.MOVEMENT_SLOWDOWN,160,1);
                case 3->wave(p,at,9,92,ParticleTypes.EXPLOSION,MobEffects.WEAKNESS,120,-1.7);
                default->false;
            };
            case WING->switch(slot){
                case 1->cleave(p,9,50,ParticleTypes.CLOUD,false);
                case 2->{p.setDeltaMovement(p.getDeltaMovement().add(p.getLookAngle().multiply(.7,0,.7)).add(0,.95,0));p.hurtMarked=true;effect(p,MobEffects.SLOW_FALLING,160,0,p);ring(p,at,3,ParticleTypes.CLOUD);yield true;}
                case 3->wave(p,at,13,68,ParticleTypes.CLOUD,MobEffects.WEAKNESS,100,-1.6);
                default->false;
            };
            case CHOIR->switch(slot){
                case 0->buff(p,12,MobEffects.DAMAGE_RESISTANCE,240,1,ParticleTypes.ENCHANT);
                case 1->cleanse(p);
                case 2->buff(p,12,MobEffects.MOVEMENT_SPEED,360,1,ParticleTypes.CLOUD);
                case 3->buff(p,12,MobEffects.DAMAGE_BOOST,300,1,ParticleTypes.NOTE);
                default->false;
            };
        };
    }
    public static void cast(ServerPlayer p,ItemStack held,EndWeaponSpec spec,Action action){
        if(held!=p.getMainHandItem()||!p.isAlive()||p.isSpectator()||p.isUsingItem()||p.containerMenu!=p.inventoryMenu||p.isShiftKeyDown()!=action.shifted()||!spec.intercepts(action)||ledger(p).getLong(spec.key(action))>now(p))return;
        if(!castSkill(p,spec,action)){if(spec==EndWeaponSpec.KLADENETS&&action==Action.LEFT_CLICK)p.swing(InteractionHand.MAIN_HAND,true);return;}org.slavicmyths.content.runes.end.EndRuneEffects.skillUsed(p,held,action);int cooldown=org.slavicmyths.content.accessories.ExchangeAccessoryEffects.skillCooldown(p,held,spec.key(action),spec.magic,spec.cooldown(action));ledger(p).putLong(spec.key(action),now(p)+org.slavicmyths.content.armor.end.EndArmorEffects.weaponCooldown(p,cooldown));
        if(held.isDamageableItem()&&!p.hasInfiniteMaterials())held.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
        if(!held.isEmpty())sync(p,held,spec);p.swing(InteractionHand.MAIN_HAND,true);
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p&&p.tickCount%5==0){var stack=p.getMainHandItem();var spec=EndWeapons.spec(stack);if(spec!=null)sync(p,stack,spec);}
    }
    private EndWeaponSkills(){}
}
