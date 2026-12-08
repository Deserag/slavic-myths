package org.slavicmyths.combat;
import net.minecraft.world.entity.*;
import org.slavicmyths.village.SettlementCombatPolicy;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
/** Event boundary for native HurtBy/taunt goals too; no new goals on wildlife or story actors. */
@EventBusSubscriber(modid="slavicmyths")
public final class SettlementTargetSafety {
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void target(LivingChangeTargetEvent e){
  var actor=e.getEntity();var target=e.getNewAboutToBeSetTarget();if(target==null)return;
  boolean allowed=SettlementCombatPolicy.allowsTarget(actor,target);
  if(!allowed)e.setNewAboutToBeSetTarget(null);
 }
 private SettlementTargetSafety(){}
}
