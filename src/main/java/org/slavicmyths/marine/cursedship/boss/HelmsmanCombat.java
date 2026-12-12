package org.slavicmyths.marine.cursedship.boss;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.slavicmyths.marine.MarineEncounterSpawns;
import org.slavicmyths.marine.cursedship.crew.*;
import org.slavicmyths.ships.*;

/** Authoritative, telegraphed casts. Ship zones are stored in the ship frame. */
final class HelmsmanCombat {
    private final Helmsman mob;
    private final EnumMap<HelmsmanSkill,Integer> ready=new EnumMap<>(HelmsmanSkill.class);
    private HelmsmanSkill skill=HelmsmanSkill.NONE;
    private int age,rest=30,controlReady,scan,comboIndex;
    int protectedTicks;
    private boolean parried;
    private Vec3 anchor;
    private int anchorFloor;
    private Vec3 spear,velocity;
    private int flightAge;
    private boolean returning,hook;
    private final Set<UUID> outbound=new HashSet<>(),inbound=new HashSet<>();
    HelmsmanCombat(Helmsman mob){this.mob=mob;}
    boolean eligible(LivingEntity e){
        return e!=mob&&e.isAlive()&&e.level()==mob.level()&&!(e instanceof Helmsman)&&!(e instanceof CrewMember)
            &&(e instanceof Player p&&!p.isSpectator()&&!p.isCreative()||e instanceof Mob m&&MarineEncounterSpawns.isMarineBoss(m));
    }
    private LivingEntity target(ServerLevel w){
        LivingEntity current=mob.getTarget();if(current!=null&&eligible(current)&&mob.distanceToSqr(current)<64*64)return current;
        LivingEntity best=null;double score=48*48;
        for(var p:w.players())if(eligible(p)&&mob.distanceToSqr(p)<score){score=mob.distanceToSqr(p);best=p;}
        for(var m:w.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(40),MarineEncounterSpawns::isMarineBoss))
            if(eligible(m)&&mob.distanceToSqr(m)<score){score=mob.distanceToSqr(m);best=m;}
        mob.setTarget(best);return best;
    }
    void tick(ServerLevel w,FirstShipEntity ship){
        if(protectedTicks>0)protectedTicks--;
        tickHarpoon(w,ship);
        if(mob.isNoAi())return;
        LivingEntity t=mob.getTarget();
        if(scan--<=0||t==null||!eligible(t)){scan=20;t=target(w);}
        if(t!=null&&eligible(t)){
            if(ship!=null)HelmsmenEncounter.engage(ship);
            mob.lookAt(t,45,45);mob.setYRot(mob.yHeadRot);mob.yBodyRot=mob.getYRot();
        }
        if(skill!=HelmsmanSkill.NONE){
            age++;mob.publish(skill,age);
            if(t!=null&&eligible(t))execute(w,ship,t);
            if(age>=skill.duration){skill=HelmsmanSkill.NONE;mob.publish(skill,0);rest=mob.enraged()?8:13;}
            return;
        }
        if(t==null||!eligible(t))return;
        double d=mob.distanceTo(t);
        if(rest>0)rest--;
        if(rest==0){HelmsmanSkill next=choose(t,ship,d);if(next!=HelmsmanSkill.NONE){begin(next,t,ship);return;}}
        boolean retreat=mob.navigator()&&d<7;
        if(ship!=null){
            if(!mob.navigator()&&Math.abs(t.getY()-mob.getY())>3&&mob.tickCount%60==0)mob.deck.shift(ship,t);
            else if(retreat||d>(mob.navigator()?14:2.7))mob.deck.move(ship,t,mob.enraged()?.23:.15,retreat);
        }else if(d>3||retreat){
            if(retreat){Vec3 p=mob.position().add(mob.position().subtract(t.position()).normalize().scale(5));mob.getNavigation().moveTo(p.x,p.y,p.z,1.15);}
            else mob.getNavigation().moveTo(t,mob.enraged()?1.25:1);
        }
    }
    private boolean available(HelmsmanSkill s){return mob.tickCount>=ready.getOrDefault(s,0);}
    private HelmsmanSkill choose(LivingEntity t,FirstShipEntity ship,double d){
        boolean airborne=t.getY()>mob.getY()+3||t.isFallFlying();
        var other=mob.partner();
        boolean paired=other!=null&&(mob.getHealth()<mob.getMaxHealth()*.6||other.getHealth()<other.getMaxHealth()*.6);
        List<HelmsmanSkill> options=new ArrayList<>();
        if(mob.navigator()){
            if(spear==null&&d<40){options.add(HelmsmanSkill.HARPOON);if(d>4&&mob.tickCount>=controlReady)options.add(HelmsmanSkill.HOOK);}
            if(d<40){options.add(HelmsmanSkill.VOLLEY);options.add(HelmsmanSkill.SOULS);options.add(HelmsmanSkill.RAIN);}
            if(d<25&&mob.tickCount>=controlReady)options.add(HelmsmanSkill.VORTEX);
            if(d<7&&ship!=null)options.add(HelmsmanSkill.SHIFT);
            if(other!=null)options.add(HelmsmanSkill.WARD);
            if(mob.enraged())options.add(HelmsmanSkill.LAMENT);
            if(paired&&d<32){options.add(HelmsmanSkill.TRAP);options.add(HelmsmanSkill.DEAD_SEA);if(airborne)options.add(HelmsmanSkill.SKY);}
        }else{
            if(d<=3.5){options.add(HelmsmanSkill.COMBO);options.add(HelmsmanSkill.COMBO);options.add(HelmsmanSkill.BREAK_GUARD);options.add(HelmsmanSkill.PARRY);options.add(HelmsmanSkill.COUNTER);}
            if(d<=6)options.add(HelmsmanSkill.SWEEP);
            if(d<=24&&mob.tickCount>=controlReady)options.add(HelmsmanSkill.CHAIN);
            if(d>4&&d<16)options.add(HelmsmanSkill.DASH);
            if(ship!=null&&d<24)options.add(HelmsmanSkill.ORDER);
            if(mob.enraged()&&d<20)options.add(HelmsmanSkill.VENGEANCE);
            if(paired&&d<25){options.add(HelmsmanSkill.BOARDING);options.add(HelmsmanSkill.OATH);if(ship!=null)options.add(HelmsmanSkill.CREW);}
        }
        options.removeIf(s->!available(s)||s==HelmsmanSkill.TRAP&&spear!=null);
        if(airborne&&available(mob.navigator()?HelmsmanSkill.VOLLEY:HelmsmanSkill.CHAIN)&&d<24&&mob.tickCount>=controlReady)return mob.navigator()?HelmsmanSkill.VOLLEY:HelmsmanSkill.CHAIN;
        return options.isEmpty()?HelmsmanSkill.NONE:options.get(mob.getRandom().nextInt(options.size()));
    }
    private void begin(HelmsmanSkill s,LivingEntity t,FirstShipEntity ship){
        skill=s;age=0;parried=false;mob.getNavigation().stop();mob.publish(s,0);
        ready.put(s,mob.tickCount+(int)(s.cooldown*(mob.enraged()?.8:1)));
        anchor=t.position();if(ship!=null){var local=FirstShipHull.toLocal(t.getX(),t.getZ(),ship.getX(),ship.getZ(),ship.getYRot());anchor=new Vec3(local.x(),t.getY()-ship.getY(),local.z());}
        mob.playSound(SoundEvents.SOUL_ESCAPE.value(),.8F,.8F);
    }
    void enrage(){skill=HelmsmanSkill.ENRAGE;age=0;mob.publish(skill,0);mob.playSound(SoundEvents.BEACON_ACTIVATE,1,.6F);}
    private Vec3 zone(FirstShipEntity ship){
        if(ship==null)return anchor;var p=FirstShipHull.toWorld(anchor.x,anchor.z,ship.getX(),ship.getZ(),ship.getYRot());return new Vec3(p.x(),ship.getY()+anchor.y,p.z());
    }
    private void execute(ServerLevel w,FirstShipEntity ship,LivingEntity t){
        if(age<10&&age%3==0)particles(w,mob.position().add(0,1.1,0),5);
        switch(skill){
            case COMBO -> {if(age==10||age==19||age==28||age==40)strike(w,t,age==40?22:age==28?8:12,3.8,ship);}
            case SWEEP -> {if(age==16)area(w,mob.position(),5,24,true);}
            case CHAIN -> {if(age==15&&mob.distanceTo(t)<25&&visible(ship,t)){damage(t,10);pull(t,mob.position(),1.1);controlReady=mob.tickCount+100;var other=mob.partner();if(other!=null)other.combat.controlReady=other.tickCount+100;}}
            case DASH -> {if(age==10){approach(ship,t,1.2);strike(w,t,26,4,ship);}}
            case BREAK_GUARD -> {if(age==23&&mob.distanceTo(t)<4&&visible(ship,t)){if(t instanceof Player player)player.getCooldowns().addCooldown(Items.SHIELD,100);damage(t,32);}}
            case ORDER -> {if(age==18&&ship!=null)for(var m:w.getEntitiesOfClass(Mob.class,ship.getBoundingBox().inflate(24,18,24),m->m instanceof CrewMember c&&c.crew().belongs(ship))){m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST,200,0));m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,200,0));}}
            case COUNTER -> {if(age==30&&parried)strike(w,t,22,4,ship);}
            case PARRY -> {}
            case HARPOON,HOOK -> {if(age==14&&spear==null)launch(t,skill==HelmsmanSkill.HOOK);}
            case VOLLEY -> {if(age==18)volley(w,t,mob.enraged()?9:5);}
            case SOULS -> {if(age==18||age==24||age==30)bolt(w,t,10,0);}
            case VORTEX,DEAD_SEA -> {if(age>=20&&age%10==0){Vec3 z=zone(ship);particles(w,z,20);for(var e:near(w,z,5)){if(skill==HelmsmanSkill.DEAD_SEA&&org.slavicmyths.content.accessories.marine.SeaLordCrownEffects.wears(e))continue;pull(e,z,.25);e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,25,1));if(skill==HelmsmanSkill.DEAD_SEA&&age%30==0)damage(e,14);}}}
            case RAIN,BOARDING -> {Vec3 z=zone(ship);if(age<=40&&age%5==0)particles(w,z,12);if(age==42)area(w,z,4,22,false);if(skill==HelmsmanSkill.BOARDING&&age==15)area(w,mob.position(),4,18,true);}
            case SHIFT -> {if(age==13&&ship!=null){particles(w,mob.position(),25);mob.deck.shift(ship,t);particles(w,mob.position(),25);}}
            case WARD,OATH -> {if(age==15){var other=mob.partner();if(other!=null){other.combat.protectedTicks=120;if(skill==HelmsmanSkill.OATH)protectedTicks=120;}}}
            case TRAP -> {if(age==12&&spear==null)launch(t,true);if(age==38){var other=mob.partner();if(other!=null&&other.distanceTo(t)<5)other.combat.strike(w,t,32,5,ship);}}
            case CREW -> {if(age==20&&ship!=null)HelmsmenEncounter.reinforce(w,ship);}
            case SKY -> {if(age==15){pull(t,mob.partner()!=null?mob.partner().position():mob.position(),.8);volley(w,t,5);}}
            case VENGEANCE -> {if(age>=16&&age<=64&&(age-16)%12==0){approach(ship,t,.8);strike(w,t,19,4,ship);}}
            case LAMENT -> {if(age>=20&&age<=70&&(age-20)%10==0){particles(w,mob.position(),20);area(w,mob.position(),10,12,false);}}
            case ENRAGE -> {if(age%5==0)particles(w,mob.position().add(0,1,0),25);}
            default -> {}
        }
    }
    private boolean visible(FirstShipEntity ship,LivingEntity t){return mob.hasLineOfSight(t)&&(ship==null||DeckCrewBrain.visible(ship,mob.getEyePosition(),t.getEyePosition()));}
    boolean parry(DamageSource source){
        if(mob.navigator()||!(skill==HelmsmanSkill.PARRY||skill==HelmsmanSkill.COUNTER)||age<8||age>32||source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)||source.is(DamageTypeTags.IS_EXPLOSION))return false;
        Entity attacker=source.getDirectEntity();if(attacker==null)return false;
        Vec3 d=attacker.position().subtract(mob.position());Vec3 look=mob.getLookAngle();
        if(d.horizontalDistanceSqr()<.001||new Vec3(d.x,0,d.z).normalize().dot(new Vec3(look.x,0,look.z).normalize())<.4)return false;
        parried=true;mob.playSound(SoundEvents.SHIELD_BLOCK,1,.75F);if(mob.level() instanceof ServerLevel w)particles(w,mob.getEyePosition(),12);return true;
    }
    private void approach(FirstShipEntity ship,LivingEntity t,double amount){
        if(ship!=null){for(int i=0;i<5;i++)mob.deck.move(ship,t,amount/5,false);}
        else mob.setDeltaMovement(t.position().subtract(mob.position()).normalize().scale(amount));
    }
    private void strike(ServerLevel w,LivingEntity t,float value,double range,FirstShipEntity ship){
        if(mob.distanceTo(t)<=range&&visible(ship,t)){damage(t,value);particles(w,t.position().add(0,1,0),8);}
        mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1,.8F);
    }
    private List<LivingEntity> near(ServerLevel w,Vec3 p,double r){return w.getEntitiesOfClass(LivingEntity.class,new AABB(p,p).inflate(r),e->eligible(e)&&e.position().distanceToSqr(p)<=r*r);}
    private void area(ServerLevel w,Vec3 p,double r,float value,boolean push){particles(w,p,28);for(var e:near(w,p,r))if(mob.hasLineOfSight(e)&&(mob.ship()==null||DeckCrewBrain.visible(mob.ship(),mob.getEyePosition(),e.getEyePosition()))){damage(e,value);if(push)pull(e,p,-.7);}}
    private void damage(LivingEntity t,float value){if(eligible(t))t.hurt(mob.damageSources().mobAttack(mob),value*(mob.enraged()?1.2F:1F));}
    private void pull(LivingEntity t,Vec3 p,double v){if(t.position().distanceToSqr(p)<.1)return;Vec3 d=p.subtract(t.position()).normalize().scale(v);t.setDeltaMovement(t.getDeltaMovement().scale(.35).add(d));t.hurtMarked=true;}
    private void particles(ServerLevel w,Vec3 p,int count){w.sendParticles(ParticleTypes.SOUL,p.x,p.y,p.z,count,.55,.5,.55,.03);}
    private void bolt(ServerLevel w,LivingEntity t,float amount,double side){
        Arrow a=new Arrow(w,mob,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));
        Vec3 delta=t.getEyePosition().subtract(a.position());a.setBaseDamage(amount/2);
        Vec3 d=delta.yRot((float)side);a.shoot(d.x,d.y+delta.horizontalDistance()*.09,d.z,2F,1F);a.pickup=net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;w.addFreshEntity(a);
    }
    private void volley(ServerLevel w,LivingEntity t,int count){for(int i=0;i<count;i++)bolt(w,t,9,(i-(count-1)/2D)*.11);}
    private void launch(LivingEntity t,boolean hook){this.hook=hook;spear=mob.getEyePosition().add(mob.getLookAngle().scale(.5));velocity=t.getEyePosition().subtract(spear).normalize().scale(1.7);flightAge=0;returning=false;outbound.clear();inbound.clear();mob.playSound(SoundEvents.TRIDENT_THROW.value(),1,.8F);}
    private void tickHarpoon(ServerLevel w,FirstShipEntity ship){
        if(spear==null)return;
        if(++flightAge>100){clear();return;}
        Vec3 hand=mob.getEyePosition().add(0,-.55,0);
        if(returning){Vec3 d=hand.subtract(spear);if(d.length()<1.8){clear();mob.playSound(SoundEvents.TRIDENT_RETURN,1,1);return;}velocity=d.normalize().scale(mob.enraged()?2.9:2.1);}
        Vec3 next=spear.add(velocity);
        if(!w.hasChunkAt(net.minecraft.core.BlockPos.containing(next))){clear();return;}
        if(!returning){
            if(w.clip(new ClipContext(spear,next,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob)).getType()!=HitResult.Type.MISS||ship!=null&&!DeckCrewBrain.visible(ship,spear,next)||flightAge>=24){returning=true;return;}
        }
        for(var e:w.getEntitiesOfClass(LivingEntity.class,new AABB(spear,next).inflate(.65),this::eligible)){
            var seen=returning?inbound:outbound;if(seen.contains(e.getUUID()))continue;
            if(e.getBoundingBox().inflate(.35).clip(spear,next).isEmpty())continue;
            seen.add(e.getUUID());
            damage(e,returning?8:hook?18:16);
            if(!returning){if(hook){var other=mob.partner();pull(e,other!=null?other.position():mob.position(),1.2);controlReady=mob.tickCount+100;if(other!=null)other.combat.controlReady=other.tickCount+100;}returning=true;break;}
        }
        spear=next;w.sendParticles(ParticleTypes.SOUL,spear.x,spear.y,spear.z,3,.08,.08,.08,.015);
        Vec3 d=spear.subtract(mob.position());mob.publishHarpoon(new int[]{(int)(d.x*256),(int)(d.y*256),(int)(d.z*256),(int)(velocity.x*256),(int)(velocity.y*256),(int)(velocity.z*256)});
    }
    void clear(){spear=null;mob.publishHarpoon(new int[0]);}
}
