package org.slavicmyths.badlands;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.badlands.kingdom.*;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class CopperMistressGameTests {
    @GameTest(template="empty") public static void registryAndNonlethalFloor(GameTestHelper h){
        var b=ModEntities.COPPER_MISTRESS.get().create(h.getLevel());
        h.assertTrue(b!=null&&b.getMaxHealth()==1600&&b.getHealth()==1600,"uncapped 1600 HP");
        h.assertTrue(b.getBbHeight()==3.5F&&ModItems.COPPER_MISTRESS_SPAWN_EGG.get()!=null,"boss model scale and egg");
        b.setHealth(0);h.assertTrue(b.getHealth()==159&&b.isAlive(),"lethal health is clamped");
        var g=ModEntities.COPPER_TRIAL_GOLEM.get().create(h.getLevel());h.assertTrue(g!=null&&g.getMaxHealth()==40&&g.getBbHeight()<=1.5F,"temporary combat golem");
        h.assertTrue(MalachitePlan.get().standable(96,116,5),"arena slot");
        h.succeed();
    }
}
