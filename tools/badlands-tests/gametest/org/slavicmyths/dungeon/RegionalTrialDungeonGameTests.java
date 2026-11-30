package org.slavicmyths.dungeon;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.BadlandsBlocks;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class RegionalTrialDungeonGameTests {
    @GameTest(template="empty")
    public static void paletteAndCommonFixtures(GameTestHelper h){
        var box=new DungeonPlan.Box(0,0,0,20,10,20,DungeonPlan.Kind.HALL,0);
        h.assertTrue(BadlandsBlocks.ALL.size()==34,"regional block count");
        h.assertTrue(DungeonBuild.sample(box,0,0,2,4,false).is(Blocks.SANDSTONE),"original desert wall");
        h.assertTrue(DungeonBuild.sample(box,0,0,2,4,true).is(BadlandsBlocks.get("terracotta_bricks")),"Badlands wall");
        h.assertTrue(DungeonBuild.sample(box,0,2,0,2,false).is(Blocks.SMOOTH_SANDSTONE),"original desert floor");
        h.assertTrue(DungeonBuild.sample(box,0,2,0,2,true).is(BadlandsBlocks.get("polished_terracotta")),"Badlands floor");
        h.assertTrue(DungeonBuild.sample(box,0,3,0,3,true).is(BadlandsBlocks.get("terracotta_mosaic")),"mosaic floor");
        for(boolean region:new boolean[]{false,true}){
            h.assertTrue(DungeonBuild.sample(box,1,2,2,2,region).isAir(),"interior must stay air");
            h.assertTrue(DungeonBuild.sample(box,2,3,2,3,region).is(Blocks.SOUL_LANTERN),"common lantern");
        }
        h.assertTrue(DungeonStructure.TYPE.get()!=DungeonStructure.BADLANDS_TYPE.get(),"separate registry IDs");
        h.succeed();
    }
}
