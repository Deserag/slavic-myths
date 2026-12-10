package org.slavicmyths.marine.cursedship;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slavicmyths.ships.*;

@EventBusSubscriber(modid="slavicmyths")
public final class CursedShipEncounter {
    private static final int INTERVAL=1200;
    private static final int SEPARATION=256;
    private static final int ATTEMPTS=8;
    private CursedShipEncounter() {}

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel world) || world.dimension()!=Level.OVERWORLD
                || world.getDifficulty()==Difficulty.PEACEFUL || world.getGameTime()%INTERVAL!=0
                || world.random.nextInt(4)!=0)return;
        // At most one successful natural spawn per interval. No chunk generation.
        for(var player:world.players()) {
            if(!player.isAlive() || player.isSpectator() || !world.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN))continue;
            if(nearby(world,player.blockPosition(),SEPARATION)!=null)continue;
            if(spawnNear(world,player.blockPosition(),true)!=null)return;
        }
    }

    public static FirstShipEntity nearby(ServerLevel world,BlockPos origin,int range) {
        return world.getEntitiesOfClass(FirstShipEntity.class,new AABB(origin).inflate(range),
                ship->ship.isCursedShip()&&!ship.isRemoved()).stream()
                .min(java.util.Comparator.comparingDouble(s->s.distanceToSqr(origin.getX()+.5D,origin.getY()+.5D,origin.getZ()+.5D))).orElse(null);
    }

    public static FirstShipEntity spawnNear(ServerLevel world,BlockPos origin,boolean natural) {
        if(world.dimension()!=Level.OVERWORLD)return null;
        if(natural && nearby(world,origin,SEPARATION)!=null)return null;
        for(int i=0;i<ATTEMPTS;i++){
            int radius=natural?48+world.random.nextInt(33):i==0?0:24+world.random.nextInt(25);
            double angle=world.random.nextDouble()*Math.PI*2;
            int x=origin.getX()+(int)(Math.cos(angle)*radius),z=origin.getZ()+(int)(Math.sin(angle)*radius);
            BlockPos probe=new BlockPos(x,world.getSeaLevel(),z);
            if(!world.hasChunkAt(probe))continue;
            int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)-1;
            BlockPos anchor=new BlockPos(x,y,z);
            if(!world.getFluidState(anchor).is(FluidTags.WATER)
                    || !world.getBiome(anchor).is(BiomeTags.IS_OCEAN))continue;
            // Do not overlap another moving ship (which has no physical world blocks).
            if(!world.getEntitiesOfClass(FirstShipEntity.class,new AABB(anchor).inflate(60,30,60)).isEmpty())continue;
            var ship=RaftContent.FIRST_SHIP.get().create(world);
            if(ship==null)return null;
            if(!ship.initializeCursedShip(world,anchor,world.random.nextInt(4)))continue;
            if(world.addFreshEntity(ship))return ship;
        }
        return null;
    }
}
