package org.slavicmyths.marine.cursedship.crew;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.marine.MarineEncounterSpawns;
import org.slavicmyths.ships.*;

/** Server-owned local deck coordinates. Vanilla pathfinding cannot see a detached hull. */
public final class DeckCrewBrain {
    private UUID owner;
    private CrewRole role;
    private int floor, cooldown, retarget;
    private int aimTicks;
    private double x,z;
    private LivingEntity target;
    private BlockPos patrol;
    private final ArrayDeque<BlockPos> route=new ArrayDeque<>();
    public boolean bound(){return owner!=null;}
    public boolean belongs(FirstShipEntity ship){return owner!=null&&owner.equals(ship.getUUID());}
    public void bind(Mob mob,FirstShipEntity ship,CrewRole role,int floor,int x,int z){
        owner=ship.getUUID();this.role=role;this.floor=floor;this.x=x;this.z=z;
        mob.setNoAi(true);mob.setNoGravity(true);mob.setCanPickUpLoot(false);mob.setPersistenceRequired();
        sync(mob,ship);
    }
    public void sync(Mob mob,FirstShipEntity ship){
        var pos=FirstShipHull.toWorld(x,z,ship.getX(),ship.getZ(),ship.getYRot());
        mob.setPos(pos.x(),ship.getY()+ShipDeckContact.height(ship.modularConfiguration(),floor)+.02D,pos.z());
        mob.setDeltaMovement(Vec3.ZERO);mob.setOnGround(true);mob.fallDistance=0;
    }
    public static boolean walkable(FirstShipEntity ship,int floor,int x,int z){
        if(!ShipDeckContact.supports(ship,x,z,floor))return false;
        int y=(int)ShipDeckContact.height(ship.modularConfiguration(),floor);
        var palette=ship.serverMovingPalette();
        if(palette==null)return false;
        for(int i=0;i<2;i++){var block=palette.get(new BlockPos(x,y+i,z));if(block!=null&&!block.isAir())return false;}
        return true;
    }
    private static BlockPos cell(double x,double z){return new BlockPos((int)Math.round(x),0,(int)Math.round(z));}
    public static boolean visible(FirstShipEntity ship,Vec3 a,Vec3 b){
        var palette=ship.serverMovingPalette();
        if(palette==null)return false;
        // Sample in the detached hull's actual local block space, not empty world chunks.
        int steps=Math.max(1,(int)Math.ceil(a.distanceTo(b)*4));
        for(int i=1;i<steps;i++){
            Vec3 v=a.lerp(b,i/(double)steps);
            var p=FirstShipHull.toLocal(v.x,v.z,ship.getX(),ship.getZ(),ship.getYRot());
            var state=palette.get(new BlockPos((int)Math.round(p.x()),(int)Math.floor(v.y-ship.getY()),(int)Math.round(p.z())));
            if(state!=null&&!state.isAir()&&!state.getCollisionShape(ship.level(),ship.blockPosition()).isEmpty())return false;
        }
        return true;
    }
    public void tick(Mob mob){
        if(!(mob.level() instanceof ServerLevel world))return;
        if(!(world.getEntity(owner) instanceof FirstShipEntity ship)||ship.isRemoved()||!ship.isCursedShip()){mob.discard();return;}
        if(cooldown>0)cooldown--;
        if(retarget--<=0 || target!=null&&!target.isAlive()){
            retarget=20+mob.getRandom().nextInt(10);
            target=pickTarget(mob,ship,world);
            BlockPos destination=null;
            if(target!=null){
                var local=FirstShipHull.toLocal(target.getX(),target.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
                if(Math.abs(target.getY()-mob.getY())<2.6D)destination=cell(local.x(),local.z());
                else if(role.ranged && floor==1)destination=cell(local.x(),local.z());
            }
            if(destination==null){
                if(patrol==null||cell(x,z).equals(patrol))patrol=cell(x+mob.getRandom().nextInt(11)-5,z+mob.getRandom().nextInt(13)-6);
                destination=patrol;
            }
            route.clear();route.addAll(path(ship,cell(x,z),destination));
        }
        if(target!=null&&target.isAlive()){
            double distance=mob.distanceTo(target);
            if(distance<=role.reach && mob.hasLineOfSight(target)&&visible(ship,mob.getEyePosition(),target.getEyePosition())){
                mob.lookAt(target,30F,30F);mob.setAggressive(true);
                if(role.ranged && cooldown<=20){
                    if(!mob.isUsingItem())mob.startUsingItem(InteractionHand.MAIN_HAND);
                    aimTicks++;
                }
                if(role==CrewRole.GUARD && cooldown>5 && !mob.isUsingItem())mob.startUsingItem(InteractionHand.OFF_HAND);
                if(cooldown==0 && (!role.ranged||aimTicks>=20)){
                    mob.stopUsingItem();org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.engage(ship);attack(mob,target);cooldown=role.cooldown;aimTicks=0;
                }
                sync(mob,ship);return;
            }
        }
        mob.setAggressive(false);if(mob.isUsingItem())mob.stopUsingItem();aimTicks=0;
        if(!route.isEmpty()){
            BlockPos next=route.peek();
            double dx=next.getX()-x,dz=next.getZ()-z,d=Math.hypot(dx,dz);
            if(d<.13D){x=next.getX();z=next.getZ();route.remove();}
            else {
                x+=dx/d*.12D;z+=dz/d*.12D;
                float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz))+ship.getYRot();
                mob.setYRot(yaw);mob.setYHeadRot(yaw);mob.yBodyRot=yaw;
            }
        }
        sync(mob,ship);
    }
    private LivingEntity pickTarget(Mob mob,FirstShipEntity ship,ServerLevel world){
        LivingEntity best=null;double score=32D*32D;
        for(var player:world.players()){
            if(!player.isAlive()||player.isSpectator()||player.isCreative())continue;
            double d=mob.distanceToSqr(player);
            if(d<score){score=d;best=player;}
        }
        for(var boss:world.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(28),MarineEncounterSpawns::isMarineBoss)){
            if(!boss.isAlive())continue;double d=mob.distanceToSqr(boss);
            if(d<score){score=d;best=boss;}
        }
        return best;
    }
    private List<BlockPos> path(FirstShipEntity ship,BlockPos start,BlockPos goal){
        var queue=new ArrayDeque<BlockPos>();var prev=new HashMap<BlockPos,BlockPos>();
        queue.add(start);prev.put(start,start);BlockPos best=start;
        while(!queue.isEmpty()&&prev.size()<1000){
            BlockPos at=queue.remove();
            if(at.distSqr(goal)<best.distSqr(goal))best=at;
            if(at.equals(goal))break;
            for(var next:List.of(at.north(),at.south(),at.east(),at.west())){
                if(prev.containsKey(next)||!walkable(ship,floor,next.getX(),next.getZ()))continue;
                prev.put(next,at);queue.add(next);
            }
        }
        var result=new ArrayList<BlockPos>();
        for(BlockPos at=best;!at.equals(start);at=prev.get(at))result.add(at);
        Collections.reverse(result);return result;
    }
    private void attack(Mob mob,LivingEntity target){
        mob.swing(InteractionHand.MAIN_HAND);
        if(!role.ranged){mob.doHurtTarget(target);return;}
        Arrow arrow=new Arrow(mob.level(),mob,new ItemStack(Items.ARROW),mob.getMainHandItem());
        double dx=target.getX()-mob.getX(),dz=target.getZ()-mob.getZ();
        arrow.setBaseDamage(role==CrewRole.CROSSBOWMAN?3D:2D);
        arrow.shoot(dx,target.getY(.5)-arrow.getY()+Math.hypot(dx,dz)*.12D,dz,role==CrewRole.CROSSBOWMAN?2.4F:1.6F,4F);
        arrow.pickup=net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        mob.level().addFreshEntity(arrow);
        mob.playSound(role==CrewRole.CROSSBOWMAN?SoundEvents.CROSSBOW_SHOOT:SoundEvents.SKELETON_SHOOT,.8F,1F);
    }
}
