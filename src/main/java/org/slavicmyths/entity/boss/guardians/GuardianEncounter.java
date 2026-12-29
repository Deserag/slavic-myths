package org.slavicmyths.entity.boss.guardians;

import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.guardians.GuardianLedger;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;
import org.slavicmyths.guardians.GuardianRules;
import org.slavicmyths.guardians.GuardianWorld;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.slavicmyths.karachun.NightOwners;
/** Native encounter tick, ledger reconciliation and target refresh. Package-local access avoids widening entity hooks. */
final class GuardianEncounter {
 private GuardianEncounter(){}
 static void tick(GuardianEntity host){if(host.level().isClientSide)return;var w=(ServerLevel)host.level();if(w.dimension()!=Level.OVERWORLD){host.discard();return;}if(host.instance==null){host.standalone(w);}var d=GuardianLedger.get(w);var n=d.row(host.instance);if(n.getString("Stage").equals("CLEARED")&&host.state()!=GuardianCombatRules.CLEANSED){host.clearHazards();host.state(GuardianCombatRules.CLEANSED);host.restoreEncounterHealth();}else if(host.state()==GuardianCombatRules.CLEANSED&&!n.getString("Stage").equals("CLEARED"))d.stage(host.instance,"CLEARED");
  // No navigation or hazard can carry the guardian beyond its own physical room.
  if(!host.arena().contains(host.position())){var back=Vec3.atBottomCenterOf(BlockPos.of(host.layout.getLong("SpawnAnchor")));if(w.hasChunkAt(BlockPos.containing(back))){host.setPos(back);host.getNavigation().stop();}}
  host.incrementEncounterAge();if(host.tickCount%20==0){n.putUUID("Boss",host.getUUID());n.putLong("LastPosition",host.blockPosition().asLong());n.putFloat("Health",host.getHealth());org.slavicmyths.combat.CreatureHealthBalance.mark(n);d.setDirty();GuardianWorld.install(w,host.instance,n);var ts=host.targets();boolean any=ts.stream().anyMatch(t->t instanceof ServerPlayer);host.absent=any?0:host.absent+20;for(var old:new ArrayList<>(host.bar.getPlayers()))if(!host.candidate(old)||host.state()>=GuardianCombatRules.PURIFY||host.state()==GuardianCombatRules.IDLE)host.bar.removePlayer(old);if(host.state()>GuardianCombatRules.IDLE&&host.state()<GuardianCombatRules.PURIFY)for(var t:ts)if(t instanceof ServerPlayer p){host.bar.addPlayer(p);d.participate(host.instance,p.getUUID());}
   if(host.state()==GuardianCombatRules.IDLE&&any&&!n.getString("Stage").equals("SEALED")){host.state(GuardianCombatRules.AWAKEN);host.sound(host.water?"spring_keeper_emerge":"fire_guardian_awaken");}
   if(host.absent>=GuardianCombatRules.ABSENT_RESET&&host.fighting()&&!org.slavicmyths.entity.boss.shared.RegionalBossRecovery.hasAttempt(host)){host.clearHazards();host.state(GuardianCombatRules.IDLE);d.stage(host.instance,"READY");host.bar.removeAllPlayers();host.setTarget(null);}
   if(host.fighting()){var choices=ts.stream().filter(host::hasLineOfSight).sorted(Comparator.comparingDouble(host::distanceToSqr)).toList();var selected=choices.isEmpty()?null:choices.getFirst();if(choices.size()>1&&w.getGameTime()%120==0)selected=choices.get(1);host.setTarget(selected);}
  }
  host.bar.setProgress(Math.clamp(host.getHealth()/host.getMaxHealth(),0,1));if(host.getTarget()!=null&&!host.candidate(host.getTarget())){host.setTarget(null);host.getNavigation().stop();}
  if(host.state()==GuardianCombatRules.AWAKEN&&host.age()>=GuardianCombatRules.AWAKEN_TICKS){host.state(GuardianCombatRules.COMBAT);d.stage(host.instance,"ACTIVE");}
  if(host.state()==GuardianCombatRules.PURIFY){host.bar.removeAllPlayers();host.advancePurificationScene();return;}
  if(host.state()==GuardianCombatRules.CLEANSED){host.setTarget(null);host.bar.removeAllPlayers();if(host.tickCount%240==0)host.sound(host.water?"spring_keeper_idle":"fire_guardian_idle");return;}
  if(host.fighting()){if(host.tickCount%160==0)host.sound(host.water?"spring_keeper_idle":"fire_guardian_idle");host.combat();}
 }
}
