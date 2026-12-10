package org.slavicmyths.marine.cursedship.boss;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.slavicmyths.ships.*;
import org.slavicmyths.marine.cursedship.crew.DeckCrewBrain;

/** Authoritative deck-local locomotion. No vanilla navigation over empty world chunks. */
final class HelmsmanDeck {
    private final Helmsman mob;
    int floor;
    double x,z;
    private int refresh;
    private final ArrayDeque<BlockPos> route=new ArrayDeque<>();
    HelmsmanDeck(Helmsman mob){this.mob=mob;}
    void bind(FirstShipEntity ship,int floor,int x,int z){this.floor=floor;this.x=x;this.z=z;sync(ship);}
    void sync(FirstShipEntity ship){
        var p=FirstShipHull.toWorld(x,z,ship.getX(),ship.getZ(),ship.getYRot());
        mob.setPos(p.x(),ship.getY()+ShipDeckContact.height(ship.modularConfiguration(),floor)+.02,p.z());
        mob.setDeltaMovement(Vec3.ZERO);mob.setOnGround(true);mob.fallDistance=0;
    }
    static boolean fits(FirstShipEntity ship,int floor,int x,int z,boolean female){
        if(!DeckCrewBrain.walkable(ship,floor,x,z))return false;
        if(female)return true;
        var state=ship.serverMovingPalette().get(new BlockPos(x,(int)ShipDeckContact.height(ship.modularConfiguration(),floor)+2,z));
        return state==null||state.isAir();
    }
    static BlockPos find(FirstShipEntity ship,int wanted,int x,int z,boolean female){
        for(int f:new int[]{wanted,2,3,1,0})for(int r=0;r<=10;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++)
            if(Math.max(Math.abs(dx),Math.abs(dz))==r&&fits(ship,f,x+dx,z+dz,female))return new BlockPos(x+dx,f,z+dz);
        return null;
    }
    void shift(FirstShipEntity ship,LivingEntity target){
        var p=FirstShipHull.toLocal(target.getX(),target.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
        int wanted=2;
        double targetY=target.getY()-ship.getY();
        if(targetY<9D)wanted=1;
        else if(targetY>15D && p.z()<-ship.modularConfiguration().length()/2D+20D)wanted=3;
        if(mob.navigator()&&floor==wanted)wanted=floor==2?3:2;
        var cell=find(ship,wanted,p.x()>0?-4:4,wanted==3?-ship.modularConfiguration().length()/2+12:(int)Math.max(-22,Math.min(22,p.z())),mob.navigator());
        if(cell!=null){floor=cell.getY();x=cell.getX();z=cell.getZ();route.clear();sync(ship);}
    }
    void move(FirstShipEntity ship,LivingEntity target,double speed,boolean retreat){
        var p=FirstShipHull.toLocal(target.getX(),target.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
        double tx=p.x(),tz=p.z();
        if(retreat){double dx=x-tx,dz=z-tz,l=Math.max(.1,Math.hypot(dx,dz));tx=x+dx/l*7;tz=z+dz/l*7;}
        if(refresh--<=0){
            refresh=12;route.clear();
            BlockPos start=new BlockPos((int)Math.round(x),0,(int)Math.round(z)),goal=new BlockPos((int)Math.round(tx),0,(int)Math.round(tz));
            var queue=new ArrayDeque<BlockPos>();var prev=new HashMap<BlockPos,BlockPos>();queue.add(start);prev.put(start,start);BlockPos best=start;
            while(!queue.isEmpty()&&prev.size()<1500){
                var at=queue.remove();if(at.distSqr(goal)<best.distSqr(goal))best=at;if(at.equals(goal))break;
                for(var n:List.of(at.north(),at.south(),at.east(),at.west()))if(!prev.containsKey(n)&&fits(ship,floor,n.getX(),n.getZ(),mob.navigator())){prev.put(n,at);queue.add(n);}
            }
            for(var at=best;!at.equals(start);at=prev.get(at))route.addFirst(at);
        }
        if(!route.isEmpty()){
            var n=route.peek();double dx=n.getX()-x,dz=n.getZ()-z,l=Math.hypot(dx,dz);
            if(l<=speed){x=n.getX();z=n.getZ();route.remove();}else{x+=dx/l*speed;z+=dz/l*speed;}
        }
        sync(ship);
    }
}
