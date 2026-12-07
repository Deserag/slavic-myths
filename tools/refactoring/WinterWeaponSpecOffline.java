package org.slavicmyths.refactoring;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slavicmyths.combat.abilities.WeaponActionSpec;
import org.slavicmyths.content.weapons.winter.WinterWeaponSpec;
import org.slavicmyths.content.weapons.winter.WinterWeaponState;

/** Baseline is the exact pre-migration HUD order, keys and input ownership. */
public final class WinterWeaponSpecOffline {
    private static int checks;
    private static void need(boolean condition, String reason) {
        checks++;
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        Map<String, List<String[]>> rows = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of(args[0]))) {
            String[] fields = line.split("\t", -1);
            need(fields.length == 5, "fixture shape");
            rows.computeIfAbsent(fields[0] + ":" + fields[1], ignored -> new ArrayList<>()).add(fields);
        }
        // Exact pre-refactor item attribute inputs, independent of production definitions.
        String[] meleeIds = {"silence_blades", "northern_beast_claws", "ice_sword", "ice_axe",
                "ice_mace", "ice_halberd", "ice_scythe"};
        float[][] meleeBaseline = {{24, 2.0F, 0}, {19, 2.5F, 0}, {12, 1.6F, 0},
                {16, 1.0F, 0}, {18, .85F, 0}, {14, 1.15F, 1.25F}, {13, 1.25F, .75F}};
        for (int i = 0; i < meleeIds.length; i++) {
            var stats = WinterWeaponSpec.byId(meleeIds[i]).meleeAttributes();
            need(stats.damage() == meleeBaseline[i][0], meleeIds[i] + " damage");
            need(stats.speed() == meleeBaseline[i][1], meleeIds[i] + " speed");
            need(stats.reach() == meleeBaseline[i][2], meleeIds[i] + " reach");
        }
        var captain = WinterWeaponSpec.CAPTAIN_AXES.pairAttributes();
        var hammer = WinterWeaponSpec.WANDERER_HAMMERS.pairAttributes();
        need(captain.damage()==28 && captain.speed()==1.5F && captain.knockback()==.15F,"captain attributes");
        need(hammer.damage()==25 && hammer.speed()==1.05F && hammer.knockback()==.35F,"hammer attributes");
        String[] rarities={"EPIC","RARE","EPIC","RARE","RARE","UNCOMMON","UNCOMMON","UNCOMMON",
                "UNCOMMON","UNCOMMON","RARE","UNCOMMON","EPIC","RARE"};
        int rarityIndex=0;
        for(var definition:WinterWeaponSpec.values())need(definition.rarity().name().equals(rarities[rarityIndex++]),definition.id+" rarity");
        int[][] cooldowns = {{0,80,240,500},{0,120,200,0},{0,120,400,700},
                {0,100,0,240},{0,120,200,0},{0,100,0,0},{0,140,0,0},{0,160,0,0},
                {0,140,0,140},{0,120,0,0},{0,0,100,240},{0,0,25,120},{0,10,160,240},{0,140,160,240}};
        int index=0;
        for (var definition : WinterWeaponSpec.values()) {
            for (var action : WeaponActionSpec.values()) {
                need(definition.cooldownTicks(action,false)==cooldowns[index][action.wireId], definition.id+" base cooldown "+action);
            }
            index++;
        }
        int[] staffCooldowns={12,10,300,1800};
        for(var action:WeaponActionSpec.values()) {
            need(WinterWeaponSpec.QUEEN.cooldownTicks(action,true)==staffCooldowns[action.wireId],"staff cooldown "+action);
        }
        need(WinterWeaponSpec.values().length == 14, "weapon count");
        need(rows.size() == 15, "14 weapons plus staff mode");
        need(WinterWeaponSpec.byId("not_a_weapon") == null, "unknown path");
        for (var entry : rows.values()) {
            String id = entry.getFirst()[0];
            boolean staff = Boolean.parseBoolean(entry.getFirst()[1]);
            var spec = WinterWeaponSpec.byId(id);
            need(spec != null && spec.id.equals(id), id);
            var slots = spec.hudSlots(staff);
            need(slots.size() == entry.size(), id + " slots");
            for (int i = 0; i < slots.size(); i++) {
                var old = entry.get(i);
                var actual = slots.get(i);
                need(actual.icon().equals(old[2].equals("crit")?"critical_strike":old[2]), id + " icon " + i);
                need(actual.label().equals(old[3].equals("-") ? "" : old[3]), id + " label " + i);
                need(actual.deadline() == !old[4].equals("-"), id + " readiness " + i);
                if (actual.deadline()) {
                    need(spec.cooldownKey(actual.action(), staff).equals(old[4]), id + " key " + i);
                    need(WinterWeaponState.isCooldownKey(old[4]), id + " sync ownership");
                }
            }
            for (var action : WeaponActionSpec.values()) {
                boolean expected = entry.stream().anyMatch(r -> r[3].equals(action.label) && !r[4].equals("-"));
                need(spec.intercepts(action, staff) == expected, id + " action " + action);
            }
        }
        need(WinterWeaponState.STAFF_MODE.equals("WinterStaffMode"), "saved staff mode");
        need(WinterWeaponState.CROSSBOW_CHARGED.equals("WinterCharged"), "saved charge flag");
        need(WinterWeaponState.CROSSBOW_READY.equals("WinterChargeReady"), "saved charge time");
        need(WinterWeaponState.kalinKeys().equals(List.of("KalinWaveReady", "KalinSummonReady", "KalinThrustReady")), "Kalin sync");
        need(WinterWeaponState.isCooldownKey("CD_winter_unknown_99"), "old prefix policy");
        need(!WinterWeaponState.isCooldownKey("WinterCharged"), "do not remove mode flag");
        need(!WinterWeaponState.isCooldownKey("KalinOtherReady"), "unrelated state");
        System.out.println("Winter weapon contract offline PASS: " + checks + " assertions");
    }
}
