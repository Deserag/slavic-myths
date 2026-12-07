package org.slavicmyths.entity.boss.badlands.effect;
import org.slavicmyths.badlands.BasiliskAntidote;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import org.slavicmyths.registry.ModEffects;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.*;
import static org.slavicmyths.entity.boss.badlands.rules.BasiliskRules.*;

public final class BasiliskStone {
 private static final String KEY="SlavicBasiliskStone";
 private static final ResourceLocation MOVE=ResourceLocation.fromNamespaceAndPath("slavicmyths","basilisk_stone_move"),ATTACK=ResourceLocation.fromNamespaceAndPath("slavicmyths","basilisk_stone_attack");
 private static long now(ServerPlayer p){return p.level().getGameTime();}
 private static Stone read(ServerPlayer p){var n=p.getPersistentData().getCompound(KEY);return n.isEmpty()?Stone.empty():new Stone(n.getDouble("Amount"),n.getLong("Exposure"),n.getLong("Frozen"),n.getLong("Immune"));}
 private static void write(ServerPlayer p,Stone s){var n=p.getPersistentData().getCompound(KEY);n.putDouble("Amount",s.amount());n.putLong("Exposure",s.lastExposure());n.putLong("Frozen",s.frozenUntil());n.putLong("Immune",s.immuneUntil());p.getPersistentData().put(KEY,n);}
 public static double amount(ServerPlayer p){return read(p).amount();}
 public static boolean canReceiveGaze(ServerPlayer p,Vec3 o,boolean ultimate){boolean facing=p.getLookAngle().dot(o.subtract(p.getEyePosition()).normalize())>.5;boolean mirror=p.isBlocking()&&"slavicmyths:basilisk_mirror_shield".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(p.getUseItem().getItem()).toString());return (ultimate||facing)&&!(mirror&&facing);}
 public static void expose(ServerPlayer p,double gain){if(p.isCreative()||p.isSpectator()||!p.isAlive())return;Stone before=read(p),after=before.expose(gain,now(p));write(p,after);if(!before.frozen(now(p))&&after.frozen(now(p))){var n=p.getPersistentData().getCompound(KEY);n.remove("Rescuer");n.remove("RescueEnd");n.remove("RescueLast");n.putDouble("X",p.getX());n.putDouble("Z",p.getZ());p.getPersistentData().put(KEY,n);}}
 public static void antidote(ServerPlayer p){write(p,read(p).antidote(now(p)));}
 public static boolean frozen(ServerPlayer p){return read(p).frozen(now(p));}
 private static void visual(ServerPlayer p,double amount){
  int stage=amount>=100?3:amount>=75?2:amount>=50?1:amount>=25?0:-1;
  var old=p.getEffect(ModEffects.BASILISK_STONE);
  if(stage<0){if(old!=null)p.removeEffect(ModEffects.BASILISK_STONE);return;}
  if(old!=null&&old.getAmplifier()!=stage){p.removeEffect(ModEffects.BASILISK_STONE);old=null;}
  if(old==null||old.getDuration()<15)p.addEffect(new MobEffectInstance(ModEffects.BASILISK_STONE,40,stage,true,false,false));
 }
 private static void modifier(AttributeInstance instance,ResourceLocation id,double factor){if(instance==null)return;var m=instance.getModifier(id);if(m!=null&&Math.abs(m.amount()-(factor-1))<.0001)return;instance.removeModifier(id);if(factor!=1)instance.addTransientModifier(new AttributeModifier(id,factor-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}
 public static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p))return;
  if(!p.getPersistentData().contains(KEY)){visual(p,0);modifier(p.getAttribute(Attributes.MOVEMENT_SPEED),MOVE,1);modifier(p.getAttribute(Attributes.ATTACK_SPEED),ATTACK,1);return;}
  Stone s=read(p).advance(now(p));if(!p.isAlive()||p.isCreative()||p.isSpectator())s=Stone.empty();
  var n=p.getPersistentData().getCompound(KEY);
  if(n.hasUUID("Rescuer")&&s.frozen(now(p))){
   ServerPlayer r=p.getServer().getPlayerList().getPlayer(n.getUUID("Rescuer"));
   if(now(p)-n.getLong("RescueLast")>10||r==null||!r.isAlive()||r.level()!=p.level()||r.distanceToSqr(p)>9||frozen(r)||!r.hasLineOfSight(p)||r.getLookAngle().dot(p.getEyePosition().subtract(r.getEyePosition()).normalize())<.65){n.remove("Rescuer");p.getPersistentData().put(KEY,n);}
   else if(now(p)>=n.getLong("RescueEnd")){s=s.release(now(p));n.remove("Rescuer");p.getPersistentData().put(KEY,n);}
  }
  if(!s.frozen(now(p))&&n.hasUUID("Rescuer")){n.remove("Rescuer");n.remove("RescueEnd");n.remove("RescueLast");p.getPersistentData().put(KEY,n);}
  write(p,s);visual(p,s.amount());modifier(p.getAttribute(Attributes.MOVEMENT_SPEED),MOVE,speedFactor(s.amount()));modifier(p.getAttribute(Attributes.ATTACK_SPEED),ATTACK,attackFactor(s.amount()));
  if(s.frozen(now(p))){p.stopUsingItem();p.setDeltaMovement(0,p.getDeltaMovement().y,0);if(n.contains("X")&&Math.hypot(p.getX()-n.getDouble("X"),p.getZ()-n.getDouble("Z"))>.1)p.teleportTo(n.getDouble("X"),p.getY(),n.getDouble("Z"));}
  if(s.amount()>0&&p.tickCount%10==0)p.displayClientMessage(Component.translatableWithFallback("hud.slavicmyths.basilisk_stone","Окаменение: %s%%",(int)Math.ceil(s.amount())),true);
  if(s.amount()==0&&!s.immune(now(p)))p.getPersistentData().remove(KEY);
 }
 public static void jump(LivingEvent.LivingJumpEvent e){if(e.getEntity() instanceof ServerPlayer p&&!canJump(amount(p)))p.setDeltaMovement(p.getDeltaMovement().multiply(1,0,1));}
 public static void attack(AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p&&frozen(p))e.setCanceled(true);}
 public static void item(PlayerInteractEvent.RightClickItem e){if(e.getEntity() instanceof ServerPlayer p&&frozen(p)&&!(e.getItemStack().getItem() instanceof BasiliskAntidote))e.setCanceled(true);}
 public static void block(PlayerInteractEvent.RightClickBlock e){if(e.getEntity() instanceof ServerPlayer p&&frozen(p))e.setCanceled(true);}
 public static void leftBlock(PlayerInteractEvent.LeftClickBlock e){if(e.getEntity() instanceof ServerPlayer p&&frozen(p))e.setCanceled(true);}
 public static void rescue(PlayerInteractEvent.EntityInteract e){if(!(e.getEntity() instanceof ServerPlayer r))return;if(frozen(r)){e.setCanceled(true);return;}if(e.getTarget() instanceof ServerPlayer p&&frozen(p)){requestRescue(r,p);e.setCanceled(true);}}
 public static void requestRescue(ServerPlayer r,ServerPlayer p){
  if(r==p||!r.isAlive()||r.isSpectator()||r.level()!=p.level()||!p.isAlive()||!frozen(p)||frozen(r)||r.distanceToSqr(p)>9||!r.hasLineOfSight(p)||r.getLookAngle().dot(p.getEyePosition().subtract(r.getEyePosition()).normalize())<.65)return;
  var n=p.getPersistentData().getCompound(KEY);long t=now(p);
  if(!n.hasUUID("Rescuer")||t-n.getLong("RescueLast")>10){n.putUUID("Rescuer",r.getUUID());n.putLong("RescueEnd",t+ALLY_RESCUE_TICKS);}
  if(n.getUUID("Rescuer").equals(r.getUUID())){n.putLong("RescueLast",t);p.getPersistentData().put(KEY,n);}
 }
 private BasiliskStone(){}
}
