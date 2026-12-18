package org.slavicmyths.entity.boss.targeting;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.targeting.BossThreatLedger.Encounter;
import org.slavicmyths.entity.boss.targeting.BossThreatLedger.Threat;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.*;
import static org.slavicmyths.entity.boss.BossAttackState.attacking;
import static org.slavicmyths.entity.boss.targeting.BossThreatEntries.decay;

/** Native boss threat, including attacking creatures, owner credit and target-change interception. */
final class PlayerBossThreatPolicy {
 private PlayerBossThreatPolicy(){}
 private static final net.minecraft.tags.TagKey<EntityType<?>> TYPES=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","boss_threat"));
 private static boolean boss(Mob b){return b.isAlive()&&!b.level().isClientSide&&(b.getType().is(TYPES)||b.getType().is(CombatTargeting.BOSS)||org.slavicmyths.entity.boss.mor.higher.HigherMor.higher(b))&&CombatTargeting.bossMode(b);}
 private static boolean valid(Mob b,LivingEntity target){
  if(target==null||!target.isAlive()||target.level()!=b.level()||b.distanceToSqr(target)>48*48)return false;
  if(target instanceof Player p)return (!(b instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen q)||q.participant(p))&&!p.isCreative()&&!p.isSpectator()&&CombatTargeting.canAttack(b,p,CombatTargeting.Context.ACQUIRE);
  // Trial bosses have their own participant gates, not a generic target selector.
  if(b instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen||b instanceof org.slavicmyths.entity.boss.winter.morozko.Morozko||b instanceof org.slavicmyths.entity.boss.winter.karachun.Karachun)return false;
  return !CombatTargeting.sceneProtected(target)&&CombatTargeting.canAttack(b,target,CombatTargeting.Context.RETALIATION);
 }
 private static Threat entry(Encounter e,LivingEntity p,long now){var t=e.players.computeIfAbsent(p.getUUID(),id->new Threat(now));decay(t,now);return t;}
 static void damage(BossThreatLedger<Mob> ENCOUNTERS,LivingDamageEvent.Post event){
  if(!(event.getEntity() instanceof Mob b)||!boss(b)||event.getNewDamage()<=0)return;
  Entity source=event.getSource().getEntity();Player p=source instanceof Player player?player:null;
  long now=b.level().getGameTime();
  if(source instanceof LivingEntity living&&!(living instanceof Player)&&valid(b,living)){
   var encounter=ENCOUNTERS.getOrCreate(b);var threat=entry(encounter,living,now);
   threat.score=BossThreatScoring.livingDamage(threat.score,event.getNewDamage(),event.getSource().is(DamageTypeTags.IS_PROJECTILE));threat.active=now;
  }
  // Owner credit remains separate; it must not replace the creature that actually attacked.
  if(p==null&&source instanceof LivingEntity living){UUID owner=CombatTargeting.affiliation(living);if(owner!=null&&b.level() instanceof ServerLevel w)p=w.getServer().getPlayerList().getPlayer(owner);}
  if(valid(b,p)){var e=ENCOUNTERS.getOrCreate(b);var t=entry(e,p,now);t.score=BossThreatScoring.credit(t.score,event.getNewDamage());t.active=now;}

 }
 static void tick(BossThreatLedger<Mob> ENCOUNTERS,EntityTickEvent.Post event){
  if(!(event.getEntity() instanceof Mob b)||b.level().isClientSide||b instanceof LivingThreatBoss)return;
  if(!boss(b)){ENCOUNTERS.remove(b);return;}
  if(b.tickCount%10!=0||!(b.level() instanceof ServerLevel w))return;
  var current=b.getTarget();boolean keep=valid(b,current);long now=w.getGameTime();
  var e=ENCOUNTERS.get(b);
  if(e==null){if(!keep)return;e=ENCOUNTERS.getOrCreate(b);}
  Threat currentThreat=keep?entry(e,current,now):null;
  if(keep&&e.focus==null){e.focus=current.getUUID();e.switched=e.diverted=now;currentThreat.score=Math.max(12,currentThreat.score);}
  if(current instanceof Player player&&keep&&b.distanceToSqr(current)<=36&&b.hasLineOfSight(current)){
   currentThreat.score=BossThreatScoring.credit(currentThreat.score,player.isBlocking()?5:2);currentThreat.active=now;
  }
  e.players.entrySet().removeIf(row->!(w.getEntity(row.getKey()) instanceof LivingEntity living)||!valid(b,living)||now-row.getValue().active>400);
  if(attacking(b)||keep&&now-e.switched<60)return;
  LivingEntity best=null,alternate=null;double highest=-1,other=-1;
  for(var row:e.players.entrySet()){
   if(!(w.getEntity(row.getKey()) instanceof LivingEntity candidate)||!valid(b,candidate)||!b.hasLineOfSight(candidate))continue;
   var t=row.getValue();decay(t,now);
   if(t.score>highest){highest=t.score;best=candidate;}
   if(candidate!=current&&now-t.active<=120&&(candidate instanceof Player?b.distanceToSqr(candidate)>36:true)&&t.score>other){other=t.score;alternate=candidate;}
  }
  boolean diversion=keep&&now-e.diverted>=240&&alternate!=null&&other>=12;
  if(diversion){best=alternate;e.diverted=now;}
  double baseline=currentThreat==null?0:currentThreat.score;
  if(best!=null&&best!=current&&(diversion||!keep||BossThreatScoring.exceedsPlayerSwitch(highest,baseline))){
   e.focus=best.getUUID();e.switched=now;b.setTarget(best);
  }

 }
 static void changing(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingChangeTargetEvent event){
  if(!boss(b))return;
  var e=ENCOUNTERS.get(b);var current=b.getTarget();if(e==null||e.focus==null||!valid(b,current)||!(b.level() instanceof ServerLevel w))return;
  var proposed=event.getNewAboutToBeSetTarget();
  if(proposed==null)return; // Preserve explicit disengagement.
  if(attacking(b)){event.setNewAboutToBeSetTarget(current);return;}
  var focus=w.getEntity(e.focus);
  if(focus instanceof LivingEntity living&&valid(b,living)&&b.hasLineOfSight(living))event.setNewAboutToBeSetTarget(living);
 }
}
