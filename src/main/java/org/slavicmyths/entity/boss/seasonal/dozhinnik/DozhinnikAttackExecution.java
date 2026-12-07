package org.slavicmyths.entity.boss.seasonal.dozhinnik;

import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.dozhinnik.DozhinnikTerrain;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;


import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.*;
import org.slavicmyths.wolf.WolfBleeding;
import static org.slavicmyths.dozhinnik.DozhinnikRules.*;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Native strike, warning and terrain effects; lease ownership remains in DozhinnikTerrain. */
final class DozhinnikAttackExecution {
 private final DozhinnikBoss owner;
 private final Supplier<Vec3> origin,aim;
 private final Consumer<Vec3> setAim,face;
 private final Supplier<UUID> locked;
 private final Supplier<List<Player>> players;
 private final Function<UUID,Player> resolve;
 private final List<Vec3> marks;
 private final Set<UUID> waveHits;
 DozhinnikAttackExecution(DozhinnikBoss owner,Supplier<Vec3> origin,Supplier<Vec3> aim,Consumer<Vec3> setAim,
      Consumer<Vec3> face,Supplier<UUID> locked,Supplier<List<Player>> players,Function<UUID,Player> resolve,
      List<Vec3> marks,Set<UUID> waveHits){
  this.owner=owner;this.origin=origin;this.aim=aim;this.setAim=setAim;this.face=face;this.locked=locked;
  this.players=players;this.resolve=resolve;this.marks=marks;this.waveHits=waveHits;
 }
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private boolean hit(Player p,float damage,boolean bleed){
  if(!owner.eligible(p)||!owner.getSensing().hasLineOfSight(p)||!p.hurt(MythDamageSources.caused("dozhinnik_strike",owner),damage))return false;
  if(bleed&&p instanceof ServerPlayer sp)WolfBleeding.apply(owner,sp);return true;
 }
 private void slash(float damage,double reach,double angle,boolean low){
  for(Player p:players.get()){
   Vec3 v=flat(p.position().subtract(owner.position()));double dy=p.getBoundingBox().getCenter().y-owner.getY();
   if(dy<-.8||dy>(owner.form()==1?(low?1.8:3.1):(low?3:7.8))||!arc(v.length(),v.normalize().dot(aim.get()),reach,angle))continue;
   if(hit(p,damage,true)&&CombatTargeting.canControl(owner,p)){Vec3 n=v.normalize();p.push(n.x*.25,.14,n.z*.25);p.hurtMarked=true;}
  }owner.playSound(SoundEvents.PLAYER_ATTACK_SWEEP,1.5F,owner.form()==1?1.1F:.58F);
 }
 private BlockPos ground(ServerLevel w,Vec3 v){return DozhinnikTerrain.ground(w,v.x,v.z,Math.min(v.y+2,owner.arenaCenter().y+8),18);}
 private void column(ServerLevel w,Vec3 at,Material m,int h){
  BlockPos pos=ground(w,at);if(pos==null)return;var data=DozhinnikTerrain.get(w);for(int y=0;y<h;y++)if(!data.place(w,owner,pos.above(y),m))break;
 }
 private void wall(ServerLevel w,Vec3 at,int width,int h,boolean gap){
  Vec3 side=new Vec3(-aim.get().z,0,aim.get().x);for(int i=-width;i<=width;i++){if(gap&&i==0)continue;column(w,at.add(side.scale(i)),Material.LOG,h-(Math.abs(i)==width?1:0));}
 }
 private void roots(ServerLevel w,Vec3 center,int radius,int duration,float damage){
  BlockPos g=ground(w,center);if(g==null)return;var data=DozhinnikTerrain.get(w);Vec3 pos=Vec3.atBottomCenterOf(g);
  var created=new ArrayList<AABB>();
  for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++)if(x*x+z*z<=radius*radius){
   BlockPos q=ground(w,pos.add(x,0,z));if(q!=null&&data.place(w,owner,q,Material.VINE)){
    created.add(new AABB(q).inflate(.12));if(data.place(w,owner,q.above(),Material.VINE))created.add(new AABB(q.above()).inflate(.12));
   }
  }
  // Existing vines are handled by the terrain contact tick. A failed placement cannot
  // produce an invisible root attack, even if the global lease budget is exhausted.
  for(Player p:players.get())if(created.stream().anyMatch(a->a.intersects(p.getBoundingBox()))&&owner.getSensing().hasLineOfSight(p)){
   if(damage<=0||hit(p,damage,false))DozhinnikRoot.apply(owner,p,duration);
  }
 }
 private void spike(ServerLevel w,Vec3 at,int h,float damage){
  BlockPos g=ground(w,at);if(g==null)return;Vec3 c=Vec3.atBottomCenterOf(g);
  for(Player p:players.get())if(flat(p.position().subtract(c)).length()<=1.55&&Math.abs(p.getY()-c.y)<2.8&&waveHits.add(p.getUUID())&&hit(p,damage,false)){p.push(0,.65,0);p.hurtMarked=true;}
  column(w,c,Material.STONE,h);
 }
 private void rift(ServerLevel w,int step,float damage){
  Vec3 p=origin.get().add(aim.get().scale(3+step*4));Vec3 side=new Vec3(-aim.get().z,0,aim.get().x);
  for(int j=-1;j<=1;j++)spike(w,p.add(side.scale(j*1.1)),2+step%2,damage);
 }
 private void quake(ServerLevel w,int step,float damage){
  waveHits.clear();double r=5+step*6;for(int i=0;i<16;i++){double a=i*Math.PI/8;spike(w,origin.get().add(Math.cos(a)*r,0,Math.sin(a)*r),2+(i%3),damage);}
 }
 private void sky(ServerLevel w,Vec3 mark,int duration,float damage){
  // A fixed marked landing volume, physical vine column limited to 48 blocks; no tracking through ceilings.
  BlockPos g=ground(w,new Vec3(mark.x,owner.arenaCenter().y,mark.z));if(g==null)return;
  var data=DozhinnikTerrain.get(w);int height=(int)Math.clamp(Math.ceil(mark.y-g.getY()+2),2,48);
  int made=0;for(int y=0;y<height;y++){if(!data.place(w,owner,g.above(y),Material.VINE))break;made++;}
  if(made<1)return;AABB volume=new AABB(g.getX()-.65,g.getY(),g.getZ()-.65,g.getX()+1.65,g.getY()+made,g.getZ()+1.65);
  for(Player p:players.get())if(volume.intersects(p.getBoundingBox())&&owner.getSensing().hasLineOfSight(p)&&hit(p,damage,false)&&DozhinnikRoot.apply(owner,p,duration)){p.stopFallFlying();Vec3 v=p.getDeltaMovement();p.setDeltaMovement(v.x,Math.min(v.y,-.35),v.z);p.hurtMarked=true;}
 }
 private void warning(ServerLevel w,Skill a,int t){
  if(t%5!=0)return;
  if(a.aerial()||a==Skill.ROOT_TRAP||a==Skill.ROOT_DOMINION||a==Skill.RISE||a==Skill.WOOD_MAZE)for(Vec3 mark:marks){w.sendParticles(ParticleTypes.HAPPY_VILLAGER,mark.x,mark.y+.3,mark.z,10,.65,.3,.65,0);BlockPos g=ground(w,new Vec3(mark.x,Math.min(mark.y,owner.arenaCenter().y+2),mark.z));if(g!=null)w.sendParticles(ParticleTypes.POOF,g.getX()+.5,g.getY()+.2,g.getZ()+.5,8,.6,.1,.6,.01);}
  else{double r=a==Skill.EARTH_RIFT?12:a==Skill.QUAKE?14:owner.form()==1?3:9;double heading=Math.atan2(aim.get().z,aim.get().x);for(int i=0;i<12;i++){double d=heading-1.3+i*2.6/11;w.sendParticles(ParticleTypes.POOF,origin.get().x+Math.cos(d)*r,origin.get().y+.2,origin.get().z+Math.sin(d)*r,1,.05,.05,.05,0);}}
 }
 void perform(ServerLevel w,Skill a,int t){
  Player p=resolve.apply(locked.get());if(t<a.first)warning(w,a,t);if(a!=Skill.WOOD_AMBUSH||t<20||t>=36)owner.getNavigation().stop();
  if(a==Skill.LEAP&&p!=null&&t>=9&&t<24&&owner.getSensing().hasLineOfSight(p)){Vec3 v=flat(p.position().subtract(owner.position())).normalize();if(t==9)owner.setDeltaMovement(v.x*.75,.52,v.z*.75);else if(owner.distanceTo(p)>2.1)owner.setDeltaMovement(v.x*.73,owner.getDeltaMovement().y,v.z*.73);}
  if(a==Skill.WOOD_AMBUSH&&p!=null&&t>=20&&t<36){if(t%5==0){Vec3 side=new Vec3(-aim.get().z,0,aim.get().x);Vec3 dest=p.position().add(side.scale(2));owner.getNavigation().moveTo(dest.x,dest.y,dest.z,1.25);}if(t==31)face.accept(p.position().subtract(owner.position()));}
  if(a==Skill.EARTH_CONSUME&&t>=22&&t<44&&t%4==0)for(Player q:players.get())if(flat(q.position().subtract(origin.get())).length()<=18&&Math.abs(q.getY()-origin.get().y)<=7&&owner.getSensing().hasLineOfSight(q)&&CombatTargeting.canControl(owner,q)){Vec3 v=flat(owner.position().subtract(q.position())).normalize();q.push(v.x*.23,.02,v.z*.23);q.hurtMarked=true;}
  if(!a.impacts.contains(t))return;int i=a.impacts.indexOf(t);
  switch(a){
   case DOUBLE_REAP -> slash(14,3,120,false);
   case LOW_CUT -> {slash(18,3,130,true);for(Player q:players.get())if(owner.distanceTo(q)<3&&owner.getSensing().hasLineOfSight(q))q.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1),owner);}
   case LEAP -> {if(p!=null)face.accept(p.position().subtract(owner.position()));slash(26,3.8,130,false);}
   case STRAW_SPIN -> slash(10,3.6,360,false);
   case ROOT_TRAP -> {if(marks.getFirst().y-owner.arenaCenter().y>3.5)sky(w,marks.getFirst(),40,8);else roots(w,marks.getFirst(),1,40,8);}
   case WOOD_AMBUSH -> {if(i==0){wall(w,origin.get().add(aim.get().scale(3)),1,2,true);}else slash(24,3.4,110,false);}
   case GREAT_REAP -> slash(Skill.GREAT_REAP.damage,9,150,false);
   case EARTH_RIFT -> rift(w,i,32);
   case LOG_WALL -> wall(w,marks.getFirst().subtract(aim.get().scale(3)),3,5,true);
   case ROOT_DOMINION -> {for(Vec3 mark:marks)roots(w,mark,1,60,8);}
   case SKY_GRAB -> sky(w,marks.getFirst(),60,24);
   case QUAKE -> quake(w,i,22);
   case WOOD_MAZE -> {for(Vec3 mark:marks){wall(w,mark.add(aim.get().scale(3)),3,4,true);Vec3 keep=aim.get();setAim.accept(new Vec3(-aim.get().z,0,aim.get().x));wall(w,mark.add(keep.scale(-3)),2,3,true);setAim.accept(keep);}}
   case EARTH_CONSUME -> {if(i==0)for(Vec3 mark:marks)roots(w,mark,1,60,0);else slash(Skill.EARTH_CONSUME.damage,9,360,false);}
   case RISE -> {for(Vec3 mark:marks){BlockPos g=ground(w,mark);if(g==null)continue;for(Player q:players.get())if(flat(q.position().subtract(Vec3.atBottomCenterOf(g))).length()<3.2&&Math.abs(q.getY()-g.getY())<3&&waveHits.add(q.getUUID())&&hit(q,30,false)){q.push(0,.65,0);q.hurtMarked=true;}for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)column(w,Vec3.atBottomCenterOf(g).add(x,0,z),Material.EARTH,1+(2-Math.max(Math.abs(x),Math.abs(z))));}}
   case SKY_HARVEST -> {for(Vec3 mark:marks)sky(w,mark,60,34);}
   case FINAL_REAP -> {if(i==0){rift(w,1,28);for(Vec3 mark:marks)roots(w,mark,1,60,0);}else slash(28,9,220,false);}
   default -> {}
  }
 }
}
