package org.slavicmyths.badlands;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.temple.*;
import static org.slavicmyths.badlands.temple.BasiliskTemplePlan.Material.*;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class BasiliskTempleGameTests {
    @GameTest(template="empty")
    public static void templeGeometryAndCaches(GameTestHelper h){
        var p=new BasiliskTemplePlan(42L);var q=new BasiliskTemplePlan(42L);
        h.assertTrue(p.caches.size()==6,"six chests");
        var kinds=new HashSet<String>();
        for(var c:p.caches){
            kinds.add(c.loot());
            h.assertTrue(p.at(c.x(),c.y(),c.z())==CHEST,"cache block");
            h.assertTrue(p.at(c.x(),c.y()+1,c.z())==AIR,"cache opens");
        }
        h.assertTrue(kinds.size()==4,"four loot tables");
        for(int x=-3;x<=3;x++)for(int y=1;y<=6;y++)h.assertTrue(p.at(x,y,-17)==AIR,"main gateway open");
        for(int x=-2;x<=2;x++)for(int z=6;z<=10;z++)for(int y=2;y<=7;y++)h.assertTrue(p.at(x,y,z)==AIR,"boss spawn volume open");
        for(int x=-29;x<=30;x++)for(int z=-29;z<=30;z++)for(int y=0;y<30;y++)h.assertTrue(p.at(x,y,z)==q.at(x,y,z),"deterministic geometry");
        int sun=0,coal=0,torches=0;
        for(int x=-29;x<=30;x++)for(int z=-29;z<=30;z++)for(int y=0;y<30;y++){
            var m=p.at(x,y,z);
            if(m==SUN_HEART)sun++;else if(m==GLOWING_COAL)coal++;else if(m==FIRE_TORCH){torches++;h.assertTrue(p.at(x,y-1,z)!=AIR,"supported torch");}
        }
        h.assertTrue(sun>=8&&coal>=8&&torches>=2,"temple light distribution");
        var structure=h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath("slavicmyths","basilisk_temple"));
        h.assertTrue(structure!=null&&structure.type()==BasiliskTempleStructure.TYPE.get(),"registered structure");
        h.assertTrue(structure.biomes().size()==3,"all Badlands variants");
        h.succeed();
    }
}
