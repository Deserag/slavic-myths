package org.slavicmyths.entity.boss.marine.ai;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Species-owned motion policies with native entity state and callbacks.
 * Water, flight and seafloor clearance are deliberately not interchangeable.
 */
public final class MarineMovement {
    private MarineMovement() {}

    @FunctionalInterface
    public interface WingClearance {
        boolean test(Level level,Vec3 destination,Vec3 heading);
    }

    public static boolean serpentFreeWater(Monster owner,Vec3 candidate) {
        BlockPos base=BlockPos.containing(candidate);
        for(int y=-1;y<=1;y++)
            for(int x=-1;x<=1;x++)
                for(int z=-1;z<=1;z++){
                    BlockPos pos=base.offset(x,y,z);
                    if(!owner.level().getFluidState(pos).is(FluidTags.WATER)
                        || !owner.level().getBlockState(pos).getCollisionShape(owner.level(),pos).isEmpty())
                        return false;
                }
        AABB target=owner.getBoundingBox().expandTowards(candidate.subtract(owner.position()));
        return owner.level().noCollision(owner,target);
    }

    public static void serpentSteer(Monster owner,Vec3 toward,double speed,BooleanSupplier wet,Predicate<Vec3> freeWater) {
        if(!wet.getAsBoolean()||toward.lengthSqr()<.0001)return;
        Vec3 wish=toward.normalize().scale(speed);
        Vec3 desired=owner.getDeltaMovement().scale(.72).add(wish.scale(.28));
        if(desired.lengthSqr()>speed*speed)desired=desired.normalize().scale(speed);
        if(!freeWater.test(owner.position().add(desired.scale(3)))){
            // Broaden the turn away from the shore/ships/bottom before moving.
            Vec3 side=new Vec3(-toward.z,.12,toward.x);
            if(freeWater.test(owner.position().add(side.normalize().scale(2))))
                desired=side.normalize().scale(speed*.65);
            else desired=Vec3.ZERO;
        }
        owner.setDeltaMovement(desired);owner.hasImpulse =true;
    }

    public static void pikeRush(Monster owner,LivingEntity target,double strength,BooleanSupplier leaping) {
        Vec3 dir=target.position().add(0,target.getBbHeight()*.5,0)
            .subtract(owner.position().add(0,owner.getBbHeight()*.52,0));
        if(dir.lengthSqr()>.1){
            Vec3 velocity=dir.normalize().scale(strength);
            BlockPos next=BlockPos.containing(owner.position().add(velocity.scale(2)));
            if(owner.level().getFluidState(next).is(FluidTags.WATER)
                || (leaping.getAsBoolean() && owner.level().getBlockState(next).isAir())){
                owner.setDeltaMovement(org.slavicmyths.combat.LargeMobClearance.steer(owner,owner.getDeltaMovement().scale(.25).add(velocity)));owner.hasImpulse =true;
            }
        }
    }

    public static boolean pikeNearSurface(Monster owner) {
        return owner.level().getFluidState(owner.blockPosition()).is(FluidTags.WATER)
            && (!owner.level().getFluidState(owner.blockPosition().above(2)).is(FluidTags.WATER)
                || !owner.level().getFluidState(owner.blockPosition().above(3)).is(FluidTags.WATER));
    }

    public static void oceanFaceTarget(Monster owner,LivingEntity target) {
        Vec3 direction=target.position().subtract(owner.position());
        if(direction.horizontalDistanceSqr()<.0001)return;
        float goal=(float)(Mth.atan2(-direction.x,direction.z)*Mth.RAD_TO_DEG);
        owner.setYRot(owner.getYRot()+Mth.clamp(Mth.wrapDegrees(goal-owner.getYRot()),-15F,15F));
        owner.setYHeadRot(owner.getYRot());owner.setYBodyRot(owner.getYRot());
    }

    public static void oceanMoveToward(Monster owner,Vec3 destination,double speed,BooleanSupplier airborne,Predicate<Vec3> clearFlight) {
        Vec3 delta=destination.subtract(owner.position());
        if(delta.lengthSqr()<.01)return;
        float goal=(float)(Mth.atan2(-delta.x,delta.z)*Mth.RAD_TO_DEG);
        owner.setYRot(owner.getYRot()+Mth.clamp(Mth.wrapDegrees(goal-owner.getYRot()),-13F,13F));
        owner.setYHeadRot(owner.getYRot());owner.setYBodyRot(owner.getYRot());
        double inertia=delta.lengthSqr()<8*8?.48:.70;
        Vec3 motion=owner.getDeltaMovement().scale(inertia)
            .add(delta.normalize().scale(speed*(1-inertia)));
        if(airborne.getAsBoolean()&&!clearFlight.test(motion)){
            owner.setDeltaMovement(owner.getDeltaMovement().scale(.35));return;
        }
        BlockPos next=BlockPos.containing(owner.position().add(motion.scale(3)));
        if(!owner.level().hasChunkAt(next))return;
        if(!owner.level().getBlockState(next).getCollisionShape(owner.level(),next).isEmpty())
            motion=new Vec3(-motion.z,.1,motion.x).scale(.45);
        motion=org.slavicmyths.combat.LargeMobClearance.steer(owner,motion);
        owner.setDeltaMovement(motion);owner.hasImpulse =true;
    }

