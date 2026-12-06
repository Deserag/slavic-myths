package org.slavicmyths.dungeon;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.verify.Accessories278GameTests;
@GameTestHolder("slavicmyths_accessories278") @PrefixGameTestTemplate(false)
public final class RelatedTempleSpawnGameTests {
 @GameTest(template="empty",timeoutTicks=1200) public static void sunTempleCreativeBoss(GameTestHelper h)throws Exception{check(h,false);}
 @GameTest(template="empty",timeoutTicks=1200) public static void basiliskTempleCreativeBoss(GameTestHelper h)throws Exception{check(h,true);}
 private static void check(GameTestHelper h,boolean basilisk)throws Exception{
  var w=h.getLevel();var p=Accessories278GameTests.player(h);p.setGameMode(GameType.CREATIVE);BlockPos origin=h.absolutePos(new BlockPos(basilisk?11000:9000,100,9000));
  var records=basilisk?org.slavicmyths.badlands.temple.BasiliskTempleRecords.get(w):org.slavicmyths.desert.temple.SunTempleRecords.get(w);
  var saved=records.save(new net.minecraft.nbt.CompoundTag(),w.registryAccess());var old=new ArrayList<BlockPos>();for(var entry:saved.getList("Sites",10))old.add(BlockPos.of(((net.minecraft.nbt.CompoundTag)entry).getLong("Origin")));
  boolean conflict=true;while(conflict){conflict=false;for(var at:old)if(Math.abs((long)at.getX()-origin.getX())<256&&Math.abs((long)at.getZ()-origin.getZ())<256){origin=origin.offset(512,0,0);conflict=true;break;}}
  var clip=new BoundingBox(origin.getX()-32,origin.getY()-4,origin.getZ()-32,origin.getX()+90,origin.getY()+60,origin.getZ()+100);for(int x=clip.minX()>>4;x<=clip.maxX()>>4;x++)for(int z=clip.minZ()>>4;z<=clip.maxZ()>>4;z++)w.getChunk(x,z);
  if(basilisk){var method=org.slavicmyths.badlands.temple.BasiliskTempleBuild.class.getDeclaredMethod("render",WorldGenLevel.class,BlockPos.class,org.slavicmyths.badlands.temple.BasiliskTemplePlan.class,BoundingBox.class,Set.class);method.setAccessible(true);method.invoke(null,w,origin,new org.slavicmyths.badlands.temple.BasiliskTemplePlan(5821),clip,new HashSet<Long>());}
  else{var method=org.slavicmyths.desert.temple.SunTempleBuild.class.getDeclaredMethod("render",WorldGenLevel.class,BlockPos.class,BoundingBox.class,int.class);method.setAccessible(true);method.invoke(null,w,origin,clip,org.slavicmyths.desert.temple.SunTemplePlan.VERSION);}
  var natural=records.getClass().getDeclaredMethod("natural",basilisk?new Class<?>[]{BlockPos.class}:new Class<?>[]{BlockPos.class,int.class});natural.setAccessible(true);if(basilisk)natural.invoke(records,origin);else natural.invoke(records,origin,org.slavicmyths.desert.temple.SunTemplePlan.VERSION);
  var center=basilisk?org.slavicmyths.badlands.temple.BasiliskTempleRecords.center(origin):org.slavicmyths.desert.temple.SunTempleRecords.center(origin,org.slavicmyths.desert.temple.SunTemplePlan.VERSION);var spawned=new ArrayList<net.minecraft.world.entity.Entity>();
  java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener=e->{if(e.getLevel()==w&&(basilisk?e.getEntity() instanceof org.slavicmyths.entity.boss.badlands.Basilisk:e.getEntity() instanceof org.slavicmyths.entity.boss.desert.HalaEntity))spawned.add(e.getEntity());};net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(listener);
  try{p.moveTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(center.offset(10,0,0)));for(int n=0;n<41;n++){p.tick();p.doTick();}h.assertTrue(spawned.size()==1&&spawned.getFirst().isAlive(),"native creative entry spawns one actual temple boss");System.out.println("RELATED_TEMPLE_SPAWN type="+(basilisk?"basilisk":"sun")+" creative=true boss="+spawned.getFirst().getType());h.succeed();}finally{net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(listener);spawned.forEach(net.minecraft.world.entity.Entity::discard);p.discard();}
 }
}
