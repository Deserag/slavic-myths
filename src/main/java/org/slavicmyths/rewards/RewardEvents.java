package org.slavicmyths.rewards;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slavicmyths.item.FolkAccessoryItem;

/** Equipment-triggered server hooks. No world traversal or globally polled entity list. */
@EventBusSubscriber(modid="slavicmyths")
public final class RewardEvents {
 public static final float REFLECTION=1.5F,COUNTER=1.75F;
 public static long now(ServerPlayer p){return p.server.overworld().getGameTime();}
 public static CompoundTag state(ServerPlayer p){var n=p.getPersistentData();if(!n.contains("slavicmyths.rewards176"))n.put("slavicmyths.rewards176",new CompoundTag());return n.getCompound("slavicmyths.rewards176");}
 public static boolean ready(ServerPlayer p,String key){return now(p)>=state(p).getLong(key);}
 public static void cooldown(ServerPlayer p,String key,int ticks){state(p).putLong(key,now(p)+ticks);}
 public static boolean wears(LivingEntity e,String id){Item item=RewardContent.item(id);if(item instanceof ArmorItem)return e.getItemBySlot(EquipmentSlot.CHEST).is(item);if(item instanceof FolkAccessoryItem a){var inventory=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(e);if(inventory.isEmpty())return false;var slot=inventory.get().getStacksHandler(a.slot);if(slot.isEmpty())return false;var stacks=slot.get().getStacks();for(int i=0;i<stacks.getSlots();i++)if(stacks.getStackInSlot(i).is(item))return true;}return false;}
 public static boolean hostile(LivingEntity e,ServerPlayer p){return e.isAlive()&&enemy(e,p);}
 public static boolean enemy(LivingEntity e,ServerPlayer p){return e!=p&&!e.isAlliedTo(p)&&!(e instanceof net.minecraft.world.entity.player.Player)&&(e instanceof Monster||!ordinary(e));}
 public static boolean ordinary(LivingEntity e){return !(e instanceof org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity||e instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity||e instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity||e instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity||e instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity);}
 public static boolean melee(DamageSource s,ServerPlayer p){return s.getEntity()==p&&s.getDirectEntity()==p&&s.is(DamageTypes.PLAYER_ATTACK);}
 public static void fx(ServerPlayer p,String sound){var s=RewardContent.SOUNDS.get(sound);if(s!=null)p.serverLevel().playSound(null,p.blockPosition(),s.get(),net.minecraft.sounds.SoundSource.PLAYERS,.65F,1);int color=sound.contains("dispelling")||sound.contains("suppression")?0xB173E8:sound.contains("stomp")?0xD6B47B:sound.contains("marinka")?0x981E43:sound.contains("kartaus")?0x901921:sound.contains("pursuit")?0xF5B82E:sound.contains("finist")?0xE8C274:0xCF9E44;var dust=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(((color>>16)&255)/255F,((color>>8)&255)/255F,(color&255)/255F),.6F);boolean ring=sound.contains("stomp")||sound.contains("ilya")||sound.contains("battle_line");if(ring){double radius=sound.contains("stomp")?3.5:3;for(int i=0;i<20;i++){double a=i*Math.PI/10;p.serverLevel().sendParticles(dust,p.getX()+Math.cos(a)*radius,p.getY()+.2,p.getZ()+Math.sin(a)*radius,1,0,0,0,0);}}else p.serverLevel().sendParticles(dust,p.getX(),p.getY()+1,p.getZ(),12,.4,.3,.4,.01);if(sound.contains("marinka"))p.serverLevel().sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY()+.6,p.getZ(),10,.3,.4,.3,.02);}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){RewardLedger.reconcile(p);if(RewardLedger.available(p)>0)p.sendSystemMessage(Component.translatable("reward176.available"));}}
 @SubscribeEvent public static void clone(PlayerEvent.Clone e){if(e.getEntity() instanceof ServerPlayer p){var old=e.getOriginal().getPersistentData();if(old.contains("slavicmyths.reward_claims176"))p.getPersistentData().put("slavicmyths.reward_claims176",old.getCompound("slavicmyths.reward_claims176").copy());if(old.contains("slavicmyths.rewards176"))p.getPersistentData().put("slavicmyths.rewards176",old.getCompound("slavicmyths.rewards176").copy());}}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){state(p).remove("PursuitTarget");state(p).remove("PursuitCount");state(p).remove("CounterUntil");}}
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void gift(PlayerInteractEvent.EntityInteract e){if(!(e.getEntity() instanceof ServerPlayer p))return;var target=e.getTarget();int i=-1;UUID owner=null;
  if(target instanceof org.slavicmyths.entity.boss.bogatyr.core.IlyaEntity h){i=0;owner=h.owner;}else if(target instanceof org.slavicmyths.entity.boss.bogatyr.marinka.DobrynyaEntity h){i=1;owner=h.owner;}else if(target instanceof org.slavicmyths.entity.boss.bogatyr.skim.AlyoshaEntity h){i=2;owner=h.owner;}else if(target instanceof org.slavicmyths.entity.boss.bogatyr.finist.FinistEntity h){i=3;owner=h.owner;}
  if(i<0||!p.getUUID().equals(owner)||!RewardLedger.giftEligible(p,i)||RewardLedger.state(p).getBoolean("Gift"+i))return;
  if(p.isShiftKeyDown()){RewardLedger.claimGift(p,i);e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);e.setCanceled(true);}else p.displayClientMessage(Component.translatable("reward176.gift_hint"),false);
 }
 /** Pure mitigation estimate; never damages armor or invokes mutable damage-container methods. */
 public static float potential(ServerPlayer p,DamageSource source,float raw){float amount=raw;if(!source.is(DamageTypeTags.BYPASSES_ARMOR))amount=CombatRules.getDamageAfterAbsorb(p,amount,source,p.getArmorValue(),(float)p.getAttributeValue(Attributes.ARMOR_TOUGHNESS));if(!source.is(DamageTypeTags.BYPASSES_EFFECTS)){
  var res=p.getEffect(MobEffects.DAMAGE_RESISTANCE);if(res!=null&&!source.is(DamageTypeTags.BYPASSES_RESISTANCE))amount=Math.max(0,amount*(25-(res.getAmplifier()+1)*5)/25F);
  if(!source.is(DamageTypeTags.BYPASSES_ENCHANTMENTS))amount=CombatRules.getDamageAfterMagicAbsorb(amount,net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageProtection(p.serverLevel(),p,source));
 }amount=Math.max(0,amount-p.getAbsorptionAmount());if(amount>=6&&source.getEntity() instanceof LivingEntity attacker&&hostile(attacker,p)&&!source.is(DamageTypeTags.BYPASSES_ARMOR)&&!source.is(DamageTypeTags.IS_FIRE)&&!source.is(DamageTypeTags.IS_EXPLOSION)){if(wears(p,"trophy_idol_chest"))amount*=.9F;if(RewardRunes.active(p,"battle_line")&&ready(p,"LineReady")&&allies(p)>=2)amount*=.85F;}return amount;}
 /** Called by the existing accepted-block mixin, after every block event subscriber. */
 public static void blocked(LivingEntity defender,LivingShieldBlockEvent event){if(!(defender instanceof ServerPlayer p)||!event.getBlocked()||event.getDamageContainer().getBlockedDamage()<=0)return;var source=event.getDamageSource();if(!(source.getEntity() instanceof LivingEntity attacker)||!hostile(attacker,p)||source.getMsgId().equals("reward_reflection"))return;
  org.slavicmyths.accessories.EarlyAccessories.blocked(p);
  if(wears(p,"gift_dobrynya_ring")&&ready(p,"CounterReady")){state(p).putLong("CounterUntil",now(p)+80);fx(p,"gift_dobrynya_ring_ready");}
  if(p.getUseItem().is(RewardContent.item("gift_ilya_shield"))&&ready(p,"ShieldReady")){
   float damage=potential(p,source,event.getDamageContainer().getBlockedDamage())*REFLECTION;if(damage<=0)return;cooldown(p,"ShieldReady",700);
   for(var mob:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3),e->hostile(e,p)&&ordinary(e)&&e.distanceToSqr(p)<=9))mob.knockback(.65,p.getX()-mob.getX(),p.getZ()-mob.getZ());
   attacker.hurt(org.slavicmyths.combat.MythDamageSources.periodic("reward_reflection",p),damage);fx(p,"gift_ilya_block_reflect");
  }
 }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent.Pre e){var source=e.getSource();var target=e.getEntity();if(target.level().isClientSide||e.getNewDamage()<=0)return;
  if(source.getEntity() instanceof LivingEntity from&&from.getPersistentData().contains("RewardSuppressed")){var n=from.getPersistentData();long clock=((ServerLevel)target.level()).getServer().overworld().getGameTime();if(clock>=n.getLong("RewardSuppressed"))n.remove("RewardSuppressed");else if(AdvancedDirect(source,from)){e.setNewDamage(e.getNewDamage()*.85F);}}
  if(source.getEntity() instanceof ServerPlayer p&&melee(source,p)&&hostile(target,p)){
   var n=state(p);float multiplier=1;
   if(wears(p,"gift_dobrynya_ring")&&now(p)<n.getLong("CounterUntil")&&ready(p,"CounterReady")){multiplier*=COUNTER;n.remove("CounterUntil");cooldown(p,"CounterReady",240);fx(p,"gift_dobrynya_counter");}
   if(!RewardRunes.active(p,"pursuit")){n.remove("PursuitTarget");n.remove("PursuitCount");}if(RewardRunes.active(p,"pursuit")){boolean same=n.hasUUID("PursuitTarget")&&n.getUUID("PursuitTarget").equals(target.getUUID())&&now(p)-n.getLong("PursuitAt")<=80;int hits=same?n.getInt("PursuitCount")+1:1;n.putUUID("PursuitTarget",target.getUUID());n.putLong("PursuitAt",now(p));if(hits==3){multiplier*=1.15F;hits=0;fx(p,"rune_pursuit_proc");}n.putInt("PursuitCount",hits);}
   if(wears(p,"trophy_skim_necklace")&&target.getHealth()<target.getMaxHealth()*.35F){multiplier*=1.15F;fx(p,"trophy_skim_execute");}
   e.setNewDamage(e.getNewDamage()*multiplier);
  }
  if(source.getEntity() instanceof ServerPlayer archer&&source.is(DamageTypeTags.IS_PROJECTILE)&&source.getDirectEntity()!=null&&hostile(target,archer)&&wears(archer,"trophy_skim_necklace")&&target.getHealth()<target.getMaxHealth()*.35F){e.setNewDamage(e.getNewDamage()*1.15F);fx(archer,"trophy_skim_execute");}
  if(target instanceof ServerPlayer p&&source.getEntity() instanceof LivingEntity attacker&&hostile(attacker,p)&&source.getDirectEntity()!=null){
   boolean physical=!source.is(DamageTypeTags.BYPASSES_ARMOR)&&!source.is(DamageTypeTags.IS_FIRE)&&!source.is(DamageTypeTags.IS_EXPLOSION);
   if(physical&&e.getNewDamage()>=6){if(wears(p,"trophy_idol_chest")){e.setNewDamage(e.getNewDamage()*.9F);fx(p,"trophy_idol_heavy_guard");}if(RewardRunes.active(p,"battle_line")&&ready(p,"LineReady")&&allies(p)>=2){e.setNewDamage(e.getNewDamage()*.85F);cooldown(p,"LineReady",600);fx(p,"rune_battle_line_proc");}}
  }
 }
 private static boolean AdvancedDirect(DamageSource s,LivingEntity from){return s.getDirectEntity()==from&&(s.is(DamageTypes.PLAYER_ATTACK)||s.is(DamageTypes.MOB_ATTACK))||s.is(DamageTypeTags.IS_PROJECTILE)&&s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow;}
 @SubscribeEvent public static void expireSuppression(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){var entity=e.getEntity();if(entity.level() instanceof ServerLevel w&&entity.tickCount%20==0){var n=entity.getPersistentData();long clock=w.getServer().overworld().getGameTime();if(n.contains("RewardSuppressed")&&clock>=n.getLong("RewardSuppressed"))n.remove("RewardSuppressed");if(n.contains("RewardSuppressionReady")&&clock>=n.getLong("RewardSuppressionReady"))n.remove("RewardSuppressionReady");}}
 public static int allies(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(10),e->e!=p&&e.isAlive()&&e.distanceToSqr(p)<=100&&((e instanceof ServerPlayer other&&!other.isSpectator()&&p.isAlliedTo(other))||(p.getUUID().equals(owner(e))&&e.getHealth()>e.getMaxHealth()*.15F&&!e.getPersistentData().getBoolean("KalinRetreated")))).size();}
 public static UUID owner(LivingEntity e){if(e instanceof org.slavicmyths.entity.boss.bogatyr.core.IlyaEntity h)return h.owner;if(e instanceof org.slavicmyths.entity.boss.bogatyr.marinka.DobrynyaEntity h)return h.owner;if(e instanceof org.slavicmyths.entity.boss.bogatyr.skim.AlyoshaEntity h)return h.owner;if(e instanceof org.slavicmyths.entity.boss.bogatyr.finist.FinistEntity h)return h.owner;return null;}
 public static Vec3 safeSide(ServerPlayer p){var w=p.serverLevel();Vec3 side=p.getLookAngle().multiply(1,0,1).normalize().cross(new Vec3(0,1,0)).scale(2.5);for(int sign:new int[]{1,-1}){var to=p.position().add(side.scale(sign));var pos=BlockPos.containing(to);if(!w.hasChunkAt(pos)||!w.getWorldBorder().isWithinBounds(pos)||!w.getFluidState(pos).isEmpty()||!w.getBlockState(pos.below()).isCollisionShapeFullBlock(w,pos.below())||!w.noCollision(p,p.getBoundingBox().move(to.subtract(p.position())))||w.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),to.add(0,p.getEyeHeight(),0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.ANY,p)).getType()!=HitResult.Type.MISS)continue;return to;}return null;}
 @SubscribeEvent public static void after(LivingDamageEvent.Post e){if(e.getEntity() instanceof ServerPlayer p&&e.getNewDamage()>0&&wears(p,"trophy_marinka_cloak")&&ready(p,"BlinkReady")&&p.isAlive()){var to=safeSide(p);if(to!=null){p.teleportTo(p.serverLevel(),to.x,to.y,to.z,p.getYRot(),p.getXRot());cooldown(p,"BlinkReady",900);fx(p,"trophy_marinka_blink");}}
  if(e.getSource().getEntity() instanceof ServerPlayer p&&melee(e.getSource(),p)&&e.getNewDamage()>0&&hostile(e.getEntity(),p)&&RewardRunes.active(p,"suppression")){var n=e.getEntity().getPersistentData();if(now(p)>=n.getLong("RewardSuppressionReady")){n.putLong("RewardSuppressionReady",now(p)+500);n.putLong("RewardSuppressed",now(p)+80);if(e.getEntity() instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity a&&a.getType().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("slavicmyths","reward_interruptible")))&&a.action()==org.slavicmyths.finist.FalconAction.EYE&&a.age()<24)a.begin(org.slavicmyths.finist.FalconAction.STAGGER,8);fx(p,"rune_suppression_proc");}}
 }
 @SubscribeEvent public static void fall(LivingFallEvent e){if(e.getEntity() instanceof ServerPlayer p&&e.getDistance()>=2&&p.onGround()&&!p.isFallFlying()&&!p.hasEffect(MobEffects.LEVITATION)&&RewardRunes.active(p,"stomp")&&ready(p,"StompReady")){cooldown(p,"StompReady",400);for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(3.5),t->hostile(t,p)&&ordinary(t)&&t.distanceToSqr(p)<=12.25))enemy.knockback(.65,p.getX()-enemy.getX(),p.getZ()-enemy.getZ());fx(p,"rune_stomp_proc");}}
 @SubscribeEvent public static void knockback(LivingKnockBackEvent e){if(wears(e.getEntity(),"trophy_idol_chest"))e.setStrength(e.getStrength()*.55F);}
 @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;var id=ResourceLocation.fromNamespaceAndPath("slavicmyths","idol_chest_slow176");var attr=p.getAttribute(Attributes.MOVEMENT_SPEED);if(attr!=null){attr.removeModifier(id);if(wears(p,"trophy_idol_chest"))attr.addTransientModifier(new AttributeModifier(id,-.05,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));}}
 @SubscribeEvent public static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||!p.isAlive())return;var n=state(p);if(!wears(p,"gift_dobrynya_ring"))n.remove("CounterUntil");if(p.tickCount%5==0&&(wears(p,"gift_alyosha_belt")||wears(p,"gift_finist_amulet")))telegraphs(p);if(p.tickCount%80==0&&wears(p,"gift_finist_amulet")){
  var targets=p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(18),t->hostile(t,p)&&t.distanceToSqr(p)<=324&&p.hasLineOfSight(t)).stream().limit(30).map(t->new org.slavicmyths.equipment.ClearSightNetwork.Target(t.getId(),t.getUUID())).toList();
  net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new org.slavicmyths.equipment.ClearSightNetwork.Visible(p.level().dimension().location(),targets));if(!targets.isEmpty())fx(p,"gift_finist_detection");
 }if(n.getBoolean("MantleBuff")&&!wears(p,"trophy_kartaus_mantle")){var effect=p.getEffect(MobEffects.DAMAGE_RESISTANCE);if(effect!=null&&effect.getAmplifier()==0&&effect.getDuration()<=100)p.removeEffect(MobEffects.DAMAGE_RESISTANCE);n.remove("MantleBuff");}if(p.tickCount%20==0&&RewardRunes.active(p,"dispelling")&&ready(p,"DispelReady"))for(var effect:p.getActiveEffects())if(magic(effect)){p.removeEffect(effect.getEffect());cooldown(p,"DispelReady",900);fx(p,"rune_dispelling_proc");break;}}
 public static boolean magic(MobEffectInstance e){return !e.isInfiniteDuration()&&(e.getEffect().is(MobEffects.WEAKNESS)||e.getEffect().is(MobEffects.BLINDNESS)||e.getEffect().is(MobEffects.CONFUSION));}
 public static boolean heavyWindup(LivingEntity e){if(e instanceof org.slavicmyths.entity.boss.bogatyr.core.IdolishcheEntity b)return b.state()==org.slavicmyths.bogatyr.BogatyrRules.State.FIST_WINDUP&&b.elapsed()<16;if(e instanceof org.slavicmyths.entity.boss.bogatyr.skim.SkimBeastEntity b)return b.action()==org.slavicmyths.skim.SkimAction.CLAWS&&b.age()<16;return e instanceof org.slavicmyths.entity.boss.bogatyr.finist.FalconActor a&&(a instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity||a instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity)&&a.action()==org.slavicmyths.finist.FalconAction.SWORD&&a.age()<8;}
 public static void telegraphs(ServerPlayer p){for(var enemy:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(18),t->hostile(t,p)&&p.hasLineOfSight(t)&&heavyWindup(t))){if(wears(p,"gift_finist_amulet")&&ready(p,"WarningReady")){cooldown(p,"WarningReady",20);p.displayClientMessage(Component.translatable("reward176.warning",Math.round(enemy.getX()-p.getX()),Math.round(enemy.getZ()-p.getZ())),true);fx(p,"gift_finist_warning");}if(wears(p,"gift_alyosha_belt")&&ready(p,"DodgeReady")&&enemy.distanceToSqr(p)<=16&&enemy instanceof Mob mob&&mob.getTarget()==p){var to=safeSide(p);if(to!=null){p.teleportTo(p.serverLevel(),to.x,to.y,to.z,p.getYRot(),p.getXRot());cooldown(p,"DodgeReady",800);fx(p,"gift_alyosha_dodge");}break;}}}
 public static boolean ownedSummon(LivingEntity mob){if(!(mob.level() instanceof ServerLevel w))return false;if(mob instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinSoldier s)return s.commander!=null&&w.getEntity(s.commander) instanceof org.slavicmyths.entity.boss.bogatyr.kalin.KalinEntity k&&k.valid()&&!k.surrendered()&&k.soldiers.contains(s.getUUID());var data=mob.getPersistentData();if(data.hasUUID("KartausBoss174")&&w.getEntity(data.getUUID("KartausBoss174")) instanceof org.slavicmyths.entity.boss.bogatyr.finist.KartausEntity k&&k.ownsGuard(mob.getUUID()))return true;if(mob instanceof org.slavicmyths.entity.boss.bogatyr.marinka.TurMinion s)return s.boss!=null&&w.getEntity(s.boss) instanceof org.slavicmyths.entity.boss.bogatyr.marinka.MarinkaEntity m&&m.active;return false;}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){if(!(e.getSource().getEntity() instanceof ServerPlayer p)||e.isCanceled()||!enemy(e.getEntity(),p))return;var mob=e.getEntity();if(ownedSummon(mob)&&wears(p,"trophy_kartaus_mantle")&&ready(p,"MantleReady")){p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,0));state(p).putBoolean("MantleBuff",true);cooldown(p,"MantleReady",400);fx(p,"trophy_kartaus_resistance");}}
  public static void sabreWave(ServerPlayer p){
   var level=p.serverLevel();Vec3 forward=p.getLookAngle().multiply(1,0,1).normalize();
   if(forward.lengthSqr()<.01)forward=new Vec3(0,0,1);
   Vec3 side=new Vec3(-forward.z,0,forward.x);
   var gold=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.98F,.74F,.24F),1.3F);
   for(int ring=1;ring<=5;ring++)for(int i=-8;i<=8;i++){
    double angle=i*Math.acos(.35)/8,radius=ring*1.1;
    Vec3 step=forward.scale(Math.cos(angle)*radius).add(side.scale(Math.sin(angle)*radius));
    level.sendParticles(gold,p.getX()+step.x,p.getY()+1.1+ring*.04,p.getZ()+step.z,2,.08,.12,.08,.01);
   }
   int hits=0;
   for(var victim:level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(5.5),e->e instanceof net.minecraft.world.entity.monster.Enemy&&org.slavicmyths.combat.CombatTargeting.canAttack(p,e)&&e.distanceToSqr(p)<=30.25&&p.hasLineOfSight(e))){
    Vec3 toward=victim.position().subtract(p.position()).multiply(1,0,1).normalize();
    if(toward.lengthSqr()<.01||toward.dot(forward)<.35)continue;
    if(victim.hurt(org.slavicmyths.combat.MythDamageSources.periodic("reward_sweep",p),35F)){
     level.sendParticles(ParticleTypes.CRIT,victim.getX(),victim.getY()+victim.getBbHeight()*.5,victim.getZ(),6,.25,.25,.25,.08);
     level.sendParticles(ParticleTypes.SWEEP_ATTACK,victim.getX(),victim.getY()+victim.getBbHeight()*.5,victim.getZ(),3,.35,.2,.35,0);
     if(++hits>=6)break;
    }
   }
   level.playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,net.minecraft.sounds.SoundSource.PLAYERS,1.2F,.75F);
   p.displayClientMessage(Component.literal("Разящий взмах: поражено "+hits+" целей"),true);
  }
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void applied(MobEffectEvent.Applicable e){if(!(e.getEntity() instanceof ServerPlayer p)||e.getResult()==MobEffectEvent.Applicable.Result.DO_NOT_APPLY||!RewardRunes.active(p,"dispelling")||!magic(e.getEffectInstance())||state(p).getBoolean("DispelGuard"))return;var original=e.getEffectInstance();if(original.isInfiniteDuration()||original.getDuration()<1)return;e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);state(p).putBoolean("DispelGuard",true);try{p.addEffect(new MobEffectInstance(original.getEffect(),Math.max(1,(int)Math.ceil(original.getDuration()*.75)),original.getAmplifier(),original.isAmbient(),original.isVisible(),original.showIcon()),e.getEffectSource());}finally{state(p).remove("DispelGuard");}}
 @SubscribeEvent public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e){var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem());if(!id.getNamespace().equals("slavicmyths"))return;if(id.getPath().equals("gift_dobrynya_ring"))e.getToolTip().add(Component.translatable("reward176.counter_numbers",COUNTER));if(id.getPath().equals("gift_ilya_shield"))e.getToolTip().add(Component.translatable("reward176.shield_numbers",REFLECTION));}
 private RewardEvents(){}
}
