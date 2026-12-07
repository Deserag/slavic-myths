package org.slavicmyths.entity.creatures.water;

import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/** Original water acceleration and yaw control; native land fallback is unchanged. */
final class WaterSpiritMoveControl extends MoveControl {
 private final WaterSpirit spirit;
 WaterSpiritMoveControl(WaterSpirit spirit){super(spirit);this.spirit=spirit;}
 public void tick(){if(spirit.isInWater()&&operation==Operation.MOVE_TO){Vec3 d=new Vec3(wantedX-spirit.getX(),wantedY-spirit.getY(),wantedZ-spirit.getZ());if(d.lengthSqr()>.15){spirit.setDeltaMovement(spirit.getDeltaMovement().add(d.normalize().scale(.025*speedModifier)));spirit.setYRot((float)(Math.atan2(d.z,d.x)*180/Math.PI)-90);}else operation=Operation.WAIT;}else super.tick();}
}