    public static boolean oceanClearFlight(Monster owner,Vec3 velocity,Supplier<Vec3> forward) {
        if(!owner.level().noCollision(owner,owner.getBoundingBox().expandTowards(velocity).inflate(.25)))return false;
        Vec3 horizontal=velocity.multiply(1,0,1);
        if(horizontal.lengthSqr()<.0001)horizontal=forward.get();
        else horizontal=horizontal.normalize();
        Vec3 side=new Vec3(-horizontal.z,0,horizontal.x);
        for(int step=1;step<=3;step++){
            Vec3 center=owner.position().add(velocity.scale(step));
            for(int sign:new int[]{-1,1})
                for(int span=4;span<=8;span+=4){
                    BlockPos p=BlockPos.containing(center.add(side.scale(sign*span)).add(0,2,0));
                    if(!owner.level().hasChunkAt(p)
                        ||!owner.level().getBlockState(p).getCollisionShape(owner.level(),p).isEmpty())
                        return false;
                }
        }
        return true;
    }

    public static boolean stratimClear(Monster owner,Vec3 destination,WingClearance wingClearance) {
        Vec3 movement=destination.subtract(owner.position());
        int steps=Math.max(1,Mth.ceil(movement.length()/1.5));
        for(int i=1;i<=steps;i++){
            Vec3 delta=movement.scale(i/(double)steps);
            Vec3 sample=owner.position().add(delta);
            if(!wingClearance.test(owner.level(),sample,movement))return false;
            if(!owner.level().noCollision(owner,owner.getBoundingBox().expandTowards(delta).inflate(.35)))return false;
        }
        return true;
    }

    public static void stratimFly(Monster owner,Vec3 destination,double speed,Predicate<Vec3> clear,Consumer<Vec3> rotation) {
        Vec3 delta=destination.subtract(owner.position());
        if(delta.lengthSqr()<.02){owner.setDeltaMovement(owner.getDeltaMovement().scale(.72));return;}
        Vec3 desired=delta.normalize().scale(speed);
        Vec3 next=owner.getDeltaMovement().scale(.70).add(desired.scale(.30));
        if(next.lengthSqr()>speed*speed)next=next.normalize().scale(speed);
        if(!clear.test(owner.position().add(next.scale(3)))){
            Vec3 raised=owner.position().add(0,4,0);
            Vec3 lateral=owner.position().add(-next.z*5,1,next.x*5);
            if(clear.test(raised))next=new Vec3(0,.16,0);
            else if(clear.test(lateral))next=new Vec3(-next.z*.6,.06,next.x*.6);
            else next=Vec3.ZERO;
        }
        owner.setDeltaMovement(next);owner.hasImpulse =true;
        if(next.horizontalDistanceSqr()>.001){
            rotation.accept(next);
        }
    }

    public static void zhelvaSwim(Monster owner,Vec3 target,double speed,Consumer<Vec3> turnTo,Supplier<Vec3> home,Predicate<Vec3> clearSwimMotion) {
        if (!owner.isInWaterOrBubble()) return;
        Vec3 delta = target.subtract(owner.position()).multiply(1, 0, 1);
        if (delta.lengthSqr() < .2) {
            owner.setDeltaMovement(owner.getDeltaMovement().scale(.72));
            return;
        }
        turnTo.accept(target);
        Vec3 step = delta.normalize().scale(speed);
        // Never follow a flying player vertically. Patrol near the seafloor.
        double vertical = home.get() == null ? 0 : Mth.clamp((home.get().y - owner.getY()) * .025, -.045, .045);
        Vec3 motion = owner.getDeltaMovement().scale(.72).add(step.scale(.28)).add(0, vertical, 0);
        if (!clearSwimMotion.test(motion)) {
            Vec3 direction=delta.normalize();
            boolean found=false;
            for(double angle:new double[]{Math.PI/4,-Math.PI/4,Math.PI/2,-Math.PI/2,3*Math.PI/4,-3*Math.PI/4}){
                double x=direction.x*Math.cos(angle)-direction.z*Math.sin(angle);
                double z=direction.x*Math.sin(angle)+direction.z*Math.cos(angle);
                Vec3 side=new Vec3(x*Math.min(speed,.18),vertical,z*Math.min(speed,.18));
                if(clearSwimMotion.test(side)){motion=side;found=true;break;}
            }
            if(!found){owner.setDeltaMovement(Vec3.ZERO);return;}
        }
        owner.setDeltaMovement(motion);
        owner.hasImpulse = true;
    }

