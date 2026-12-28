import org.slavicmyths.content.armor.hunt.HuntArmorRules;
import static org.slavicmyths.content.armor.hunt.HuntArmorRules.*;

class HuntArmorRulesTest {
    private static void equal(double actual, double expected) {
        if (Math.abs(actual-expected)>1e-6) throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args) {
        int[] armor={19,18,17,18,17}, health={4,4,4,4,2};
        int i=0;
        for(var set:values()) {
            equal(set.defense.stream().mapToInt(Integer::intValue).sum(),armor[i]);
            equal(set.health.stream().mapToInt(Integer::intValue).sum(),health[i++]);
            for(int slot=0;slot<4;slot++) if(set.durability(slot)<=15*new int[]{11,16,15,13}[slot])
                throw new AssertionError("Durability must exceed iron: "+set);
            equal(speed(set,false),set==PODVEY||set==VOLKOLAK?.10:0);
            equal(speed(set,true),set==PODVEY||set==VOLKOLAK?.10:0);
            equal(damageMultiplier(set,true,false,false),set==FIRE_SERPENT?0:set==HEARTH_GUARDIAN?.5:1);
            equal(damageMultiplier(set,false,true,false),set==PODVEY?.5:1);
            equal(damageMultiplier(set,false,false,true),set==NORTH_HUNTER?.5:1);
            equal(damageMultiplier(set,false,false,false),1);
        }
        equal(speed(null,true),0);equal(damageMultiplier(null,true,true,true),1);
        equal(burnTicks(160,0),80); equal(burnTicks(79,80),79);
        equal(burnTicks(160,79),80); equal(burnTicks(0,0),0); equal(burnTicks(1,0),1);
        System.out.println("HuntArmorRulesTest PASS (5 sets, totals, full-set multipliers, burn transitions)");
    }
}
