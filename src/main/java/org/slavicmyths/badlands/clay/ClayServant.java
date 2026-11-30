package org.slavicmyths.badlands.clay;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.slavicmyths.combat.CombatTargeting;
public final class ClayServant extends Monster{
 private UUID owner;private int life=400,cooldown;
 public ClayServant(EntityType<? extends ClayServant> t,Level w){super(t,w);xpReward=0;setPersistenceRequired();}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,25).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,24);}
 @Override protected void registerGoals(){}
 public void bind(UUID id){owner=id;}public UUID ownerId(){return owner;}
 @Override public boolean isAlliedTo(Entity e){return owner!=null&&(owner.equals(e.getUUID())||e instanceof ClayServant s&&owner.equals(s.owner))||super.isAlliedTo(e);}
 @Override public void tick(){super.tick();if(!(level() instanceof ServerLevel w)||!isAlive())return;if(owner==null||!(w.getEntity(owner) instanceof ClayIvanushka b)||!b.isAlive()||--life<=0){discard();return;}if(b.phase()==1&&b.armorStage()>0){if(distanceToSqr(b)<8){b.servantRepair();discard();return;}getNavigation().moveTo(b,1);return;}if(cooldown>0)cooldown--;if(b.getTarget() instanceof Player p&&CombatTargeting.canAttack(this,p,CombatTargeting.Context.DIRECT)){getNavigation().moveTo(p,1);getLookControl().setLookAt(p);if(distanceToSqr(p)<4&&hasLineOfSight(p)&&cooldown==0){p.hurt(damageSources().mobAttack(this),6);cooldown=30;}}}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);if(owner!=null)n.putUUID("ClayOwner",owner);n.putInt("Life",life);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);owner=n.hasUUID("ClayOwner")?n.getUUID("ClayOwner"):null;life=n.getInt("Life");}
}
