package org.slavicmyths.poloz;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import org.slavicmyths.content.runes.Runes;

/** Server-authoritative bounded reward effects, triggered by equipment and accepted hits. */
@EventBusSubscriber(modid="slavicmyths")
public final class PolozRewardEvents {
 @SubscribeEvent public static void attack(AttackEntityEvent e){if(e.getEntity() instanceof ServerPlayer p&&p.getMainHandItem().is(PolozRewards.WHIP.get())){p.getPersistentData().putLong("PolozPrimaryAt",p.server.overworld().getGameTime());p.getPersistentData().putBoolean("PolozPrimaryCharged",p.getAttackStrengthScale(.5f)>.85f);}}
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.tooltip(e);}
 public static boolean secondary(ServerPlayer p){return EFFECT.contains(p.getUUID());}
 private static final Set<UUID> EFFECT=new HashSet<>();
 public static void refresh(LivingEntity e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.refresh(e);}
 private static void apply(LivingEntity e,net.minecraft.core.Holder<Attribute> attr,String name,double value){org.slavicmyths.content.armor.rewards.PolozArmorEffects.apply(e,attr,name,value);}
 @SubscribeEvent public static void equip(LivingEquipmentChangeEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.equip(e);}
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.join(e);}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.login(e);}
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.respawn(e);}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.dimension(e);}
 @SubscribeEvent public static void mitigate(LivingDamageEvent.Pre e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.mitigate(e);}
 /** Equivalent smithing-table operation: sneak-use with netherite piece in hand, two scales in inventory. */
 @SubscribeEvent public static void smith(PlayerInteractEvent.RightClickBlock e){org.slavicmyths.content.armor.rewards.PolozArmorEffects.smith(e);}
 public static boolean eligible(ServerPlayer p,LivingEntity t){return t!=p&&t.isAlive()&&!t.isAlliedTo(p)&&!p.getUUID().equals(org.slavicmyths.kalin.KalinParty.owner(t))&&(!(t instanceof TamableAnimal pet)||!p.getUUID().equals(pet.getOwnerUUID()))&&(p.serverLevel().getServer().isPvpAllowed()||!(t instanceof net.minecraft.world.entity.player.Player));}
 private static boolean sight(ServerPlayer p,LivingEntity t){return p.hasLineOfSight(t);}
 @SubscribeEvent public static void hit(LivingDamageEvent.Post e){if(e.getNewDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||e.getSource().getDirectEntity()!=p||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||EFFECT.contains(p.getUUID()))return;
  var target=e.getEntity();var s=p.getMainHandItem();long now=p.server.overworld().getGameTime();var data=p.getPersistentData();
  // Secondary lash hits and fissures cannot feed themselves or multiply rune counters.
  if(target==p||target.isAlliedTo(p)||p.getUUID().equals(org.slavicmyths.kalin.KalinParty.owner(target)))return;
  if(s.is(PolozRewards.WHIP.get()))s.hurtAndBreak(1,p,EquipmentSlot.MAINHAND);
  if(s.is(PolozRewards.WHIP.get())&&data.getLong("PolozPrimaryAt")==now&&data.getBoolean("PolozPrimaryCharged")&&now>=data.getLong("PolozSweepAt")){data.putLong("PolozSweepAt",now+20);var look=p.getLookAngle().multiply(1,0,1).normalize();EFFECT.add(p.getUUID());try{int hits=0;for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6,2,6),t->t!=target&&eligible(p,t))){var delta=t.position().subtract(p.position()).multiply(1,0,1);if(delta.lengthSqr()>36||delta.normalize().dot(look)<.25||!sight(p,t))continue;if(hits++>=3)break;t.hurt(p.damageSources().playerAttack(p),27);}}finally{EFFECT.remove(p.getUUID());}p.serverLevel().sendParticles(ParticleTypes.CRIT,p.getX()+look.x*1.5,p.getY()+1.0,p.getZ()+look.z*1.5,24,1.0,.35,1.0,.12);p.serverLevel().sendParticles(new DustParticleOptions(new org.joml.Vector3f(.85f,.55f,.12f),1.2f),p.getX()+look.x*2,p.getY()+.8,p.getZ()+look.z*2,32,1.2,.45,1.2,.05);p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,.8f,.65f);}
  if(!org.slavicmyths.content.runes.AdvancedRunes.active(s,"earth_lord_iv"))return;
  // Only one accepted primary strike per tick, including multipart or broad attacks.
  if(data.getLong("PolozRuneHitAt")==now&&data.contains("PolozRuneHitAt"))return;data.putLong("PolozRuneHitAt",now);
  int count=(data.getInt("PolozRuneHits")+1)%4;data.putInt("PolozRuneHits",count);if(count!=0||now<data.getLong("PolozRuneReady"))return;data.putLong("PolozRuneReady",now+400);
  EFFECT.add(p.getUUID());try{Vec3 impact=target.position();if(target instanceof GreatPoloz boss){double distance=boss.getBoundingBox().distanceToSqr(p.getEyePosition());for(var part:boss.parts){double d=part.getBoundingBox().distanceToSqr(p.getEyePosition());if(d<distance){distance=d;impact=part.position();}}boss.rewardFissure(p,6);}fissure(p,impact);final Vec3 center=impact;int n=target instanceof GreatPoloz?1:0;for(var t:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(impact,impact).inflate(2),t->eligible(p,t)&&!(t instanceof GreatPoloz)&&t.position().distanceToSqr(center)<=4)){if(n++>=4)break;t.invulnerableTime=0;t.hurt(p.damageSources().playerAttack(p),6);}}finally{EFFECT.remove(p.getUUID());}
 }
 public static void fissure(ServerPlayer p,Vec3 at){var w=p.serverLevel();var dust=new DustParticleOptions(new org.joml.Vector3f(.75f,.09f,.12f),.9f);for(int i=0;i<12;i++)w.sendParticles(dust,at.x+(i-6)*.18,at.y+.08,at.z+Math.sin(i*2)*.12,1,0,0,0,0);w.playSound(null,BlockPos.containing(at),SoundEvents.DEEPSLATE_BREAK,SoundSource.PLAYERS,.8f,.6f);}
 public static void earthRift(ServerPlayer p){
  var look=p.getLookAngle().multiply(1,0,1).normalize();if(look.lengthSqr()<.1)return;
  EFFECT.add(p.getUUID());try{
   int hits=0;for(var target:p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),t->eligible(p,t)&&p.distanceToSqr(t)<=64&&sight(p,t))){
    var delta=target.position().subtract(p.position()).multiply(1,0,1);
    if(delta.lengthSqr()>.01&&delta.normalize().dot(look)<.7)continue;
    if(target.hurt(p.damageSources().playerAttack(p),40)){
     target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,60,1),p);
     if(++hits>=5)break;
    }
   }
   for(int i=1;i<=8;i++)fissure(p,p.position().add(look.scale(i)));
  }finally{EFFECT.remove(p.getUUID());}
 }
 public static void spikes(ServerPlayer p){var w=p.serverLevel();var direction=p.getLookAngle().multiply(1,0,1).normalize();if(direction.lengthSqr()<.5)return;Set<UUID> struck=new HashSet<>();EFFECT.add(p.getUUID());try{for(int i=1;i<=3;i++){Vec3 at=p.position().add(direction.scale(i*1.8));var hit=w.clip(new net.minecraft.world.level.ClipContext(p.position().add(0,.5,0),at.add(0,.5,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));if(hit.getType()!=HitResult.Type.MISS)break;var ground=w.clip(new net.minecraft.world.level.ClipContext(at.add(0,1,0),at.add(0,-2,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));if(ground.getType()==HitResult.Type.MISS||!w.hasChunkAt(BlockPos.containing(ground.getLocation())))continue;at=ground.getLocation();var spike=PolozContent.SPIKE.get().create(w);if(spike!=null){spike.setPos(at);w.addFreshEntity(spike);}fissure(p,at);for(int y=0;y<8;y++)w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.DEEPSLATE.defaultBlockState()),at.x,at.y+y*.18,at.z,5,.12,.05,.12,.015);for(var t:w.getEntitiesOfClass(LivingEntity.class,new AABB(at.x-.8,at.y,at.z-.8,at.x+.8,at.y+2,at.z+.8),t->eligible(p,t)))if(struck.add(t.getUUID()))t.hurt(p.damageSources().playerAttack(p),36);}}finally{EFFECT.remove(p.getUUID());}}
 private PolozRewardEvents(){}
}
