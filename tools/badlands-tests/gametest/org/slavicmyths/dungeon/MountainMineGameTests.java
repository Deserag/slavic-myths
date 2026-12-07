package org.slavicmyths.dungeon;

import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.mine.*;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class MountainMineGameTests {
    @GameTest(template="empty")
    public static void registryAndSeededGeometry(GameTestHelper h){
        var registry=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var structure=registry.get(ResourceLocation.fromNamespaceAndPath("slavicmyths","badlands_mountain_mine"));
        h.assertTrue(structure!=null&&structure.type()==MountainMineStructure.TYPE.get(),"registered mine");
        h.assertTrue(structure.biomes().size()==3,"all three Badlands biomes");
        h.assertTrue(MountainMineBlocks.ALL.size()==11,"mountain mine blocks registered");
        h.assertTrue(MountainMineBlocks.get("luminous_dripstone_base").defaultBlockState().getLightEmission()==12,"luminous support");
        var variants=EnumSet.noneOf(MountainMinePlan.Variant.class);
        for(long seed=0;seed<128;seed++){
            var p=new MountainMinePlan(seed);var q=new MountainMinePlan(seed);
            variants.add(p.variant);
            h.assertTrue(p.rooms.equals(q.rooms)&&p.passages.equals(q.passages),"deterministic geometry");
            for(var room:p.rooms){
                var column=p.column(room.x(),room.z(),0);
                h.assertTrue(column!=null&&column.roof()-column.floor()>=4,"open room center");
                h.assertTrue(Math.abs(room.x())+room.rx()+2<=MountainMinePlan.RADIUS&&Math.abs(room.z())+room.rz()+2<=MountainMinePlan.RADIUS,"piece bounds");
            }
            for(var passage:p.passages)for(int i=0;i<=100;i++){
                double t=i/100.0;
                int x=(int)Math.round(passage.a().x()+(passage.b().x()-passage.a().x())*t);
                int z=(int)Math.round(passage.a().z()+(passage.b().z()-passage.a().z())*t);
                h.assertTrue(p.column(x,z,0)!=null,"connected passage");
            }
        }
        h.assertTrue(variants.size()==3,"all variants reachable");
        for(long seed=0;seed<8;seed++){
            var plan=new MountainMinePlan(seed);int lairLights=0,otherLights=0;
            for(int x=-MountainMinePlan.RADIUS;x<=MountainMinePlan.RADIUS;x++)for(int z=-MountainMinePlan.RADIUS;z<=MountainMinePlan.RADIUS;z++){
                var column=plan.column(x,z,0);
                var light=MountainMinePiece.floorLight(plan,x,z,column);
                if(light==null)continue;
                h.assertTrue(column!=null&&light.getLightEmission()==15,"valid floor light");
                if(column.zone()==MountainMinePlan.Zone.LAIR){
                    h.assertTrue(light.is(org.slavicmyths.badlands.light.BadlandsLights.SUN_HEART.get()),"lair uses sun heart");lairLights++;
                }else otherLights++;
            }
            h.assertTrue(lairLights>=30&&otherLights>=20,"distributed mine lighting");
        }
        h.succeed();
    }
}
