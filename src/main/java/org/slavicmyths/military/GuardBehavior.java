package org.slavicmyths.military;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.*;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.village.VillageRoles;
/** A bounded CORE behavior alongside native schedule/POI/sleep/raid packages. */
public final class GuardBehavior extends Behavior<Villager> {
 private final GuardPatrol patrol=new GuardPatrol();private final GuardCombat combat=new GuardCombat();
 public GuardBehavior(){super(Map.of(),Integer.MAX_VALUE);}
 public static Item weapon(int kind){return switch(kind){case 0->ModItems.SPEAR.get();case 1->Items.IRON_SWORD;case 2->ModItems.BATTLE_AXE.get();case 3->Items.BOW;default->ModItems.RESTORED_SPEAR.get();};}
 public static int archetype(UUID id){int roll=Math.floorMod(id.hashCode(),100);int total=0;for(int i=0;i<Military.ARCHETYPE_WEIGHTS.length;i++){total+=Military.ARCHETYPE_WEIGHTS[i];if(roll<total)return i;}return 4;}
 public static boolean shield(int kind){return kind>=0&&kind<3;}
 public static boolean hostile(Villager guard,LivingEntity e){if(!org.slavicmyths.combat.CombatTargeting.canAttack(guard,e)||e==guard||!e.isAlive()||e instanceof Villager||e instanceof net.minecraft.world.entity.animal.IronGolem||e instanceof WanderingTrader||e instanceof net.minecraft.world.entity.TamableAnimal||e instanceof net.minecraft.world.entity.monster.Creeper)return false;
  if(e instanceof Player p)return !p.isCreative()&&!p.isSpectator()&&(guard.getLastHurtByMob()==p||guard.getPlayerReputation(p)<=-100||guard.getPersistentData().getLong("GuardAggressorUntil")>guard.level().getGameTime()&&guard.getPersistentData().hasUUID("GuardAggressor")&&guard.getPersistentData().getUUID("GuardAggressor").equals(p.getUUID()));return org.slavicmyths.combat.CombatTargeting.isThreatToSettlement(guard,e)||guard.getPersistentData().getLong("GuardAggressorUntil")>guard.level().getGameTime()&&guard.getPersistentData().hasUUID("GuardAggressor")&&guard.getPersistentData().getUUID("GuardAggressor").equals(e.getUUID());}
 protected boolean checkExtraStartConditions(ServerLevel l,Villager v){return Military.guard(v);}
 protected boolean canStillUse(ServerLevel l,Villager v,long t){return Military.guard(v);}
 protected void start(ServerLevel l,Villager v,long t){v.getPersistentData().remove("GuardAllowDemotion");if(v.getData(Military.ARCHETYPE)<0)v.setData(Military.ARCHETYPE,archetype(v.getUUID()));var hp=v.getAttribute(Attributes.MAX_HEALTH);var id=VillageRoles.id("guard_health");if(hp!=null&&!hp.hasModifier(id)){hp.addPermanentModifier(new AttributeModifier(id,10,AttributeModifier.Operation.ADD_VALUE));v.setHealth(Math.min(v.getMaxHealth(),v.getHealth()+10));}var armor=v.getAttribute(Attributes.ARMOR);if(armor!=null&&!armor.hasModifier(VillageRoles.id("guard_armor")))armor.addPermanentModifier(new AttributeModifier(VillageRoles.id("guard_armor"),4,AttributeModifier.Operation.ADD_VALUE));}
 protected void tick(ServerLevel l,Villager v,long now){
  if(!patrol.refresh(l,v,now))return;
  combat.tick(l,v,now,patrol);
 }
 public static void cleanup(Villager v){for(var a:List.of(Attributes.MAX_HEALTH,Attributes.ARMOR)){var inst=v.getAttribute(a);if(inst!=null){inst.removeModifier(VillageRoles.id("guard_health"));inst.removeModifier(VillageRoles.id("guard_armor"));}}v.setHealth(Math.min(v.getHealth(),v.getMaxHealth()));v.getPersistentData().remove("GuardBlockUntil");v.getPersistentData().remove("GuardTarget");}
 protected void stop(ServerLevel l,Villager v,long now){if(!Military.guard(v))cleanup(v);patrol.clearWalk(v);combat.reset();}
}
