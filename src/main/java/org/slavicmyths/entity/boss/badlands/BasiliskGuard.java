package org.slavicmyths.entity.boss.badlands;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.slavicmyths.combat.CombatTargeting;
public final class BasiliskGuard extends Monster {
 private UUID owner;private int life=600,attack;
 public BasiliskGuard(EntityType<? extends BasiliskGuard> t,Level w){super(t,w);xpReward=0;setPersistenceRequired();}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,60).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.ATTACK_DAMAGE,8).add(Attributes.FOLLOW_RANGE,32);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(this));}
 public void bind(Mob b){owner=b.getUUID();}
 public boolean belongsTo(UUID id){return id.equals(owner);}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(owner==null||!(w.getEntity(owner) instanceof Mob b)||!b.isAlive()||--life<=0||distanceToSqr(b)>4096){discard();return;}var t=b.getTarget();if(t==null||!CombatTargeting.canAttack(this,t,CombatTargeting.Context.DIRECT)){getNavigation().stop();return;}getNavigation().moveTo(t,1);if(attack>0)attack--;if(attack==0&&distanceToSqr(t)<4&&hasLineOfSight(t)){t.hurt(damageSources().mobAttack(this),8);attack=25;}}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(owner!=null)n.putUUID("BasiliskOwner",owner);n.putInt("Life",life);n.putInt("Attack",attack);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);if(n.hasUUID("BasiliskOwner"))owner=n.getUUID("BasiliskOwner");life=Math.clamp(n.getInt("Life"),1,600);attack=Math.clamp(n.getInt("Attack"),0,25);}
}
