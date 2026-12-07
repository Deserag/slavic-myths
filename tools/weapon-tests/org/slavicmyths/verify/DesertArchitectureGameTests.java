package org.slavicmyths.verify;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.combat.WeaponInputHandler;
import org.slavicmyths.content.weapons.desert.DesertWeaponItem;
import org.slavicmyths.rpg.PathData;

/** Actual execution checks; also runnable against the original integration implementation. */
@GameTestHolder("slavicmyths_weapon_architecture") @PrefixGameTestTemplate(false)
public final class DesertArchitectureGameTests {
 @GameTest(template="empty") public static void desertDelayedHitAndItemSwap(GameTestHelper t) {
  var p=Issue217GameTests.player(t,"DesertPulse");p.setYRot(0);p.setXRot(0);
  var target=EntityType.SLIME.create(t.getLevel());target.setSize(4,true);target.setNoAi(true);target.setNoGravity(true);
  target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);target.setHealth(500);
  target.moveTo(p.getX(),p.getY(),p.getZ()+2.5);t.getLevel().addFreshEntity(target);
  var stack=Issue217GameTests.item("scorpion_double_sting");p.setItemInHand(InteractionHand.MAIN_HAND,stack);
  var handler=(WeaponInputHandler)stack.getItem();
  handler.onWeaponAction(p,stack,WeaponInputHandler.Action.SHIFT_RIGHT_CLICK);
  t.assertTrue(target.getHealth()==500,"Forged modifier caused desert damage");
  handler.onWeaponAction(p,stack,WeaponInputHandler.Action.RIGHT_CLICK);
  t.assertTrue(target.getHealth()==487 && stack.getDamageValue()==1,"Desert first hit/cost");
  t.assertTrue(PathData.data(p).getLong("CD_desert_scorpion_double_sting_1")==p.server.overworld().getGameTime()+100,"Desert cooldown changed");
  target.invulnerableTime=0;handler.onWeaponAction(p,stack,WeaponInputHandler.Action.RIGHT_CLICK);
  t.assertTrue(target.getHealth()==487 && stack.getDamageValue()==1,"Desert cooldown repeated hit/cost");
  p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
  t.runAfterDelay(4,()->{
   target.invulnerableTime=0;
   DesertWeaponItem.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
   t.assertTrue(target.getHealth()==474,"Pending hit lost after item swap: "+target.getHealth());
   target.discard();t.succeed();
  });
 }
 @GameTest(template="empty") public static void mirageNativeSkillProtocol(GameTestHelper t) {
  for(int slot=1;slot<=2;slot++) {
   var p=Issue217GameTests.player(t,"MirageProtocol"+slot);var stack=Issue217GameTests.item("mirage_bow");
   p.setItemInHand(InteractionHand.MAIN_HAND,stack);var handler=(WeaponInputHandler)stack.getItem();
   var action=slot==1?WeaponInputHandler.Action.SHIFT_LEFT_CLICK:WeaponInputHandler.Action.SHIFT_RIGHT_CLICK;
   handler.onWeaponAction(p,stack,action);t.assertTrue(stack.getDamageValue()==0,"Forged mirage modifier cost");
   p.setShiftKeyDown(true);handler.onWeaponAction(p,stack,action);
   var shots=t.getLevel().getEntitiesOfClass(org.slavicmyths.combat.WeaponProjectile.class,p.getBoundingBox().inflate(4),shot->shot.getOwner()==p);
   t.assertTrue(shots.size()==(slot==1?3:1) && stack.getDamageValue()==1,"Mirage ammo-free projectile count/cost");
   t.assertTrue(p.getProjectile(stack).isEmpty(),"Mirage fixture unexpectedly has ammo");
   t.assertTrue(PathData.data(p).getLong("CD_desert_mirage_bow_"+slot)==p.server.overworld().getGameTime()+(slot==1?160:300),"Mirage slot protocol changed");
   handler.onWeaponAction(p,stack,action);t.assertTrue(stack.getDamageValue()==1,"Mirage repeated cooldown cost");
   for(var shot:shots)shot.discard();
  }
  t.succeed();
 }
}
