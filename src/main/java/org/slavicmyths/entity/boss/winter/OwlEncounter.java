package org.slavicmyths.entity.boss.winter;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.entity.boss.winter.morozko.FrostHazard;
import org.slavicmyths.entity.boss.winter.morozko.FrostShard;


import org.slavicmyths.owl.WinterOwlContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.morozko.*;
import org.slavicmyths.entity.boss.winter.rules.OwlRules;
import static org.slavicmyths.entity.boss.winter.rules.OwlRules.*;

/** Per-entity owl encounter: combat clocks, attack execution, trails, grab and spirit lifecycle. */
final class OwlEncounter {
 private final WinterOwl owl;
 private final OwlFlight flight;
 OwlEncounter(WinterOwl owl){this.owl=owl;this.flight=new OwlFlight(owl);}
 private final List<Patch> patches=new ArrayList<>();
 private final Set<UUID> spirits=new HashSet<>(),struck=new HashSet<>();
 private record Patch(Vec3 pos,long until){}
 private UUID parent,grabbed;
 private int life=600,combatAge,nextAttack=35,cursor,groundDue=260,lowDue=130;
 private Vec3 aim=Vec3.ZERO,landing;

 void bindSpirit(UUID id){parent=id;}
 int cursor(){return cursor;}
 void cursor(int value){cursor=value;}
 boolean valid(LivingEntity p){return p instanceof Player player&&!player.isCreative()&&!player.isSpectator()&&CombatTargeting.canAttack(owl,p,CombatTargeting.Context.NATIVE_DAMAGE);}
 private List<Player> players(ServerLevel w,Vec3 p,double r,double h){return w.getEntitiesOfClass(Player.class,new AABB(p,p).inflate(r,h,r),e->valid(e)&&e.position().subtract(p).horizontalDistanceSqr()<=r*r);}
 void begin(int a,LivingEntity p){owl.setActionFrame(a,0);struck.clear();if(p!=null)aim=p.position();if(a!=GROUND&&a!=LAND)owl.setNoGravity(true);}
 private void finish(){release();begin(ORBIT,owl.getTarget());nextAttack=combatAge+(owl.secondPhase()?25:45);}
 void release(){if(grabbed!=null&&owl.level() instanceof ServerLevel w&&w.getEntity(grabbed) instanceof LivingEntity p&&p.getVehicle()==owl)p.stopRiding();grabbed=null;}
 void cleanup(){patches.clear();if(owl.level() instanceof ServerLevel w)for(UUID id:spirits){Entity e=w.getEntity(id);if(e!=null)e.discard();}spirits.clear();}
 private void hit(LivingEntity p,float damage,int cold){if(valid(p)&&p.hurt(owl.damageSources().mobAttack(owl),damage))FrostCold.add(p,cold);}
 private void pulse(ServerLevel w,Vec3 pos,double r,double h,float damage,boolean push){for(Player p:players(w,pos,r,h)){if(!owl.hasLineOfSight(p))continue;hit(p,damage,12);if(push&&CombatTargeting.canControl(owl,p)){Vec3 v=p.position().subtract(pos).multiply(1,0,1).normalize();p.push(v.x*1.2,.28,v.z*1.2);}}}
 private void trail(ServerLevel w){Vec3 pos=flight.floor(w,owl.position(),30);if(pos==null)return;if(patches.size()>=80)patches.removeFirst();patches.add(new Patch(pos,w.getGameTime()+100));}
 private void tickPatches(ServerLevel w){long now=w.getGameTime();patches.removeIf(p->p.until<=now||!w.hasChunkAt(BlockPos.containing(p.pos)));if(owl.tickCount%10!=0)return;Set<UUID> affected=new HashSet<>();for(Patch patch:patches){FrostVisuals.ring(w,patch.pos,2.3,.05,8);for(Player p:players(w,patch.pos,2.3,.8))if(affected.add(p.getUUID())&&p.onGround()&&!p.hasEffect(org.slavicmyths.registry.ModEffects.AUKA_FROST_BLOOD)){p.addEffect(new MobEffectInstance(org.slavicmyths.registry.ModEffects.AUKA_FROST,80),owl);FrostCold.add(p,4);}}}
 private void icicle(ServerLevel w){double a=owl.getRandom().nextDouble()*Math.PI*2,r=1.5+owl.getRandom().nextDouble()*3;Vec3 at=owl.position().add(Math.cos(a)*r,1.6,Math.sin(a)*r);Vec3 ground=flight.floor(w,at,35);if(ground!=null&&w.noCollision(new AABB(at,at).inflate(.25)))FrostHazard.falling(owl,at,10,ground.y);}
 private void summon(ServerLevel w,LivingEntity p){spirits.removeIf(id->w.getEntity(id)==null);for(int i=0;i<3&&spirits.size()<3;i++){double a=i*Math.PI*2/3;Vec3 at=owl.position().add(Math.cos(a)*3,0,Math.sin(a)*3);if(!w.hasChunkAt(BlockPos.containing(at))||!w.noCollision(new AABB(at,at.add(.7,1.4,.7))))continue;WinterOwl s=WinterOwlContent.SPIRIT.get().create(w);if(s==null)continue;s.bindSpirit(owl.getUUID());s.moveTo(at);s.setTarget(p);if(w.addFreshEntity(s))spirits.add(s.getUUID());}}
 void spiritTick(ServerLevel w){if(--life<=0||parent==null||!(w.getEntity(parent) instanceof WinterOwl boss)||!boss.isAlive()){owl.discard();return;}LivingEntity p=boss.getTarget();if(!valid(p)){flight.steer(w,boss.position().add(0,2,0),.4);return;}combatAge++;flight.orbit(w,p,1.1,2.5,.63,combatAge);if(owl.tickCount%25==0&&owl.distanceToSqr(p)<16&&owl.hasLineOfSight(p))hit(p,5,5);if(owl.distanceToSqr(boss)>1600)owl.discard();}
 void tick(ServerLevel w){LivingEntity p=owl.getTarget();if(grabbed!=null&&w.getEntity(grabbed) instanceof LivingEntity held&&valid(held))p=held;if(!valid(p)||owl.distanceToSqr(p)>6400){p=players(w,owl.position(),64,40).stream().min(Comparator.comparingDouble(owl::distanceToSqr)).orElse(null);owl.setTarget(p);}
 if(!valid(p)){release();patches.clear();if(owl.action()!=GROUND)begin(GROUND,null);owl.setNoGravity(false);owl.setDeltaMovement(owl.getDeltaMovement().multiply(.6,1,.6));return;}
 combatAge++;tickPatches(w);int act=owl.action(),f=owl.frame()+1;owl.setFrame(f);
 if(act!=GROUND&&act!=LAND&&owl.tickCount%28==0)owl.playSound(SoundEvents.PHANTOM_FLAP,1.7F,.75F);
 if(act==GROUND){owl.setNoGravity(false);flight.face(p.position().subtract(owl.position()));if(owl.onGround()&&owl.distanceToSqr(p)>16&&owl.distanceToSqr(p)<144){Vec3 step=p.position().subtract(owl.position()).multiply(1,0,1).normalize().scale(.17);if(flight.clear(w,step))owl.setDeltaMovement(step.x,owl.getDeltaMovement().y,step.z);}if(f%35==20&&owl.distanceToSqr(p)<36)pulse(w,owl.position(),5,3,12,true);if(f>=140){begin(TAKEOFF,p);groundDue=combatAge+260;lowDue=combatAge+125;}return;}
 if(act==TAKEOFF){flight.steer(w,p.position().add(0,9,0),.48);if(f>=35)finish();return;}
 if(act==LAND){if(landing==null){begin(LOW,p);return;}owl.setNoGravity(true);flight.steer(w,landing,.38);if(owl.position().distanceToSqr(landing)<.4||owl.onGround()){begin(GROUND,p);owl.setNoGravity(false);owl.setDeltaMovement(Vec3.ZERO);}else if(f>=90){landing=null;begin(LOW,p);}return;}
 if(act==LOW){flight.orbit(w,p,.8,2.7,.23,combatAge);if(f%35==22)pulse(w,owl.position(),4,3,10,false);if(f>=100){landing=flight.findLanding(w,p);if(landing!=null&&combatAge>=groundDue)begin(LAND,p);else{groundDue=combatAge+110;lowDue=combatAge+120;finish();}}return;}
 if(act==ORBIT){if(combatAge>=groundDue){landing=flight.findLanding(w,p);begin(landing==null?LOW:LAND,p);return;}if(combatAge>=lowDue){lowDue=combatAge+180;begin(LOW,p);return;}flight.orbit(w,p,9,10,.5,combatAge);if(combatAge>=nextAttack){begin(OwlRules.attackAt(owl.secondPhase(),cursor++),p);owl.playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,.7F);}return;}
 switch(act){
 case TRAIL->{flight.orbit(w,p,5,6,.48,combatAge);if(f>=18&&f%5==0)trail(w);if(f>=110)finish();}
 case ICICLES->{flight.orbit(w,p,9,7,.46,combatAge);if(f>=18&&f%7==0)icicle(w);if(f>=105)finish();}
 case DIVE,MULTI_DIVE,GRAB->{int cycle=org.slavicmyths.entity.boss.winter.rules.OwlRules.diveCycle(act,f);if(cycle<=14){aim=p.position();flight.steer(w,p.position().add(0,7,0),.42);if(cycle==14)struck.clear();}else if(cycle<=32){flight.steer(w,aim.add(0,.6,0),.8);if(owl.getBoundingBox().inflate(.7).intersects(p.getBoundingBox())&&owl.hasLineOfSight(p)&&struck.add(p.getUUID())){hit(p,act==GRAB?8:15,6);if(act==GRAB&&grabbed==null&&CombatTargeting.canControl(owl,p)&&!p.isPassenger()&&p.startRiding(owl,true))grabbed=p.getUUID();}}else flight.steer(w,p.position().add(0,8,0),.52);if(act==GRAB&&grabbed!=null&&f>=35){flight.steer(w,aim.add(0,9,0),.48);if(f==65)release();}if(f>=org.slavicmyths.entity.boss.winter.rules.OwlRules.diveDuration(act)){release();landing=flight.findLanding(w,p);begin(landing!=null?LAND:LOW,p);}}
 case FEATHERS->{flight.steer(w,p.position().add(0,6,0),.33);if(f==18||f==30||f==42){Vec3 side=p.position().subtract(owl.position()).multiply(1,0,1).normalize().yRot(Mth.HALF_PI);for(int i=-2;i<=2;i++)FrostShard.launch(owl,p.getEyePosition().add(side.scale(i*1.6)),7,5,null);}if(f>=54)finish();}
 case GUST,SCREAM->{flight.steer(w,p.position().add(0,1.5,0),.26);if(f==22){owl.playSound(act==GUST?SoundEvents.PHANTOM_FLAP:SoundEvents.PHANTOM_AMBIENT,2,.65F);FrostVisuals.ring(w,owl.position(),8,1,32);pulse(w,owl.position(),8,5,act==GUST?9:11,act==GUST);if(act==SCREAM)for(Player v:players(w,owl.position(),8,5))if(owl.hasLineOfSight(v))v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,0));}if(f>=44)finish();}
 case RUNES->{flight.orbit(w,p,6,6,.28,combatAge);if(f==18||f==40)for(Player v:players(w,p.position(),14,8)){Vec3 at=FrostWorld.safe(w,v.position(),.7F,2.5F,1);if(at!=null)FrostHazard.spike(owl,at,24,10,8,null);}if(f>=82)finish();}
 case BLIZZARD->{flight.orbit(w,p,8,9,.38,combatAge);if(f>=20&&f%10==0){FrostVisuals.storm(w,aim,14);for(Player v:players(w,aim,14,8)){FrostCold.add(v,4);v.addEffect(new MobEffectInstance(MobEffects.DARKNESS,25));}}if(f>=150)finish();}
 case SUMMON->{flight.steer(w,p.position().add(0,6,0),.25);if(f==30)summon(w,p);if(f>=55)finish();}
 case TORNADO->{flight.orbit(w,p,6,8,.35,combatAge);if(f>=18&&f%4==0)for(int i=0;i<3;i++){double a=i*Math.PI*2/3+f*.035;Vec3 c=aim.add(Math.cos(a)*5,0,Math.sin(a)*5);FrostVisuals.storm(w,c,2);for(Player v:players(w,c,3,3)){if(!CombatTargeting.canControl(owl,v)||!owl.hasLineOfSight(v))continue;Vec3 pull=c.subtract(v.position()).multiply(1,0,1).normalize();v.push(pull.x*.18,.04,pull.z*.18);if(f%20==0)hit(v,5,6);}}if(f>=110)finish();}
 case AWAKEN->{flight.steer(w,p.position().add(0,1.5,0),.25);if(f<35&&f%5==0)FrostVisuals.ring(w,owl.position(),4+f*.15,.2,24);if(f==36){FrostHazard.wave(owl,13,14,12,null);pulse(w,owl.position(),6,4,10,true);}if(f>=58){landing=flight.findLanding(w,p);begin(landing!=null?LAND:LOW,p);}}
 default->finish();
 }}

}
