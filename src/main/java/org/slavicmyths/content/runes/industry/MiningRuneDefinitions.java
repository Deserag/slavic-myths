package org.slavicmyths.content.runes.industry;

import java.util.List;
import java.util.Set;
import org.slavicmyths.content.runes.RuneKey;

/** Ordered bootstrap and presentation metadata; IndustryRules remains the effect authority. */
public final class MiningRuneDefinitions {
    public static final List<String> REGISTRATION_IDS = List.of(
        RuneKey.MINING_1.id(), RuneKey.MINING_2.id(), RuneKey.FORTUNE_1.id());
    public static final Set<String> CATEGORIES = Set.of("pickaxe");
    public static String itemId(String id) {
        return id.startsWith("mining")?"mining_rune_"+id.charAt(id.length()-1):"fortune_rune_1";
    }
    public static String tierLabel(String id) { return id.equals("mining_2")?"II":"I"; }
    private MiningRuneDefinitions() {}
}
