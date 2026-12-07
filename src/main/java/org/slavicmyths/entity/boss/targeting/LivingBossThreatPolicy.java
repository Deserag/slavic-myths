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

/** Native living-target threat, including non-player aggressors. */
final class LivingBossThreatPolicy {
 private LivingBossThreatPolicy(){}
 static void damage(BossThreatLedger<Mob> ENCOUNTERS,Mob b,LivingThreatBoss adapter,LivingDamageEvent.Post event){
  if(!b.isAlive()||!(b.level() instanceof ServerLevel)||event.getNewDamage()<=0
      ||!(event.getSource().getEntity() instanceof LivingEntity attacker)||!adapter.canPursue(attacker))return;
  long now=b.level().getGameTime();
  var encounter=ENCOUNTERS.getOrCreate(b);
  var threat=encounter.players.computeIfAbsent(attacker.getUUID(),x->new Threat(now));
  decay(threat,now);
  threat.score=BossThreatScoring.livingDamage(threat.score,event.getNewDamage(),event.getSource().is(DamageTypeTags.IS_PROJECTILE));
  threat.active=now;
  // First actual hit starts combat, including arrows owned by skeletons and other mobs.
  if(!adapter.validThreatTarget(b.getTarget())&&adapter.acceptThreatTarget(attacker)){
   encounter.focus=attacker.getUUID();encounter.switched=encounter.diverted=now;
  }
 }
 static void select(BossThreatLedger<Mob> ENCOUNTERS,Mob b){
  if(!(b instanceof LivingThreatBoss adapter))return;
  if(!(b.level() instanceof ServerLevel w)||!b.isAlive()||attacking(b))return;
  var encounter=ENCOUNTERS.get(b);if(encounter==null)return;
  var current=b.getTarget();boolean keep=adapter.validThreatTarget(current);
  if(keep&&b.tickCount%10!=0)return;
  long now=w.getGameTime();
  encounter.players.entrySet().removeIf(row->now-row.getValue().active>400
      ||!(w.getEntity(row.getKey()) instanceof LivingEntity living)||!adapter.canPursue(living));
  if(encounter.players.isEmpty()){ENCOUNTERS.remove(b);return;}
  if(keep&&now-encounter.switched<60)return;
  var currentThreat=keep?encounter.players.get(current.getUUID()):null;
  if(currentThreat!=null)decay(currentThreat,now);
  double baseline=currentThreat==null?0:currentThreat.score;
  LivingEntity best=null,alternate=null;double highest=-1,other=-1;
  for(var row:encounter.players.entrySet()){
   if(!(w.getEntity(row.getKey()) instanceof LivingEntity candidate)||candidate==current)continue;
   var threat=row.getValue();decay(threat,now);
   if(keep&&!b.hasLineOfSight(candidate))continue;
   if(threat.score>highest){best=candidate;highest=threat.score;}
   if(now-threat.active<=120&&threat.score>=4&&threat.score>other){alternate=candidate;other=threat.score;}
  }
  boolean diversion=keep&&now-encounter.diverted>=240&&alternate!=null;
  if(diversion)best=alternate;
  if(best!=null&&(!keep||diversion||BossThreatScoring.exceedsLivingSwitch(highest,baseline))&&adapter.acceptThreatTarget(best)){
   encounter.focus=best.getUUID();encounter.switched=now;
   if(diversion||!keep)encounter.diverted=now;
  }
 }
}
