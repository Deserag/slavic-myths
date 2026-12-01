package org.slavicmyths.brewing;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.combat.CombatTargeting;

@EventBusSubscriber(modid="slavicmyths")
public final class DrinkPowers {
 private static final String PREFIX="SlavicBrew_";
 private static long now(ServerPlayer p){return p.serverLevel().getServer().overworld().getGameTime();}
 private static CompoundTag state(ServerPlayer p){var n=p.getPersistentData();if(!n.contains(Player.PERSISTED_NBT_TAG,10))n.put(Player.PERSISTED_NBT_TAG,new CompoundTag());return n.getCompound(Player.PERSISTED_NBT_TAG);}
 private static int seconds(int base,String q){return BrewRules.duration(base,q);}
 public static String description(String id,String q){return switch(id){
  case "rescue"->"Спасение от смерти: "+seconds(180,q)+" сек.; восстанавливает 25% HP. КД 15 мин.";
  case "blood"->"Вампиризм 15%, до 3 HP за удар: "+seconds(90,q)+" сек.";
  case "ghost"->"Невидимость исчезает при первом успешном ударе.";
  case "mor"->"Следующие "+(q.equals("young")?3:5)+" попаданий: яд "+(q.equals("young")?"I":"II")+" на 5 сек. (до "+seconds(120,q)+" сек.).";
  case "berserk"->"После усиления — слабость I на 15 сек.";
  case "cleanse"->"Снимает отравление.";
  case "warm"->"Снимает замерзание.";
  case "weakness"->"Снимает слабость.";
  case "slowness"->"Снимает замедление.";
  default->"";
 };}
 public static void apply(ServerPlayer p,String id,String q){var n=state(p);long t=now(p);
  switch(id){
   case "rescue"->{if(n.getLong(PREFIX+"RescueReady")<=t&&n.getLong(PREFIX+"Rescue")<=t)n.putLong(PREFIX+"Rescue",t+20L*seconds(180,q));}
   case "blood"->n.putLong(PREFIX+"Blood",t+20L*seconds(90,q));
   case "ghost"->n.putLong(PREFIX+"Ghost",t+20L*seconds(60,q));
   case "mor"->{n.putLong(PREFIX+"Mor",t+20L*seconds(120,q));n.putInt(PREFIX+"Hits",q.equals("young")?3:5);n.putInt(PREFIX+"Amp",q.equals("young")?0:1);}
   case "berserk"->n.putLong(PREFIX+"Berserk",t+20L*seconds(60,q));
   case "cleanse"->p.removeEffect(MobEffects.POISON);
   case "warm"->p.setTicksFrozen(0);
   case "weakness"->p.removeEffect(MobEffects.WEAKNESS);
   case "slowness"->p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void rescue(LivingDeathEvent e){
  if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
  var n=state(p);long t=now(p);if(n.getLong(PREFIX+"Rescue")<=t||n.getLong(PREFIX+"RescueReady")>t)return;
  n.remove(PREFIX+"Rescue");n.putLong(PREFIX+"RescueReady",t+18000);
  e.setCanceled(true);p.setHealth(Math.max(1,p.getMaxHealth()*.25F));p.invulnerableTime=Math.max(p.invulnerableTime,40);
 }
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){
  if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||p.isSpectator()||!CombatTargeting.canAttack(p,e.getEntity())||CombatTargeting.sceneProtected(e.getEntity()))return;
  var n=state(p);long t=now(p);
  if(n.getLong(PREFIX+"Ghost")>t){n.remove(PREFIX+"Ghost");p.removeEffect(MobEffects.INVISIBILITY);}
  if(n.getLong(PREFIX+"Blood")>t)p.heal(Math.min(3F,e.getNewDamage()*.15F));
  if(n.getLong(PREFIX+"Mor")>t&&n.getInt(PREFIX+"Hits")>0&&e.getEntity().isAlive()
   &&e.getEntity().addEffect(new MobEffectInstance(MobEffects.POISON,100,n.getInt(PREFIX+"Amp")),p))n.putInt(PREFIX+"Hits",n.getInt(PREFIX+"Hits")-1);
 }
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0||!p.isAlive())return;
  var n=state(p);long end=n.getLong(PREFIX+"Berserk");if(end>0&&end<=now(p)){n.remove(PREFIX+"Berserk");p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,300,0));}
 }
 private DrinkPowers(){}
}
