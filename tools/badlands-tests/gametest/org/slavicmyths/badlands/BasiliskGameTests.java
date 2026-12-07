package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.geometry.BasiliskGeometry;

import org.slavicmyths.entity.boss.badlands.Basilisk;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.entity.boss.shared.BossBarPalette;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.*;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class BasiliskGameTests {
 private static Basilisk boss(GameTestHelper h){var b=ModEntities.BASILISK.get().create(h.getLevel());if(b==null)throw new IllegalStateException("Missing basilisk");return b;}
 @GameTest(template="empty")
 public static void basiliskStatsAndRegistry(GameTestHelper h){
  var b=boss(h);
  h.assertTrue(b.getMaxHealth()==1400&&b.getHealth()==1400,"Vanilla health ceiling");
  h.assertTrue(b.getAttributeValue(Attributes.ARMOR)==16&&b.getAttributeValue(Attributes.ATTACK_DAMAGE)==20,"Stats");
  h.assertTrue(b.isMultipartEntity()&&b.getParts().length==12,"Missing hit zones");
  h.assertTrue(BasiliskGeometry.FACES.size()==1361,"Approved polygon count");
  h.assertTrue(BossBarPalette.levelForId("basilisk")==9,"Wrong danger level");
  h.assertTrue(ModItems.BASILISK_SPAWN_EGG.get()!=null&&ModItems.BASILISK_ANTIDOTE.get()!=null&&ModItems.BASILISK_MIRROR_SHIELD.get()!=null,"Missing items");
  b.discard();h.succeed();
 }
 @GameTest(template="empty")
 public static void basiliskPhaseAndHealthPersistence(GameTestHelper h){
  var b=boss(h);b.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1880);b.setHealth(939);
  CompoundTag tag=new CompoundTag();b.saveWithoutId(tag);var copy=boss(h);copy.load(tag);
  h.assertTrue(copy.getMaxHealth()==1880&&copy.getHealth()==939,"Scaled health not saved");
  h.assertTrue(copy.phase()==2&&copy.action()==Basilisk.IDLE,"Wrong resumed phase");
  b.discard();copy.discard();h.succeed();
 }
 @GameTest(template="empty")
 public static void basiliskLegacyPartyHealthMigration(GameTestHelper h){
  var old=boss(h);old.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1920);old.setHealth(959);var tag=new CompoundTag();old.saveWithoutId(tag);var restored=boss(h);restored.load(tag);
  h.assertTrue(restored.getMaxHealth()==1880&&Math.abs(restored.getHealth()-959F*1880/1920)<.01,"old three-player health migrates proportionally to approved 1400+2x240");old.discard();restored.discard();h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=40)
 public static void basiliskMultipartDamage(GameTestHelper h){
  var b=boss(h);b.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));b.setNoAi(true);b.setNoGravity(true);
  h.assertTrue(h.getLevel().addFreshEntity(b),"Spawn failed");
  h.runAfterDelay(3,()->{float before=b.getHealth();h.assertTrue(b.getParts()[2].hurt(h.getLevel().damageSources().generic(),40),"Hit rejected");h.assertTrue(b.getHealth()<before,"Part not linked to boss HP");b.discard();h.succeed();});
 }
 @GameTest(template="empty")
 public static void basiliskGuardOwnership(GameTestHelper h){
  var b=boss(h);var g=ModEntities.BASILISK_GUARD.get().create(h.getLevel());h.assertTrue(g!=null&&g.getMaxHealth()==60,"Guard HP");
  g.bind(b);var tag=new CompoundTag();g.addAdditionalSaveData(tag);var copy=ModEntities.BASILISK_GUARD.get().create(h.getLevel());copy.readAdditionalSaveData(tag);h.assertTrue(copy.belongsTo(b.getUUID()),"Guard ownership lost");g.discard();copy.discard();b.discard();h.succeed();
 }
 @GameTest(template="empty")
 public static void basiliskStoneIsolation(GameTestHelper h){
  Stone a=Stone.empty(),b=Stone.empty();for(int i=0;i<100;i++)a=a.expose(1,i);
  h.assertTrue(a.frozen(100)&&b.amount()==0,"Independent player meters");
  a=a.release(120);h.assertTrue(a.amount()==30&&a.immune(121)&&a.expose(100,121).amount()==30,"Rescue immunity");
  h.assertTrue(a.expose(100,281).frozen(281),"Immunity expiry");h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=100)
 public static void basiliskDeathHoldsBellyPose(GameTestHelper h){
  var b=boss(h);b.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));b.setNoAi(true);b.setNoGravity(true);h.getLevel().addFreshEntity(b);
  b.setHealth(0);b.die(h.getLevel().damageSources().generic());
  h.runAfterDelay(25,()->h.assertTrue(!b.isRemoved()&&b.action()==Basilisk.DEATH,"Vanilla death removed body too early"));
  h.runAfterDelay(65,()->h.assertTrue(b.pose(0).collapse()>.95&&b.pose(0).roll()==0,"Death must settle on belly"));
  h.runAfterDelay(85,()->{h.assertTrue(b.isRemoved(),"Death did not finish");h.succeed();});
 }
}
