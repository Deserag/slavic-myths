package org.slavicmyths.entity.boss.serpent.gorynych.combat;

import java.util.*;
import java.util.function.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.gorynych.Gorynych;

/** Single owner of body attack age, rest, aim and telegraph marks; native action/flight slots stay in root. */
public final class GorynychBodyCombat {
 private final List<Vec3> marks=new ArrayList<>();
 private final List<Vec3> marksView=Collections.unmodifiableList(marks);
 private int bodyAge,bodyRest=80;
 private Vec3 bodyAim=Vec3.ZERO;
 public int age(){return bodyAge;}
 public void resetAge(){bodyAge=0;}
 public List<Vec3> marks(){return marksView;}
 public void tick(Gorynych boss,Supplier<List<LivingEntity>> targets,IntSupplier danger,GorynychGrabAttack.Sight visible,GorynychGrabAttack.Hit hit,GorynychHeadCombat.Shot shot,IntConsumer actionSync,Runnable land){if(bodyRest>0)bodyRest--;if(boss.bodyAction()==0){if(bodyRest==0&&boss.getTarget()!=null&&danger.getAsInt()<2){int action=boss.flying()?3+boss.getRandom().nextInt(5):1+boss.getRandom().nextInt(2);actionSync.accept(action);bodyAge=0;bodyAim=boss.getTarget().position();marks.clear();if(action==2||action==3){int count=action==3?7:5;for(int i=0;i<count;i++){var p=bodyAim.add((i%3-1)*3,0,(i/3-1)*3);if(visible.test(boss.getEyePosition(),p.add(0,1,0)))marks.add(p);}}boss.sound(action==1||action==7?"tail_sweep":action==2?"ground_spikes_warn":action==3?"head_mor_charge":action==4?"head_fire_charge":action==5?"wind_gust":"dive");}return;}
  bodyAge++;int action=boss.bodyAction();if(bodyAge<32&&boss.tickCount%4==0){if(marks.isEmpty())boss.particle(action==4?1:2,bodyAim,12);else for(var p:marks)boss.particle(action==3?0:2,p,6);}
  if(bodyAge==32){if(action==1||action==7){for(var t:targets.get()){var d=t.position().subtract(boss.position());double behind=d.normalize().dot(boss.getLookAngle());if(d.length()<11&&behind<.35&&hit.apply(t,12,2))t.knockback(.8,boss.getX()-t.getX(),boss.getZ()-t.getZ());}}else if(action==2){boss.sound("ground_spikes_impact");for(var p:marks){for(int y=0;y<5;y++)boss.particle(2,p.add(0,y,0),8);for(var t:targets.get())if(t.position().distanceToSqr(p)<2.25)hit.apply(t,10,2);}}else if(action==3){for(var p:marks)shot.fire(0,p.add(0,.2,0),boss.position().add(0,2,0));}else if(action==5){for(var t:targets.get())if(boss.distanceToSqr(t)<400&&t.position().subtract(boss.position()).normalize().dot(bodyAim.subtract(boss.position()).normalize())>.85&&hit.apply(t,6,2)){var direction=t.position().subtract(boss.position()).normalize();t.setDeltaMovement(t.getDeltaMovement().add(direction.scale(.7)).add(0,.3,0));t.hurtMarked=true;}boss.cloud(2,bodyAim,3);}else if(action==6&&visible.test(boss.position(),bodyAim.add(0,5,0))){var aim=bodyAim.add(0,1,0);Vec3 delta=aim.subtract(boss.position());for(int i=0;i<10;i++){var step=delta.scale(.1);if(!boss.level().noCollision(boss,boss.getBoundingBox().move(step)))break;boss.move(MoverType.SELF,step);}for(var t:targets.get())if(boss.distanceToSqr(t)<144)hit.apply(t,12,2);boss.sound("land");land.run();}}
  if(action==4&&bodyAge>=32&&bodyAge<=80&&bodyAge%12==8)shot.fire(1,bodyAim.add(boss.getRandom().nextInt(5)-2,1,boss.getRandom().nextInt(5)-2),boss.parts[1].position());
  if(bodyAge>100){actionSync.accept(0);bodyRest=boss.flying()?160:300;}
 }
}
