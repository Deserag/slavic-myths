package org.slavicmyths.badlands;
import org.slavicmyths.entity.boss.badlands.geometry.BasiliskPose;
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
public final class BasiliskAcceptanceGameTests {
 private static Basilisk boss(GameTestHelper h){var b=ModEntities.BASILISK.get().create(h.getLevel());if(b==null)throw new IllegalStateException("Missing Basilisk");return b;}
 @GameTest(template="empty")
 public static void basiliskRegistryHealthAndScale(GameTestHelper h){
  var b=boss(h);var guard=ModEntities.BASILISK_GUARD.get().create(h.getLevel());
  h.assertTrue(b.getHealth()==1400&&b.getMaxHealth()==1400&&b.getAttributeValue(Attributes.MAX_HEALTH)==1400,"Vanilla health ceiling");
  h.assertTrue(b.getAttributeValue(Attributes.ARMOR)==16&&b.getAttributeValue(Attributes.ARMOR_TOUGHNESS)==4,"Wrong armor");
  h.assertTrue(BossBarPalette.levelForId("basilisk")==9,"Wrong difficulty");
  h.assertTrue(b.isMultipartEntity()&&b.getParts().length==12&&!b.isPickable(),"Missing independently targetable parts");
  h.assertTrue(guard!=null&&guard.getMaxHealth()==60,"Missing guard");
  h.assertTrue(ModItems.BASILISK_SPAWN_EGG.get()!=null&&ModItems.BASILISK_ANTIDOTE.get()!=null&&ModItems.BASILISK_MIRROR_SHIELD.get()!=null,"Missing encounter items");
  b.getAttribute(Attributes.MAX_HEALTH).setBaseValue(healthForPlayers(6));b.setHealth(2600);h.assertTrue(b.getHealth()==2600&&b.getMaxHealth()==2600,"Multiplayer health ceiling");
  guard.discard();b.discard();h.succeed();
 }
 @GameTest(template="empty")
 public static void basiliskPhaseAndGuardPersistence(GameTestHelper h){
  var b=boss(h);b.setHealth(600);var tag=new CompoundTag();b.addAdditionalSaveData(tag);b.readAdditionalSaveData(tag);
  h.assertTrue(b.phase()==2&&b.action()==Basilisk.IDLE,"Phase must restore at half health with safe idle");
  var guard=ModEntities.BASILISK_GUARD.get().create(h.getLevel());var copy=ModEntities.BASILISK_GUARD.get().create(h.getLevel());
  guard.bind(b);var n=new CompoundTag();guard.addAdditionalSaveData(n);copy.readAdditionalSaveData(n);
  h.assertTrue(copy.belongsTo(b.getUUID()),"Guard ownership lost");guard.discard();copy.discard();b.discard();h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=40)
 public static void basiliskMultipartDamage(GameTestHelper h){
  var b=boss(h);b.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));b.setNoAi(true);b.setNoGravity(true);
  h.assertTrue(h.getLevel().addFreshEntity(b),"Spawn failed");
  h.runAfterDelay(2,()->{
   var a=b.getParts()[BasiliskGeometry.HEAD].getBoundingBox();var t=b.getParts()[11].getBoundingBox();
   h.assertTrue(a.getCenter().distanceToSqr(t.getCenter())>16,"Head and tail hitboxes overlap");
   float before=b.getHealth();h.assertTrue(b.getParts()[11].hurt(h.getLevel().damageSources().generic(),40)&&b.getHealth()<before,"Multipart damage not delegated");
   b.discard();h.succeed();
  });
 }
 @GameTest(template="empty")
 public static void basiliskStoneAndGeometryContract(GameTestHelper h){
  Stone a=Stone.empty(),b=Stone.empty();for(int i=0;i<100;i++)a=a.expose(1,i);
  h.assertTrue(a.frozen(100)&&b.amount()==0,"Meters must be independent");
  a=a.advance(179);h.assertTrue(a.amount()==30&&a.immune(180)&&a.expose(100,200).amount()==30,"Rescue/repeat lockout");
  h.assertTrue(a.expose(50,340).advance(400).amount()==79.75,"Decay rate");
  h.assertTrue(Attack.values().length==12&&!Attack.ULTIMATE.allowed(1)&&Attack.ULTIMATE.allowed(2),"Phase attack contract");
  h.assertTrue(BasiliskGeometry.FACES.size()==1361,"Approved polygons lost");
  var initial=new BasiliskGeometry.Prepared(BasiliskPose.death(0,2));var dead=new BasiliskGeometry.Prepared(BasiliskPose.death(80,2));
  var belly=new BasiliskGeometry.V(0,0,27);var first=initial.point(belly,BasiliskGeometry.BODY);var end=dead.point(belly,BasiliskGeometry.BODY);
  h.assertTrue(first.y()-end.y()>1&&Math.abs(end.x())<.01&&BasiliskPose.death(80,2).roll()==0,"Death must settle onto belly, not roll");
  for(Attack attack:Attack.values())for(double t=0;t<=attack.duration;t+=Math.max(1,attack.duration/12.0)){
   var p=new BasiliskGeometry.Prepared(BasiliskPose.attack(attack,t,2));
   for(var f:BasiliskGeometry.FACES)for(var v:f.points()){var q=p.point(v,f.group());h.assertTrue(Double.isFinite(q.x())&&Double.isFinite(q.y())&&Double.isFinite(q.z())&&q.y()>-.001,"Invalid animated geometry");}
  }
  h.succeed();
 }
}
