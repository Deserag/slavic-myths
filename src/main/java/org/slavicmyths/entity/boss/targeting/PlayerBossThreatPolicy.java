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

/** Native player-only threat, including owner credit and target-change interception. */
final class PlayerBossThreatPolicy {
 private PlayerBossThreatPolicy(){}
 private static final net.minecraft.tags.TagKey<EntityType<?>> TYPES=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","boss_threat"));
 private static boolean boss(Mob b){return b.isAlive()&&!b.level().isClientSide&&(b.getType().is(TYPES)||b.getType().is(CombatTargeting.BOSS)||org.slavicmyths.entity.boss.mor.higher.HigherMor.higher(b))&&CombatTargeting.bossMode(b);}
 private static boolean valid(Mob b,Player p){return (!(b instanceof org.slavicmyths.entity.boss.winter.icequeen.IceQueen q)||q.participant(p))&&p!=null&&p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.level()==b.level()&&b.distanceToSqr(p)<=48*48&&CombatTargeting.canAttack(b,p,CombatTargeting.Context.ACQUIRE);}
 private static Threat entry(Encounter e,Player p,long now){var t=e.players.computeIfAbsent(p.getUUID(),id->new Threat(now));decay(t,now);return t;}
 static void damage(BossThreatLedger<Mob> ENCOUNTERS,LivingDamageEvent.Post event){
  if(!(event.getEntity() instanceof Mob b)||!boss(b)||event.getNewDamage()<=0)return;
  Entity source=event.getSource().getEntity();Player p=source instanceof Player player?player:null;
  if(p==null&&source instanceof LivingEntity living){UUID owner=CombatTargeting.affiliation(living);if(owner!=null&&b.level() instanceof net.minecraft.server.level.ServerLevel w)p=w.getServer().getPlayerList().getPlayer(owner);}
  if(!valid(b,p))return;
  long now=b.level().getGameTime();var e=ENCOUNTERS.getOrCreate(b);var t=entry(e,p,now);
  t.score=BossThreatScoring.credit(t.score,event.getNewDamage());t.active=now;
 }
 static void tick(BossThreatLedger<Mob> ENCOUNTERS,EntityTickEvent.Post event){
  if(!(event.getEntity() instanceof Mob b)||b.level().isClientSide||b instanceof LivingThreatBoss)return;
  if(!boss(b)){ENCOUNTERS.remove(b);return;}
  if(b.tickCount%10!=0||!(b.getTarget() instanceof Player current))return;
  long now=b.level().getGameTime();var e=ENCOUNTERS.getOrCreate(b);
  var currentThreat=entry(e,current,now);
  if(e.focus==null){e.focus=current.getUUID();e.switched=e.diverted=now;currentThreat.score=Math.max(12,currentThreat.score);}
  if(valid(b,current)&&b.distanceToSqr(current)<=36&&b.hasLineOfSight(current)){
   currentThreat.score=BossThreatScoring.credit(currentThreat.score,current.isBlocking()?5:2);currentThreat.active=now;
  }
  e.players.entrySet().removeIf(row->{var p=b.level().getPlayerByUUID(row.getKey());return !valid(b,p)||now-row.getValue().active>400;});
  if(attacking(b)||now-e.switched<60)return;
  Player best=null,alternate=null;double highest=-1,other=-1;
  for(var row:e.players.entrySet()){
   var p=b.level().getPlayerByUUID(row.getKey());if(!valid(b,p)||!b.hasLineOfSight(p))continue;
   var t=row.getValue();decay(t,now);
   if(t.score>highest){highest=t.score;best=p;}
   if(p!=current&&now-t.active<=120&&b.distanceToSqr(p)>36&&t.score>other){other=t.score;alternate=p;}
  }
  boolean diversion=now-e.diverted>=240&&alternate!=null&&other>=12;
  if(diversion){best=alternate;e.diverted=now;}
  if(best!=null&&best!=current&&(diversion||!valid(b,current)||BossThreatScoring.exceedsPlayerSwitch(highest,currentThreat.score))){
   e.focus=best.getUUID();e.switched=now;b.setTarget(best);
  }
 }
 static void changing(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingChangeTargetEvent event){
  if(!boss(b))return;
  var e=ENCOUNTERS.get(b);if(e==null||e.focus==null||!(b.getTarget() instanceof Player current)||!valid(b,current))return;
  var proposed=event.getNewAboutToBeSetTarget();
  if(proposed==null||!(proposed instanceof Player))return; // Preserve disengagement and retaliation against mobs.
  if(attacking(b)){event.setNewAboutToBeSetTarget(current);return;}
  var focus=b.level().getPlayerByUUID(e.focus);
  if(valid(b,focus)&&b.hasLineOfSight(focus))event.setNewAboutToBeSetTarget(focus);
 }
}
