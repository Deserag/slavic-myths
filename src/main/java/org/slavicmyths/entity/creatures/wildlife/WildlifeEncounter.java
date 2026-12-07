package org.slavicmyths.entity.creatures.wildlife;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.*;
import org.slavicmyths.entity.creatures.wildlife.WildlifeEntity.Kind;

/** Native wildlife reaction, pack coordination, attack timeline and summon admission.
 * Family identity remains in WildlifeFamily, while client animation and synced fields stay native.
 */
final class WildlifeEncounter {
 private final WildlifeEntity animal;
 private BlockPos territory;
 private boolean rage;
 private int actionTicks,actionLength,recovery,alertTicks,fleeTicks,leapCooldown;
 private Vec3 chargeDirection=Vec3.ZERO;
 private LivingEntity danger;
 private long angerUntil;
 private int packRole,packSize;private Vec3 herdEscape=Vec3.ZERO;
 WildlifeEncounter(WildlifeEntity animal){this.animal=animal;}
 void setTerritory(BlockPos pos){territory=pos;}
 BlockPos territory(){return territory;}
 void ensureTerritory(){if(territory==null)territory=animal.blockPosition();}
 boolean rage(){return rage;}
 void enrage(){rage=true;}
 void restore(boolean rage,BlockPos territory){this.rage=rage;this.territory=territory;}
 void resetAfterLoad(){actionTicks=recovery=0;}
 boolean active(){return actionTicks>0||animal.getTarget()!=null||fleeTicks>0;}
 void action(int s,int ticks){animal.state(s);actionTicks=actionLength=ticks;animal.syncAction(ticks);animal.getNavigation().stop();}
 private boolean valid(LivingEntity e){return e!=null&&e.isAlive()&&(!(e instanceof Player)||!((Player)e).isCreative()&&!e.isSpectator());}

