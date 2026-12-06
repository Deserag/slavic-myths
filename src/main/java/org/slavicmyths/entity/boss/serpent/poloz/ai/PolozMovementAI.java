package org.slavicmyths.entity.boss.serpent.poloz.ai;

import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.entity.boss.serpent.poloz.GreatPoloz;
import org.slavicmyths.entity.boss.serpent.poloz.rules.PolozRules;

/** Authored movement, shore selection and world-bound checks; native heading remains entity-owned. */
public final class PolozMovementAI {
 private PolozMovementAI(){}
 public interface Heading {float get();void set(float value);}
 public static void shoreHeading(GreatPoloz boss,ServerLevel w,BooleanSupplier water,Heading heading){if(!water.getAsBoolean())return;Vec3 nearest=null;double best=Double.POSITIVE_INFINITY;for(int r:new int[]{16,32})for(int i=0;i<8;i++){double angle=i*Math.PI/4;BlockPos q=boss.blockPosition().offset((int)(Math.cos(angle)*r),0,(int)(Math.sin(angle)*r));if(!w.hasChunkAt(q))continue;q=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,q);if(!w.getFluidState(q.below()).isEmpty())continue;double d=boss.position().distanceToSqr(Vec3.atBottomCenterOf(q));if(d<best){best=d;nearest=Vec3.atBottomCenterOf(q);}}if(nearest!=null)heading.set(Mth.rotateIfNecessary(heading.get(),(float)(Math.atan2(nearest.z-boss.getZ(),nearest.x-boss.getX())*180/Math.PI)-90,15));}
 public static void move(GreatPoloz boss,ServerLevel w,BooleanSupplier water,IntSupplier age,Supplier<Vec3> aim,Supplier<Vec3> mark,Heading heading,RandomSource random,Runnable shore){
  double speed=PolozRules.movementSpeed(water.getAsBoolean(),boss.phase());Vec3 direction;
  if(boss.action()==1&&age.getAsInt()>=30&&age.getAsInt()<60||boss.action()==2&&age.getAsInt()>=40&&age.getAsInt()<80){speed=.55;direction=aim.get();}else if(boss.action()==5){speed=.55;double a=Math.atan2(aim.get().z,aim.get().x)+age.getAsInt()*.061;Vec3 ring=mark.get().add(Math.cos(a)*9,0,Math.sin(a)*9);direction=ring.subtract(boss.position()).multiply(1,0,1).normalize();}else {var target=boss.getTarget();if(target!=null){float wanted=(float)(Mth.atan2(target.getZ()-boss.getZ(),target.getX()-boss.getX())*180/Math.PI)-90;heading.set(Mth.rotateIfNecessary(heading.get(),wanted,15));if(boss.tickCount%20==0)shore.run();}else if(boss.tickCount%160==0)heading.set(heading.get()+(random.nextInt(61)-30));direction=Vec3.directionFromRotation(0,heading.get()+(float)Math.sin(boss.tickCount*.055)*5);}
  if(boss.action()!=0&&boss.action()!=5&&age.getAsInt()<PolozAttackAI.windup(boss.action()))speed=0;
  Vec3 dest=boss.position().add(direction.scale(speed));var pos=BlockPos.containing(dest);if(w.hasChunkAt(pos)&&w.getWorldBorder().isWithinBounds(pos)){int y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos.getX(),pos.getZ());if(boss.action()==2&&!water.getAsBoolean()&&age.getAsInt()>=40&&age.getAsInt()<100)y-=3;double dy=Math.clamp(y-boss.getY(),-.4,.4);boss.setPos(dest.x,boss.getY()+dy,dest.z);boss.setYRot(heading.get());}
 }
}
