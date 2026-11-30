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
        for(String id:List.of("fire_torch","glowing_coal_block","sun_heart")){
            var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",id);
            h.assertTrue(BuiltInRegistries.BLOCK.containsKey(key)&&BuiltInRegistries.ITEM.containsKey(key),"registered "+id);
        }
        h.assertTrue(BadlandsLights.NODE.get().asItem()==Items.AIR,"helper has no item");
        h.succeed();
    }
}
