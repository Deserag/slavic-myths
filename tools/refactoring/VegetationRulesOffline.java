package org.slavicmyths.refactoring;
import org.slavicmyths.navya.NavyaTreePlan;
public final class VegetationRulesOffline {
    public static void main(String[] args) {
        int[] counts = new int[3];
        for (int roll = 0; roll < 12; roll++) {
            int expected = roll == 0 ? 2 : roll < 5 ? 0 : 1;
            int actual = NavyaTreePlan.sizeForRoll(roll);
            if (expected != actual) throw new AssertionError("Navya tree roll " + roll);
            counts[actual]++;
        }
        if (counts[0] != 4 || counts[1] != 7 || counts[2] != 1)
            throw new AssertionError("Navya tree roll weights");
        System.out.println("PASS Navya tree roll 12/12");
    }
}
