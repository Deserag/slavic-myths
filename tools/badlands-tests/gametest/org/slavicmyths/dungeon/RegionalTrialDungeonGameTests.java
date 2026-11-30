package org.slavicmyths.dungeon;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biomes;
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
    @GameTest(template="empty")
    public static void regionalNaturalRegistration(GameTestHelper h){
        var registry=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var badlands=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_trial_dungeon"));
        var desert=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","desert_trial_dungeon"));
        h.assertTrue(badlands!=null&&desert!=null,"both natural structure IDs must load");
        h.assertTrue(badlands.type()==DungeonStructure.BADLANDS_TYPE.get(),"Badlands codec");
        h.assertTrue(desert.type()==DungeonStructure.TYPE.get(),"desert codec");
        var biomes=badlands.biomes();
        h.assertTrue(biomes.size()==3,"exactly three Badlands biomes");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.BADLANDS)),"ordinary Badlands");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.WOODED_BADLANDS)),"wooded Badlands");
        h.assertTrue(biomes.stream().anyMatch(b->b.is(Biomes.ERODED_BADLANDS)),"eroded Badlands");
        h.assertTrue(desert.biomes().stream().anyMatch(b->b.is(Biomes.DESERT)),"existing desert biome");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void sharedGatesAndRegionPersistence(GameTestHelper h){
        var plan=DungeonPlan.create(12345L,4);
        var stair=plan.boxes.stream().filter(b->b.kind()==DungeonPlan.Kind.STAIR_DESCENT).findFirst().orElseThrow();
        int steps=0,gates=0;
        for(int x=stair.x0();x<=stair.x1();x++)for(int z=stair.z0();z<=stair.z1();z++){
            int u=DungeonPlan.stairU(stair,x,z),v=DungeonPlan.stairV(stair,x,z);
            int y=DungeonPlan.stairY(stair,u);
            if(u>=1&&u<=DungeonPlan.PITCH&&Math.abs(v)<2){
                h.assertTrue(DungeonBuild.sample(stair,6,x,y,z,true).is(BadlandsBlocks.get("polished_terracotta_stairs")),"regional stairs");
                h.assertTrue(DungeonBuild.sample(stair,6,x,y,z,false).is(Blocks.SMOOTH_SANDSTONE_STAIRS),"desert stairs");
                steps++;
            }
            for(int gy=y+1;gy<=y+3;gy++)if(DungeonPlan.stairGate(stair,x,gy,z)){
                h.assertTrue(DungeonBuild.sample(stair,6,x,gy,z,true).equals(DungeonBuild.sample(stair,6,x,gy,z,false)),"same gate geometry");
                h.assertTrue(DungeonBuild.sample(stair,6,x,gy,z,true).is(Blocks.IRON_BARS),"common gate");
                gates++;
            }
        }
        h.assertTrue(steps>0&&gates>0,"test covered stairs and gates");
        for(boolean region:new boolean[]{false,true}){
            var piece=new DungeonPiece(plan,BlockPos.ZERO,plan.top()+4,region);
            var tag=new CompoundTag();
            piece.addAdditionalSaveData(null,tag);
            h.assertTrue(tag.getBoolean("BadlandsPalette")==region,"region saved");
            h.assertTrue(tag.getLong("Seed")==plan.seed&&tag.getInt("Floors")==4&&tag.getInt("PlanVersion")==plan.version,"shared plan saved");
        }
        h.succeed();
    }
}
