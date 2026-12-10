package org.slavicmyths.marine.forbiddencity;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;

/** Vanilla skeleton rig; tridents work in water, swords remain the close-combat alternative. */
public final class MorDrownedSkeleton extends Skeleton {
    public MorDrownedSkeleton(EntityType<? extends Skeleton> type,Level world){
        super(type,world);
        setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER,0);
        goalSelector.addGoal(2,new RangedAttackGoal(this,1.05,35,18F){
            private boolean armed(){return getMainHandItem().is(Items.TRIDENT)&&getTarget()!=null&&distanceToSqr(getTarget())>9;}
            @Override public boolean canUse(){return armed()&&super.canUse();}
            @Override public boolean canContinueToUse(){return armed()&&super.canContinueToUse();}
        });
    }
    @Override protected int decreaseAirSupply(int air){return getMaxAirSupply();}
    @Override protected boolean isSunBurnTick(){return false;}
    @Override protected void doFreezeConversion(){setFreezeConverting(false);}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor world,DifficultyInstance difficulty,MobSpawnType reason,SpawnGroupData data){
        var result=super.finalizeSpawn(world,difficulty,reason,data);
        MorCityGuards.equip(this,getRandom().nextBoolean()?Items.TRIDENT:Items.IRON_SWORD);
        setHealth(getMaxHealth());return result;
    }
    @Override public void performRangedAttack(LivingEntity target,float strength){
        if(!getMainHandItem().is(Items.TRIDENT)){super.performRangedAttack(target,strength);return;}
        if(level().isClientSide)return;
        var trident=new ThrownTrident(level(),this,getMainHandItem().copy());
        trident.pickup=AbstractArrow.Pickup.DISALLOWED;
        double dx=target.getX()-getX(),dz=target.getZ()-getZ(),dy=target.getY(.5)-trident.getY();
        trident.shoot(dx,dy+Math.hypot(dx,dz)*.08,dz,1.8F,3F);
        level().addFreshEntity(trident);swing(InteractionHand.MAIN_HAND);playSound(SoundEvents.DROWNED_SHOOT,1F,1F);
    }
    @Override public void travel(Vec3 input){
        if(isEffectiveAi()&&isInWater()){
            var target=getTarget();
            if(target!=null&&target.isAlive()&&hasLineOfSight(target)){
                Vec3 d=target.position().subtract(position());
                double range=getMainHandItem().is(Items.TRIDENT)?8:1.6;
                if(d.lengthSqr()>range*range)setDeltaMovement(getDeltaMovement().add(d.normalize().scale(.055)));
            }else moveRelative(.025F,input);
            move(MoverType.SELF,getDeltaMovement());setDeltaMovement(getDeltaMovement().scale(.82));
        }else super.travel(input);
    }
}
