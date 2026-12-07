package org.slavicmyths.entity.creatures.spirits;

import org.slavicmyths.entity.ai.AttackTimeline;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Forest master: neutral watch, warned snare, local vanish and recoverable strike. */
public final class LeshyEntity extends LandSpiritEntity {
 public enum Behavior { WATCH, WARN, VANISH, REPOSITION, ROOT_SNARE, WOODLAND_STRIKE, FALSE_PRESENCE, CHASE, DISENGAGE }
 private final LeshyCombat combat=new LeshyCombat(this);
 private Behavior behavior=Behavior.WATCH;
 
 private final SpiritDisturbances disturbances=new SpiritDisturbances();
 public LeshyEntity(EntityType<? extends LeshyEntity> type,Level world){super(type,world);}
 public Behavior behavior(){return behavior;}
    void setBehavior(Behavior value){behavior=value;}
 public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,200).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.30).add(Attributes.FOLLOW_RANGE,36).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.KNOCKBACK_RESISTANCE,.25);}
 @Override protected boolean meleeReady(){return false;}
 @Override protected AttackTimeline attackTimeline(){return combat.timeline();}
 @Override public boolean hurt(DamageSource source,float amount){
  if(morState()==0&&combat.vanished()&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
  boolean hit=super.hurt(source,amount);if(hit&&source.getEntity() instanceof Player player)org.slavicmyths.progression.Knowledge.award(player,"meet_leshy");return hit;
 }
 public void disturb(Player player){
  int count=disturbances.record(player.getUUID());behavior=Behavior.WARN;voice("angry",.5F);if(count>=4)provoke(player);
 }
 @Override protected void think(){
  if(home==null)home=blockPosition();
  if(getTarget()!=null)return;
  behavior=Behavior.WATCH;var player=nearby(24);if(player!=null)getLookControl().setLookAt(player,30,30);else wander();
 }
    @Override protected void abilityTick(){combat.tick();}
 @Override protected InteractionResult mobInteract(Player player,InteractionHand hand){org.slavicmyths.progression.Knowledge.award(player,"meet_leshy");return player.getItemInHand(hand).isEmpty()?InteractionResult.sidedSuccess(level().isClientSide):super.mobInteract(player,hand);}
 @Override public void addAdditionalSaveData(CompoundTag tag){super.addAdditionalSaveData(tag);tag.putLong("NextEscape",combat.nextEscape());}
 @Override public void readAdditionalSaveData(CompoundTag tag){super.readAdditionalSaveData(tag);combat.restore(tag.getLong("NextEscape"));}
 @Override protected int getBaseExperienceReward(){return 20;}
 @Override public int getAmbientSoundInterval(){return 400;}
}
