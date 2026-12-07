package org.slavicmyths.verify;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.nethersmithing.*;
import org.slavicmyths.content.weapons.nether.NetherSkills;
import org.slavicmyths.content.weapons.nether.InfernalBow;


/** Actual native hooks, executable unchanged on the original baseline. */
@GameTestHolder("slavicmyths_weapon_architecture") @PrefixGameTestTemplate(false)
public final class NetherArchitectureGameTests {
 @GameTest(template="empty") public static void netherChargedDamageCostAndIsolation(GameTestHelper t) {
  String[] ids={"navya_ostroga","ashen_greatsword","volcanic_heart_flail"};
  int[] charges={10,16,18},damage={30,44,40},wear={4,5,4},cooldown={240,360,360};
  for(int i=0;i<ids.length;i++) {
   var p=Issue217GameTests.player(t,"NetherCharge"+i);p.setYRot(0);p.setXRot(0);
   var target=EntityType.SLIME.create(t.getLevel());target.setSize(4,true);target.setNoAi(true);target.setNoGravity(true);
   target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);target.setHealth(500);
   target.moveTo(p.getX(),p.getY(),p.getZ()+2.5);t.getLevel().addFreshEntity(target);
   var stack=Issue217GameTests.item(ids[i]);p.setItemInHand(InteractionHand.MAIN_HAND,stack);
   NetherSkills.release(p,stack,ids[i],charges[i]-1);t.assertTrue(target.getHealth()==500 && stack.getDamageValue()==0,"Early nether release");
   NetherSkills.release(p,stack,ids[i],charges[i]);
   t.assertTrue(target.getHealth()==500-damage[i] && stack.getDamageValue()==wear[i],ids[i]+" actual skill damage/cost: "+target.getHealth()+"/"+stack.getDamageValue());
   t.assertTrue(NetherSkills.readyAt(p,stack,ids[i])==p.server.overworld().getGameTime()+cooldown[i],"Nether deadline");
   target.invulnerableTime=0;NetherSkills.release(p,stack,ids[i],charges[i]);
   t.assertTrue(target.getHealth()==500-damage[i] && stack.getDamageValue()==wear[i],"Repeated nether release");
   var replacement=Issue217GameTests.item(ids[i]);t.assertTrue(!NetherSkills.ready(p,replacement,ids[i]),"Nether item swap bypassed ledger");
   var other=Issue217GameTests.player(t,"NetherOther"+i);t.assertTrue(NetherSkills.ready(other,replacement,ids[i]),"Nether cooldown leaked between players");
   target.discard();
  }
  t.succeed();
 }
 @GameTest(template="empty") public static void infernalNativeShotsAmmoAndComponents(GameTestHelper t) {
  for(int mode=0;mode<4;mode++) {
   boolean empowered=(mode&1)!=0,special=(mode&2)!=0;
   String id=empowered?"empowered_infernal_bow":"infernal_bow";
   var p=Issue217GameTests.player(t,"InfernalShot"+mode);var stack=Issue217GameTests.item(id);
   p.setItemInHand(InteractionHand.MAIN_HAND,stack);p.setShiftKeyDown(special);
   p.getInventory().add(new ItemStack(Items.ARROW,2));
   var bow=(InfernalBow)stack.getItem();
   bow.releaseUsing(stack,t.getLevel(),p,bow.getUseDuration(stack,p)-24);
   var arrows=t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,p.getBoundingBox().inflate(4),a->a.getOwner()==p);
   t.assertTrue(arrows.size()==1,"Infernal native shot count "+mode);
   var arrow=arrows.getFirst();float raw=arrow.getPersistentData().getFloat("InfernalRaw");
   t.assertTrue(raw==(special?(empowered?42:34):(empowered?30:24)),"Infernal damage profile "+mode+"="+raw);
   t.assertTrue(arrow.getPersistentData().getBoolean("InfernalSkill")==special && arrow.getPersistentData().getBoolean("InfernalEmpowered")==empowered,"Infernal saved projectile flags");
   t.assertTrue(stack.getDamageValue()==(special?4:1) && p.getInventory().countItem(Items.ARROW)==1,"Infernal ammo/wear "+mode);
   t.assertTrue(special!=NetherSkills.ready(p,stack,id),"Infernal skill cooldown "+mode);
   arrow.discard();
  }
  t.succeed();
 }
}
