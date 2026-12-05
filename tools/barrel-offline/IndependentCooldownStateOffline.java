package org.slavicmyths.combat.cooldowns;

import java.util.List;
import net.minecraft.nbt.CompoundTag;

/** Exact persisted key compatibility and HUD math, without server or world. */
public final class IndependentCooldownStateOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        var weapons = List.of("neveya_scythe", "lomeya_hammer", "nine_mor_spear",
                "nine_mor_axe", "mytar_shackled_sickle", "poloz_whip", "storm_harpoon",
                "shadow_throwing_knife", "healing_staff", "hala_solar_staff");
        for (String weapon : weapons) {
            CompoundTag old = new CompoundTag();
            for (boolean shift : new boolean[]{false, true}) {
                String key = "SlavicSkillReady_" + weapon + (shift ? "_shift" : "_normal");
                need(IndependentCooldownState.key(weapon, shift).equals(key), "legacy key");
                long deadline = shift ? 350 : 150;
                old.putLong(key, deadline);
                for (long now : new long[]{0, 149, 150, 151, 349, 350, 351, 1000}) {
                    need(IndependentCooldownState.remaining(old, weapon, shift, now)
                            == Math.max(0L, deadline - now), "deadline " + weapon);
                }
            }
            need(IndependentCooldownState.remaining(old, weapon, false, 100) == 50, "normal independent");
            need(IndependentCooldownState.remaining(old, weapon, true, 100) == 250, "shift independent");
            need(IndependentCooldownState.remaining(new CompoundTag(), weapon, false, 100) == 0, "missing key");
            need(weapon.equals("healing_staff") ? IndependentCooldownState.heldWeapon(weapon) == null
                    : weapon.equals(IndependentCooldownState.heldWeapon(weapon)), "held ledger");
        }
        need("lomeya_hammer".equals(IndependentCooldownState.heldWeapon("lomeya_hammer_offhand")), "paired hammer");
        need("healing_staff".equals(IndependentCooldownState.heldWeapon("ice_healing_staff")), "ice staff alias");
        need("healing_staff".equals(IndependentCooldownState.heldWeapon("fire_healing_staff")), "fire staff alias");
        for (String unknown : new String[]{null, "", "unknown", "NEVEYA_SCYTHE"}) {
            for (boolean shift : new boolean[]{false, true}) {
                need(IndependentCooldownState.key(unknown, shift)
                        .equals("SlavicSkillReady_" + unknown + (shift ? "_shift" : "_normal")), "fallback");
            }
        }
        need(IndependentCooldownState.heldWeapon("unknown") == null, "unsupported held item");
        System.out.println("Independent cooldown state offline PASS: " + checks + " assertions");
    }
}
