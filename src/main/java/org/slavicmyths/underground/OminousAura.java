package org.slavicmyths.underground;

import org.slavicmyths.entity.boss.underground.LargePodzemnik;
import org.slavicmyths.entity.boss.underground.RoomBoss;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.content.runes.Runes;
@EventBusSubscriber(modid="slavicmyths")
public final class OminousAura {
 public static final TagKey<EntityType<?>> IMMUNE=TagKey.create(Registries.ENTITY_TYPE,UndergroundMobs.id("ominous_aura_immune"));
 public static int active(Player p){return org.slavicmyths.content.runes.underground.OminousRuneEffects.active(p);}
 public static boolean ignores(Mob mob,Player p){return org.slavicmyths.content.runes.underground.OminousRuneEffects.ignores(mob, p);}
 @SubscribeEvent public static void target(LivingChangeTargetEvent e){org.slavicmyths.content.runes.underground.OminousRuneEffects.target(e);}
 @SubscribeEvent public static void provoke(LivingDamageEvent.Post e){org.slavicmyths.content.runes.underground.OminousRuneEffects.provoke(e);}
 public static float exhaustion(Player p,float amount){if(amount<=0||p.level().isClientSide||p.isCreative()||p.isSpectator()||!p.isAlive())return amount;return p.level().getEntitiesOfClass(LargePodzemnik.class,p.getBoundingBox().inflate(12),b->b.auraActive()&&b.distanceToSqr(p)<=144).isEmpty()?amount:EncounterRules.exhaustion(amount,true);}
 public static boolean knocked(LivingEntity p){return p.hasEffect(UndergroundMobs.KNOCKDOWN);}
 public static void knock(Player p,LargePodzemnik owner){long now=p.level().getGameTime();var n=p.getPersistentData();if(p.isPassenger()||p.isCreative()||p.isSpectator()||n.getLong("UndergroundControlImmune")>now)return;n.putLong("UndergroundControlImmune",now+52);n.putUUID("UndergroundControlOwner",owner.getUUID());n.putString("UndergroundControlDimension",p.level().dimension().location().toString());p.addEffect(new MobEffectInstance(UndergroundMobs.KNOCKDOWN,20,0,false,false,true));if(p.getForcedPose()==null){p.setForcedPose(Pose.SWIMMING);n.putBoolean("UndergroundForcedPose",true);}}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){Player p=e.getEntity();if(p.level().isClientSide)return;var n=p.getPersistentData();if(knocked(p)){boolean valid=n.hasUUID("UndergroundControlOwner")&&p.level() instanceof ServerLevel w&&w.getEntity(n.getUUID("UndergroundControlOwner")) instanceof LargePodzemnik b&&b.isAlive()&&n.getString("UndergroundControlDimension").equals(w.dimension().location().toString());if(!valid||!p.isAlive()||p.isPassenger())clear(p);else p.setDeltaMovement(p.getDeltaMovement().multiply(.05,1,.05));}else if(n.contains("UndergroundControlOwner"))clear(p);}
 @SubscribeEvent public static void attack(AttackEntityEvent e){if(knocked(e.getEntity()))e.setCanceled(true);}
 @SubscribeEvent public static void mine(PlayerInteractEvent.LeftClickBlock e){if(knocked(e.getEntity()))e.setCanceled(true);}
 @SubscribeEvent public static void item(PlayerInteractEvent.RightClickItem e){if(knocked(e.getEntity()))e.setCanceled(true);}
 @SubscribeEvent public static void directAttack(LivingIncomingDamageEvent e){if(e.getSource().getEntity() instanceof Player p&&e.getSource().getDirectEntity()==p&&knocked(p))e.setCanceled(true);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){clear(e.getEntity());}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){clear(e.getEntity());}
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){clear(e.getEntity());}
 private static void clear(Player p){var n=p.getPersistentData();p.removeEffect(UndergroundMobs.KNOCKDOWN);if(n.getBoolean("UndergroundForcedPose")&&p.getForcedPose()==Pose.SWIMMING)p.setForcedPose(null);n.remove("UndergroundForcedPose");n.remove("UndergroundControlOwner");n.remove("UndergroundControlDimension");}
 private OminousAura(){}
}
