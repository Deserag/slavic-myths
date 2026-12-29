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
    private static final java.util.Map<ServerLevel,Preparation> PREPARING=new java.util.IdentityHashMap<>();
    private static final int APPROACH_TICKS=2400;

    /** Called only on the server thread; no world scan for ordinary item movement. */
    public static boolean hasActiveNear(ServerLevel world,AABB region) {
        for(var ship:ACTIVE)if(!ship.isRemoved() && ship.level()==world
                && ship.getBoundingBox().inflate(ship.modularConfiguration().physicalRadius()+3D,24,ship.modularConfiguration().physicalRadius()+3D).intersects(region))return true;
        return false;
    }
    private CursedShipEncounter() {}

    @SubscribeEvent public static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel world)||world.dimension()!=Level.OVERWORLD)return;
        var preparation=PREPARING.get(world);
        if(preparation!=null){preparation.step();return;}
        if(world.getDifficulty()==Difficulty.PEACEFUL || world.getGameTime()%INTERVAL!=0
                || world.random.nextInt(4)!=0)return;
        ACTIVE.removeIf(ship->ship.isRemoved());
        if(ACTIVE.stream().filter(ship->ship.level()==world).count()>=MAX_NATURAL_SHIPS)return;
        // At most two candidate players and one preparation per interval; no blocking chunk loads.
        int budget=2;
        for(var player:world.players()) {
            if(!player.isAlive() || player.isSpectator() || !world.getBiome(player.blockPosition()).is(BiomeTags.IS_OCEAN))continue;
            if(nearby(world,player.blockPosition(),SEPARATION)!=null)continue;
            if(budget--<=0)return;
            if(prepareAhead(world,player.blockPosition()))return;
        }
    }

    @SubscribeEvent public static void warm(net.neoforged.neoforge.event.level.LevelEvent.Load event){
        if(event.getLevel() instanceof ServerLevel world&&world.dimension()==Level.OVERWORLD)CursedShipHull.preparedPalette();
    }
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel world){var job=PREPARING.remove(world);if(job!=null)job.chunks.close();}
    }
    private static boolean prepareAhead(ServerLevel world,BlockPos origin){
        int minimum=Math.max(256,Math.min(640,(world.getServer().getPlayerList().getViewDistance()+8)*16));
        for(int i=0;i<ATTEMPTS;i++){
            double angle=world.random.nextDouble()*Math.PI*2;int radius=minimum+world.random.nextInt(49);
            var at=new BlockPos(origin.getX()+(int)(Math.cos(angle)*radius),world.getSeaLevel()-1,origin.getZ()+(int)(Math.sin(angle)*radius));
            if(!world.getWorldBorder().isWithinBounds(at.offset(96,0,96))||!world.getWorldBorder().isWithinBounds(at.offset(-96,0,-96)))continue;
            var generator=world.getChunkSource().getGenerator();
            if(!generator.getBiomeSource().getNoiseBiome(at.getX()>>2,world.getSeaLevel()>>2,at.getZ()>>2,world.getChunkSource().randomState().sampler()).is(BiomeTags.IS_OCEAN))continue;
            if(nearby(world,at,SEPARATION)!=null||!world.getEntitiesOfClass(FirstShipEntity.class,new AABB(at).inflate(125,40,125)).isEmpty())continue;
            PREPARING.put(world,new Preparation(world,at,world.random.nextInt(4)));return true;
        }
        return false;
    }
    private static FirstShipEntity createAt(ServerLevel world,BlockPos anchor,int turns){
        var ship=RaftContent.FIRST_SHIP.get().create(world);if(ship==null||!ship.initializeCursedShip(world,anchor,turns))return null;
        if(!world.addFreshEntity(ship))return null;ACTIVE.add(ship);
        if(!org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.populate(world,ship)||!org.slavicmyths.marine.cursedship.crew.CursedCrewSpawner.populate(world,ship)){
            org.slavicmyths.marine.cursedship.boss.HelmsmenEncounter.abort(world,ship);ship.discard();ACTIVE.remove(ship);return null;
        }
        return ship;
    }
    private static final class Preparation {
        final ServerLevel world;final BlockPos at;final int turns;final org.slavicmyths.worldgen.SiteChunks chunks;
        final java.util.List<net.minecraft.world.level.ChunkPos> footprint=new java.util.ArrayList<>();
        final long until;int cursor;FirstShipEntity ship;
        Preparation(ServerLevel world,BlockPos at,int turns){
            this.world=world;this.at=at;this.turns=turns;until=world.getGameTime()+APPROACH_TICKS;chunks=new org.slavicmyths.worldgen.SiteChunks(world);
            int minX=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE;
            for(var p:CursedShipHull.preparedPalette().keySet()){
                var q=FirstShipHull.toWorld(p.getX(),p.getZ(),at.getX()+.5,at.getZ()+.5,turns*90D);
                minX=Math.min(minX,(int)Math.floor(q.x())-2);maxX=Math.max(maxX,(int)Math.ceil(q.x())+2);
                minZ=Math.min(minZ,(int)Math.floor(q.z())-2);maxZ=Math.max(maxZ,(int)Math.ceil(q.z())+2);
            }
            for(int x=minX>>4;x<=maxX>>4;x++)for(int z=minZ>>4;z<=maxZ>>4;z++)footprint.add(new net.minecraft.world.level.ChunkPos(x,z));
        }
        void close(){PREPARING.remove(world,this);chunks.close();}
        void step(){
            try{
                if(world.getDifficulty()==Difficulty.PEACEFUL||world.getGameTime()>=until){close();return;}
                if(ship!=null){
                    if(ship.isRemoved()||world.players().stream().anyMatch(p->p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(ship)<=CursedShipPilot.ACTIVE_RADIUS*CursedShipPilot.ACTIVE_RADIUS))close();
                    return;
                }
                if(world.players().stream().noneMatch(p->p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(at.getCenter())<896*896)){close();return;}
                long deadline=System.nanoTime()+chunks.budgetNanos();
                while(cursor<footprint.size()&&System.nanoTime()<deadline){chunks.prefetch(footprint,cursor);if(!chunks.ready(footprint.get(cursor)))return;cursor++;}
                if(cursor<footprint.size())return;
                // Never finish a delayed preparation on top of an approaching player.
                if(world.players().stream().anyMatch(p->!p.isSpectator()&&p.distanceToSqr(at.getCenter())<160*160)){close();return;}
                int y=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,at.getX(),at.getZ())-1;var anchor=at.atY(y);
                if(!world.getFluidState(anchor).is(FluidTags.WATER)||nearby(world,anchor,SEPARATION)!=null){close();return;}
                ship=createAt(world,anchor,turns);if(ship==null)close();
            }catch(RuntimeException failure){com.mojang.logging.LogUtils.getLogger().warn("Cursed ship advance preparation stopped safely at {}",at,failure);close();}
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
