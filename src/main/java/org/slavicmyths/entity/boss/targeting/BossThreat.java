package org.slavicmyths.entity.boss.targeting;

import org.slavicmyths.entity.boss.desert.SandKingEntity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.*;

/** Per-encounter, server-only threat. Weak keys release unloaded bosses; entries expire locally. */
@EventBusSubscriber(modid="slavicmyths")
public final class BossThreat {
 private static final BossThreatLedger<Mob> ENCOUNTERS=new BossThreatLedger<>();
 public static void clear(Mob boss){ENCOUNTERS.remove(boss);}
 public static boolean attacking(Mob b){
  return org.slavicmyths.entity.boss.BossAttackState.attacking(b);
 }
 /** Same encounter ledger and decay as other bosses; Sand King additionally tracks non-player aggressors. */
 public static boolean recordedAttacker(Mob boss,LivingEntity attacker){
  var encounter=ENCOUNTERS.get(boss);
  if(encounter==null||attacker==null)return false;
  var threat=encounter.players.get(attacker.getUUID());
  return threat!=null&&threat.score>0&&boss.level().getGameTime()-threat.active<=400;
 }
 public static void selectSandKing(SandKingEntity b){selectLivingBoss(b);}
 public static void selectLivingBoss(Mob b){LivingBossThreatPolicy.select(ENCOUNTERS,b);}
 @SubscribeEvent public static void damage(LivingDamageEvent.Post event){
  if(event.getEntity() instanceof Mob livingBoss&&livingBoss instanceof LivingThreatBoss adapter){LivingBossThreatPolicy.damage(ENCOUNTERS,livingBoss,adapter,event);return;}
  PlayerBossThreatPolicy.damage(ENCOUNTERS,event);
 }
 @SubscribeEvent public static void tick(EntityTickEvent.Post event){PlayerBossThreatPolicy.tick(ENCOUNTERS,event);}
 @SubscribeEvent(priority=EventPriority.HIGH) public static void changing(LivingChangeTargetEvent event){
  if(!(event.getEntity() instanceof Mob b))return;
  if(b instanceof LivingThreatBoss adapter){if(adapter.threatAttackLocked())event.setNewAboutToBeSetTarget(b.getTarget());return;}
  PlayerBossThreatPolicy.changing(ENCOUNTERS,b,event);
 }
 private BossThreat(){}
}
