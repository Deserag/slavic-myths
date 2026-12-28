import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.slavicmyths.dungeon.DungeonPlan;

public final class RegionalDungeonRosterCheck {
    private static final Map<String, Set<String>> EXPECTED = Map.of(
        "desert", Set.of("ant_queen", "sand_king", "large_podzemnik", "kladovik", "ovinnik",
                         "fire_serpent", "hala", "indrik_zmey", "storm_idol"),
        "badlands", Set.of("great_griffon_vulture", "gold_lizard", "basilisk", "clay_ivanushka"),
        "winter", Set.of("northern_wolverine", "winter_owl", "ship_captain"),
        "savanna", Set.of("black_hyena", "polkan", "div"));

    public static void main(String[] args) {
        for (String region : EXPECTED.keySet()) {
            for (int count : new int[]{3, 4}) {
                var seen = new HashSet<String>();
                int doubles = 0;
                for (long seed = -128; seed < 128; seed++) {
                    var plan = DungeonPlan.create(seed, count, DungeonPlan.VERSION, region);
                    if (plan.doubled) doubles++;
                    if (!region.equals(plan.region) || plan.floors.size() != count)
                        throw new AssertionError(region + " count=" + count + " seed=" + seed);
                    for (var floor : plan.floors) {
                        var bosses = floor.bosses();
                        if (bosses.isEmpty() || !EXPECTED.get(region).containsAll(bosses))
                            throw new AssertionError(region + " seed=" + seed + " floor=" + floor.index() + " " + bosses);
                        seen.addAll(bosses);
                    }
                }
                if (doubles == 0 || doubles == 256 || !seen.equals(EXPECTED.get(region)))
                    throw new AssertionError(region + " floors=" + count + " doubles=" + doubles + " seen=" + seen);
                System.out.println(region + " floors=" + count + " doubles=" + doubles + " seen=" + seen);
            }
        }
    }
}
