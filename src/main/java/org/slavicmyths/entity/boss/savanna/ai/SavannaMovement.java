package org.slavicmyths.entity.boss.savanna.ai;

import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Canonical heading and distinct native movement policies. Owners retain animation writes and clocks. */
public final class SavannaMovement {
 private SavannaMovement(){}
 public static Vec3 forward(float yaw){double a=Math.toRadians(yaw);return new Vec3(-Math.sin(a),0,Math.cos(a));}
 public static Vec3 flat(Vec3 v){return v.multiply(1,0,1).normalize();}
 public static float yaw(Vec3 origin,Vec3 target){Vec3 d=target.subtract(origin);return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
 private static double horizontal(Vec3 a,Vec3 b){return Math.hypot(a.x-b.x,a.z-b.z);}
 public static void fly(Mob owner,Vec3 target,double speed,Consumer<Boolean> flying){
  Vec3 d=target.subtract(owner.position());Vec3 v=d.length()<speed?d:d.normalize().scale(speed);
  if(owner.level().hasChunkAt(BlockPos.containing(owner.position().add(v)))&&owner.level().noCollision(owner,owner.getBoundingBox().move(v))){
   owner.setNoGravity(true);flying.accept(true);owner.setDeltaMovement(v);
  }else{owner.setDeltaMovement(Vec3.ZERO);owner.setNoGravity(false);flying.accept(false);}
 }
 public static void retreat(Mob owner,LivingEntity t,double speed,Supplier<Vec3> home,Supplier<Vec3> front){
  Vec3 away=flat(owner.position().subtract(t.position()));if(away.lengthSqr()<.001)away=front.get().scale(-1);
  Vec3 p=owner.position().add(away.scale(7));if(home.get()!=null&&horizontal(home.get(),p)>48)p=home.get().add(flat(owner.position().subtract(home.get())).scale(40));
  owner.getNavigation().moveTo(p.x,p.y,p.z,speed);
 }
 public static void polkanRoam(Mob owner,ServerLevel w,IntUnaryOperator random){
  for(int i=0;i<8;i++){
   BlockPos p=owner.blockPosition().offset(random.applyAsInt(31)-15,0,random.applyAsInt(31)-15);
   if(!w.hasChunkAt(p))continue;
   p=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,p);
   if(Math.abs(p.getY()-owner.getY())<=4&&w.canSeeSky(p)&&w.getFluidState(p).isEmpty()){
    owner.getNavigation().moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,1);break;
   }
  }
 }

 public static void divPursuit(Mob owner,LivingEntity t){
  owner.getLookControl().setLookAt(t,30,30);if(owner.tickCount%8==0)owner.getNavigation().moveTo(t,1.35);
 }
 public static void skarapeyaPursuit(Mob owner,LivingEntity t,java.util.function.IntSupplier phase,java.util.function.ObjDoubleConsumer<LivingEntity> retreat){
  double d=horizontal(owner.position(),t.position());
  if(owner.tickCount%8==0){
   if(phase.getAsInt()==1)owner.getNavigation().moveTo(t,1.3);
   else if(d<(phase.getAsInt()==3?25:18))retreat.accept(t,phase.getAsInt()==3?1.65:1.3);
   else if(d>(phase.getAsInt()==3?40:30))owner.getNavigation().moveTo(t,1);
   else owner.getNavigation().stop();
  }
 }
}
