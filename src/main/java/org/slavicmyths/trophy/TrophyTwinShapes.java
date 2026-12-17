package org.slavicmyths.trophy;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Per-cell collision from the same cuboids as the renderer, rotated with the placed trophy. */
final class TrophyTwinShapes {
 private static final VoxelShape[][] CACHE=new VoxelShape[4][4];
 static {
  for(Direction f:Direction.Plane.HORIZONTAL)for(var q:TrophyHeadBlock.Quarter.values())CACHE[f.get2DDataValue()][q.ordinal()]=build(f,q);
 }
 private TrophyTwinShapes(){}
 static VoxelShape get(Direction f,TrophyHeadBlock.Quarter q){return CACHE[f.get2DDataValue()][q.ordinal()];}
 private static VoxelShape build(Direction f,TrophyHeadBlock.Quarter q){
  VoxelShape result=Shapes.empty();
  double dx=q.dx*16D,dz=q.dz*16D;
  for(var b:TrophyTwinGeometry.boxes()){
   // The north-facing renderer reverses model X; Z points toward the rear row.
   double x=Math.max(0,32-b.x()-b.w()-dx),X=Math.min(16,32-b.x()-dx);
   double z=Math.max(0,b.z()-dz),Z=Math.min(16,b.z()+b.d()-dz);
   double y=Math.max(0,b.y()-TrophyTwinGeometry.BASE_Y),Y=Math.min(16,b.y()+b.h()-TrophyTwinGeometry.BASE_Y);
   if(x>=X||y>=Y||z>=Z)continue;
   VoxelShape piece=switch(f){
    case EAST->Block.box(16-Z,y,x,16-z,Y,X);
    case SOUTH->Block.box(16-X,y,16-Z,16-x,Y,16-z);
    case WEST->Block.box(z,y,16-X,Z,Y,16-x);
    default->Block.box(x,y,z,X,Y,Z);
   };
   result=Shapes.or(result,piece);
  }
  return result.optimize();
 }
}
