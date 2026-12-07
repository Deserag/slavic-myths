package org.slavicmyths.entity.boss.serpent.poloz.encounter;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.levelgen.Heightmap;

/** Original random and fallback spawn search, with no ritual side effects. */
public final class PolozSpawnSearch {
 private PolozSpawnSearch(){}
 public record Candidate(BlockPos position,float yaw){}
 public static Candidate find(ServerLevel w,ServerPlayer player,BlockPos altar){
  BlockPos selected=null;float angle=0;
  for(int i=0;i<32;i++){double a=w.random.nextDouble()*Math.PI*2,r=200+w.random.nextDouble()*100;BlockPos q=altar.offset((int)(Math.cos(a)*r),0,(int)(Math.sin(a)*r));if(!w.hasChunkAt(q)||!w.getWorldBorder().isWithinBounds(q))continue;int y=w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,q.getX(),q.getZ());q=new BlockPos(q.getX(),y,q.getZ());if(y<w.getMinBuildHeight()+5||y>w.getMaxBuildHeight()-6)continue;boolean safe=true;for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int h=0;h<5;h++){var pos=q.offset(x,h,z);if(!w.hasChunkAt(pos)||w.getBlockState(pos).getDestroySpeed(w,pos)<0||w.getBlockEntity(pos)!=null){safe=false;break;}}if(safe){selected=q;angle=(float)(a*180/Math.PI+90);break;}}
  if(selected==null){for(int radius:new int[]{64,48,32,24}){for(int i=0;i<8;i++){double a=Math.toRadians(player.getYRot())+i*Math.PI/4;BlockPos q=altar.offset((int)(-Math.sin(a)*radius),0,(int)(Math.cos(a)*radius));if(!w.hasChunkAt(q)||!w.getWorldBorder().isWithinBounds(q))continue;q=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,q);if(q.getY()<w.getMinBuildHeight()+5||q.getY()>w.getMaxBuildHeight()-6||!w.getFluidState(q).isEmpty()||w.getBlockEntity(q)!=null||w.getBlockEntity(q.below())!=null)continue;selected=q;angle=(float)(a*180/Math.PI+90);break;}if(selected!=null)break;}}
  return new Candidate(selected,angle);
 }
}
