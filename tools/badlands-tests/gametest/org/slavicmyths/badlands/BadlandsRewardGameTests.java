package org.slavicmyths.badlands;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.content.weapons.badlands.BadlandsWeapons;
import org.slavicmyths.content.weapons.badlands.BadlandsWeapons.Kind;
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class BadlandsRewardGameTests {
    @GameTest(template="empty") public static void registryAndSkillSlots(GameTestHelper h){
        int total=0;
        for(Kind k:Kind.values()){
            Item item=BadlandsWeapons.item(k);
            h.assertTrue(BadlandsWeapons.kind(new ItemStack(item))==k,"registered "+k.id);
            h.assertTrue(k.skills.length==(k.rank==2?4:k.rank==1?2:1),"skill count "+k.id);
            h.assertTrue(item.isValidRepairItem(new ItemStack(item),new ItemStack(k.repair())),"repair "+k.id);
            for(int i=0;i<k.skills.length;i++)h.assertTrue(k.icon(i).equals(k.id+"_"+i),"unique icon "+k.id+" "+i);
            total+=k.skills.length;
        }
        h.assertTrue(Kind.values().length==15&&total==32,"weapon and skill totals");
        h.assertTrue(BadlandsWeapons.item(Kind.GREAT_BOW) instanceof BowItem,"native bow use");
        h.assertTrue(BadlandsWeapons.item(Kind.CROSSBOW) instanceof CrossbowItem,"native crossbow use");
        h.succeed();
    }
}
