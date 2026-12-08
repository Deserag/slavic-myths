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
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Bounded air spawn trials near players, including vanilla outer islands and actual void.
 * Native land spawn lists are deliberately not used for giant airborne bodies. */
public final class EndFaunaSpawner {
    public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel world)||!world.dimension().equals(Level.END)||world.getGameTime()%100!=0||!world.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING))return;
        for(var player:world.players()){
            if(player.isSpectator()||!player.isAlive()||!EndFlightRules.outer(player.getX(),player.getZ()))continue;
            attempt(world,player);
        }
    }
    private static void attempt(ServerLevel world,ServerPlayer player){
        var rng=world.getRandom();
        var nearby=world.getEntitiesOfClass(EndFlyingCreature.class,player.getBoundingBox().inflate(112),EndFlyingCreature::isAlive);
        if(nearby.size()>=EndFlightRules.LOCAL_CAP)return;
        double angle=rng.nextDouble()*Math.PI*2;
        double distance=EndFlightRules.SPAWN_MIN_RADIUS+rng.nextDouble()*(EndFlightRules.SPAWN_MAX_RADIUS-EndFlightRules.SPAWN_MIN_RADIUS);
        int x=Mth.floor(player.getX()+Math.cos(angle)*distance),z=Mth.floor(player.getZ()+Math.sin(angle)*distance);
        if(!EndFlightRules.outer(x,z)||!world.hasChunkAt(new BlockPos(x,64,z)))return;
        int floor=world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        var biome=world.getBiome(new BlockPos(x,Math.max(floor,55),z)).unwrapKey().map(k->k.location().toString()).orElse("");
        var eligible=java.util.Arrays.stream(EndFaunaSpecies.values()).filter(k->k.biome()==null||biome.equals("slavicmyths:"+k.biome())).filter(k->!k.predator()||world.getDifficulty()!=Difficulty.PEACEFUL).toList();
        int roll=rng.nextInt(eligible.stream().mapToInt(k->k.weight).sum());
        EndFaunaSpecies kind=eligible.getFirst();
        for(var k:eligible){roll-=k.weight;if(roll<0){kind=k;break;}}
        int same=0;for(var e:nearby)if(e.kind()==kind)same++;
        int count=EndFlightRules.available(nearby.size(),same,kind);
        if(count==0)return;
        double y=EndFlightRules.altitude(Math.max(kind.flightMin(),Math.max(floor+9,player.getY()+rng.nextInt(21)-10)),world.getMaxBuildHeight(),kind.height);
        for(int i=0;i<count;i++){
            double spacing=Math.max(4,kind.width+1.5);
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
            world.addFreshEntity(mob);
        }
    }
    private EndFaunaSpawner(){}
}
