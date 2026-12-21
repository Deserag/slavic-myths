package org.slavicmyths.military;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slavicmyths.hunt.BossAnchors;
import org.slavicmyths.hunt.BossKind;
import org.slavicmyths.hunt.HuntRecords;

public final class StoryLikho {
 public static double distance(BlockPos a,BlockPos b){return Math.hypot(a.getX()-b.getX(),a.getZ()-b.getZ());}
 public static BlockPos clue(BlockPos anchor,Random r){double angle=r.nextDouble()*Math.PI*2,radius=150+r.nextDouble()*100;return new BlockPos((int)Math.round((anchor.getX()+Math.cos(angle)*radius)/100)*100,64,(int)Math.round((anchor.getZ()+Math.sin(angle)*radius)/100)*100);}

 public static boolean isStoryEncounter(HuntRecords.Boss boss){
  return boss!=null&&boss.kind==BossKind.LIKHO&&!boss.natural&&boss.key.startsWith("wolf_story_likho:");
 }

 public static void ensure(ServerPlayer player,BlockPos home){
  ServerLevel world=player.serverLevel();
  var quest=GreyWolfStory.quest(player,2);
  var records=HuntRecords.get(world);
  var boss=records.bosses.get(quest.getString("BossKey"));
  if(!isStoryEncounter(boss)||!boss.active&&boss.target!=null){
   quest.remove("BossKey");
   quest.remove("Target");
   quest.remove("Hint");
   boss=reserve(world,records,home);
   if(boss==null)return;
   quest.putString("BossKey",boss.key);
   quest.putLong("BoundAt",world.getGameTime());
  }
  BlockPos marker=boss.anchor;
  if(!boss.active){
   marker=world.hasChunkAt(marker)?world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,marker)
           :marker.atY(world.getSeaLevel()+1);
  }
  quest.putLong("Hint",marker.asLong());
  if(boss.target!=null)quest.putUUID("Target",boss.target);
  if(boss.active||distance(player.blockPosition(),boss.anchor)>160||!world.hasChunkAt(boss.anchor))return;
  BlockPos spot=BossAnchors.find(world,boss.anchor,BossKind.LIKHO,0,48,128);
  if(spot==null||distance(spot,home)<1000||distance(spot,home)>2000)return;
  var exclusion=new BoundingBox(spot.getX()-96,world.getMinBuildHeight(),spot.getZ()-96,
          spot.getX()+96,world.getMaxBuildHeight(),spot.getZ()+96);
  if(!org.slavicmyths.worldgen.ManualStructureRecords.get(world).overlapping(exclusion).isEmpty())return;
  if(world.getPoiManager().getInRange(h->h.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME),
          spot,96,net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).findAny().isPresent())return;
  boss.anchor=spot;
  quest.putLong("Hint",spot.asLong());
  if(BossAnchors.spawn(world,boss,player))quest.putUUID("Target",boss.target);
 }

 private static HuntRecords.Boss reserve(ServerLevel world,HuntRecords records,BlockPos home){
  var existing=records.bosses.values().stream().filter(StoryLikho::isStoryEncounter)
          .filter(b->distance(b.anchor,home)>=1000&&distance(b.anchor,home)<=2000&&(b.active||b.target==null))
          .min(java.util.Comparator.comparingDouble(b->distance(b.anchor,home))).orElse(null);
  if(existing!=null)return existing;
  var random=new Random(world.getSeed()^home.asLong());
  var generator=world.getChunkSource().getGenerator();
  var randomState=world.getChunkSource().randomState();
  for(int i=0;i<192;i++){
   double angle=random.nextDouble()*Math.PI*2,radius=1048+random.nextDouble()*904;
   BlockPos pos=home.offset((int)(Math.cos(angle)*radius),0,(int)(Math.sin(angle)*radius));
   if(!world.getWorldBorder().isWithinBounds(pos))continue;
   var biome=generator.getBiomeSource().getNoiseBiome(pos.getX()>>2,16,pos.getZ()>>2,randomState.sampler());
   if(!BossAnchors.biome(world,biome,BossKind.LIKHO)
           ||generator.getBaseHeight(pos.getX(),pos.getZ(),Heightmap.Types.OCEAN_FLOOR_WG,world,randomState)<=world.getSeaLevel()
           ||records.bosses.values().stream().anyMatch(b->distance(b.anchor,pos)<128))continue;
   String key="wolf_story_likho:"+(pos.getX()>>4)+":"+(pos.getZ()>>4);
   var boss=new HuntRecords.Boss(key,BossKind.LIKHO,new BlockPos(pos.getX(),0,pos.getZ()),false);
   records.bosses.put(key,boss);
   records.setDirty();
   return boss;
  }
  return null;
 }

 private StoryLikho(){}
}
