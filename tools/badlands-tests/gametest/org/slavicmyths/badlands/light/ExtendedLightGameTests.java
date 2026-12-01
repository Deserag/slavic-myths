package org.slavicmyths.badlands.light;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class ExtendedLightGameTests {
    @GameTest(template="empty")
    public static void sourceRegistryAndRays(GameTestHelper h){
        var source=BlockPos.ZERO;
        for(int reach:new int[]{18,24,32}){
            var open=ExtendedLightGeometry.targets(source,reach,p->true);
            int offset=reach-14;
            h.assertTrue(open.contains(source.offset(offset,0,0))&&open.contains(source.offset(0,0,-offset))&&open.contains(source.offset(0,offset,0)),"axial target "+reach);
            h.assertTrue(open.stream().allMatch(p->Math.abs(p.getX())+Math.abs(p.getY())+Math.abs(p.getZ())<=offset),"bounded reach");
            h.assertTrue(open.size()<=52,"bounded node count");
            var wall=ExtendedLightGeometry.targets(source,reach,p->p.getX()!=2);
            h.assertTrue(wall.stream().noneMatch(p->p.getX()>=2),"no helper behind solid wall");
            var dry=ExtendedLightGeometry.targets(source,reach,p->p.getZ()!=-1);
            h.assertTrue(dry.stream().noneMatch(p->p.getZ()<0),"blocked ray");
        }
        h.assertTrue(BadlandsLights.reach(BadlandsLights.FIRE_TORCH.get().defaultBlockState())==18,"standing torch");
        h.assertTrue(BadlandsLights.reach(BadlandsLights.WALL_FIRE_TORCH.get().defaultBlockState())==18,"wall torch");
        h.assertTrue(BadlandsLights.reach(BadlandsLights.GLOWING_COAL.get().defaultBlockState())==24,"coal block");
        h.assertTrue(BadlandsLights.reach(BadlandsLights.SUN_HEART.get().defaultBlockState())==32,"sun heart");
        h.assertTrue(BadlandsLights.reach(BadlandsLights.MALACHITE_LAMP.get().defaultBlockState())==24,"malachite lamp reach");
        h.assertTrue(BadlandsLights.reach(BadlandsLights.MALACHITE_LIGHT_TILE.get().defaultBlockState())==18,"malachite tile reach");
        h.assertTrue(BadlandsLights.MALACHITE_LAMP.get().defaultBlockState().getLightEmission()==15,"lamp emission");
        h.assertTrue(BadlandsLights.MALACHITE_LIGHT_TILE.get().defaultBlockState().getLightEmission()==15,"tile emission");
        for(String id:List.of("fire_torch","glowing_coal_block","sun_heart","malachite_lamp","malachite_light_tile")){
            var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
            h.assertTrue(BuiltInRegistries.BLOCK.containsKey(key)&&BuiltInRegistries.ITEM.containsKey(key),"registered "+id);
        }
        h.assertTrue(BadlandsLights.NODE.get().asItem()==Items.AIR,"helper has no item");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=120)
    public static void sharedNodesAndCleanup(GameTestHelper h){
        var w=h.getLevel();
        // Entire 11x3x3 sealed tunnel fits the 12x6x12 empty test template.
        // Two floor torches four blocks from the common node. All other rays blocked.
        for(int x=0;x<=10;x++)for(int y=1;y<=3;y++)for(int z=4;z<=6;z++){
            boolean edge=x==0||x==10||y!=2||z!=5;
            w.setBlock(h.absolutePos(new BlockPos(x,y,z)),(edge?net.minecraft.world.level.block.Blocks.STONE:net.minecraft.world.level.block.Blocks.CAVE_AIR).defaultBlockState(),3);
        }
        var a=h.absolutePos(new BlockPos(1,2,5));
        var b=h.absolutePos(new BlockPos(9,2,5));
        var node=h.absolutePos(new BlockPos(5,2,5));
        // Use the world X/Z orientation chosen by GameTest, preserving distance.
        w.setBlock(a,BadlandsLights.FIRE_TORCH.get().defaultBlockState(),3);
        w.setBlock(b,BadlandsLights.FIRE_TORCH.get().defaultBlockState(),3);
        h.runAfterDelay(20,()->{
            h.assertTrue(w.getBlockState(node).is(BadlandsLights.NODE.get()),"shared light node created");
            h.assertTrue(w.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,node)==15,"helper contributes real block light");
            w.removeBlock(a,false);
        });
        h.runAfterDelay(40,()->{
            h.assertTrue(w.getBlockState(node).is(BadlandsLights.NODE.get()),"second source keeps shared node alive");
            w.removeBlock(b,false);
        });
        h.runAfterDelay(65,()->{
            h.assertTrue(w.getBlockState(node).is(net.minecraft.world.level.block.Blocks.CAVE_AIR),"restore original cave air");
            h.assertTrue(w.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,node)==0,"no ghost light after final removal");
            h.succeed();
        });
    }
}
