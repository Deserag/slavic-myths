package org.slavicmyths.entity.boss.bogatyr.kalin;

import org.slavicmyths.kalin.KalinContent;

import java.util.UUID;import net.minecraft.nbt.CompoundTag;import net.minecraft.server.level.ServerLevel;import net.minecraft.world.entity.*;import net.minecraft.world.entity.monster.Monster;import net.minecraft.world.level.Level;
public final class KalinSoldier extends Monster {
 public UUID commander;
 public KalinSoldier(EntityType<? extends KalinSoldier> t,Level w){super(t,w);setPersistenceRequired();}
 private int attackDelay; private int windup;
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> AIMING=net.minecraft.network.syncher.SynchedEntityData.defineId(KalinSoldier.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
 @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(AIMING,false);}
 public boolean aiming(){return entityData.get(AIMING);}
 private void aim(boolean value){entityData.set(AIMING,value);}
 public boolean archer(){return getType()==KalinContent.ARCHER.get();}
 public boolean spear(){return getType()==KalinContent.SPEARMAN.get();}
 public boolean shieldBearer(){return getType()==KalinContent.SHIELD_BEARER.get();}
 public boolean elite(){return getType()==KalinContent.ELITE.get();}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));if(!archer()&&!spear())goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this,1,true));}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w))return;if(attackDelay>0)attackDelay--;if(tickCount%10!=0)return;var e=commander==null?null:w.getEntity(commander);if(!(e instanceof KalinEntity k)||!k.valid()||k.surrendered()||!k.soldiers.contains(getUUID())||position().distanceToSqr(k.origin())>36*36){discard();return;}var t=k.partyTarget(this);if(getPersistentData().getLong("AlyoshaTauntUntil")>w.getGameTime()&&getTarget()!=null&&k.enemy(getTarget()))t=getTarget();if(getPersistentData().getLong("BogatyrTauntUntil")>w.getGameTime()&&getPersistentData().hasUUID("BogatyrTauntHero")&&w.getEntity(getPersistentData().getUUID("BogatyrTauntHero")) instanceof LivingEntity hero&&k.enemy(hero))t=hero;if(getPersistentData().getLong("FinistDistractedUntil")>w.getGameTime())t=null;if(t!=getTarget()){windup=0;aim(false);}setTarget(t);if(t==null&&distanceToSqr(k)>8*8)getNavigation().moveTo(k,1);else if(t!=null&&(archer()||spear())){double d=distanceTo(t);getLookControl().setLookAt(t,30,30);double reach=archer()?18:3.6;if(d>reach||!hasLineOfSight(t)){windup=0;aim(false);getNavigation().moveTo(t,1);}else if(archer()&&d<5){windup=0;aim(false);var away=position().subtract(t.position()).multiply(1,0,1).normalize().scale(4);var at=position().add(away);if(at.distanceToSqr(k.origin())<30*30)getNavigation().moveTo(at.x,at.y,at.z,1.15);}else{getNavigation().stop();if(attackDelay==0){if(windup==0){windup=1;aim(true);swing(net.minecraft.world.InteractionHand.MAIN_HAND);}else{windup=0;aim(false);attackDelay=archer()?40:30;if(archer()){var arrow=new net.minecraft.world.entity.projectile.Arrow(w,this,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW),null);var v=t.getEyePosition().subtract(arrow.position());arrow.setBaseDamage(getPersistentData().getLong("KalinOrderUntil")>w.getGameTime()?4:3);arrow.pickup=net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;arrow.shoot(v.x,v.y+.04*v.horizontalDistance(),v.z,1.8F,2);w.addFreshEntity(arrow);playSound(net.minecraft.sounds.SoundEvents.SKELETON_SHOOT,1,.9F);}else if(d<=3.6)doHurtTarget(t);}}}}else if(t!=null&&getNavigation().isDone())getNavigation().moveTo(t,1);}
 @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource s,float d){if(shieldBearer()&&s.getSourcePosition()!=null){var delta=s.getSourcePosition().subtract(position()).multiply(1,0,1).normalize();if(getLookAngle().multiply(1,0,1).normalize().dot(delta)>.6&&!s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))d*=.45F;}return super.hurt(s,d);}
 @Override public boolean removeWhenFarAway(double d){return false;}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(commander!=null)n.putUUID("KalinCommander",commander);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);commander=n.hasUUID("KalinCommander")?n.getUUID("KalinCommander"):null;}
 @Override protected void dropAllDeathLoot(ServerLevel w,net.minecraft.world.damagesource.DamageSource s){}@Override protected void dropExperience(Entity e){}
}
