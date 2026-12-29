package org.slavicmyths.marine.cursedship;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter;
import org.slavicmyths.marine.cursedship.boss.Helmsman;
import org.slavicmyths.marine.cursedship.crew.CrewMember;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.ships.*;

/** Per-vessel transient state. No global ticking, pathfinding or chunk tickets. */
public final class CursedShipPilot {
    public static final int ACTIVE_RADIUS = 128;
    private static final int GRACE_TICKS = 100;
    private static final int APPROACH_TICKS = 2400;
    private boolean approached;
    private boolean stopped;
    private int farTicks, blockedTicks;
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
            else {farTicks=0;approached=true;}
        }
        // A newly prepared encounter may wait outside render distance for two minutes.
        // Once approached, the original short departure grace applies unchanged.
        if(!approached&&ship.tickCount<APPROACH_TICKS)return true;
        if(farTicks>=GRACE_TICKS && !org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.protectFromVanish(ship))return false;
        org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.tick(world,ship);
        if(farTicks==0 && ship.tickCount%10==0) {
            double spread=Math.min(8,ship.modularConfiguration().width()/2D);
            world.sendParticles(ParticleTypes.SOUL,ship.getX(),ship.getY()+3,ship.getZ(),8,spread,2,spread,.015D);
            var config=ship.modularConfiguration();
            // The phantom wake follows the real sides instead of a cloud in the middle.
            for(int z=-config.length()/2+5;z<=config.length()/2-5;z+=10){
                int beam=ShipHullVoxelLayout.halfBeam(config.structure(),z);
                for(int sign:new int[]{-1,1}){
                    var p=FirstShipHull.toWorld(sign*(beam+.6D),z,ship.getX(),ship.getZ(),ship.getYRot());
                    world.sendParticles(ParticleTypes.SOUL,p.x(),ship.getY()+.6D,p.z(),2,.3D,.4D,.3D,.008D);
                }
            }
        }
        return true;
    }

    public ShipRigidMotion.Control control(ServerLevel world,FirstShipEntity ship) {
        if(blockedTicks>0)blockedTicks--;
        if(stopped || farTicks>0 || ship.tickCount<40 || HelmsmenEncounter.victorious(ship)
                || HelmsmenEncounter.engaged(ship) || occupiedCorridor(world,ship) || blockedTicks>0) {
            desiredYaw=Double.NaN;
            return ShipRigidMotion.Control.IDLE;
        }
        if(Double.isNaN(desiredYaw))desiredYaw=ship.getYRot();
        // Patrol gently; never steer directly into a player or their boat.
        if(ship.tickCount%240==0)desiredYaw=ship.getYRot()+world.random.nextDouble()*24D-12D;
        double delta=ShipRigidMotion.wrapDegrees(desiredYaw-ship.getYRot());
        double rudder=Math.max(-.12D,Math.min(.12D,delta/90D));
        return new ShipRigidMotion.Control(Math.abs(delta)>15D?.08D:.22D,rudder);
    }

    /** Conservative local safety corridor includes the bow and a turning margin.
     * A deck visitor also anchors the encounter before combat begins. */
    private static boolean occupiedCorridor(ServerLevel world,FirstShipEntity ship) {
        var config=ship.modularConfiguration();
        double radius=config.physicalRadius()+6D;
        var region=new AABB(ship.getX()-radius,ship.getY()-2,ship.getZ()-radius,
                ship.getX()+radius,ship.getY()+50,ship.getZ()+radius);
        for(var e:world.getEntities(ship,region,entity->entity instanceof LivingEntity||entity instanceof Boat)) {
            if(!e.isAlive() || e.isSpectator())continue;
            if(e instanceof Helmsman h&&h.belongs(ship))continue;
            if(e instanceof CrewMember c&&c.crew().belongs(ship))continue;
            if(e instanceof FirstShipEntity)continue;
            var p=FirstShipHull.toLocal(e.getX(),e.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
            double margin=3D+Math.max(e.getBbWidth(),1D);
            if(Math.abs(p.x())<=config.width()/2D+margin
                    && Math.abs(p.z())<=config.length()/2D+19D+margin)return true;
        }
        for(var other:world.getEntitiesOfClass(FirstShipEntity.class,region.inflate(80,0,80))) {
            if(other==ship||other.isRemoved())continue;
            var otherConfig=other.modularConfiguration();
            double limit=radius+(otherConfig==null?10D:otherConfig.physicalRadius())+2D;
            if(Math.hypot(other.getX()-ship.getX(),other.getZ()-ship.getZ())<=limit)return true;
        }
        return false;
    }

    public void blocked(){blockedTicks=100;desiredYaw=Double.NaN;}

    /** Loose drops are transported in the same local reference frame as deck walkers. */
    public static void carryItems(FirstShipEntity ship,double oldX,double oldY,double oldZ,float oldYaw) {
        if(!(ship.level() instanceof ServerLevel world))return;
        double r=ship.modularConfiguration().physicalRadius()+2D;
        for(var item:world.getEntitiesOfClass(ItemEntity.class,new AABB(oldX-r,oldY,oldZ-r,oldX+r,oldY+24,oldZ+r))) {
            var local=FirstShipHull.toLocal(item.getX(),item.getZ(),oldX,oldZ,oldYaw);
            for(int floor=0;floor<=3;floor++){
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
