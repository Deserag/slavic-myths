package org.slavicmyths.refactoring;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.slavicmyths.content.runes.*;
import org.slavicmyths.content.runes.industry.MiningRuneDefinitions;

/** Independent literal catalog baseline and compiled pre-refactor admission-policy differential. */
public final class RuneCatalogOffline {
    private static long checks;
    private static void check(boolean value, String label) {
        checks++;
        if (!value) throw new AssertionError(label);
    }
    private static Object result(boolean old, int count, int capacity, int sockets,
            List<String> installed, String id, boolean compatible, String[] accepted) {
        try {
            return old ? RuneLegacyAdmissionReference.reason(count,capacity,sockets,installed,id,compatible,accepted)
                : RuneSocketRules.installationReason(count,capacity,sockets,installed,id,compatible,accepted);
        } catch (RuntimeException error) { return error.getClass(); }
    }
    public static void main(String[] args) throws Exception {
        Path baseline=Path.of("tools/refactoring/fixtures/rune-catalog-baseline.tsv");
        Map<String,LegacyRuneDefinitions.Definition> legacy=new LinkedHashMap<>();
        for (var d:LegacyRuneDefinitions.DEFINITIONS) legacy.put(d.id(),d);
        Map<String,Integer> parameterCounts=new HashMap<>();
        int familyCount=0, legacyCount=0;
        for (String line:Files.readAllLines(baseline)) {
            String[] row=line.split("\t",-1);
            switch(row[0]) {
                case "IDS" -> {
                    var expected=List.of(row[1].split(","));
                    check(RuneKey.IDS.equals(expected),"105 IDs/order");
                    check(new HashSet<>(RuneKey.IDS).size()==105,"Unique canonical IDs");
                    check(RuneIds.class.getFields().length==105,"Compile-time identity count");
                    for (String id:expected) {
                        check(RuneIds.class.getField(id.toUpperCase(Locale.ROOT)).get(null).equals(id),"Constant identity");
                        check(RuneKey.valueOf(id.toUpperCase(Locale.ROOT)).id().equals(id),"Typed identity");
                    }
                }
                case "FAMILY" -> {
                    familyCount++;
                    Object actual=RuneFamilyDefinitions.class.getField(row[1]).get(null);
                    var expected=List.of(row[3].split(","));
                    check(actual.equals(row[2].equals("Set")?new HashSet<>(expected):expected),"Family order/membership "+row[1]);
                    try { ((Collection<?>)actual).clear(); throw new AssertionError("Mutable family"); }
                    catch(UnsupportedOperationException expectedError) { checks++; }
                }
                case "LEGACY" -> {
                    legacyCount++;
                    var d=legacy.get(row[1]);
                    check(d!=null&&d.categories().equals(Set.of(row[2].split(","))),"Legacy eligibility descriptors");
                    try { d.parameters().clear(); throw new AssertionError("Mutable legacy values"); }
                    catch(UnsupportedOperationException expected) { checks++; }
                }
                case "VALUE" -> {
                    parameterCounts.merge(row[1],1,Integer::sum);
                    check(Double.doubleToLongBits(legacy.get(row[1]).parameters().get(row[2]))
                        ==Double.doubleToLongBits(Double.parseDouble(row[3])),"Legacy exact scalar "+row[1]+"/"+row[2]);
                }
                default -> throw new AssertionError("Unexpected baseline record");
            }
        }
        check(familyCount==RuneFamilyDefinitions.class.getFields().length,"All family definitions covered");
        check(legacyCount==legacy.size(),"All legacy definitions covered");
        for(var e:parameterCounts.entrySet()) check(legacy.get(e.getKey()).parameters().size()==e.getValue(),"No extra/missing legacy parameters");
        var mutable=new HashMap<String,Double>();mutable.put("x",1D);
        var categories=new HashSet<String>();categories.add("sword");
        var copy=new LegacyRuneDefinitions.Definition("fixture",mutable,categories);
        mutable.clear();categories.clear();check(copy.parameters().size()==1&&copy.categories().size()==1,"Defensive metadata copy");
        check(MiningRuneDefinitions.REGISTRATION_IDS.equals(List.of("mining_1","mining_2","fortune_1")),"Mining registration order");
        for(String id:List.of("mining_1","mining_2","fortune_1","mining","mining_22","","unknown")) {
            String expected=id.startsWith("mining")?"mining_rune_"+id.charAt(id.length()-1):"fortune_rune_1";
            check(MiningRuneDefinitions.itemId(id).equals(expected),"Mining legacy item fallback");
            check(MiningRuneDefinitions.tierLabel(id).equals(id.equals("mining_2")?"II":"I"),"Mining tier label");
        }
        check(RuneFoundationDefinitions.CHISEL_DURABILITY==192,"Chisel durability");
        check(RuneFoundationDefinitions.MATERIAL_IDS.equals(List.of("iron_dust","gold_dust","coal_dust","lapis_dust","diamond_dust","perunite_dust","soul_fragment","soul","empowered_soul","bound_soul","soul_fragment_ii","soul_fragment_iii","soul_fragment_iv","soul_fragment_v","end_soul_v")),"Foundation material registration order");
        for(int tier=-1;tier<=6;tier++) check(RuneFoundationDefinitions.material(tier).equals(tier==1?"iron":tier==2?"diamond":"perunite"),"Original substrate default");
        for(int tier=0;tier<=4;tier++) check(RuneFoundationDefinitions.tierLabel(tier).equals(new String[]{"","I","II","III","IV"}[tier]),"Tier label");
        check(org.slavicmyths.content.runes.netherboss.NetherRuneDefinitions.IDS.equals(List.of("navya_roots","unpaid_debt","beast_hunger")),"Nether registration order");
        check(org.slavicmyths.content.runes.netherboss.NetherRuneDefinitions.ROOT_COOLDOWN_TICKS==500,"Roots deadline");
        check(org.slavicmyths.content.runes.netherboss.NetherRuneDefinitions.DEBT_COOLDOWN_TICKS==160,"Debt deadline");
        check(org.slavicmyths.content.runes.netherboss.NetherRuneDefinitions.HUNGER_COOLDOWN_TICKS==100,"Hunger deadline");
        int[][] weights={{65,30,4,1},{30,50,17,3},{10,35,40,15}};
        check(Arrays.deepEquals(TrialRuneDefinitions.rewardWeights(),weights),"Trial weights and order");
        check(Arrays.equals(TrialRuneDefinitions.rewardChances(),new double[]{.35,.65,1}),"Trial drop chances");
        var firstWeights=TrialRuneDefinitions.rewardWeights();firstWeights[0][0]=0;
        check(TrialRuneDefinitions.rewardWeights()[0][0]==65,"Trial caller cannot mutate definitions");
        for(int i=0;i<RuneFamilyDefinitions.TRIALRUNES_IDS.size();i++) check(TrialRuneDefinitions.rank(RuneFamilyDefinitions.TRIALRUNES_IDS.get(i))==(i<5?0:i<12?1:i<21?2:3),"Trial rarity bands");
        check(TrialRuneDefinitions.rank("unknown")==0,"Original unknown rank fallback");
        List<List<String>> installedCases=List.of(List.of(),List.of("heat"),List.of("heat","heat"),
            List.of("wind"),List.of("earth_lord_iv"),List.of("veles_oath_iv"),List.of("mastery_iv"),
            List.of("magma_1"),List.of("magma_2"),List.of("miner_iii"),List.of("miner_iv"),
            List.of("miner_iii","farmer_iv"),List.of("unknown"),List.of("thunder","forest","wind","heat"));
        var requests=new ArrayList<>(RuneKey.IDS);requests.addAll(Arrays.asList("unknown","",null));
        for(String[] accepted:new String[][]{RuneKey.IDS.toArray(String[]::new),new String[]{"external","heat","magma_1",null}}) {
            for(String id:requests) for(var installed:installedCases)
                for(int count:new int[]{0,1,2}) for(int capacity:new int[]{-1,0,1,3,4})
                    for(int sockets:new int[]{-1,0,1,2,4}) for(boolean compatible:new boolean[]{false,true})
                        check(Objects.equals(result(true,count,capacity,sockets,installed,id,compatible,accepted),
                            result(false,count,capacity,sockets,installed,id,compatible,accepted)),"Admission order/differential "+id);
        }
        System.out.println("Rune catalog/admission PASS: "+checks+" baseline and differential assertions");
    }
}