    public static boolean zhelvaClearSwim(Monster owner,Vec3 motion) {
        var swept=owner.getBoundingBox().expandTowards(motion.scale(4)).deflate(.001);
        // Check loaded bounds before collision queries; steering never generates terrain.
        for(double x:new double[]{swept.minX,swept.maxX})for(double z:new double[]{swept.minZ,swept.maxZ})
            if(!owner.level().hasChunkAt(BlockPos.containing(x,owner.getY(),z)))return false;
        BlockPos destination=BlockPos.containing(owner.position().add(motion.scale(4)));
        return owner.level().getFluidState(destination).is(net.minecraft.tags.FluidTags.WATER)
            &&owner.level().noCollision(owner,swept);
    }

    public static void returnToWater(Monster owner,int minRadius,int maxRadius,double minDistanceSquared,double inertia,double strength) {
        for(int d=minRadius;d<=maxRadius;d++)for(int x=-d;x<=d;x++)for(int z=-d;z<=d;z++){
            BlockPos p=owner.blockPosition().offset(x,-1,z);
            if(owner.level().getFluidState(p).is(FluidTags.WATER)){
                Vec3 toward=Vec3.atCenterOf(p).subtract(owner.position());
                if(toward.lengthSqr()>minDistanceSquared){
                    owner.setDeltaMovement(owner.getDeltaMovement().scale(inertia).add(toward.normalize().scale(strength)));
                    owner.hasImpulse=true;
                }
                return;
            }
        }
    }
    @FunctionalInterface
    public interface MeleeRange {
        boolean test(LivingEntity target,double reach);
    }

    public static void pharaohkaFollow(Monster owner,LivingEntity target,BooleanSupplier leader,Predicate<LivingEntity> inWater,MeleeRange meleeRange) {
        owner.getLookControl().setLookAt(target,35,35);
        boolean underwaterTarget=inWater.test(target);
        if (underwaterTarget && (owner.tickCount%8==0 || owner.getNavigation().isDone())) {
            owner.getNavigation().moveTo(target,leader.getAsBoolean()?1.65:1.3);
        } else if (!underwaterTarget && !owner.getNavigation().isDone()) {
            // Follow from water at the shoreline, not onto the dry dock.
            owner.getNavigation().stop();
        }
        double targetY=underwaterTarget
            ? Mth.clamp(target.getY()+target.getBbHeight()*.45,owner.getY()-1.7,owner.getY()+1.7)
            : Mth.clamp(target.getY()-1.0,owner.getY()-1.2,owner.getY()+1.15);
        owner.getMoveControl().setWantedPosition(target.getX(),targetY,target.getZ(),
            leader.getAsBoolean()?1.65:1.3);
        // Water pathfinding alone can stall at the surface or next to a dock.
        // Apply bounded, collision-aware steering when there is a visible route.
        if (owner.isInWater() && owner.hasLineOfSight(target) && !meleeRange.test(target,0.55)) {
            Vec3 toward=new Vec3(target.getX()-owner.getX(),targetY-owner.getY(),target.getZ()-owner.getZ());
            if (toward.lengthSqr()>.04) {
                Vec3 velocity=owner.getDeltaMovement().scale(.78)
                    .add(toward.normalize().scale(leader.getAsBoolean()?.095:.065));
                double max=leader.getAsBoolean()?.44:.32;
                if (velocity.lengthSqr()>max*max) velocity=velocity.normalize().scale(max);
                BlockPos next=BlockPos.containing(owner.getX()+velocity.x*2.0,
                    owner.getY()+velocity.y*2.0,owner.getZ()+velocity.z*2.0);
                if (owner.level().getFluidState(next).is(FluidTags.WATER)
                        || owner.level().getFluidState(next.below()).is(FluidTags.WATER)) {
                    owner.setDeltaMovement(org.slavicmyths.combat.LargeMobClearance.steer(owner,velocity));
                    owner.hasImpulse =true;
                }
            }
        }
    }

    public static boolean pharaohkaTargetInWater(Monster owner,LivingEntity target) {
        BlockPos pos=target.blockPosition();
        return target.isInWaterOrBubble() || owner.level().getFluidState(pos.below()).is(FluidTags.WATER);
    }

    public static void pikePursuit(Monster owner,LivingEntity target,boolean wet,double distance) {
        owner.getLookControl().setLookAt(target,30,30);
        if(wet && owner.tickCount%6==0) owner.getNavigation().moveTo(target,1.45);
        if(wet && owner.hasLineOfSight(target) && distance>4){
            Vec3 toward=target.position().add(0,target.getBbHeight()*.5,0)
                .subtract(owner.position().add(0,owner.getBbHeight()*.5,0));
            if(toward.lengthSqr()>.01){
                Vec3 candidate=owner.getDeltaMovement().scale(.70).add(toward.normalize().scale(.08));
                if(candidate.lengthSqr()>.32*.32)candidate=candidate.normalize().scale(.32);
                BlockPos ahead=BlockPos.containing(owner.position().add(candidate.scale(3)));
                if(owner.level().getFluidState(ahead).is(FluidTags.WATER)){
                    owner.setDeltaMovement(org.slavicmyths.combat.LargeMobClearance.steer(owner,candidate));owner.hasImpulse =true;
                }
            }
        }
    }
}
