package org.slavicmyths.military;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slavicmyths.entity.boss.bandits.BanditEntity;
import org.slavicmyths.registry.ModEntities;

/** Native bounded raider placement and rollback. Persistent membership is committed by BanditRaids only. */
final class BanditRaidPlacement {
 private BanditRaidPlacement(){}
 static ListTag spawn(ServerLevel l,BlockPos anchor){
  int homes=(int)l.getPoiManager().getInRange(h->h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),anchor,48,PoiManager.Occupancy.ANY).count();int size=homes<8?3+l.random.nextInt(3):homes<20?5+l.random.nextInt(4):8+l.random.nextInt(5);ListTag ids=new ListTag();List<BanditEntity> spawned=new ArrayList<>();var city=org.slavicmyths.gorodishche.CitySites.find(l,anchor);
  for(int i=0;i<size;i++){BanditEntity b=null;for(int attempt=0;attempt<16;attempt++){double angle=l.random.nextDouble()*Math.PI*2;BlockPos pos=new BlockPos(anchor.getX()+(int)(Math.cos(angle)*56),anchor.getY(),anchor.getZ()+(int)(Math.sin(angle)*56));if(city.isPresent()){var site=city.get();pos=site.approach().relative(site.outward(),l.random.nextInt(9)).relative(site.outward().getClockWise(),l.random.nextInt(17)-8);if(site.bounds().isInside(pos))continue;}if(!l.hasChunkAt(pos))continue;pos=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos);BlockPos spawn=pos;if(!l.getBlockState(pos.below()).isSolid()||!l.getBlockState(pos).isAir()||!l.getBlockState(pos.above()).isAir()||l.players().stream().anyMatch(p->p.distanceToSqr(spawn.getCenter())<24*24))continue;
    b=(i%4==3?ModEntities.BANDIT_ARCHER:ModEntities.BANDIT_FIGHTER).get().create(l);b.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);if(!l.noCollision(b)){b=null;continue;}b.finalizeSpawn(l,l.getCurrentDifficultyAt(pos),MobSpawnType.EVENT,null);b.setPersistenceRequired();b.home=city.map(site->site.approach().relative(site.outward().getOpposite(),20)).orElse(anchor);b.restrictTo(b.home,64);if(!l.addFreshEntity(b)){b=null;continue;}b.getPersistentData().putBoolean("MilitaryRaider",true);b.getPersistentData().putLong("RaidAnchor",anchor.asLong());CompoundTag id=new CompoundTag();id.putUUID("Id",b.getUUID());ids.add(id);spawned.add(b);break;} }
  int minimum=homes<8?3:homes<20?5:8;if(ids.size()<minimum){spawned.forEach(BanditEntity::discard);return null;}return ids;
 }
}
