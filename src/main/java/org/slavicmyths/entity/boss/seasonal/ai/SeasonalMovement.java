package org.slavicmyths.entity.boss.seasonal.ai;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.dozhinnik.DozhinnikRules;
import org.slavicmyths.dozhinnik.DozhinnikTerrain;
import org.slavicmyths.entity.boss.seasonal.dozhinnik.DozhinnikBoss;
import org.slavicmyths.kupala.KupalaRules;
import org.slavicmyths.maslenitsa.MaslenitsaRules;
import static org.slavicmyths.dozhinnik.DozhinnikRules.ARENA_RANGE;

/** Native navigation policies; movement clocks and synchronized phase stay on each entity. */
public final class SeasonalMovement {
 private SeasonalMovement(){}
 private static Vec3 flat(Vec3 v){return new Vec3(v.x,0,v.z);}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 public static boolean fullSizeSpace(DozhinnikBoss owner,ServerLevel w,Vec3 p){
  if(p.y+7.5>=w.getMaxBuildHeight())return false;
  AABB box=new AABB(p.x-2.15,p.y,p.z-2.15,p.x+2.15,p.y+7.5,p.z+2.15);
  for(double x:new double[]{box.minX,box.maxX})for(double z:new double[]{box.minZ,box.maxZ}){
   BlockPos cell=BlockPos.containing(x,p.y,z);if(!w.hasChunkAt(cell)||!w.getWorldBorder().isWithinBounds(cell))return false;
  }
  return w.noCollision(owner,box)&&w.getEntitiesOfClass(LivingEntity.class,box,e->e!=owner&&e.isAlive()&&!e.isSpectator()).isEmpty();
 }
 public static boolean seekClearance(DozhinnikBoss owner,ServerLevel w){
  for(int radius=2;radius<=12;radius+=2)for(int i=0;i<8;i++){
   double a=i*Math.PI/4;BlockPos ground=DozhinnikTerrain.ground(w,owner.getX()+Math.cos(a)*radius,owner.getZ()+Math.sin(a)*radius,owner.getY()+2,5);
   if(ground==null)continue;Vec3 p=Vec3.atBottomCenterOf(ground);
   if(p.distanceToSqr(owner.arenaCenter())>ARENA_RANGE*ARENA_RANGE||!fullSizeSpace(owner,w,p))continue;
   var path=owner.getNavigation().createPath(ground,0);if(path!=null&&path.canReach()){owner.getNavigation().moveTo(path,1.15);return true;}
  }return false;
 }

 public static void retreat(Monster owner,Player target,Supplier<Vec3> anchor,IntSupplier form){
  Vec3 away=flat(owner.position().subtract(target.position())).normalize();if(away.lengthSqr()<.01)away=new Vec3(1,0,0);
  for(int i=0;i<5;i++){
   double a=(i==0?0:((i%2==0?1:-1)*((i+1)/2)*.65));
   Vec3 v=new Vec3(away.x*Math.cos(a)-away.z*Math.sin(a),0,away.x*Math.sin(a)+away.z*Math.cos(a));
   Vec3 p=owner.position().add(v.scale(7));if(anchor.get()!=null&&horizontal(anchor.get(),p)>35)continue;
   var path=owner.getNavigation().createPath(BlockPos.containing(p),0);
   if(path!=null&&path.canReach()){owner.getNavigation().moveTo(path,form.getAsInt()==3?1.55:1.35);return;}
  }
  // No teleport through walls: if trapped, keep the player-facing cast instead.
  owner.getNavigation().stop();
 }

 public static void returnToAnchor(Monster owner,Vec3 center,Vec3 anchor){
  if(owner.position().distanceToSqr(center)>16){if(owner.tickCount%15==0)owner.getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else owner.getNavigation().stop();
 }
 public static void returnMaslenitsa(Monster owner,Vec3 anchor){
  if(horizontal(anchor,owner.position())>4){if(owner.tickCount%20==0)owner.getNavigation().moveTo(anchor.x,anchor.y,anchor.z,1);}else owner.getNavigation().stop();
 }
 public static void dozhinnikPursuit(Monster owner,Player current,IntSupplier form){
  double d=flat(current.position().subtract(owner.position())).length();
  if(d>(form.getAsInt()==1?2.3:6.5)){if(DozhinnikRules.air(current.getY()-owner.getY(),current.isFallFlying()))owner.getNavigation().moveTo(current.getX(),owner.getY(),current.getZ(),form.getAsInt()==1?1.25:1);else owner.getNavigation().moveTo(current,form.getAsInt()==1?1.25:1);}else owner.getNavigation().stop();
 }
 public static void kupalaPursuit(Monster owner,Player current,boolean air,IntSupplier form){
  if(owner.distanceTo(current)>3.7){if(air)owner.getNavigation().moveTo(current.getX(),owner.getY(),current.getZ(),KupalaRules.speed(form.getAsInt()));else owner.getNavigation().moveTo(current,KupalaRules.speed(form.getAsInt()));}
  else owner.getNavigation().stop();
 }
 public static void maslenitsaPursuit(Monster owner,Player target,double distance,IntSupplier form,Consumer<Player> retreat){
  if(MaslenitsaRules.retreat(form.getAsInt(),distance))retreat.accept(target);else if(distance>(form.getAsInt()==1?5:MaslenitsaRules.preferred(form.getAsInt()))){if(MaslenitsaRules.airTarget(target.getY()-owner.getY(),target.isFallFlying()||target.getAbilities().flying))owner.getNavigation().moveTo(target.getX(),owner.getY(),target.getZ(),form.getAsInt()==1?1.2:1.05);else owner.getNavigation().moveTo(target,form.getAsInt()==1?1.2:1.05);}else owner.getNavigation().stop();
 }
}
