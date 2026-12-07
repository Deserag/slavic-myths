package org.slavicmyths.entity.boss.seasonal.kupala;

import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.kupala.KupalaElements;
import org.slavicmyths.kupala.KupalaRules;


import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.*;
import static org.slavicmyths.kupala.KupalaRules.*;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Native blade timeline, movement and hit effects. The boss retains phase and aim. */
final class KupalaAttackExecution {
 private final KupalaBoss owner;
 private final Supplier<Vec3> anchor,aim;
 private final Consumer<Vec3> face;
 private final Predicate<Player> eligible;
 KupalaAttackExecution(KupalaBoss owner,Supplier<Vec3> anchor,Supplier<Vec3> aim,Consumer<Vec3> face,Predicate<Player> eligible){
  this.owner=owner;this.anchor=anchor;this.aim=aim;this.face=face;this.eligible=eligible;
 }
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 void perform(ServerLevel w,Skill a,Player p,int t){
  owner.getNavigation().stop();
  int first=a.strikes.isEmpty()?17:a.strikes.getFirst().tick();
  if(t<Math.min(8,first-4))face.accept(p.position().subtract(owner.position()));
  // Bounded physical movement; no teleport and no damage before contact.
  if(a.aerial&&a!=Skill.DUAL_FALL&&t>=9&&t<(a==Skill.SKY_PURSUIT?42:first)&&anchor.get()!=null&&owner.position().distanceToSqr(anchor.get())<ARENA_RANGE*ARENA_RANGE&&owner.getSensing().hasLineOfSight(p)){
   Vec3 delta=p.getBoundingBox().getCenter().subtract(owner.getBoundingBox().getCenter());
   if(delta.length()>3.5){Vec3 velocity=delta.normalize().scale(Math.min(1.25,delta.length()*.22));owner.setDeltaMovement(velocity.x,Math.clamp(velocity.y+.08,-.9,1.15),velocity.z);}
  }else if(!a.aerial&&a.approach>0&&t>=8&&t<first&&owner.distanceTo(p)>3.4&&owner.getSensing().hasLineOfSight(p)){
   Vec3 d=flat(p.position().subtract(owner.position())).normalize();owner.setDeltaMovement(d.x*.88,owner.getDeltaMovement().y,d.z*.88);
  }
  if(a==Skill.DUAL_FALL&&owner.getSensing().hasLineOfSight(p)){
   if(t==9){Vec3 d=flat(p.position().subtract(owner.position())).normalize();owner.setDeltaMovement(d.x*.48,.86,d.z*.48);}
   if(t>=21&&t<32&&!owner.onGround()){Vec3 d=flat(p.position().subtract(owner.position()));Vec3 v=d.length()>2?d.normalize().scale(.45):Vec3.ZERO;owner.setDeltaMovement(v.x,-.9,v.z);}
  }
  // Second physical lunge for the double dash, aim.get() frozen shortly before the second hit.
  if(a==Skill.DOUBLE_DASH&&t>=25&&t<34){if(t<29)face.accept(p.position().subtract(owner.position()));if(owner.distanceTo(p)>3.4&&owner.getSensing().hasLineOfSight(p))owner.setDeltaMovement(aim.get().x*.95,owner.getDeltaMovement().y,aim.get().z*.95);}
  if(a==Skill.WHIRLWIND&&t>=10&&t<44&&owner.distanceTo(p)>3.2&&owner.getSensing().hasLineOfSight(p)){Vec3 d=flat(p.position().subtract(owner.position())).normalize();owner.setDeltaMovement(d.x*.42,owner.getDeltaMovement().y,d.z*.42);}
  // Re-orient only between telegraphed hits, not on the impact tick.
  for(Strike s:a.strikes){
   if(t==s.tick()-5)face.accept(p.position().subtract(owner.position()));
   if(t==s.tick()-4||t==s.tick()-2)telegraph(w,s);
   if(t==s.tick()-4)owner.playSound(s.element()==Element.FIRE?net.minecraft.sounds.SoundEvents.FIRECHARGE_USE:s.element()==Element.WATER?net.minecraft.sounds.SoundEvents.PLAYER_SPLASH:net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH,.85F,s.element()==Element.BOTH?.6F:1.1F);
   if(t==s.tick()&&(a!=Skill.DUAL_FALL||owner.onGround()))impact(w,s);
  }
  if(a.guard&&guardWindow(a,t)&&t%4==0)w.sendParticles(ParticleTypes.ENCHANT,owner.getX(),owner.getY()+2,owner.getZ(),5,.5,.4,.5,.02);
 }
 private boolean vertical(Strike s,Player p){
  double dy=p.getBoundingBox().getCenter().y-owner.getBoundingBox().getCenter().y;
  return switch(s.arc()){case LOW->dy>=-2.8&&dy<=.8;case UPPER->dy>=-2.3&&dy<=3.5;case SLAM->Math.abs(dy)<=3.4;default->Math.abs(dy)<=2.5;};
 }
 private void telegraph(ServerLevel w,Strike s){
  var particle=s.element()==Element.FIRE?ParticleTypes.FLAME:s.element()==Element.WATER?ParticleTypes.SPLASH:ParticleTypes.CLOUD;
  double heading=Math.atan2(aim.get().z,aim.get().x),arc=Math.toRadians(s.angle());
  double y=owner.getY()+(s.arc()==Arc.LOW?.5:s.arc()==Arc.UPPER?3:1.7);
  for(int i=0;i<=18;i++){double a=heading-arc*.5+arc*i/18;w.sendParticles(particle,owner.getX()+Math.cos(a)*s.reach(),y,owner.getZ()+Math.sin(a)*s.reach(),1,.02,.02,.02,0);}
 }
 private void impact(ServerLevel w,Strike s){
  telegraph(w,s);
  owner.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,1.35F,s.element()==Element.FIRE?.8F:s.element()==Element.WATER?1.2F:.6F);
  for(Player p:owner.level().getEntitiesOfClass(Player.class,owner.getBoundingBox().inflate(s.reach(),4,s.reach()),eligible)){
   if(!vertical(s,p)||!owner.getSensing().hasLineOfSight(p))continue;
   Vec3 offset=flat(p.position().subtract(owner.position()));
   double distance=offset.length(),dot=distance<.01?1:offset.normalize().dot(aim.get());
   if(!inArc(distance,dot,s.reach(),s.angle()))continue;
   // Actual 3D blade reach for aerial strikes: no ground-only hit or remote hit.
   if(s.arc()==Arc.UPPER&&owner.getBoundingBox().getCenter().distanceTo(p.getBoundingBox().getCenter())>s.reach()+.5)continue;
   if(p.hurt(MythDamageSources.caused("kupala_blade",owner),s.damage()))KupalaElements.apply(owner,p,s.element());
  }
 }
}
