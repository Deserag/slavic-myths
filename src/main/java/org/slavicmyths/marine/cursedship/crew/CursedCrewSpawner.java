package org.slavicmyths.marine.cursedship.crew;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.slavicmyths.ships.FirstShipEntity;

public final class CursedCrewSpawner {
    private static final int[][] POSTS={{1,-4,-10},{1,4,-10},{1,-4,-5},{1,4,-5},{1,-4,0},{1,4,0},{1,-3,6},{1,3,6},{2,-2,-10},{2,2,-10},{0,-3,-5},{0,3,5}};
    private static final CrewRole[] ROLES={CrewRole.GUARD,CrewRole.CROSSBOWMAN,CrewRole.SWORDSMAN,CrewRole.SPEARMAN,CrewRole.ARCHER,CrewRole.CROSSBOWMAN,CrewRole.BOATSWAIN,CrewRole.SPEARMAN,CrewRole.ARCHER,CrewRole.GUARD,CrewRole.SWORDSMAN,CrewRole.SWORDSMAN};
    public static void populate(ServerLevel world,FirstShipEntity ship){spawn(world,ship,0,POSTS.length);}
    public static void reinforce(ServerLevel world,FirstShipEntity ship){spawn(world,ship,2,6);}
    private static void spawn(ServerLevel world,FirstShipEntity ship,int first,int end){
        var occupied=new java.util.HashSet<net.minecraft.core.BlockPos>();
        for(int i=first;i<end;i++){
            int floor=POSTS[i][0],x=POSTS[i][1],z=POSTS[i][2];
            net.minecraft.core.BlockPos chosen=null;
            for(int r=0;r<=4&&chosen==null;r++)for(int dx=-r;dx<=r&&chosen==null;dx++)for(int dz=-r;dz<=r;dz++){
                var cell=new net.minecraft.core.BlockPos(x+dx,floor,z+dz);
                if(!occupied.contains(cell)&&DeckCrewBrain.walkable(ship,floor,cell.getX(),cell.getZ())){chosen=cell;break;}
            }
            if(chosen==null)continue;occupied.add(chosen);
            CrewRole role=ROLES[i];
            Mob mob=role.ranged||i==10?CursedCrewContent.SKELETON.get().create(world):CursedCrewContent.DROWNED.get().create(world);
            if(mob==null)continue;
            role.equip(mob,i==0||i==6||i==9);
            ((CrewMember)mob).crew().bind(mob,ship,role,floor,chosen.getX(),chosen.getZ());
            mob.setHealth(mob.getMaxHealth());world.addFreshEntity(mob);
        }
    }
    public static void carry(ServerLevel world,FirstShipEntity ship,double oldX,double oldY,double oldZ){
        for(var mob:world.getEntitiesOfClass(Mob.class,new AABB(oldX-22,oldY-2,oldZ-22,oldX+22,oldY+18,oldZ+22),
                m->m.isAlive()&&m instanceof CrewMember c&&c.crew().belongs(ship)))
            ((CrewMember)mob).crew().sync(mob,ship);
    }
    public static int count(ServerLevel world,FirstShipEntity ship){
        return world.getEntitiesOfClass(Mob.class,ship.getBoundingBox().inflate(24,18,24),
            m->m.isAlive()&&m instanceof CrewMember c&&c.crew().belongs(ship)).size();
    }
    private CursedCrewSpawner(){}
}