 void onHurt(DamageSource source){
  if(!animal.getPersistentData().getBoolean("GreyPackAlly")&&!animal.getPersistentData().getBoolean("summonedByGreyWolf")&&!animal.level().isClientSide&&source.getEntity() instanceof LivingEntity){
   LivingEntity attacker=(LivingEntity)source.getEntity();
   if(valid(attacker)){
    if(animal.kind()==Kind.CUB||animal.kind()==Kind.DOE||animal.kind()==Kind.STAG&&animal.distanceToSqr(attacker)>9){danger=attacker;fleeTicks=180;animal.setTarget(null);}
    else {animal.setTarget(attacker);angerUntil=animal.level().getGameTime()+400;}
    if(animal.kind()==Kind.CUB&&animal.parentId()!=null&&animal.level() instanceof ServerLevel world&&world.getEntity(animal.parentId()) instanceof WildlifeEntity parent&&parent.isMother()&&animal.distanceToSqr(parent)<=32*32){
     parent.setTarget(attacker);parent.encounter().angerUntil=animal.level().getGameTime()+400;parent.encounter().rage=true;parent.encounter().action(STAND,20);
    }
    if(animal.kind()==Kind.WOLF||animal.kind()==Kind.CUB)for(WildlifeEntity ally:animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(14),a->a!=animal&&!a.getPersistentData().getBoolean("GreyPackAlly")&&!a.getPersistentData().getBoolean("summonedByGreyWolf")&&(animal.kind()==Kind.CUB?a.kind()==Kind.BEAR:a.kind()==Kind.WOLF))){
     if(animal.kind()==Kind.CUB&&animal.parentId()!=null&&!animal.parentId().equals(ally.getUUID()))continue;
     ally.setTarget(attacker);ally.encounter().angerUntil=animal.level().getGameTime()+400;ally.encounter().rage=ally.isMother();
     if(animal.kind()==Kind.CUB)ally.encounter().action(STAND,20);
    }
    if(animal.kind()==Kind.STAG||animal.kind()==Kind.DOE)for(var ally:animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(14),a->a!=animal&&(a.kind()==Kind.STAG||a.kind()==Kind.DOE))){ally.encounter().danger=attacker;ally.encounter().fleeTicks=160;ally.encounter().alertTicks=5+ally.getId()%10;}
    if(animal.kind()==Kind.WOLF&&animal.getHealth()<animal.getMaxHealth()*.35F){danger=attacker;fleeTicks=100;animal.setTarget(null);}
   }
  }
 }
 private void inspect(){
  Player player=animal.level().getNearestPlayer(animal,animal.isMother()?21:animal.kind()==Kind.BEAR?7:animal.kind()==Kind.BOAR?5:14);
  if(!valid(player))player=null;
  boolean veles=player!=null&&org.slavicmyths.item.FolkEquipmentEffects.wears(player,org.slavicmyths.registry.ModItems.VELES_AMULET.get());
  if((animal.kind()==Kind.CUB||animal.isFawn())&&animal.getTarget()==null&&fleeTicks==0){
   WildlifeEntity adult=animal.parentId()!=null&&animal.level() instanceof ServerLevel w&&w.getEntity(animal.parentId()) instanceof WildlifeEntity a?a:null;
   if(adult!=null&&animal.distanceToSqr(adult)>9)animal.getNavigation().moveTo(adult,1.05);
   if(player!=null&&animal.distanceToSqr(player)<49*(veles?.55*.55:1)){danger=player;fleeTicks=100;}
   return;
  }
  if((animal.kind()==Kind.STAG||animal.kind()==Kind.DOE)&&animal.familyState().herdId()!=null&&player==null&&fleeTicks==0&&animal.getTarget()==null){
   var herd=animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(24),a->a!=animal&&animal.familyState().herdId().equals(a.familyState().herdId())&&!a.isFawn()&&a.isAlive());
   if(!herd.isEmpty()){
    Vec3 center=Vec3.ZERO;for(var member:herd)center=center.add(member.position());center=center.scale(1.0/herd.size());
    if(animal.position().distanceToSqr(center)>36)animal.getNavigation().moveTo(center.x,center.y,center.z,.85);
   }
  }
  if(animal.kind()==Kind.WOLF&&!animal.getPersistentData().getBoolean("summonedByGreyWolf")&&animal.getTarget()==null&&(animal.tickCount+animal.getId())%100<20){
   LivingEntity prey=animal.level().getEntitiesOfClass(net.minecraft.world.entity.animal.Sheep.class,animal.getBoundingBox().inflate(16),a->a.isAlive()).stream().findFirst().orElse(null);
   if(prey!=null){animal.setTarget(prey);angerUntil=animal.level().getGameTime()+300;}
  }
  if(player==null||animal.getTarget()!=null||fleeTicks>0)return;
  if(animal.kind()==Kind.DOE||animal.kind()==Kind.STAG){
   if(veles&&animal.distanceToSqr(player)>=14*14*.55*.55)return;
   org.slavicmyths.content.accessories.FolkAccessoryItem.award(player,"wildlife_encounter");
   danger=player;alertTicks=20;fleeTicks=140;herdEscape=animal.position().subtract(player.position()).multiply(1,0,1).normalize();
   for(var ally:animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(12),a->a!=animal&&(a.kind()==Kind.STAG||a.kind()==Kind.DOE))){ally.encounter().danger=player;ally.encounter().herdEscape=herdEscape;ally.encounter().alertTicks=5+ally.getId()%12;ally.encounter().fleeTicks=140;}
   animal.voice("alert",.4F);return;
  }
  if(animal.kind()==Kind.BEAR||animal.kind()==Kind.BOAR){
   double threshold=animal.kind()==Kind.BEAR?3.2:2.5;
   var cubs=animal.isMother()?animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(14),a->a.kind()==Kind.CUB&&animal.getUUID().equals(a.parentId())):List.<WildlifeEntity>of();
   Player intruder=player;boolean cub=animal.isMother()&&cubs.stream().anyMatch(a->a.distanceToSqr(intruder)<49);
   if(cub)threshold=14;
   if(!cub&&veles)threshold*=.55;
   if(cub||animal.distanceToSqr(player)<threshold*threshold){animal.setTarget(player);angerUntil=animal.level().getGameTime()+220;action(animal.kind()==Kind.BEAR?STAND:WINDUP,animal.kind()==Kind.BEAR?25:12);animal.voice(animal.kind()==Kind.BEAR?"roar":"alert",.65F);}
  }
 }

 void tickNative(){
  if(org.slavicmyths.artifact.ArtifactEvents.calm(animal)||org.slavicmyths.artifact.ArtifactEvents.summoned(animal)){actionTicks=fleeTicks=alertTicks=0;Vec3 motion=animal.getDeltaMovement();animal.state(motion.x*motion.x+motion.z*motion.z>.001?WALK:IDLE);return;}
  if(recovery>0)recovery--;if(leapCooldown>0)leapCooldown--;
  if(animal.getTarget()!=null&&(!valid(animal.getTarget())||animal.level().getGameTime()>angerUntil||animal.distanceToSqr(animal.getTarget())>24*24||territory.distSqr(animal.blockPosition())>32*32)){
   animal.setTarget(null);actionTicks=0;animal.state(IDLE);animal.getNavigation().moveTo(territory.getX()+.5,territory.getY(),territory.getZ()+.5,.9);
  }
  if(!animal.getPersistentData().getBoolean("GreyPackAlly")&&!animal.getPersistentData().getBoolean("summonedByGreyWolf")&&(animal.tickCount+animal.getId())%20==0&&actionTicks==0)inspect();
  if(animal.kind()==Kind.WOLF&&animal.getTarget()!=null&&(animal.tickCount+animal.getId())%20==0){
   var pack=animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(16),a->a.kind()==Kind.WOLF&&a.getTarget()==animal.getTarget()&&a.isAlive()&&a.getPersistentData().getBoolean("summonedByGreyWolf")==animal.getPersistentData().getBoolean("summonedByGreyWolf")&&a.getPersistentData().getBoolean("GreyPackAlly")==animal.getPersistentData().getBoolean("GreyPackAlly")&&(!animal.getPersistentData().getBoolean("GreyPackAlly")||Objects.equals(a.getPersistentData().getUUID("GreyPackOwner"),animal.getPersistentData().getUUID("GreyPackOwner"))));
   pack.sort(Comparator.comparingInt(Entity::getId));packRole=Math.max(0,pack.indexOf(animal))%4;
   if(packSize>pack.size()&&animal.getRandom().nextBoolean()){danger=animal.getTarget();fleeTicks=100;animal.setTarget(null);}packSize=pack.size();
  }
  if(actionTicks==0&&animal.getTarget()==null&&fleeTicks==0){
   double speed=animal.getDeltaMovement().x*animal.getDeltaMovement().x+animal.getDeltaMovement().z*animal.getDeltaMovement().z;
   animal.state(animal.isInWaterOrBubble()?SWIM:speed>.045?RUN:speed>.007?TROT:speed>.0003?WALK:IDLE);
  }
 }
 private void soil(int count){
  if(animal.level() instanceof ServerLevel)((ServerLevel)animal.level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,animal.level().getBlockState(animal.blockPosition().below())),animal.getX(),animal.getY()+.12,animal.getZ(),count,.3,.05,.3,.03);
 }
 private void strike(LivingEntity target,float multiplier,float knock){
  if(animal.getPersistentData().getBoolean("GreyPackAlly")&&(animal.ringOwner()==null||!org.slavicmyths.content.accessories.finist.GreyPackRing.enemy(animal.ringOwner(),target)))return;
  if(!valid(target)||animal.distanceToSqr(target)>Math.pow(animal.getBbWidth()+target.getBbWidth()+1,2)||!animal.hasLineOfSight(target))return;
  int blockedBefore=target instanceof net.minecraft.server.level.ServerPlayer?((net.minecraft.server.level.ServerPlayer)target).getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DAMAGE_BLOCKED_BY_SHIELD)):0;
  float damage=(float)animal.getAttributeValue(Attributes.ATTACK_DAMAGE)*multiplier;
  if(animal.kind()==Kind.BOAR&&animal.motion()==CHARGE)damage=7;
  if(animal.isMother())damage=animal.motion()==CHARGE?10:rage?9:8;
  target.hurt(animal.damageSources().mobAttack(animal),damage);
  if(knock>0)target.knockback(knock,animal.getX()-target.getX(),animal.getZ()-target.getZ());
  boolean blocking=target instanceof net.minecraft.server.level.ServerPlayer&&((net.minecraft.server.level.ServerPlayer)target).getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DAMAGE_BLOCKED_BY_SHIELD))>blockedBefore;
  if(blocking&&animal.kind()==Kind.BOAR&&target instanceof Player){
   org.slavicmyths.content.accessories.FolkAccessoryItem.award(target,"boar_charge_block");
   Player p=(Player)target;
   p.getCooldowns().addCooldown(p.getUseItem().getItem(),30);p.stopUsingItem();animal.voice("impact",.75F);
  }
 }

 boolean ringControl(){var d=animal.getPersistentData();if(!d.getBoolean("GreyPackAlly")||!(animal.level() instanceof ServerLevel w))return false;var p=animal.ringOwner();long now=w.getServer().overworld().getGameTime();
  if(p==null||!p.isAlive()||p.isSpectator()||now>=d.getLong("GreyPackExpires")||!d.hasUUID("GreyPackActivation")||!org.slavicmyths.content.accessories.finist.GreyPackRing.data(p).hasUUID("Activation")||!d.getUUID("GreyPackActivation").equals(org.slavicmyths.content.accessories.finist.GreyPackRing.data(p).getUUID("Activation"))){animal.setTarget(null);actionTicks=fleeTicks=alertTicks=0;if(!d.contains("GreyPackFade")){d.putLong("GreyPackFade",now);animal.getNavigation().stop();animal.playSound(org.slavicmyths.finist.FinistSounds.get("ring_expire"),.2F,1);w.sendParticles(ParticleTypes.POOF,animal.getX(),animal.getY()+.4,animal.getZ(),3,.1,.1,.1,0);}if(now-d.getLong("GreyPackFade")>=8)animal.discard();return true;}
  var chosen=org.slavicmyths.content.accessories.finist.GreyPackRing.target(p,animal);if(chosen!=animal.getTarget()){actionTicks=fleeTicks=alertTicks=0;animal.setTarget(chosen);}angerUntil=d.getLong("GreyPackExpires");territory=p.blockPosition();if(chosen==null){animal.state(animal.getDeltaMovement().horizontalDistanceSqr()>.007?RUN:WALK);return true;}return false;
 }
 boolean greyWolfControl(){
  var d=animal.getPersistentData();if(!d.getBoolean("summonedByGreyWolf")||!(animal.level() instanceof ServerLevel w))return false;
  long now=w.getGameTime();var actor=d.hasUUID("greyWolfActor")?w.getEntity(d.getUUID("greyWolfActor")):null;var target=d.hasUUID("targetPlayerUUID")?(ServerPlayer)w.getPlayerByUUID(d.getUUID("targetPlayerUUID")):null;
  boolean leaving=d.contains("greyWolfLeave")||now>=d.getLong("expireGameTime")||!(actor instanceof org.slavicmyths.entity.boss.story.wolf.GreyWolf wolf)||!wolf.ownsPack(d.getUUID("targetPlayerUUID"))||target==null||!target.isAlive()||target.level()!=animal.level()||w.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL;
  if(leaving){animal.setTarget(null);actionTicks=fleeTicks=alertTicks=0;if(!d.contains("greyWolfLeave")){d.putLong("greyWolfLeave",now);animal.getNavigation().stop();}long elapsed=now-d.getLong("greyWolfLeave");if(elapsed>=40){animal.discard();return true;}if(elapsed%10==0&&actor!=null){var away=animal.position().subtract(actor.position()).multiply(1,0,1).normalize().scale(6);animal.getNavigation().moveTo(animal.getX()+away.x,animal.getY(),animal.getZ()+away.z,1);}animal.state(WALK);return true;}
  if(now<d.getLong("greyWolfActivate")){animal.setTarget(null);animal.getNavigation().stop();animal.state(ALERT);return true;}
  animal.setTarget(target);angerUntil=d.getLong("expireGameTime");territory=actor.blockPosition();return false;
 }

  void tickGoal(){
   if(animal.getPersistentData().getBoolean("summonedByGreyWolf")&&animal.getPersistentData().contains("greyWolfLeave"))return;
   if(org.slavicmyths.artifact.ArtifactEvents.calm(animal)||org.slavicmyths.artifact.ArtifactEvents.summoned(animal))return;
   LivingEntity target=animal.getTarget();
   if(fleeTicks>0&&valid(danger)){
    if(alertTicks>0){alertTicks--;animal.state(ALERT);animal.getNavigation().stop();animal.getLookControl().setLookAt(danger,20,20);return;}
    fleeTicks--;animal.state(FLEE);
    if(animal.tickCount%10==0){Vec3 away=herdEscape.lengthSqr()>0?herdEscape:animal.position().subtract(danger.position()).multiply(1,0,1).normalize();var flee=net.minecraft.world.entity.ai.util.LandRandomPos.getPosAway(animal,10,3,animal.position().subtract(away.scale(8)));if(flee!=null)animal.getNavigation().moveTo(flee.x,flee.y,flee.z,1.45);}
    if((animal.kind()==Kind.STAG||animal.kind()==Kind.DOE)&&animal.onGround()&&!animal.isInWater()&&leapCooldown==0&&animal.distanceToSqr(danger)<64){
     animal.setDeltaMovement(animal.getDeltaMovement().add(0,.48,0));leapCooldown=70;
    }
    return;
   }else if(fleeTicks>0)fleeTicks=0;
   if(actionTicks>0){
    actionTicks--;
    if(animal.motion()==CHARGE){
     if(animal.horizontalCollision){action(STUN,35);animal.voice("impact",.75F);soil(8);return;}
     double speed=.22+.46*(1-actionTicks/(double)actionLength);
     animal.setDeltaMovement(chargeDirection.scale(speed).add(0,animal.getDeltaMovement().y,0));
     if(animal.tickCount%4==0)soil(3);
     if(valid(target)&&animal.distanceToSqr(target)<3.5){strike(target,1.35F,1);action(STUN,20);return;}
    }else{
     animal.getNavigation().stop();
     if(valid(target))animal.getLookControl().setLookAt(target,20,20);
     if(animal.motion()==WINDUP&&actionTicks%9==0)soil(3);
     if(animal.kind()==Kind.WOLF&&animal.motion()==ATTACK&&actionTicks==actionLength/2+2&&valid(target)&&animal.hasLineOfSight(target)&&animal.onGround()&&!animal.isInWater()){
      Vec3 lunge=target.position().subtract(animal.position()).multiply(1,0,1).normalize().scale(.35);
      if(animal.level().noCollision(animal,animal.getBoundingBox().move(lunge)))animal.setDeltaMovement(lunge.add(0,.05,0));
     }
     if(animal.motion()==ATTACK&&actionTicks==actionLength/2){strike(target,animal.kind()==Kind.BEAR&&animal.attackStyle()==1?1.35F:1,animal.kind()==Kind.STAG?.6F:.15F);animal.voice("attack",.55F);}
    }
    if(actionTicks==0){
     if(animal.motion()==WINDUP&&valid(target)){
      chargeDirection=target.position().subtract(animal.position()).multiply(1,0,1).normalize();animal.setYRot((float)(Math.atan2(chargeDirection.z,chargeDirection.x)*180/Math.PI)-90);animal.setYHeadRot(animal.getYRot());action(CHARGE,12);animal.voice("attack",.7F);
     }else{recovery=animal.kind()==Kind.BEAR?(rage?25:30):animal.kind()==Kind.WOLF?14:20;animal.state(IDLE);}
    }return;
   }
   if(!valid(target))return;
   if(recovery>0){
    if(animal.kind()==Kind.WOLF&&animal.tickCount%8==0){Vec3 away=animal.position().subtract(target.position()).normalize().scale(3);animal.getNavigation().moveTo(animal.getX()+away.x,animal.getY(),animal.getZ()+away.z,.9);}
    else animal.getNavigation().stop();return;
   }
   double distance=animal.distanceToSqr(target);
   if(animal.kind()==Kind.STAG&&distance>9){danger=target;fleeTicks=120;animal.setTarget(null);return;}
   if(animal.isMother()&&distance>=25){
    if(animal.tickCount%8!=0&&animal.getNavigation().isInProgress()){animal.state(RUN);return;}
    var cub=animal.level().getEntitiesOfClass(WildlifeEntity.class,animal.getBoundingBox().inflate(14),a->a.kind()==Kind.CUB&&animal.getUUID().equals(a.parentId())).stream().min(Comparator.comparingDouble(a->a.distanceToSqr(target))).orElse(null);
    if(cub!=null){Vec3 guard=cub.position().add(target.position()).scale(.5);if(animal.getNavigation().moveTo(guard.x,guard.y,guard.z,1.2)){animal.state(RUN);return;}}
   }
   if((animal.kind()==Kind.BOAR||animal.kind()==Kind.BEAR)&&distance<100&&distance>5&&!animal.isInWater()){action(WINDUP,animal.kind()==Kind.BEAR?20:12);animal.voice("alert",.65F);return;}
   if(animal.kind()==Kind.WOLF&&packRole==3&&distance>4){
    if(animal.tickCount%20==0){animal.getNavigation().stop();animal.state(ALERT);}return;
   }
   if(distance<Math.pow(animal.getBbWidth()+target.getBbWidth()+.8,2)&&animal.hasLineOfSight(target)){
    animal.setAttackStyle(animal.getRandom().nextInt(3));action(ATTACK,animal.kind()==Kind.BEAR?30:20);
    if(animal.kind()==Kind.BEAR&&animal.attackStyle()==2)animal.setDeltaMovement(target.position().subtract(animal.position()).normalize().scale(.25).add(0,.05,0));
   }else if(animal.tickCount%8==0){
    double side=animal.kind()==Kind.WOLF&&distance>16?(packRole==1?-3:packRole==2?3:0):0;
    Vec3 delta=target.position().subtract(animal.position()).normalize();
    animal.getNavigation().moveTo(target.getX()-delta.z*side,target.getY(),target.getZ()+delta.x*side,1.3);animal.state(RUN);
   }
  }
}
