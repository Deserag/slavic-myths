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
    private static final int MAX_NATURAL_SHIPS=3;
    private static final java.util.Set<FirstShipEntity> ACTIVE=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** Called only on the server thread; no world scan for ordinary item movement. */
    public static boolean hasActiveNear(ServerLevel world,AABB region) {
        for(var ship:ACTIVE)if(!ship.isRemoved() && ship.level()==world
                && ship.getBoundingBox().inflate(ship.modularConfiguration().physicalRadius()+3D,24,ship.modularConfiguration().physicalRadius()+3D).intersects(region))return true;
        return false;
    }
    private CursedShipEncounter() {}

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel world) || world.dimension()!=Level.OVERWORLD
                || world.getDifficulty()==Difficulty.PEACEFUL || world.getGameTime()%INTERVAL!=0
                || world.random.nextInt(4)!=0)return;
        ACTIVE.removeIf(ship->ship.isRemoved());
        if(ACTIVE.stream().filter(ship->ship.level()==world).count()>=MAX_NATURAL_SHIPS)return;
        // At most two candidate players and one successful spawn per interval. No chunk generation.
        int budget=2;
        for(var player:world.players()) {
            if(!player.isAlive() || player.isSpectator() || !world.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN))continue;
            if(nearby(world,player.blockPosition(),SEPARATION)!=null)continue;
            if(budget--<=0)return;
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
            int radius=natural?76+world.random.nextInt(21):70+world.random.nextInt(17);
            double angle=world.random.nextDouble()*Math.PI*2;
            int x=origin.getX()+(int)(Math.cos(angle)*radius),z=origin.getZ()+(int)(Math.sin(angle)*radius);
            BlockPos probe=new BlockPos(x,world.getSeaLevel(),z);
            if(!world.hasChunkAt(probe))continue;
            int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z)-1;
            BlockPos anchor=new BlockPos(x,y,z);
            if(!world.getFluidState(anchor).is(FluidTags.WATER)
                    || natural && !world.getBiome(anchor).is(BiomeTags.IS_OCEAN))continue;
            // Do not overlap another moving ship (which has no physical world blocks).
            if(!world.getEntitiesOfClass(FirstShipEntity.class,new AABB(anchor).inflate(125,40,125)).isEmpty())continue;
            var ship=RaftContent.FIRST_SHIP.get().create(world);
            if(ship==null)return null;
            if(!ship.initializeCursedShip(world,anchor,world.random.nextInt(4)))continue;
            if(world.addFreshEntity(ship)){
                ACTIVE.add(ship);
                if(!org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.populate(world,ship)){
                    ship.discard();ACTIVE.remove(ship);continue;
                }
                if(!org.slavicmyths.marine.cursedship.crew.CursedCrewSpawner.populate(world,ship)){
                    org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.abort(world,ship);
                    ship.discard();ACTIVE.remove(ship);continue;
                }
                return ship;
            }
        }
        return null;
    }
}
