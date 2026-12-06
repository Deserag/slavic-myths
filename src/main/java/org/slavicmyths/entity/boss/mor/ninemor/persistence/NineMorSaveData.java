package org.slavicmyths.entity.boss.mor.ninemor.persistence;

import java.util.function.IntUnaryOperator;
import net.minecraft.nbt.CompoundTag;

/** Original Nine Mor save schema. Active attacks and flight are reset by the native owner. */
public final class NineMorSaveData {
    private NineMorSaveData() {}
    public static void write(CompoundTag tag, int ritualAge, boolean ritual, int nextFlight, int nextHead,
                             IntUnaryOperator packed, IntUnaryOperator headCooldown, IntUnaryOperator tailCooldown) {
        tag.putInt("RitualAge", ritualAge);
        tag.putBoolean("Ritual", ritual);
        tag.putInt("NextFlight", nextFlight);
        tag.putInt("NextHead", nextHead);
        for (int i = 0; i < 9; i++) {
            tag.putInt("Head"+i, packed.applyAsInt(i));
            tag.putInt("HeadCooldown"+i, headCooldown.applyAsInt(i));
        }
        for (int i = 0; i < 3; i++) tag.putInt("TailCooldown"+i, tailCooldown.applyAsInt(i));
    }
    public static int ritualAge(CompoundTag tag) { return tag.getInt("RitualAge"); }
    public static boolean ritual(CompoundTag tag) { return tag.getBoolean("Ritual"); }
    public static int nextFlight(CompoundTag tag) { return Math.max(100, tag.getInt("NextFlight")); }
    public static int nextHead(CompoundTag tag) { return Math.floorMod(tag.getInt("NextHead"), 9); }
    public static int headCooldown(CompoundTag tag, int i) { return Math.max(5, tag.getInt("HeadCooldown"+i)); }
    public static int tailCooldown(CompoundTag tag, int i) { return Math.max(25, tag.getInt("TailCooldown"+i)); }
}
