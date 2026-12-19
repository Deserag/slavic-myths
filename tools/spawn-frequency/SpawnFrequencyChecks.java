import java.util.*;
import org.slavicmyths.hunt.*;
import org.slavicmyths.mor.MorRules;

/** Java-only deterministic policy regression; no Minecraft world or chunk generation. */
public final class SpawnFrequencyChecks {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        long total=0,tugarin=0;long[] likho=new long[3];
        String[] forests={"minecraft:dark_forest","minecraft:forest","minecraft:birch_forest"};
        double[] expected={.85,.40,.30};
        for(long seed:new long[]{1,912,-9876,1234567})for(int x=-100;x<100;x++)for(int z=-100;z<100;z++){
            total++;
            if(BossRules.eligibleRegion(seed,x,z,BossKind.TUGARIN))tugarin++;
            double roll=new Random(BossRules.seed(seed,x,z,BossKind.LIKHO)^0x4C494B484F313933L).nextDouble();
            for(int i=0;i<3;i++)if(roll<BossRules.likhoForestChance(forests[i]))likho[i]++;
        }
        check(Math.abs((double)tugarin/total-.60)<.01,"Tugarin region odds");
        for(int i=0;i<3;i++)check(Math.abs((double)likho[i]/total-expected[i])<.01,"Likho forest odds "+forests[i]);
        check(BossRules.likhoForestChance("minecraft:ocean")==0,"no sea spawn");
        String old="tugarin_zmey:-2:4";
        Set<String> regions=new HashSet<>(Set.of(old));
        check(BossRules.prepareRegion(regions,old,false),"old rejected region gets a new attempt");
        check(!BossRules.prepareRegion(regions,old,false),"no repeated seed reroll");
        check(!BossRules.prepareRegion(regions,"existing",true),"keep existing anchor");
        check(BossRules.activationRadius(BossKind.LIKHO)==112&&BossRules.activationRadius(BossKind.TUGARIN)==128,"activation radii");
        check(BossRules.RESPAWN==168000,"seven-day respawn preserved");
        int mor=0;
        for(int roll=0;roll<100;roll++)if(MorRules.natural(true,48000,161*161,true,roll))mor++;
        check(mor==24,"Mor 24 percent");
        check(!MorRules.natural(true,47999,161*161,true,0),"day restriction");
        check(!MorRules.natural(true,48000,160*160,true,0),"spawn protection");
        check(!MorRules.natural(false,48000,161*161,true,0),"dimension");
        check(!MorRules.natural(true,48000,161*161,false,0),"spawn reason");
        check(!MorRules.natural(true,48000,161*161,true,-1),"invalid roll");
        System.out.printf(Locale.ROOT,"PASS: %,d regions; Tugarin %.2f%%, Likho dark %.2f%% forest %.2f%% birch %.2f%%, Mor %d%%; saved-region policy and boundaries PASS%n",total,100.0*tugarin/total,100.0*likho[0]/total,100.0*likho[1]/total,100.0*likho[2]/total,mor);
    }
}
