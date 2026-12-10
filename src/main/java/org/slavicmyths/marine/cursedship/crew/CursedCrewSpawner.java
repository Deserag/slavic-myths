package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.slavicmyths.ships.FirstShipEntity;

public final class CursedCrewSpawner {
    private static final int[][] POSTS={{2,-5,-16},{2,5,-16},{2,-5,-5},{2,5,-5},{2,-5,3},{2,5,3},{2,-4,18},{2,4,18},{3,-3,-27},{3,3,-27},{1,-4,4},{1,4,12}};
    private static final CrewRole[] ROLES={CrewRole.GUARD,CrewRole.CROSSBOWMAN,CrewRole.SWORDSMAN,CrewRole.SPEARMAN,CrewRole.ARCHER,CrewRole.CROSSBOWMAN,CrewRole.BOATSWAIN,CrewRole.SPEARMAN,CrewRole.ARCHER,CrewRole.GUARD,CrewRole.SWORDSMAN,CrewRole.SWORDSMAN};
    public static boolean populate(ServerLevel world,FirstShipEntity ship){return spawn(world,ship,0,POSTS.length)==POSTS.length;}
    public static void reinforce(ServerLevel world,FirstShipEntity ship){spawn(world,ship,2,6);}
    private static int spawn(ServerLevel world,FirstShipEntity ship,int first,int end){
        int added=0;
        var occupied=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(int i=first;i<end;i++){
            int floor=POSTS[i][0],x=POSTS[i][1],z=POSTS[i][2];
            net.minecraft.core.BlockPos chosen=null;
            for(int candidateFloor:new int[]{floor,2,1,3,0}){
                for(int r=0;r<=9&&chosen==null;r++)for(int dx=-r;dx<=r&&chosen==null;dx++)for(int dz=-r;dz<=r;dz++){
                    if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
                    var cell=new net.minecraft.core.BlockPos(x+dx,candidateFloor,z+dz);
                    if(occupied.contains(cell)||!DeckCrewBrain.walkable(ship,candidateFloor,cell.getX(),cell.getZ()))continue;
                    var pos=org.slavicmyths.ships.FirstShipHull.toWorld(cell.getX(),cell.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
                    double y=ship.getY()+org.slavicmyths.ships.ShipDeckContact.height(ship.modularConfiguration(),candidateFloor);
                    if(!world.getEntitiesOfClass(Mob.class,new AABB(pos.x()-.65,y,pos.z()-.65,pos.x()+.65,y+2.3,pos.z()+.65)).isEmpty())continue;
                    chosen=cell;break;
                }
                if(chosen!=null)break;
            }
            if(chosen==null)continue;occupied.add(chosen);
            CrewRole role=ROLES[i];
            Mob mob=role.ranged||i==10?CursedCrewContent.SKELETON.get().create(world):CursedCrewContent.DROWNED.get().create(world);
            if(mob==null)continue;
            role.equip(mob,i==0||i==6||i==9);
            ((CrewMember)mob).crew().bind(mob,ship,role,chosen.getY(),chosen.getX(),chosen.getZ());
            mob.setHealth(mob.getMaxHealth());if(world.addFreshEntity(mob))added++;
        }
        return added;
    }
    public static void carry(ServerLevel world,FirstShipEntity ship,double oldX,double oldY,double oldZ){
        double radius=ship.modularConfiguration().physicalRadius()+3D;
        for(var mob:world.getEntitiesOfClass(Mob.class,new AABB(oldX-radius,oldY-2,oldZ-radius,oldX+radius,oldY+24,oldZ+radius),
                m->m.isAlive()&&m instanceof CrewMember c&&c.crew().belongs(ship)))
            ((CrewMember)mob).crew().sync(mob,ship);
    }
    public static int count(ServerLevel world,FirstShipEntity ship){
        return world.getEntitiesOfClass(Mob.class,ship.getBoundingBox().inflate(ship.modularConfiguration().physicalRadius()+3D,24,ship.modularConfiguration().physicalRadius()+3D),
            m->m.isAlive()&&m instanceof CrewMember c&&c.crew().belongs(ship)).size();
    }
    private CursedCrewSpawner(){}
}
