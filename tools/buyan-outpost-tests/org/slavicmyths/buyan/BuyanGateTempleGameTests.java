package org.slavicmyths.buyan;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class BuyanGateTempleGameTests {
    private static void require(boolean valid,String message) {
        if(!valid)throw new IllegalStateException(message);
    }

    @GameTest(template="empty",timeoutTicks=1200)
    public static void gateTempleActualPlacement(GameTestHelper helper) {
        var world=helper.getLevel();
        BlockPos test=helper.absolutePos(BlockPos.ZERO);
        // High, disposable fixture above the normal test terrain, not a city regeneration.
        BlockPos origin=new BlockPos(test.getX(),world.getMaxBuildHeight()-45,test.getZ());
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++)if(BuyanGateTemple.inside(x,z)){
            world.setBlock(origin.offset(x,0,z),BuyanGateTemple.plaza(x,z),2);
            for(int y=1;y<=33;y++)world.setBlock(origin.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        BlockPos obstruction=origin.offset(0,3,0);
        world.setBlock(obstruction,Blocks.DIAMOND_BLOCK.defaultBlockState(),2);
        require(BuyanGateTemple.placeAt(world,origin)!=null,"occupied space accepted");
        require(world.getBlockState(obstruction).is(Blocks.DIAMOND_BLOCK),"protected block overwritten");
        require(world.getBlockState(origin).is(Blocks.YELLOW_TERRACOTTA),"partial placement after failed preflight");
        world.setBlock(obstruction,Blocks.AIR.defaultBlockState(),2);
        String error=BuyanGateTemple.placeAt(world,origin);
        require(error==null,"placement failed: "+error);
        var plan=BuyanGateTemple.blueprint();
        for(var e:plan.entrySet())require(world.getBlockState(origin.offset(e.getKey())).equals(e.getValue()),"missing block "+e.getKey());
        for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}})for(int t=-1;t<=1;t++)for(int y=1;y<=4;y++)
            require(world.getBlockState(origin.offset(16*d[0]+t*d[1],y,16*d[1]+t*d[0])).isAir(),"blocked entrance");
        for(int[] flight:new int[][]{{0,11},{7,-12}})for(int i=0;i<7;i++)for(int x=flight[1];x<=flight[1]+1;x++){
            BlockPos stair=origin.offset(x,flight[0]+1+i,-8+i);
            require(world.getBlockState(stair).is(i==6?Blocks.SMOOTH_QUARTZ:Blocks.SMOOTH_QUARTZ_STAIRS),"missing staircase");
            require(world.getBlockState(stair.above()).isAir()&&world.getBlockState(stair.above(2)).isAir(),"blocked stair headroom");
        }
        for(int floor:new int[]{0,7,14}){
            final int h=floor;
            require(plan.entrySet().stream().filter(e->e.getKey().getY()>h&&e.getKey().getY()<=h+3&&e.getValue().is(Blocks.BOOKSHELF)).count()>=120,"missing library floor");
        }
        require(BuyanGateTemple.placeAt(world,origin)!=null,"second generation must not overwrite temple");
        // Remove fixture so later city tests cannot be affected.
        for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++)if(BuyanGateTemple.inside(x,z))
            for(int y=0;y<=33;y++)world.setBlock(origin.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        helper.succeed();
    }
}
