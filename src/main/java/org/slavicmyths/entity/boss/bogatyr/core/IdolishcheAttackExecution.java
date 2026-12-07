package org.slavicmyths.entity.boss.bogatyr.core;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.bogatyr.BogatyrConfig;
import org.slavicmyths.bogatyr.BogatyrLedger;
import org.slavicmyths.bogatyr.BogatyrRules;
import org.slavicmyths.bogatyr.BogatyrRules.State;
import static org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity.source;

/** Native attack dispatch and transient capture, minion, poison and hit state. */
final class IdolishcheAttackExecution {
    private final IdolishcheEntity owner;
    private long lastDanger;
    private UUID victim,minion,contestHero;
    private final Map<UUID,Long> poisonAt=new HashMap<>(),grabImmunity=new HashMap<>();
    private final Map<UUID,Integer> poisonTicks=new HashMap<>();
    private final Set<UUID> minions=new HashSet<>(),hit=new HashSet<>();
    private Vec3 locked=new Vec3(0,0,1);
    private float interruptMeter,heroInterrupt;
    IdolishcheAttackExecution(IdolishcheEntity owner){this.owner=owner;}
    boolean hasVictim(){return victim!=null;}
    boolean grabbed(LivingEntity e){return e!=null&&e.getUUID().equals(victim);}
    void begin(State s){if(s==State.STOMP_TELEGRAPH||s==State.CHARGE_WINDUP||s==State.BREATH_WINDUP){hit.clear();locked=owner.heading();owner.syncHeading(owner.getYRot());}if(s==State.FEED_CHEW){interruptMeter=0;heroInterrupt=0;}}
    void registeredDamage(float raw){if(owner.state()==State.FEED_CHEW&&owner.elapsed()>=12&&owner.elapsed()<=38){interruptMeter+=raw;if(interruptMeter>=32||heroInterrupt>=40&&interruptMeter>=8)interruptFeed();}if(victim!=null&&owner.handHit){interruptMeter+=raw;if(interruptMeter>=25){release(true);owner.begin(State.STUNNED,16);}}}
    void tickPoison(ServerLevel w){for(var id:new ArrayList<>(poisonAt.keySet()))if(w.getGameTime()>=poisonAt.get(id)){if(w.getEntity(id) instanceof LivingEntity e&&owner.valid(e))e.hurt(w.damageSources().indirectMagic(owner,owner),1);int left=poisonTicks.getOrDefault(id,0)-1;if(left<=0){poisonAt.remove(id);poisonTicks.remove(id);}else{poisonTicks.put(id,left);poisonAt.put(id,w.getGameTime()+40);}}}
    void clearMinions(ServerLevel w){for(var id:minions)if(w.getEntity(id) instanceof Zombie z)z.discard();minions.clear();}
    void clearPoison(){poisonAt.clear();poisonTicks.clear();}
    void choose(ServerLevel w,LivingEntity t,long startTick){float wanted=(float)Math.toDegrees(Math.atan2(t.getZ()-owner.getZ(),t.getX()-owner.getX()))-90;if(Math.abs(net.minecraft.util.Mth.wrapDegrees(wanted-owner.getYRot()))>25){owner.begin(State.ACQUIRE_TARGET,18);return;}long age=w.getGameTime()-startTick;if(w.getGameTime()-lastDanger<20)return;
        var food=ownMinions(w).stream().filter(z->owner.distanceToSqr(z)<=64).findFirst().orElse(null);
        if(owner.getHealth()<owner.getMaxHealth()*.85F&&owner.feeds<2&&food!=null&&owner.ready("feed")){minion=food.getUUID();owner.cooldown("feed",800);owner.begin(State.FEED_GRAB,24);return;}
        if(owner.feeds<2&&age>=240&&owner.ready("summon")&&ownMinions(w).size()<5&&(food==null||owner.hunger==2)){owner.cooldown("summon",840);owner.begin(State.FEED_SUMMON,50);return;}
        if(owner.distanceToSqr(t)>=81&&owner.distanceToSqr(t)<=529&&owner.ready("charge")){owner.cooldown("charge",340);owner.begin(State.CHARGE_WINDUP,28);return;}
        if(age>=80&&owner.distanceToSqr(t)<225&&owner.ready("stomp")){owner.cooldown("stomp",300);owner.begin(State.STOMP_TELEGRAPH,32);return;}
        if(owner.edge(t)<6&&owner.ready("grab")&&w.getGameTime()>=grabImmunity.getOrDefault(t.getUUID(),0L)){owner.cooldown("grab",360);owner.begin(State.GRAB_START,25);return;}
        if(owner.edge(t)<11&&owner.ready("breath")){owner.cooldown("breath",420);owner.begin(State.BREATH_WINDUP,25);return;}
        if(owner.edge(t)<4.8&&owner.ready("fist")){owner.begin(State.FIST_WINDUP,22);}
    }
    void step(ServerLevel w){int t=owner.elapsed();switch(owner.state()){
        case ACQUIRE_TARGET->{if(owner.valid(owner.getTarget()))owner.face(owner.getTarget());}
        case FIST_SLAM->{if(t==8){owner.cue("punch_impact_01");for(var e:owner.targets(5))if(owner.cone(e,4.8,95,owner.heading())&&e.getY()<owner.getY()+3&&owner.hasLineOfSight(e))damage(e,"fist",20, .8);owner.dust(25);lastDanger=w.getGameTime();}}
        case STOMP_PULSE->{if(t==4||t==10||t==16){int ring=(t-4)/6;owner.cue(switch(ring){case 0->"stomp_near_01";case 1->"stomp_mid_01";default->"stomp_outer_01";});for(var e:owner.targets(16)){double r=e.position().multiply(1,0,1).distanceTo(owner.originContact().multiply(1,0,1));int zone=r<=5?0:r<=10?1:r<=15?2:-1;if(zone!=ring||hit.contains(e.getUUID())||!groundVisible(e))continue;hit.add(e.getUUID());float raw=BogatyrRules.stompRaw(ring);if(e.getY()>owner.getY()+.55&&!e.onGround())raw*=.45F;damage(e,"stomp",raw,.65);}lastDanger=w.getGameTime();owner.dust(40);}}
        case GRAB_HOLD->{if(t==8&&victim==null){var target=owner.getTarget();if(owner.valid(target)&&!target.isBlocking()&&org.slavicmyths.combat.CombatTargeting.canControl(owner,target)&&owner.cone(target,6,62,owner.heading())&&owner.hasLineOfSight(target)){victim=target.getUUID();owner.syncVictim(target.getId());damage(target,"grasp",18,0);owner.cue("grasp_01");}}}
        case GRAB_THROW->{if(t==12){owner.cue("throw_01");release(false);lastDanger=w.getGameTime();}}
        case FEED_SUMMON->{if(t==29){summon(w);owner.cue("minions_summon_01");}}
        case FEED_GRAB->{if(minion!=null&&w.getEntity(minion) instanceof Zombie z){z.getNavigation().stop();z.setNoAi(true);z.setDeltaMovement(Vec3.ZERO);if(t>=14)z.teleportTo(owner.hand().x,owner.hand().y,owner.hand().z);}else owner.begin(State.IDLE,0);}
        case FEED_CHEW->{if(minion!=null&&w.getEntity(minion) instanceof Zombie z){var mouth=owner.position().add(owner.heading().scale(1.65)).add(0,7.45,0);var at=owner.hand().lerp(mouth,Math.clamp(t/14.0,0,1));z.teleportTo(at.x,at.y,at.z);if(t==18)owner.cue("eat_01");if(t==40){if(owner.feeds<2){owner.heal(45);owner.feeds++;}z.discard();minions.remove(minion);minion=null;owner.hunger=0;}}else if(t<40)owner.begin(State.IDLE,0);}
        case BREATH_ACTIVE->{if(t==1)owner.cue("poison_breath_01");if(t%10==0){for(var e:owner.targets(13))if(owner.cone(e,11,75,locked)&&owner.hasLineOfSight(e)&&e.getY()<owner.getY()+4&&!hit.contains(e.getUUID())){hit.add(e.getUUID());damage(e,"breath",20,0);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60));e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80));e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,50));poisonAt.put(e.getUUID(),w.getGameTime()+40);poisonTicks.put(e.getUUID(),2);}w.sendParticles(net.minecraft.core.particles.ColorParticleOption.create(net.minecraft.core.particles.ParticleTypes.ENTITY_EFFECT,0xFF879F43),owner.getX()+locked.x*4,owner.getY()+2,owner.getZ()+locked.z*4,14,2,1,2,.01);}lastDanger=w.getGameTime();}
        case CHARGE_RUNNING->{if(t==1)owner.cue("rush_charge_01");owner.setYRot(owner.lockedYaw());owner.yBodyRot=owner.getYRot();Vec3 next=owner.position().add(locked.scale(.31));if(!w.hasChunkAt(BlockPos.containing(next))||!w.getWorldBorder().isWithinBounds(BlockPos.containing(next))){owner.begin(State.SHIELD_RECOVER,15);return;}owner.setDeltaMovement(locked.scale(.31).add(0,owner.getDeltaMovement().y,0));for(var e:owner.targets(.8))if(!hit.contains(e.getUUID())&&owner.getBoundingBox().inflate(.4).intersects(e.getBoundingBox())){hit.add(e.getUUID());if(e instanceof IlyaEntity h&&h.shield()&&h.ready("contest")&&h.heading().dot(locked)<-.42){h.cooldown("contest",280);h.hurt(source(owner,"charge"),32);owner.setDeltaMovement(Vec3.ZERO);contestHero=h.getUUID();owner.begin(State.CONTEST,24);return;}damage(e,"charge",22,1.1);lastDanger=w.getGameTime();}if(owner.horizontalCollision&&thickWall(w)){owner.setDeltaMovement(Vec3.ZERO);owner.begin(State.STUNNED,50);}owner.dust(14);}
        case CONTEST->{owner.setDeltaMovement(Vec3.ZERO);if(t==6&&contestHero!=null&&w.getEntity(contestHero) instanceof IlyaEntity h){var delta=locked.scale(.35);if(w.noCollision(h,h.getBoundingBox().move(delta)))h.setPos(h.position().add(delta));}if(t==12&&BogatyrConfig.HINTS.get())owner.attackHint("gui.slavicmyths.171.combo_hint");}
        case RAGE_TRANSITION->{if(t==30){owner.cue("rage_01");owner.attackHint("gui.slavicmyths.171.boss.rage");}}
        default->{}
    }}
    void finish(ServerLevel w){switch(owner.state()){
        case FIST_WINDUP->owner.begin(State.FIST_SLAM,17);
        case FIST_SLAM->{owner.cooldown("fist",owner.rage()?61:72);owner.begin(State.SHIELD_RECOVER,16);}
        case STOMP_TELEGRAPH->owner.begin(State.STOMP_PULSE,22);
        case GRAB_START->owner.begin(State.GRAB_HOLD,18);
        case GRAB_HOLD->owner.begin(State.GRAB_THROW,24);
        case FEED_GRAB->owner.begin(State.FEED_CHEW,52);
        case BREATH_WINDUP->owner.begin(State.BREATH_ACTIVE,60);
        case CHARGE_WINDUP->owner.begin(State.CHARGE_RUNNING,44);
        case CHARGE_RUNNING->owner.begin(State.SHIELD_RECOVER,15);
        case CONTEST->owner.begin(State.STUNNED,16);
        default->owner.begin(State.CHASE,0);
    }}
    void holdVictim(ServerLevel w){if(w.getEntity(victim) instanceof LivingEntity e&&owner.valid(e)){var h=owner.hand();if(!w.noCollision(e,e.getBoundingBox().move(h.subtract(e.position())))||!owner.hasLineOfSight(e)){release(true);owner.begin(State.STUNNED,16);return;}e.setDeltaMovement(Vec3.ZERO);e.fallDistance=0;e.teleportTo(h.x,h.y,h.z);}else release(true);}
    void release(boolean rescued){if(victim!=null&&owner.level() instanceof ServerLevel w&&w.getEntity(victim) instanceof LivingEntity e){grabImmunity.put(victim,w.getGameTime()+240);if(rescued){var at=owner.position().add(owner.heading().scale(4.8));var safe=at.add(0,owner.getY()+.35-at.y,0);if(w.noCollision(e,e.getBoundingBox().move(safe.subtract(e.position()))))e.teleportTo(safe.x,safe.y,safe.z);e.fallDistance=0;}else{e.setDeltaMovement(owner.heading().scale(.9).add(0,.48,0));e.hurtMarked=true;e.getPersistentData().putLong("IdolThrowUntil",w.getGameTime()+80);e.getPersistentData().putUUID("IdolThrowBoss",owner.getUUID());}if(e instanceof IlyaEntity h&&rescued)h.begin(State.SHIELD_RECOVER,10);}victim=null;owner.syncVictim(-1);interruptMeter=0;}
    void struggle(ServerPlayer p){if(owner.grabbed(p)&&owner.ready("struggle")&&(owner.state()==State.GRAB_HOLD&&owner.elapsed()>=8||owner.state()==State.GRAB_THROW&&owner.elapsed()<12)){owner.cooldown("struggle",3);interruptMeter+=5;if(interruptMeter>=30){release(true);owner.begin(State.STUNNED,16);}}}
    private boolean thickWall(ServerLevel w){var p=BlockPos.containing(owner.position().add(locked.scale(2.3)).add(0,1,0));var q=BlockPos.containing(owner.position().add(locked.scale(3.3)).add(0,1,0));return w.hasChunkAt(p)&&w.hasChunkAt(q)&&w.getBlockState(p).isCollisionShapeFullBlock(w,p)&&w.getBlockState(q).isCollisionShapeFullBlock(w,q);}
    private void damage(LivingEntity e,String attack,float raw,double knock){if(owner.rage()&&!attack.equals("breath"))raw*=1.1F;if(e.hurt(source(owner,attack),raw)&&knock>0&&org.slavicmyths.combat.CombatTargeting.canControl(owner,e))e.knockback(knock,owner.getX()-e.getX(),owner.getZ()-e.getZ());}
    private List<Zombie> ownMinions(ServerLevel w){var result=new ArrayList<Zombie>();minions.removeIf(id->!(w.getEntity(id) instanceof Zombie z)||!z.isAlive());for(var id:minions)if(w.getEntity(id) instanceof Zombie z)result.add(z);return result;}
    private void summon(ServerLevel w){int remaining=Math.min(5-ownMinions(w).size(),owner.rage()?4:2+owner.getRandom().nextInt(2));for(int i=0;i<12&&remaining>0;i++){double a=i*Math.PI/6;var at=BogatyrLedger.safe(w,owner.position().add(Math.cos(a)*6,0,Math.sin(a)*6),.6,1.95,3);if(at==null||at.distanceToSqr(owner.origin)>26*26||!w.getEntitiesOfClass(ServerPlayer.class,new AABB(at,at).inflate(3)).isEmpty())continue;var z=EntityType.ZOMBIE.create(w);if(z==null)continue;z.moveTo(at.x,at.y,at.z,0,0);z.setPersistenceRequired();z.getPersistentData().putUUID("IdolOwner",owner.getUUID());z.getPersistentData().putUUID("IdolEncounter",owner.encounter);z.getPersistentData().putBoolean("feedEligible",true);z.setCanPickUpLoot(false);if(owner.getTarget()!=null)z.setTarget(owner.getTarget());if(w.addFreshEntity(z)){minions.add(z.getUUID());remaining--;}}}
    private boolean groundVisible(LivingEntity e){
        Vec3 from=owner.position().add(0,.5,0),to=e.position().add(0,.5,0);
        for(int i=0;i<=16;i++)if(!owner.level().hasChunkAt(BlockPos.containing(from.lerp(to,i/16.0))))return false;
        return owner.level().clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner)).getType()==HitResult.Type.MISS;
    }
    void heroMace(IlyaEntity h){if(owner.state()==State.FEED_CHEW&&owner.elapsed()>=12&&owner.elapsed()<=38){heroInterrupt+=40;if(interruptMeter>=8)interruptFeed();}if(victim!=null&&owner.level() instanceof ServerLevel w&&w.getEntity(victim) instanceof ServerPlayer&&h.position().distanceToSqr(owner.hand())<=20.25){release(true);owner.begin(State.STUNNED,16);}}
    private void interruptFeed(){if(owner.level() instanceof ServerLevel w&&minion!=null&&w.getEntity(minion) instanceof Zombie z){z.setNoAi(false);var at=owner.position().add(owner.heading().scale(5));z.teleportTo(at.x,owner.getY(),at.z);}minion=null;owner.hunger=0;owner.begin(State.STUNNED,16);}
}
