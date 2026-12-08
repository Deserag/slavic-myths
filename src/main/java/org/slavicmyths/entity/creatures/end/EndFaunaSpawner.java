package org.slavicmyths.entity.creatures.end;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import java.util.EnumMap;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Independent common and biome-specialist spawn cycles; never requests unloaded chunks. */
public final class EndFaunaSpawner {
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel world)||!world.dimension().equals(Level.END)||!world.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING))return;
        long time=world.getGameTime();
        boolean common=time%EndFlightRules.SPAWN_INTERVAL==0,specialist=time%EndFlightRules.SPECIALIST_INTERVAL==0;
        if(!common&&!specialist)return;
        for(var player:world.players()){
            if(player.isSpectator()||!player.isAlive()||!EndFlightRules.outer(player.getX(),player.getZ()))continue;
            if(common)attempt(world,player,false);
            if(specialist)attempt(world,player,true);
        }
    }
    private static void attempt(ServerLevel world,ServerPlayer player,boolean specialist){
        var rng=world.getRandom();
        AABB area=new AABB(player.getX()-112,world.getMinBuildHeight(),player.getZ()-112,
                player.getX()+112,world.getMaxBuildHeight(),player.getZ()+112);
        var nearby=world.getEntitiesOfClass(EndFlyingCreature.class,area,EndFlyingCreature::isAlive);
        if(nearby.size()>=EndFlightRules.LOCAL_CAP)return;
        var counts=new EnumMap<EndFaunaSpecies,Integer>(EndFaunaSpecies.class);
        for(var mob:nearby)counts.merge(mob.kind(),1,Integer::sum);
        boolean peaceful=world.getDifficulty()==Difficulty.PEACEFUL;
        // Retry unsuitable terrain, but roll the chance only once per cycle.
        EndFaunaSpecies chosen=null;
        for(int trial=0;trial<EndFlightRules.SEARCH_TRIALS;trial++){
            double angle=rng.nextDouble()*Math.PI*2;
            double distance=EndFlightRules.SPAWN_MIN_RADIUS+rng.nextDouble()*(EndFlightRules.SPAWN_MAX_RADIUS-EndFlightRules.SPAWN_MIN_RADIUS);
            int x=Mth.floor(player.getX()+Math.cos(angle)*distance),z=Mth.floor(player.getZ()+Math.sin(angle)*distance);
            if(!EndFlightRules.outer(x,z)||!world.hasChunkAt(new BlockPos(x,64,z)))continue;
            int floor=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            String biome=biomeAt(world,new BlockPos(x,Math.max(floor,55),z));
            if(chosen==null){
                var eligible=java.util.Arrays.stream(EndFaunaSpecies.values())
                    .filter(k->EndFlightRules.eligible(k,biome,specialist,peaceful,nearby.size(),counts.getOrDefault(k,0))).toList();
                if(eligible.isEmpty())continue;
                int roll=rng.nextInt(eligible.stream().mapToInt(k->k.weight).sum());
                for(var k:eligible){roll-=k.weight;if(roll<0){chosen=k;break;}}
                if(chosen==null)return;
                if(specialist&&rng.nextInt(100)>=chosen.specialistChance())return;
            }
            if(!EndFlightRules.eligible(chosen,biome,specialist,peaceful,nearby.size(),counts.getOrDefault(chosen,0)))continue;
            int count=EndFlightRules.available(nearby.size(),counts.getOrDefault(chosen,0),chosen);
            if(spawnGroup(world,player,chosen,count,x,z,floor)>0)return;
        }
    }
    private static String biomeAt(ServerLevel world,BlockPos pos){
        return world.getBiome(pos).unwrapKey().map(k->k.location().toString()).orElse("");
    }
    private static int spawnGroup(ServerLevel world,ServerPlayer player,EndFaunaSpecies kind,int count,int x,int z,int floor){
        var rng=world.getRandom();
        int spawned=0;
        double y=EndFlightRules.altitude(Math.max(kind.flightMin(),Math.max(floor+9,player.getY()+rng.nextInt(21)-10)),world.getMaxBuildHeight(),kind.height);
        for(int i=0;i<count;i++){
            double spacing=kind.aquatic()?1.5:Math.max(4,kind.width+1.5);
            double sx=x+.5+(i==0?0:Math.cos(i*2.4)*spacing),sz=z+.5+(i==0?0:Math.sin(i*2.4)*spacing);
            double sy=y+i*.7;
            if(kind.ground()){
                BlockPos column=BlockPos.containing(sx,64,sz);
                if(!world.hasChunkAt(column))continue;
                sy=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column.getX(),column.getZ());
                BlockPos feet=BlockPos.containing(sx,sy,sz),support=feet.below();
                if(sy<EndFlightRules.MIN_Y||!world.getFluidState(feet).isEmpty()||!world.getBlockState(support).isFaceSturdy(world,support,net.minecraft.core.Direction.UP))continue;
            }
            if(kind.aquatic()){
                BlockPos col=BlockPos.containing(sx,64,sz);
                if(!world.hasChunkAt(col))continue;
                int top=world.getHeight(Heightmap.Types.MOTION_BLOCKING,col.getX(),col.getZ());
                boolean found=false;
                for(int depth=1;depth<=12;depth++){
                    BlockPos wet=new BlockPos(col.getX(),top-depth,col.getZ());
                    if(world.getFluidState(wet).is(net.minecraft.tags.FluidTags.WATER)){sy=wet.getY()+.1;found=true;break;}
                }
                if(!found)continue;
            }
            if(kind.biome()!=null&&!world.getBiome(BlockPos.containing(sx,kind.ground()||kind.aquatic()?sy:Math.max(floor,55),sz)).unwrapKey().map(k->k.location().toString()).orElse("").equals("slavicmyths:"+kind.biome()))continue;
            boolean nearPlayer=false;
            for(var p:world.players())if(!p.isSpectator()&&p.isAlive()){
                double dx=p.getX()-sx,dz=p.getZ()-sz;
                if(dx*dx+dz*dz<EndFlightRules.SPAWN_MIN_RADIUS*EndFlightRules.SPAWN_MIN_RADIUS){nearPlayer=true;break;}
            }
            if(nearPlayer)continue;
            var mob=EndFaunaContent.type(kind).create(world);
            if(mob==null)continue;
            mob.moveTo(sx,sy,sz,rng.nextFloat()*360F,0);
            AABB box=mob.getBoundingBox();
            boolean loaded=true;
            for(int cx=Mth.floor(box.minX)>>4;cx<=Mth.floor(box.maxX)>>4;cx++)
                for(int cz=Mth.floor(box.minZ)>>4;cz<=Mth.floor(box.maxZ)>>4;cz++)
                    if(!world.hasChunkAt(new BlockPos(cx<<4,Mth.floor(sy),cz<<4)))loaded=false;
            if(!loaded||sy+kind.height>=world.getMaxBuildHeight()||!EndFlightRules.outer(sx,sz)||!world.noCollision(mob,box)||!world.getWorldBorder().isWithinBounds(box))continue;
            mob.finalizeSpawn(world,world.getCurrentDifficultyAt(mob.blockPosition()),MobSpawnType.NATURAL,null);
            if(world.addFreshEntity(mob))spawned++;
        }
        return spawned;
    }
    private EndFaunaSpawner(){}
}
