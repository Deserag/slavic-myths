package org.slavicmyths.badlands;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.badlands.workshop.*;
import org.slavicmyths.registry.ModEntities;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class IvanWorkshopBossGameTests {
    @GameTest(template="empty")
    public static void approvedFactorySpawnVolume(GameTestHelper h){
        var plan=new IvanWorkshopPlan();
        var at=IvanWorkshopRecords.center(BlockPos.ZERO);
        h.assertTrue(IvanWorkshopRecords.inside(BlockPos.ZERO,at),"arena lies inside factory");
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
            h.assertTrue(plan.id(at.getX()+dx,at.getY()-1,at.getZ()+dz)!=0,"solid arena floor");
            for(int dy=0;dy<9;dy++)h.assertTrue(plan.id(at.getX()+dx,at.getY()+dy,at.getZ()+dz)==0,"clear boss volume");
        }
        var boss=ModEntities.CLAY_GOLEM.get().create(h.getLevel());
        h.assertTrue(boss!=null&&boss.getMaxHealth()>0,"registered Clay Ivanushka");
        h.succeed();
    }
}
