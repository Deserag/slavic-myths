package org.slavicmyths.winter;

import org.slavicmyths.content.weapons.winter.WinterCooldownMirror;

import org.slavicmyths.content.weapons.winter.WinterWeaponState;

import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import org.slavicmyths.combat.abilities.WeaponActionSpec;

/** Differential test against the original pre-refactor mirror, including non-long old values. */
public final class WinterCooldownMirrorOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    private static boolean legacy(CompoundTag data, CompoundTag tag) {
        boolean changed=false;
        for(String key:data.getAllKeys()){
            if(!key.startsWith("CD_winter_")&&!key.equals("KalinWaveReady")&&!(key.equals("KalinSummonReady")||key.equals("KalinThrustReady")))continue;
            long value=data.getLong(key);
            if(tag.getLong(key)!=value){tag.putLong(key,value);changed=true;}
        }
        for(String key:new java.util.ArrayList<>(tag.getAllKeys())){
            if((key.startsWith("CD_winter_")||key.equals("KalinWaveReady")||(key.equals("KalinSummonReady")||key.equals("KalinThrustReady")))&&!data.contains(key)){tag.remove(key);changed=true;}
        }
        return changed;
    }

    private static void randomValue(CompoundTag tag, String key, Random random) {
        switch (random.nextInt(7)) {
            case 0 -> { }
            case 1 -> tag.putLong(key, 0);
            case 2 -> tag.putLong(key, random.nextLong());
            case 3 -> tag.putInt(key, random.nextInt());
            case 4 -> tag.putString(key, "old");
            case 5 -> tag.putBoolean(key, true);
            case 6 -> tag.put(key, new CompoundTag());
        }
    }

    public static void main(String[] args) {
        String[] families = {"captain","hammers","silence","BLADES","CLAWS","SWORD","AXE","MACE",
                "HALBERD","SCYTHE","bow","spear","staff"};
        for (String family : families) {
            for (var action : WeaponActionSpec.values()) {
                String key = WinterWeaponState.deadline(family, action);
                need(key.equals("CD_winter_" + family + "_" + action.wireId), "exact key");
                need(key == WinterWeaponState.deadline(family, action), "cached identity");
            }
        }
        need(WinterWeaponState.deadline("future", WeaponActionSpec.RIGHT_CLICK).equals("CD_winter_future_1"),
                "unknown family fallback");
        need(WinterWeaponState.deadline(null, WeaponActionSpec.RIGHT_CLICK).equals("CD_winter_null_1"),
                "legacy null family fallback");

        String[] keys = {"CD_winter_SWORD_1", "CD_winter_mode", "CD_winter_crossbow_charge",
                "CD_winter_future", "CD_winter_", "CD_winter", "cd_winter_mode", "KalinWaveReady",
                "KalinSummonReady", "KalinThrustReady", "KalinOther", "WinterCharged",
                "WinterChargeReady", "WinterStaffMode", "unrelated"};
        Random random = new Random(20261205L);
        for (int i = 0; i < 10000; i++) {
            var data = new CompoundTag();
            var target = new CompoundTag();
            for (String key : keys) {
                randomValue(data, key, random);
                randomValue(target, key, random);
            }
            var expected = target.copy();
            var sourceBefore = data.copy();
            boolean oldChanged = legacy(data, expected);
            boolean changed = WinterCooldownMirror.mirror(data, target);
            need(oldChanged == changed, "dirty flag");
            need(expected.equals(target), "exact legacy output");
            need(sourceBefore.equals(data), "source unchanged");
            need(!WinterCooldownMirror.mirror(data, target), "idempotent");
        }
        System.out.println("Winter cooldown mirror offline PASS: " + checks + " assertions");
    }
}
