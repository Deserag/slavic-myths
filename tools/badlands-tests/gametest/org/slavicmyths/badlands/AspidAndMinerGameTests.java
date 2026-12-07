package org.slavicmyths.badlands;
import net.minecraft.gametest.framework.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.entity.boss.badlands.kingdom.MalachiteGuard;
import org.slavicmyths.badlands.kingdom.MalachitePlan;
import org.slavicmyths.badlands.mine.*;
import org.slavicmyths.registry.*;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class AspidAndMinerGameTests {
    @GameTest(template="empty") public static void registryAndMiner(GameTestHelper h){
        var a=ModEntities.ASPID.get().create(h.getLevel());h.assertTrue(a!=null&&a.getMaxHealth()>=1400,"Aspid registered");
        h.assertTrue(a.isMultipartEntity()&&a.getParts().length==27,"multipart body");
        h.assertTrue(ModItems.ASPID_SPAWN_EGG.get()!=null,"egg registered");
        var g=MalachiteGuard.TYPE.get().create(h.getLevel());h.assertTrue(g!=null&&g.getBbHeight()<=1.5F&&g.getCustomName()==null,"small unnamed miner");
        h.assertTrue(g.getAttributeValue(Attributes.MOVEMENT_SPEED)==MalachiteGuard.SPEED&&g.getAttributeValue(Attributes.ATTACK_DAMAGE)==MalachiteGuard.DAMAGE,"miner attributes");
        for(int i=2;i<4;i++){var p=MalachitePlan.GUARD_POINTS[i];h.assertTrue(MalachitePlan.get().standable(p[0],p[1],p[2]),"mine spawn");}
        var m=new MountainMinePlan(42);h.assertTrue(AspidLairRecords.center(BlockPos.ZERO,m).getY()==m.lair.y()+1,"lair spawn floor");
        h.succeed();
    }
}
