package org.slavicmyths.entity.creatures.water;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.*;
import net.minecraft.world.*;
import net.minecraft.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.progression.Knowledge;
public final class VodyanoyEntity extends WaterSpirit {
 private final VodyanoyRelations relations=new VodyanoyRelations(this);
 public VodyanoyEntity(EntityType<? extends VodyanoyEntity> t,Level w){super(t,w);}
 public static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,44).add(Attributes.MOVEMENT_SPEED,.21).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.FOLLOW_RANGE,24);}
 public int reputation(Player p){return relations.reputation(p);}
 public void pressure(Player p,int loss){relations.pressure(p,loss);}
 protected void think(){if(home==null)home=blockPosition();Player p=nearby(18);if(p!=null){Knowledge.award(p,"meet_vodyanoy");if(reputation(p)<=-20&&getTarget()==null)provoke(p);}if(getTarget()==null)wander();}
 protected InteractionResult mobInteract(Player p,InteractionHand h){return relations.interact(p,h);}
 void acceptFriend(Player p,long now){friend=p.getUUID();friendUntil=now+1200;if(getTarget()==p)setTarget(null);state(0);}
 public boolean hurt(DamageSource s,float amount){boolean hit=super.hurt(s,amount);if(hit&&!level().isClientSide&&s.getEntity() instanceof Player)pressure((Player)s.getEntity(),20);return hit;}
 public boolean doHurtTarget(Entity e){boolean hit=super.doHurtTarget(e);if(hit&&isInWater()&&level().getGameTime()>=nextPower){nextPower=level().getGameTime()+100;e.setDeltaMovement(e.getDeltaMovement().add(0,-.14,0));e.hurtMarked=true;}return hit;}
 public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);relations.write(n);}
 public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);relations.read(n);}
}
