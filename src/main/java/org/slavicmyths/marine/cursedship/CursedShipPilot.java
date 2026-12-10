package org.slavicmyths.marine.cursedship;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.ships.*;

/** Per-vessel transient state. No global ticking, pathfinding or chunk tickets. */
public final class CursedShipPilot {
    public static final int ACTIVE_RADIUS = 128;
    private static final int GRACE_TICKS = 100;
    private boolean stopped;
    private int farTicks, turnTicks;
    private double escapeSign=1D;
    private double desiredYaw = Double.NaN;
    public boolean stopped() { return stopped; }
    public void setStopped(boolean value) { stopped=value; }

    private static ServerPlayer nearest(ServerLevel world, FirstShipEntity ship, double radius) {
        ServerPlayer best=null;
        double distance=radius*radius;
        for (var player:world.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            double d=player.distanceToSqr(ship);
            if(d<=distance){distance=d;best=player;}
        }
        return best;
    }

    public boolean keepAlive(ServerLevel world, FirstShipEntity ship) {
        if(ship.tickCount%20==0) {
            if(nearest(world,ship,ACTIVE_RADIUS)==null) farTicks+=20;
            else farTicks=0;
        }
        if(farTicks>=GRACE_TICKS && !org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.protectFromVanish(ship))return false;
        org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.tick(world,ship);
        if(farTicks==0 && ship.tickCount%10==0) {
            double spread=Math.min(8,ship.modularConfiguration().width()/2D);
            world.sendParticles(ParticleTypes.SOUL,ship.getX(),ship.getY()+3,ship.getZ(),8,spread,2,spread,.015D);
        }
        return true;
    }

    public ShipRigidMotion.Control control(ServerLevel world,FirstShipEntity ship) {
        if(stopped || farTicks>0 || ship.tickCount<40 || org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.victorious(ship)) return ShipRigidMotion.Control.IDLE;
        if(Double.isNaN(desiredYaw))desiredYaw=ship.getYRot();
        if(turnTicks>0) {
            turnTicks--;
            return turnTicks>50 ? new ShipRigidMotion.Control(-.6D,0D)
                : new ShipRigidMotion.Control(0D,escapeSign*.4D);
        }
        if(ship.tickCount%40==0) {
            ServerPlayer target=nearest(world,ship,72);
            if(target!=null && target.getVehicle()!=null && target.distanceToSqr(ship)>28D*28D) {
                desiredYaw=Math.toDegrees(Math.atan2(-(target.getX()-ship.getX()),target.getZ()-ship.getZ()));
            } else if(ship.tickCount%240==0) {
                desiredYaw=ship.getYRot()+world.random.nextDouble()*70D-35D;
            }
        }
        double delta=ShipRigidMotion.wrapDegrees(desiredYaw-ship.getYRot());
        double rudder=Math.max(-.30D,Math.min(.30D,delta/60D));
        return new ShipRigidMotion.Control((Math.abs(delta)>30D?.12D:.48D)*(org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.engaged(ship)?.5D:1D),rudder);
    }

    public void blocked(){ if(turnTicks==0){turnTicks=90;escapeSign=-escapeSign;desiredYaw=Double.NaN;} }

    /** Loose drops are transported in the same local reference frame as deck walkers. */
    public static void carryItems(FirstShipEntity ship,double oldX,double oldY,double oldZ,float oldYaw) {
        if(!(ship.level() instanceof ServerLevel world))return;
        double r=ship.modularConfiguration().physicalRadius()+2D;
        for(var item:world.getEntitiesOfClass(ItemEntity.class,new AABB(oldX-r,oldY,oldZ-r,oldX+r,oldY+15,oldZ+r))) {
            var local=FirstShipHull.toLocal(item.getX(),item.getZ(),oldX,oldZ,oldYaw);
            for(int floor=0;floor<=2;floor++){
                double surface=oldY+ShipDeckContact.height(ship.modularConfiguration(),floor);
                if(Math.abs(item.getY()-surface)>.35D || !ShipDeckContact.supports(ship,local.x(),local.z(),floor))continue;
                var pos=FirstShipHull.toWorld(local.x(),local.z(),ship.getX(),ship.getZ(),ship.getYRot());
                ShipDynamicCollision.carryWithWorldCollision(item,ship,new Vec3(pos.x()-item.getX(),ship.getY()-oldY,pos.z()-item.getZ()));
                Vec3 velocity=item.getDeltaMovement();
                if(velocity.y<0)item.setDeltaMovement(velocity.x,0,velocity.z);
                item.setOnGround(true);
                item.fallDistance=0;
                break;
            }
        }
    }
}
