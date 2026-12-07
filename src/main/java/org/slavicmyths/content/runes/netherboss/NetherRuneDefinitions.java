package org.slavicmyths.content.runes.netherboss;
import java.util.List;
import org.slavicmyths.content.runes.RuneIds;

/** Stable progression identities and persisted player deadlines, measured in ticks. */
public final class NetherRuneDefinitions {
    public static final List<String> IDS=List.of(RuneIds.NAVYA_ROOTS,RuneIds.UNPAID_DEBT,RuneIds.BEAST_HUNGER);
    public static final int ROOT_COOLDOWN_TICKS=500,DEBT_COOLDOWN_TICKS=160,HUNGER_COOLDOWN_TICKS=100;
    private NetherRuneDefinitions() {}
}
