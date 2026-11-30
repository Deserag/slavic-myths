package org.slavicmyths.badlands.clay;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import org.slavicmyths.combat.CombatTargeting;
public final class ClayBoulder extends ThrowableProjectile {
 private float damage=30;private boolean spent;
 public ClayBoulder(EntityType<? extends ClayBoulder> t,Level w){super(t,w);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
 public void configure(float d){damage=d;}
 @Override protected boolean canHitEntity(Entity e){return e instanceof Player p&&getOwner() instanceof LivingEntity owner&&CombatTargeting.canAttack(owner,p,CombatTargeting.Context.PROJECTILE)&&super.canHitEntity(e);}
 @Override protected void onHit(HitResult hit){super.onHit(hit);if(!(level() instanceof ServerLevel w)||spent)return;spent=true;Vec3 c=hit.getLocation();if(getOwner() instanceof LivingEntity owner)for(Player p:w.getEntitiesOfClass(Player.class,new AABB(c,c).inflate(2),e->CombatTargeting.canAttack(owner,e,CombatTargeting.Context.PROJECTILE))){if(p.position().distanceToSqr(c)>6.25)continue;if(w.clip(new ClipContext(c,p.getBoundingBox().getCenter(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getType()!=HitResult.Type.MISS&&!(hit instanceof EntityHitResult eh&&eh.getEntity()==p))continue;p.hurt(damageSources().mobProjectile(this,owner),damage);}w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.TERRACOTTA.defaultBlockState()),c.x,c.y,c.z,40,.5,.5,.5,.1);discard();}
 @Override public void tick(){super.tick();if(!level().isClientSide&&(tickCount>100||getOwner()==null||!getOwner().isAlive()))discard();}
 @Override public void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putFloat("Damage",damage);}
 @Override public void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);damage=n.getFloat("Damage");}
}
