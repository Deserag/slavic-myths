package org.slavicmyths.entity.boss.seasonal.maslenitsa;

import org.slavicmyths.maslenitsa.MaslenitsaRules;
import org.slavicmyths.maslenitsa.MaslenitsaScore;
import org.slavicmyths.maslenitsa.MaslenitsaSounds;


import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.shared.CreatureBossBar;
import org.slavicmyths.combat.CreatureHealthBalance;
import static org.slavicmyths.maslenitsa.MaslenitsaRules.Skill;

import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Native ground and aerial spell execution and musical cues.
 * The boss retains its synchronized action, target lock and attack journal.
 */
final class MaslenitsaAttackExecution {
 private final MaslenitsaBoss owner;
 private final Supplier<Vec3> origin,aim,skyOrigin,skyAim;
 private final Consumer<Vec3> setSkyAim;
 private final Supplier<UUID> aerialTarget;
 private final DoubleFunction<List<Player>> players;
 private final Predicate<Player> eligible;
 private final List<Vec3> marks;
 private final Set<UUID> ringHits;
 MaslenitsaAttackExecution(MaslenitsaBoss owner,Supplier<Vec3> origin,Supplier<Vec3> aim,Supplier<Vec3> skyOrigin,
      Supplier<Vec3> skyAim,Consumer<Vec3> setSkyAim,Supplier<UUID> aerialTarget,
      DoubleFunction<List<Player>> players,Predicate<Player> eligible,List<Vec3> marks,Set<UUID> ringHits){
  this.owner=owner;this.origin=origin;this.aim=aim;this.skyOrigin=skyOrigin;this.skyAim=skyAim;this.setSkyAim=setSkyAim;
  this.aerialTarget=aerialTarget;this.players=players;this.eligible=eligible;this.marks=marks;this.ringHits=ringHits;
 }
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private static double segment(Vec3 p,Vec3 a,Vec3 d,double length){Vec3 v=flat(p.subtract(a));double along=v.dot(d);return along<0||along>length?Double.POSITIVE_INFINITY:v.subtract(d.scale(along)).length();}
 private void line(ServerLevel w,Vec3 start,Vec3 dir,double range,double width,boolean ash){
  Vec3 perpendicular=new Vec3(-dir.z,0,dir.x);
  for(double x=1;x<=range;x+=2)for(double side:new double[]{-width,0,width}){
   Vec3 p=start.add(dir.scale(x)).add(perpendicular.scale(side));w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,p.x,p.y+.25,p.z,1,.04,.05,.04,0);
  }
 }
 private void circle(ServerLevel w,Vec3 center,double radius,boolean ash){
  int n=Math.min(48,Math.max(12,(int)(radius*5)));
  for(int i=0;i<n;i++){double a=i*Math.PI*2/n;w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,center.x+Math.cos(a)*radius,center.y+.25,center.z+Math.sin(a)*radius,1,.04,.08,.04,0);}
 }
 private void arc(ServerLevel w,Vec3 center,Vec3 dir,double radius){
  double heading=Math.atan2(dir.z,dir.x);
  for(int i=0;i<=24;i++){double a=heading-1.42+2.84*i/24;w.sendParticles(ParticleTypes.FLAME,center.x+Math.cos(a)*radius,center.y+.25,center.z+Math.sin(a)*radius,1,.04,.05,.04,0);}
 }
 private boolean hit(Player p,float damage,boolean burn,boolean ash,double knock){
  if(!eligible.test(p)||!owner.getSensing().hasLineOfSight(p)||!p.hurt(owner.damageSources().mobAttack(owner),damage))return false;
  if(burn)p.igniteForSeconds(owner.form()==3?5:3);
  if(ash){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),owner);p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,0),owner);}
  if(knock>0&&CombatTargeting.canControl(owner,p)){Vec3 d=flat(p.position().subtract(owner.position())).normalize();p.push(d.x*knock,.22,d.z*knock);p.hurtMarked=true;}
  return true;
 }
 void playCue(ServerLevel w,Skill a,int t){
  boolean played=false;
  for(var note:MaslenitsaScore.cue(a))if(note.tick()==t){played=true;w.playSound(null,owner.getX(),owner.getY()+3,owner.getZ(),MaslenitsaSounds.cue(a),SoundSource.HOSTILE,2.4F*note.strength(),MaslenitsaScore.pitch(note.midi(),64));}
  // Different motifs also have different audible low-string/percussive accents.
  if(played&&(a==Skill.ASH_WAVE||a==Skill.ASH_CAGE||a==Skill.FINALE||a==Skill.CHORD))
   w.playSound(null,owner.getX(),owner.getY()+3,owner.getZ(),MaslenitsaSounds.BASS.get(),SoundSource.HOSTILE,1.1F,a==Skill.ASH_CAGE?.72F:a==Skill.CHORD?1.2F:.9F);
  if(played&&(a==Skill.RING||a==Skill.ECHO_STORM||a==Skill.DANCE||a==Skill.FINALE)&&t%2==0)
   w.playSound(null,owner.getX(),owner.getY()+3,owner.getZ(),MaslenitsaSounds.DRUM.get(),SoundSource.HOSTILE,.82F,a==Skill.ECHO_STORM?.72F:1F);
 }
 void perform(ServerLevel w,Skill a,int t){
  float damage=MaslenitsaRules.damage(a,owner.form());
  if(a.musical()&&t>0)playCue(w,a,t);
  if(a.aerial()){performAerial(w,a,t,damage);return;}
  if(t<a.impact&&t%4==0){
   switch(a){
    case SWEEP -> arc(w,origin.get(),aim.get(),7);
    case SPIN,CHORD,RING -> circle(w,origin.get(),a==Skill.SPIN?7:a==Skill.CHORD?11:3,false);
    case RIBBON,FIRE_NOTE,ASH_WAVE -> line(w,origin.get(),aim.get(),a.reach,a==Skill.ASH_WAVE?3.2:1.35,a==Skill.ASH_WAVE);
    case DANCE,FINALE -> {for(Vec3 pos:marks)circle(w,pos,a==Skill.FINALE?3:2.5,true);}
    default -> {}
   }
  }
  if(a==Skill.RING&&t>=a.impact&&t<a.impact+18){double r=2+(t-a.impact)*.76;circle(w,origin.get(),r,false);for(Player p:players.apply(20))if(Math.abs(p.getY()-origin.get().y)<3&&MaslenitsaRules.ring(horizontal(origin.get(),p.position()),r)&&!ringHits.contains(p.getUUID())&&hit(p,damage,true,false,.8))ringHits.add(p.getUUID());return;}
  if(a==Skill.DANCE||a==Skill.FINALE){
   int pulse=a==Skill.FINALE?10:9;
   if(t>=a.impact&&(t-a.impact)%pulse==0){for(Vec3 pos:marks){w.sendParticles(ParticleTypes.FLAME,pos.x,pos.y+1,pos.z,28,.8,1.4,.8,.05);for(Player p:players.apply(35))if(horizontal(pos,p.position())<= (a==Skill.FINALE?3:2.5)&&Math.abs(p.getY()-pos.y)<3&&ringHits.add(p.getUUID()))hit(p,damage,true,a==Skill.FINALE,.45);}ringHits.clear();}return;
  }
  if(a==Skill.FIRE_NOTE||a==Skill.ASH_WAVE){
   if(t<a.impact)return;
   double width=a==Skill.ASH_WAVE?3.2:1.35,travel=a.reach/(a.duration-a.impact),front=Math.min(a.reach,travel*(t-a.impact+1)),back=Math.max(0,front-travel);
   Vec3 side=new Vec3(-aim.get().z,0,aim.get().x);
   for(double d=back;d<=front;d+=.65)for(double q=-width;q<=width;q+=Math.max(.5,width/2)){
    Vec3 p=origin.get().add(aim.get().scale(d)).add(side.scale(q));w.sendParticles(a==Skill.ASH_WAVE?ParticleTypes.ASH:ParticleTypes.FLAME,p.x,p.y+(a==Skill.ASH_WAVE?.35:1.15),p.z,1,.06,.12,.06,.025);
   }
   for(Player p:players.apply(a.reach+12)){Vec3 delta=flat(p.position().subtract(origin.get()));double along=delta.dot(aim.get());if(along>=back-.8&&along<=front+.8&&delta.subtract(aim.get().scale(along)).length()<=width&&Math.abs(p.getY()-origin.get().y)<4&&!ringHits.contains(p.getUUID())&&hit(p,damage,a==Skill.FIRE_NOTE,a==Skill.ASH_WAVE,.35))ringHits.add(p.getUUID());}
   return;
  }
  if(t!=a.impact)return;
  for(Player p:players.apply(a.reach+7)){double d=horizontal(origin.get(),p.position());if(Math.abs(p.getY()-origin.get().y)>3)continue;boolean inside=switch(a){
   case SWEEP -> d<=a.reach&&(d<2||flat(p.position().subtract(origin.get())).normalize().dot(aim.get())>.15);
   case RIBBON,FIRE_NOTE -> segment(p.position(),origin.get(),aim.get(),a.reach)<=1.35;
   case ASH_WAVE -> segment(p.position(),origin.get(),aim.get(),a.reach)<=3.2;
   case SPIN,CHORD -> d<=a.reach;
   default -> false;};
   if(inside)hit(p,damage,a!=Skill.ASH_WAVE,a==Skill.ASH_WAVE,a==Skill.CHORD?1.65:a==Skill.SPIN?.85:.35);
  }
  w.sendParticles(a==Skill.ASH_WAVE?ParticleTypes.ASH:ParticleTypes.FLAME,origin.get().x,origin.get().y+2,origin.get().z,22,1.2,1,1.2,.08);
 }
 // True three-dimensional telegraphs/hit volumes. No forced landing and no fire/armour bypass.
 private void beam(ServerLevel w,Vec3 start,Vec3 d,double from,double to,double radius,boolean ash){
  Vec3 side=d.cross(new Vec3(0,1,0));if(side.lengthSqr()<.01)side=new Vec3(1,0,0);else side=side.normalize();
  Vec3 up=d.cross(side).normalize();
  for(double along=from;along<=to+.01;along+=Math.max(.7,(to-from)/35)){
   Vec3 p=start.add(d.scale(along));
   w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.CRIT,p.x,p.y,p.z,2,.10,.10,.10,.01);
   if(radius>.1)for(Vec3 off:new Vec3[]{side.scale(radius),side.scale(-radius),up.scale(radius),up.scale(-radius)}){
    Vec3 q=p.add(off);w.sendParticles(ash?ParticleTypes.ASH:ParticleTypes.FLAME,q.x,q.y,q.z,1,.04,.04,.04,0);
   }
  }
 }
 private void sphere(ServerLevel w,Vec3 p,double radius,boolean burst){
  for(int ring=0;ring<3;ring++)for(int i=0;i<20;i++){double a=i*Math.PI/10,x=Math.cos(a)*radius,y=Math.sin(a)*radius;Vec3 q=p.add(ring==0?x:ring==1?x:0,ring==0?0:ring==1?y:x,ring==0?y:ring==1?0:y);
   w.sendParticles(burst?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.ASH,q.x,q.y,q.z,1,.04,.04,.04,0);
  }
 }
 private void performAerial(ServerLevel w,Skill a,int t,float damage){
  if(a==Skill.ASH_CAGE||a==Skill.ECHO_STORM||a==Skill.FINALE){
   int step=a==Skill.ASH_CAGE?100:a==Skill.ECHO_STORM?14:12;
   int count=a==Skill.ASH_CAGE?1:a==Skill.ECHO_STORM?3:3;
   double radius=a==Skill.ASH_CAGE?4.6:a==Skill.ECHO_STORM?3.5:4.2;
   // Each storm pulse has its own new marked position and full 12-tick visual warning.
   for(int pulse=0;pulse<count;pulse++){
    int impact=a.impact+pulse*step;
    if(pulse>0&&t==impact-12){
     marks.clear();for(Player p:players.apply(48).stream().sorted(Comparator.comparingDouble(owner::distanceToSqr)).limit(6).toList())marks.add(p.getBoundingBox().getCenter().add(p.getDeltaMovement().scale(3)));
    }
    if(t>= (pulse==0?0:impact-12)&&t<impact&&(t==impact-12||t%4==0))for(Vec3 p:marks)sphere(w,p,radius,false);
    if(t==impact){ringHits.clear();for(Vec3 center:marks){sphere(w,center,radius,true);w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,center.x,center.y,center.z,22,.65,.65,.65,.06);for(Player p:players.apply(48))if(p.getBoundingBox().getCenter().distanceToSqr(center)<=radius*radius&&ringHits.add(p.getUUID()))hit(p,damage,false,true,.65);}ringHits.clear();}
   }
   return;
  }
  if(skyOrigin.get()==null||skyAim.get()==null)return;
  // Aim follows during the first third of wind-up, then locks; beam is dodgeable.
  if(t<a.impact/3&&aerialTarget.get()!=null&&w.getEntity(aerialTarget.get()) instanceof Player p&&eligible.test(p)&&owner.getSensing().hasLineOfSight(p)){
   Vec3 lead=p.getBoundingBox().getCenter().add(p.getDeltaMovement().scale(3));
   Vec3 d=lead.subtract(skyOrigin.get());if(d.lengthSqr()>.01)setSkyAim.accept(d.normalize());
  }
  double radius=a==Skill.ASH_LANCE?2.15:a==Skill.SKY_RIBBON?1.75:1.45;
  if(t<a.impact){if(t%4==0)beam(w,skyOrigin.get(),skyAim.get(),1,a.reach,radius,a==Skill.ASH_LANCE);return;}
  double travel=a.reach/(a.duration-a.impact),front=Math.min(a.reach,travel*(t-a.impact+1)),back=Math.max(0,front-travel);
  beam(w,skyOrigin.get(),skyAim.get(),back,front,radius,a==Skill.ASH_LANCE);
  for(Player p:players.apply(48)){
   Vec3 delta=p.getBoundingBox().getCenter().subtract(skyOrigin.get());double along=delta.dot(skyAim.get());
   if(along>=back-1&&along<=front+1&&delta.subtract(skyAim.get().scale(along)).lengthSqr()<=radius*radius&&!ringHits.contains(p.getUUID())&&hit(p,damage,false,a==Skill.ASH_LANCE,.75))ringHits.add(p.getUUID());
  }
 }
}
