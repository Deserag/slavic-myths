package org.slavicmyths.entity.boss.badlands;
import org.slavicmyths.entity.boss.badlands.persistence.BadlandsMinionPersistence;
import org.slavicmyths.entity.boss.badlands.rules.BadlandsEntityAttributes;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.slavicmyths.combat.CombatTargeting;
public final class ClayGolemMinion extends Monster {
 private UUID owner;private int life=400,attack;
 public ClayGolemMinion(EntityType<? extends ClayGolemMinion> type,Level world){super(type,world);xpReward=0;setPersistenceRequired();}
 public static AttributeSupplier.Builder attributes(){return BadlandsEntityAttributes.clayGolemMinion();}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 public void bind(ClayGolem parent){owner=parent.getUUID();}
 public void bindPlayer(ServerPlayer p){owner=p.getUUID();life=600;getPersistentData().putUUID("BadlandsPlayerOwner",owner);}
 public boolean belongsTo(UUID id){return id.equals(owner);}
 @Override public void tick(){
  super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;
  if(getPersistentData().hasUUID("BadlandsPlayerOwner")){
   if(owner==null||!(w.getEntity(owner) instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||--life<=0||distanceToSqr(p)>1024){discard();return;}
   var t=org.slavicmyths.badlands.rewards.BadlandsCombat.summonTarget(p,this);setTarget(t);
   if(tickCount%10==0)getNavigation().moveTo(t==null?p:t,1);if(attack>0)attack--;
   if(t!=null&&attack==0&&distanceToSqr(t)<4&&hasLineOfSight(t)){t.hurt(org.slavicmyths.combat.MythDamageSources.periodic("badlands_weapon_skill",p),8);attack=25;swing(net.minecraft.world.InteractionHand.MAIN_HAND);}return;
  }
  if(owner==null||!(w.getEntity(owner) instanceof ClayGolem b)||!b.isAlive()||--life<=0||distanceToSqr(b)>4096){discard();return;}
  if(b.phase()==1){if(distanceToSqr(b)<12&&b.patchArmor()){discard();return;}if(distanceToSqr(b)>12){getNavigation().moveTo(b,1);return;}}
  var target=b.getTarget();if(target==null||!CombatTargeting.canAttack(this,target,CombatTargeting.Context.DIRECT)){getNavigation().stop();return;}
  getNavigation().moveTo(target,1);if(attack>0)attack--;
  if(attack==0&&distanceToSqr(target)<4&&hasLineOfSight(target)){target.hurt(damageSources().mobAttack(this),6);attack=25;}
 }
 @Override protected void dropAllDeathLoot(ServerLevel w,net.minecraft.world.damagesource.DamageSource s){}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);BadlandsMinionPersistence.saveClayGolemMinion(n,owner,life);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);var state=BadlandsMinionPersistence.readClayGolemMinion(n,owner);owner=state.owner();life=state.life();}
}
