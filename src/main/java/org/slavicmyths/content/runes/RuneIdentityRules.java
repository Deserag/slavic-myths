package org.slavicmyths.content.runes;

/** Existing special-IV exclusivity policy, distinct from independent crafted-IV runes. */
public final class RuneIdentityRules {
    public static boolean iv(String id) { return id.equals(RuneIds.EARTH_LORD_IV)||id.equals(RuneIds.VELES_OATH_IV)||(org.slavicmyths.marine.rewards.MarineRewardRunes.rune(id)&&id.endsWith("_iv")); }
    private RuneIdentityRules() {}
}
