package org.slavicmyths.badlands;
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
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,25).add(Attributes.ARMOR,3).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.FOLLOW_RANGE,24);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 public void bind(ClayGolem parent){owner=parent.getUUID();}
 public boolean belongsTo(UUID id){return id.equals(owner);}
 @Override public void tick(){
  super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;
  if(owner==null||!(w.getEntity(owner) instanceof ClayGolem b)||!b.isAlive()||--life<=0||distanceToSqr(b)>4096){discard();return;}
  if(b.phase()==1){if(distanceToSqr(b)<12&&b.patchArmor()){discard();return;}if(distanceToSqr(b)>12){getNavigation().moveTo(b,1);return;}}
  var target=b.getTarget();if(target==null||!CombatTargeting.canAttack(this,target,CombatTargeting.Context.DIRECT)){getNavigation().stop();return;}
  getNavigation().moveTo(target,1);if(attack>0)attack--;
  if(attack==0&&distanceToSqr(target)<4&&hasLineOfSight(target)){target.hurt(damageSources().mobAttack(this),6);attack=25;}
 }
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(owner!=null)n.putUUID("ClayOwner",owner);n.putInt("ClayLife",life);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.hasUUID("ClayOwner"))owner=n.getUUID("ClayOwner");life=Math.clamp(n.getInt("ClayLife"),1,400);}
}
