package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.geometry.ClayGolemGeometry;

import org.slavicmyths.entity.boss.badlands.ClayGolem;


import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.entity.boss.shared.BossBarPalette;
import static org.slavicmyths.entity.boss.badlands.rules.ClayGolemRules.*;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class ClayGolemGameTests {
 private static ClayGolem boss(GameTestHelper h){
  var b=ModEntities.CLAY_GOLEM.get().create(h.getLevel());
  if(b==null)throw new IllegalStateException("Missing clay boss");
  return b;
 }
 @GameTest(template="empty")
 public static void clayStatsAndRegistry(GameTestHelper h){
  var b=boss(h);
  h.assertTrue(b.getMaxHealth()==1800&&b.getHealth()==1800,"Vanilla HP cap not bypassed");
  h.assertTrue(b.getAttributeValue(Attributes.ARMOR)==24&&b.getAttributeValue(Attributes.MOVEMENT_SPEED)<.19,"Wrong tank stats");
  h.assertTrue(b.isMultipartEntity()&&b.getParts().length>=7,"Missing hit zones");
  h.assertTrue(ClayGolemGeometry.BOXES.length==251,"Approved model lost cuboids");
  h.assertTrue(BossBarPalette.levelForId("clay_ivanushka")==7,"Wrong tier");
  h.assertTrue(ModItems.CLAY_GOLEM_SPAWN_EGG.get()!=null,"Missing egg");
  h.assertTrue(ModEntities.CLAY_GOLEM_MINION.get()!=null&&ModBlocks.CLAY_GOLEM_TEMP.get()!=null,"Missing combat resources");
  b.discard();h.succeed();
 }
 @GameTest(template="empty")
 public static void clayMaskAndPhasePersist(GameTestHelper h){
  var b=boss(h);b.setHealth(749);
  var tag=new CompoundTag();b.addAdditionalSaveData(tag);tag.putInt("ClayMask",ALL&~(1<<HEAVY));
  b.readAdditionalSaveData(tag);
  h.assertTrue(b.phase()==2&&b.action()==IDLE,"Incorrect saved phase or unsafe resumed action");
  h.assertTrue(!intact(b.mask(),HEAVY)&&b.getAttributeValue(Attributes.ARMOR)<24,"Lost damaged armor");
  h.assertTrue(!b.getParts()[HEAVY].isPickable(),"Destroyed arm still targetable");
  h.assertTrue(!allowed(REBUILD,b.phase(),b.mask(),0),"Phase two repair enabled");
  b.discard();h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=40)
 public static void temporaryClayDisappears(GameTestHelper h){
  var w=h.getLevel();BlockPos pos=h.absolutePos(new BlockPos(1,2,1));var block=ModBlocks.CLAY_GOLEM_TEMP.get();
  w.setBlock(pos,block.defaultBlockState(),3);w.scheduleTick(pos,block,5);
  h.assertTrue(w.getBlockState(pos).is(block),"Temporary clay missing");
  h.runAfterDelay(8,()->{h.assertTrue(w.getBlockState(pos).isAir(),"Temporary clay did not expire");h.succeed();});
 }
 @GameTest(template="empty",timeoutTicks=40)
 public static void clayOwnershipAndExpiry(GameTestHelper h){
  var w=h.getLevel();var block=ModBlocks.CLAY_GOLEM_TEMP.get();BlockPos pos=h.absolutePos(new BlockPos(1,2,1));
  java.util.UUID first=java.util.UUID.randomUUID(),second=java.util.UUID.randomUUID();
  w.setBlock(pos,block.defaultBlockState(),3);
  h.assertTrue(w.getBlockEntity(pos) instanceof ClayTemporaryTile,"Temporary clay must have a persistent owner");
  var tile=(ClayTemporaryTile)w.getBlockEntity(pos);tile.bind(first,w.getGameTime()+5);w.scheduleTick(pos,block,5);
  h.assertTrue(tile.belongsTo(first)&&!tile.belongsTo(second),"Incorrect ownership");
  w.removeBlock(pos,false);w.setBlock(pos,block.defaultBlockState(),3);
  var replacement=(ClayTemporaryTile)w.getBlockEntity(pos);replacement.bind(second,w.getGameTime()+15);
  h.runAfterDelay(8,()->{h.assertTrue(w.getBlockEntity(pos) instanceof ClayTemporaryTile t&&t.belongsTo(second),"Old scheduled tick removed another owner's replacement");});
  h.runAfterDelay(19,()->{h.assertTrue(w.getBlockState(pos).isAir(),"Replacement failed to expire");h.succeed();});
 }
 @GameTest(template="empty")
 public static void clayMinionOwnership(GameTestHelper h){
  var b=boss(h);var m=ModEntities.CLAY_GOLEM_MINION.get().create(h.getLevel());
  h.assertTrue(m!=null&&m.getMaxHealth()==25,"Missing minion or wrong HP");
  m.bind(b);var tag=new CompoundTag();m.addAdditionalSaveData(tag);var copy=ModEntities.CLAY_GOLEM_MINION.get().create(h.getLevel());copy.readAdditionalSaveData(tag);
  h.assertTrue(copy.belongsTo(b.getUUID()),"Minion owner not saved");
  m.discard();copy.discard();b.discard();h.succeed();
 }
}
