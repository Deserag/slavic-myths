package org.slavicmyths.entity.boss.guardians;

import org.slavicmyths.guardians.GuardianContent;
import org.slavicmyths.guardians.GuardianLedger;
import org.slavicmyths.entity.boss.guardians.rules.GuardianCombatRules;
import org.slavicmyths.guardians.GuardianWorld;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
/** Per-instance spring attack and hazard executor; native entity retains tracked data. */
final class SpringKeeperCombat {
 private final SpringKeeper host;
 SpringKeeperCombat(SpringKeeper host){this.host=host;}
 private long whipReady,whirlReady,prisonReady,floodReady,healReady;
 private Vec3 whirl=Vec3.ZERO;private UUID prisonTarget,lastPrison;private WaterPrison prison;private final List<UUID> echoes=new ArrayList<>();
 private CompoundTag record(){return GuardianLedger.get((ServerLevel)host.level()).row(host.instance);}
 void tick(){var w=(ServerLevel)host.level();var d=GuardianLedger.get(w);var n=record();long now=w.getGameTime();valves(n,now);
  if(host.desperation()&&!n.getBoolean("EchoesCalled")){n.putBoolean("EchoesCalled",true);d.setDirty();for(int sign:new int[]{-1,1}){var echo=GuardianContent.ECHO.get().create(w);if(echo==null)continue;echo.configure(host);echo.setPos(host.position().add(sign*3,0,0));if(host.arena().contains(echo.position())&&w.noCollision(echo,echo.getBoundingBox())&&w.addFreshEntity(echo))echoes.add(echo.getUUID());}}
  int s=host.state(),a=host.age();if(s==GuardianCombatRules.MELEE){host.meleeTick();return;}if(s==GuardianCombatRules.INTERRUPTED){if(a>=GuardianCombatRules.EXHAUST)host.state(GuardianCombatRules.COMBAT);return;}
  if(s==GuardianCombatRules.SEEK){var center=Vec3.atBottomCenterOf(net.minecraft.core.BlockPos.of(host.layout.getLong("SpawnAnchor")));host.getNavigation().moveTo(center.x,center.y,center.z,1);if(host.distanceToSqr(center)<4){host.state(GuardianCombatRules.HEAL);host.sound("spring_heal_begin");}else if(a>GuardianCombatRules.SEEK_LIMIT){healReady=now+GuardianCombatRules.HEAL_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.HEAL){if(a%4==0)for(int role=0;role<2;role++){var from=Vec3.atCenterOf(GuardianWorld.valveAt(host.layout,role));for(int i=0;i<6;i++){var p=from.lerp(host.position().add(0,1.5,0),i/6.);host.particle(ParticleTypes.GLOW,p,(host.valves()&(1<<role))==0?2:1);}}if(a>=GuardianCombatRules.HEAL_WARNING&&a%GuardianCombatRules.HEAL_TICK==0&&GuardianCombatRules.healAllowed(host.valves(),now,n.getLong("ValveBlockedUntil"))&&w.getBlockState(GuardianWorld.healingSource(n)).is(org.slavicmyths.sanctuary.SanctuaryContent.block("pure_spring_heart"))&&host.distanceToSqr(Vec3.atBottomCenterOf(net.minecraft.core.BlockPos.of(host.layout.getLong("SpawnAnchor"))))<=4)host.heal(GuardianCombatRules.HEAL_AMOUNT);if(a>=GuardianCombatRules.HEAL_WARNING+GuardianCombatRules.HEAL_ACTIVE){healReady=now+GuardianCombatRules.HEAL_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.COMBAT){if(host.getTarget()==null)return;switch(org.slavicmyths.entity.boss.guardians.ai.GuardianAttackSelection.spring(()->!n.getBoolean("Standalone")&&host.getHealth()<host.getMaxHealth()*.8&&now>=healReady&&GuardianCombatRules.healAllowed(host.valves(),now,n.getLong("ValveBlockedUntil")),()->now>=whirlReady,()->now>=prisonReady&&!host.getTarget().getUUID().equals(lastPrison)&&host.getTarget() instanceof ServerPlayer&&safePrison(host.getTarget()),()->now>=floodReady,()->now>=whipReady&&host.distanceToSqr(host.getTarget())<=36)){
   case SEEK->{host.state(GuardianCombatRules.SEEK);host.getTarget().sendSystemMessage(GuardianContent.text("healing_hint"));}
   case WHIRL->{whirl=host.getTarget().position();host.syncWhirl(whirl);host.state(GuardianCombatRules.WHIRL);host.sound("spring_whirlpool_warning");}
   case PRISON->{prisonTarget=host.getTarget().getUUID();host.state(GuardianCombatRules.PRISON);host.sound("spring_prison_form");}
   case FLOOD->{host.state(GuardianCombatRules.FLOOD);host.sound("spring_flood_rise");}
   case WHIP->{host.state(GuardianCombatRules.WHIP);host.sound("spring_whip_windup");}
   case MELEE->host.melee();
  }return;}
  if(s==GuardianCombatRules.WHIP){if(host.getTarget()==null){whipReady=now+GuardianCombatRules.WHIP_COOLDOWN;host.state(GuardianCombatRules.COMBAT);return;}if(a==GuardianCombatRules.WHIP_WINDUP||a==GuardianCombatRules.WHIP_WINDUP+GuardianCombatRules.WHIP_GAP){boolean second=a>GuardianCombatRules.WHIP_WINDUP;host.sound("spring_whip_impact");for(var t:host.targets())if(arc(t,second)){if(host.hit(t,GuardianCombatRules.WHIP_DAMAGE)&&org.slavicmyths.combat.CombatTargeting.canControl(host,t))t.knockback(.12,host.getX()-t.getX(),host.getZ()-t.getZ());}}if(a>=GuardianCombatRules.WHIP_WINDUP+GuardianCombatRules.WHIP_GAP+12){whipReady=now+(host.desperation()?110:GuardianCombatRules.WHIP_COOLDOWN);host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.WHIRL){if(a%4==0)host.ring(whirl,GuardianCombatRules.WHIRL_RADIUS,a<=GuardianCombatRules.WHIRL_WARNING?ParticleTypes.GLOW:ParticleTypes.BUBBLE);if(a==GuardianCombatRules.WHIRL_WARNING)host.sound("spring_whirlpool_loop");if(a>GuardianCombatRules.WHIRL_WARNING)for(var t:host.targets())if(t.position().distanceToSqr(whirl)<=6.25&&host.hasLineOfSight(t)){if(org.slavicmyths.combat.CombatTargeting.canControl(host,t)){var pull=whirl.subtract(t.position()).multiply(1,0,1).normalize().scale(GuardianCombatRules.WHIRL_PULL);t.setDeltaMovement(t.getDeltaMovement().add(pull));t.hurtMarked=true;}if((a-GuardianCombatRules.WHIRL_WARNING)%20==0)host.hit(t,GuardianCombatRules.WHIRL_DAMAGE);}if(a>=GuardianCombatRules.WHIRL_WARNING+GuardianCombatRules.WHIRL_ACTIVE){whirlReady=now+GuardianCombatRules.WHIRL_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.PRISON){var t=prisonTarget==null?null:w.getEntity(prisonTarget);if(t instanceof LivingEntity l&&host.candidate(l)&&a<GuardianCombatRules.PRISON_WARNING&&a%4==0)host.ring(l.position(),1,ParticleTypes.GLOW);if(a==GuardianCombatRules.PRISON_WARNING&&t instanceof ServerPlayer p&&host.candidate(p)&&safePrison(p)){prison=new WaterPrison(GuardianContent.PRISON.get(),w);prison.configure(host,p);w.addFreshEntity(prison);lastPrison=p.getUUID();}if(a>=GuardianCombatRules.PRISON_WARNING+10){prisonReady=now+GuardianCombatRules.PRISON_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
  if(s==GuardianCombatRules.FLOOD){if(a%4==0){var regions=host.floodRegions();for(int region=0;region<regions.length;region++){var b=regions[region];int local=a-GuardianCombatRules.floodDelay(region);double height=local<GuardianCombatRules.FLOOD_WARNING?.05:Math.min(.8,(local-GuardianCombatRules.FLOOD_WARNING)/25.);height=Math.min(height,Math.max(.05,(GuardianCombatRules.FLOOD_WARNING+GuardianCombatRules.FLOOD_ACTIVE-a)/30.));for(double x=b.minX+.5;x<b.maxX;x+=2)for(double z=b.minZ+.5;z<b.maxZ;z+=2)host.particle(local<GuardianCombatRules.FLOOD_WARNING?ParticleTypes.GLOW:ParticleTypes.SPLASH,new Vec3(x,b.minY+height,z),1);}}if(a>GuardianCombatRules.FLOOD_WARNING)for(var t:host.targets())if(host.floodDanger(t.getX(),t.getZ())&&floodRegion(t.position())>=0&&a>=GuardianCombatRules.FLOOD_WARNING+GuardianCombatRules.floodDelay(floodRegion(t.position()))){t.setDeltaMovement(t.getDeltaMovement().multiply(GuardianCombatRules.FLOOD_DRAG,1,GuardianCombatRules.FLOOD_DRAG));t.hurtMarked=true;}if(a>=GuardianCombatRules.FLOOD_WARNING+GuardianCombatRules.FLOOD_ACTIVE){floodReady=now+GuardianCombatRules.FLOOD_COOLDOWN;host.state(GuardianCombatRules.COMBAT);}return;}
 }
 private int floodRegion(Vec3 p){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.floodRegion(host.floodRegions(),p);}
 private boolean arc(LivingEntity t,boolean second){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.whipArc(host,t,second);}
 private boolean safePrison(LivingEntity t){return org.slavicmyths.entity.boss.guardians.geometry.GuardianArenaGeometry.safePrison(host,t);}
 private void valves(CompoundTag n,long now){var w=(ServerLevel)host.level();var d=GuardianLedger.get(w);if(n.getInt("Valves")==3&&now>=n.getLong("ValveBlockedUntil")){n.putInt("Valves",0);d.setDirty();GuardianWorld.install(w,host.instance,n);}
  for(int role=0;role<2;role++){String key="PendingValve"+role;var action=n.getCompound(key);if(!action.hasUUID("Player")||now<action.getLong("At"))continue;n.remove(key);var p=w.getServer().getPlayerList().getPlayer(action.getUUID("Player"));var at=GuardianWorld.valveAt(n,role);if(p==null||p.level()!=w||!p.isAlive()||p.isSpectator()||p.distanceToSqr(Vec3.atCenterOf(at))>25||!w.mayInteract(p,at)||p.server.isUnderSpawnProtection(w,at,p))continue;int mask=n.getInt("Valves")|(1<<role);n.putInt("Valves",mask);d.setDirty();host.credit(p);GuardianContent.sound(w,at,"spring_valve_switch");if(mask==3){n.putLong("ValveBlockedUntil",now+GuardianCombatRules.HEAL_BLOCK);healReady=now+GuardianCombatRules.HEAL_BLOCK;host.state(GuardianCombatRules.INTERRUPTED);host.sound("spring_heal_interrupt");}GuardianWorld.install(w,host.instance,n);}
  host.syncValves(n.getInt("Valves"));
 }
 void prisonHit(ServerPlayer p){if(prison!=null&&prison.isAlive()&&p.getUUID().equals(prison.target))prison.action(p);}
 void clearHazards(){if(prison!=null){prison.discard();prison=null;}if(host.level() instanceof ServerLevel w){for(UUID id:echoes){var e=w.getEntity(id);if(e!=null)e.discard();}echoes.clear();if(host.instance!=null){var n=GuardianLedger.get(w).row(host.instance);n.remove("PendingValve0");n.remove("PendingValve1");n.putInt("Valves",host.state()==GuardianCombatRules.CLEANSED?3:0);n.remove("ValveBlockedUntil");}}}
}
