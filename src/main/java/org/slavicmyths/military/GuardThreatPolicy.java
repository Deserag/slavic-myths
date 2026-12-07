package org.slavicmyths.military;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;

/** Single owner of guard hostile admission and the saved aggressor marker. */
final class GuardThreatPolicy {
 private GuardThreatPolicy(){}
 private static boolean aggressor(Villager guard,UUID id){
  return guard.getPersistentData().getLong("GuardAggressorUntil")>guard.level().getGameTime()
      &&guard.getPersistentData().hasUUID("GuardAggressor")
      &&guard.getPersistentData().getUUID("GuardAggressor").equals(id);
 }
 static boolean hostile(Villager guard,LivingEntity e){if(!org.slavicmyths.combat.CombatTargeting.canAttack(guard,e)||e==guard||!e.isAlive()||e instanceof Villager||e instanceof net.minecraft.world.entity.animal.IronGolem||e instanceof WanderingTrader||e instanceof net.minecraft.world.entity.TamableAnimal||e instanceof net.minecraft.world.entity.monster.Creeper)return false;
  if(e instanceof Player p)return !p.isCreative()&&!p.isSpectator()&&(guard.getLastHurtByMob()==p||guard.getPlayerReputation(p)<=-100||aggressor(guard,p.getUUID()));return org.slavicmyths.combat.CombatTargeting.isThreatToSettlement(guard,e)||aggressor(guard,e.getUUID());}

 static void alert(ServerLevel l,LivingEntity victim,LivingEntity attacker){
  for(Villager guard:l.getEntitiesOfClass(Villager.class,victim.getBoundingBox().inflate(48),Military::guard)){
   if(!(attacker instanceof Player p)||(!p.isCreative()&&!p.isSpectator())){
    guard.getPersistentData().putUUID("GuardAggressor",attacker.getUUID());guard.getPersistentData().putLong("GuardAggressorUntil",l.getGameTime()+1200);
   }
   guard.setLastHurtByMob(attacker);
  }
 }
}
