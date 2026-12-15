package org.slavicmyths.content.weapons.academy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slavicmyths.combat.CombatTargeting;
import org.slavicmyths.entity.boss.end.academy.AcademyMorFaction;
import org.slavicmyths.registry.ModEffects;
import org.slavicmyths.rpg.classes.ClassState;
import org.slavicmyths.rpg.classes.ClassCatalog;

@EventBusSubscriber(modid="slavicmyths")
public final class AcademyMor {
 public static int tier(ServerPlayer p){
  var d=ClassState.data(p);var n=ClassCatalog.current(d);if(n==null)return 0;
  boolean path=ClassState.branch(p,"chernyi_vityaz")||ClassState.branch(p,"oskvernennyi_strazh")||ClassState.branch(p,"chernostrel")||ClassState.branch(p,"morovoi_lovchii")||ClassState.branch(p,"mage_hexer")||ClassState.branch(p,"mage_necromancer");
  return path?Math.clamp(n.stage()-2,0,3):0;
 }
 public static boolean infect(ServerPlayer p,LivingEntity t){
  if(t.level().isClientSide||!CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)||AcademyMorFaction.member(t))return false;
  long now=t.level().getGameTime();var d=t.getPersistentData();if(d.getLong("AcademyMorNext")>now)return false;
  int tier=tier(p);var old=t.getEffect(ModEffects.VOID_BLIGHT);if(old!=null&&old.isInfiniteDuration())return false;int amp=old==null?0:Math.min(4,old.getAmplifier()+1);
  if(tier>0&&p.getRandom().nextFloat()<tier*.10F)amp=Math.min(4,amp+1);
  int duration=400+(int)Math.round(200*tier/3.0);if(old!=null)duration=Math.max(duration,old.getDuration());
  if(!t.addEffect(new MobEffectInstance(ModEffects.VOID_BLIGHT,duration,amp),p))return false;
  t.removeEffect(ModEffects.MOROVA_PLAGUE);d.putLong("AcademyMorNext",now+20);d.putInt("AcademyMorTier",Math.max(tier,old==null?0:d.getInt("AcademyMorTier")));d.putUUID("AcademyMorOwner",p.getUUID());return true;
 }
 public static boolean infectRune(ServerPlayer p,LivingEntity t){
  if(t.level().isClientSide||!CombatTargeting.canAttack(p,t,CombatTargeting.Context.AREA)||AcademyMorFaction.member(t))return false;
  var old=t.getEffect(ModEffects.VOID_BLIGHT);
  if(old!=null&&old.isInfiniteDuration())return false;
  int duration=old==null?120:Math.max(120,old.getDuration());
  int amplifier=old==null?0:old.getAmplifier();
  if(!t.addEffect(new MobEffectInstance(ModEffects.VOID_BLIGHT,duration,amplifier),p)&&old==null)return false;
  t.removeEffect(ModEffects.MOROVA_PLAGUE);var d=t.getPersistentData();d.putUUID("AcademyMorOwner",p.getUUID());d.putLong("EndRuneMorBoostUntil",t.level().getGameTime()+120);return true;
 }
 public static float pulseMultiplier(LivingEntity target){var d=target.getPersistentData();return 1F+Math.clamp(d.getInt("AcademyMorTier"),0,3)/6F+(d.getLong("EndRuneMorBoostUntil")>target.level().getGameTime()?.5F:0F);}
 public static float damageMultiplier(ServerPlayer p,LivingEntity target){return target.hasEffect(ModEffects.VOID_BLIGHT)?1F+tier(p)*.05F:1F;}
 public static void clear(LivingEntity t){var d=t.getPersistentData();d.remove("AcademyMorTier");d.remove("AcademyMorOwner");d.remove("AcademyMorNext");d.remove("EndRuneMorBoostUntil");}
 @SubscribeEvent public static void death(LivingDeathEvent e){
  var t=e.getEntity();if(!t.hasEffect(ModEffects.VOID_BLIGHT)||!(t.level() instanceof net.minecraft.server.level.ServerLevel w))return;
  var d=t.getPersistentData();if(!d.hasUUID("AcademyMorOwner"))return;var p=w.getServer().getPlayerList().getPlayer(d.getUUID("AcademyMorOwner"));
  if(p==null||p.level()!=w||!p.isAlive()||tier(p)<3)return;
  for(var enemy:w.getEntitiesOfClass(LivingEntity.class,t.getBoundingBox().inflate(5),v->v.isAlive()&&CombatTargeting.isHostileTo(p,v)&&v.distanceToSqr(t)<=25).stream().limit(8).toList())infect(p,enemy);
 }
 private AcademyMor(){}
}
