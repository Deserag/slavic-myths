package org.slavicmyths.badlands;

import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.kingdom.*;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class MalachiteKingdomGameTests {
    @GameTest(template="empty")
    public static void approvedGeometryAndRegistry(GameTestHelper h){
        var registry=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var structure=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","malachite_kingdom"));
        h.assertTrue(structure!=null&&structure.type()==MalachiteStructure.TYPE.get(),"registered kingdom");
        h.assertTrue(structure.biomes().size()==3,"all Badlands biomes");
        h.assertTrue(MalachiteGuard.TYPE.get()!=null,"guard registered");
        var p=MalachitePlan.get();var b=new MalachiteBuild();
        h.assertTrue(MalachitePopulation.residentCount()==20&&MalachitePopulation.guardCount()==4,"initial population");
        for(int x=58;x<135;x++)for(int z=104;z<148;z++)
            if(x==58||x==134||z==104||z==147)h.assertTrue(p.id(x,z,52)!=0,"palace foundation");
        for(var home:MalachitePlan.HOMES){
            int x=home.x(),y=home.y()+2,z=home.z();
            for(int bx:new int[]{x+2,x+5}){
                h.assertTrue(b.state(bx,z+8,y).is(Blocks.GREEN_BED)&&b.state(bx,z+8,y).getValue(BlockStateProperties.BED_PART)==BedPart.FOOT,"real bed foot");
                h.assertTrue(b.state(bx,z+9,y).is(Blocks.GREEN_BED)&&b.state(bx,z+9,y).getValue(BlockStateProperties.BED_PART)==BedPart.HEAD,"real bed head");
            }
            h.assertTrue(b.state(x+home.width()/2,z,y).is(Blocks.DARK_OAK_DOOR),"functional door");
        }
        h.assertTrue(b.state(50,20,1).is(Blocks.RAIL),"mine railway");
        var sun=org.slavicmyths.badlands.light.BadlandsLights.SUN_HEART.get();
        var coal=org.slavicmyths.badlands.light.BadlandsLights.GLOWING_COAL.get();
        for(int floor:new int[]{54,63,72}){
            int count=0;for(int x=61;x<=131;x++)for(int z=108;z<=144;z++)if(b.state(x,z,floor-1).is(sun))count++;
            h.assertTrue(count>=20,"palace floor lighting "+floor);
        }
        int arena=0;for(int x=66;x<=126;x++)for(int z=90;z<=144;z++)if(b.state(x,z,4).is(sun))arena++;
        h.assertTrue(arena>=25,"arena central floor lighting");
        int torches=0;
        for(int x=0;x<MalachitePlan.W;x++)for(int z=0;z<MalachitePlan.D;z++)for(int y=1;y<=MalachitePlan.H-1;y++)
            if(b.state(x,z,y).is(org.slavicmyths.badlands.light.BadlandsLights.FIRE_TORCH.get())&&b.state(x,z,y-1).is(coal))torches++;
        h.assertTrue(torches>=5,"existing fire torches on luminous coal pedestals");
        for(int i=1;i<20;i+=4){
            h.assertTrue(b.state(89,133-i,42-i).is(coal)||b.state(93,133-i,42-i).is(coal),"first descent edge light "+i);
            h.assertTrue(b.state(91,133-i,42-i).is(Blocks.STONE_BRICK_STAIRS),"first descent central stair");
        }
        for(int i=1;i<17;i+=4){
            h.assertTrue(b.state(97,112+i,21-i).is(coal)||b.state(101,112+i,21-i).is(coal),"second descent edge light "+i);
            h.assertTrue(b.state(99,112+i,21-i).is(Blocks.STONE_BRICK_STAIRS),"second descent central stair");
        }
        h.assertTrue(b.state(68,124,60).is(Blocks.LANTERN)&&b.state(68,124,61).is(Blocks.CHAIN),"supported hanging lantern");
        for(int[] a:MalachitePlan.GUARD_POINTS)h.assertTrue(p.standable(a[0],a[1],a[2]),"guard spawn floor");
        int supported=0;
        for(int x=0;x<MalachitePlan.W;x++)for(int z=0;z<MalachitePlan.D;z++)
            if(p.id(x,z,0)==0&&p.id(x,z,1)!=0){h.assertTrue(b.state(x,z,0).is(Blocks.STONE_BRICKS),"front buttress anchored");supported++;}
        h.assertTrue(supported==23,"all front supports repaired");
        int[][] points={{92,12,9},{100,40,19},{100,64,30},{100,86,41},{96,103,53},{96,117,54},{96,117,63},{96,117,72},{90,125,43},{94,116,5},{50,36,1},{132,36,1}};
        var visited=new BitSet(MalachitePlan.VOLUME);var queue=new ArrayDeque<Integer>();
        int start=MalachitePlan.key(92,12,9);visited.set(start);queue.add(start);
        while(!queue.isEmpty()){
            int k=queue.removeFirst(),y=k%MalachitePlan.H,z=k/MalachitePlan.H%MalachitePlan.D,x=k/(MalachitePlan.D*MalachitePlan.H);
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}})for(int ny:new int[]{y,y+1,y-1}){
                int nx=x+d[0],nz=z+d[1];
                if(nx<0||nx>=MalachitePlan.W||nz<0||nz>=MalachitePlan.D||!standable(b,nx,nz,ny)
                    ||ny>y&&!passable(b,x,z,y+2)||ny<y&&!passable(b,nx,nz,y+1))continue;
                int next=MalachitePlan.key(nx,nz,ny);if(!visited.get(next)){visited.set(next);queue.add(next);}
            }
        }
        for(int[] a:points)h.assertTrue(visited.get(MalachitePlan.key(a[0],a[1],a[2])),"approved route "+Arrays.toString(a));
        for(var home:MalachitePlan.HOMES)for(int x:new int[]{home.x()+4,home.x()+7})
            h.assertTrue(visited.get(MalachitePlan.key(x,home.z()+5,home.y()+2)),"furnished home reachable");
        h.succeed();
    }
    private static boolean passable(MalachiteBuild b,int x,int z,int y){
        var s=b.state(x,z,y);
        return s.isAir()||s.is(Blocks.DARK_OAK_DOOR)||s.is(Blocks.RAIL)||s.is(Blocks.GREEN_CARPET);
    }
    private static boolean standable(MalachiteBuild b,int x,int z,int y){
        return y>0&&y<MalachitePlan.H-1&&!passable(b,x,z,y-1)&&passable(b,x,z,y)&&passable(b,x,z,y+1);
    }
}
