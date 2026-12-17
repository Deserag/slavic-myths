package org.slavicmyths.verify;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.content.runes.Runes;
import org.slavicmyths.morozko.FrostContent;
import org.slavicmyths.morozko.FrostSkills;
import org.slavicmyths.registry.ModItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

/** Native four-way controls for actual mod weapons, not mocked damage or cooldown functions. */
@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class WeaponLoadoutGameTests {
    private static void near(GameTestHelper t, double actual, double expected, String label) {
        t.assertTrue(Double.isFinite(actual) && Math.abs(actual - expected) < .005,
                label + " actual=" + actual + " expected=" + expected);
    }

    private static ItemStack weapon(GameTestHelper t, ServerPlayer p, Item item, String rune) {
        ItemStack stack = new ItemStack(item);
        if (rune != null) {
            t.assertTrue(Runes.capacity(stack) >= 1 && Runes.compatible(stack, rune),
                    "Expected legal rune for " + item + ": " + rune);
            Runes.write(stack, 1, List.of(rune));
            t.assertTrue(Runes.has(stack, rune), "Rune state missing: " + rune);
        }
        p.setItemSlot(EquipmentSlot.MAINHAND, stack);
        p.tick();
        p.doTick();
        return stack;
    }

    private static void accessory(GameTestHelper t, ServerPlayer p, String slot, String id) {
        ItemStack stack = id == null ? ItemStack.EMPTY : new ItemStack(
                BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", id)));
        if (id != null) {
            t.assertTrue(!stack.isEmpty() && CuriosApi.isStackValid(new SlotContext(slot, p, 0, false, true), stack),
                    "Invalid accessory or slot: " + id + " / " + slot);
        }
        var inventory = CuriosApi.getCuriosInventory(p).orElseThrow();
        inventory.setEquippedCurio(slot, 0, stack);
        p.tick();
        p.doTick();
        var equipped = inventory.getStacksHandler(slot).orElseThrow().getStacks().getStackInSlot(0);
        t.assertTrue(id == null ? equipped.isEmpty() : equipped.is(stack.getItem()), "Curios state did not update");
    }

    private static double hit(GameTestHelper t, ServerPlayer p) {
        var target = EntityType.PILLAGER.create(t.getLevel());
        t.assertTrue(target != null, "Pillager fixture unavailable");
        target.moveTo(p.position().add(2, 0, 0));
        target.setNoAi(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        target.getAttribute(Attributes.ARMOR).setBaseValue(0);
        target.setHealth(1000);
        t.assertTrue(t.getLevel().addFreshEntity(target), "Target spawn rejected");
        try {
            p.setSprinting(false);
            p.fallDistance = 0;
            p.attackStrengthTicker = 100;
            p.attack(target);
            return 1000 - target.getHealth();
        } finally {
            target.discard();
        }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void modDaggerRuneAndBeltFourWay(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var dagger = ModItems.NIGHTINGALE_DAGGER.get();
        weapon(t, p, dagger, null);
        double base = hit(t, p);
        t.assertTrue(base > 0, "Native attack did not damage target");
        near(t, base, p.getAttributeValue(Attributes.ATTACK_DAMAGE), "Unmodified dagger damage");

        weapon(t, p, dagger, "trial_might");
        near(t, hit(t, p), base * 1.10, "Rune alone");
        weapon(t, p, dagger, null);
        accessory(t, p, "belt", "heavyweight_belt");
        near(t, hit(t, p), base * 1.30, "Belt alone");
        weapon(t, p, dagger, "trial_might");
        near(t, hit(t, p), base * 1.10 * 1.30, "Both bonuses exactly once");
        accessory(t, p, "belt", null);
        near(t, hit(t, p), base * 1.10, "Belt removal leaves rune only");
        weapon(t, p, dagger, null);
        near(t, hit(t, p), base, "Rune removal restores baseline");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frostStaffRuneAndHeadbandFourWay(GameTestHelper t) {
        int[] expected = {16, 8, 12, 6};
        for (int i = 0; i < expected.length; i++) {
            var p = Accessories278GameTests.player(t);
            boolean rune = (i & 1) != 0;
            boolean headband = (i & 2) != 0;
            weapon(t, p, FrostContent.STAFF.get(), rune ? "trial_time" : null);
            if (headband) accessory(t, p, "head", "spellcaster_headband");

            p.attackStrengthTicker = 100;
            FrostSkills.action(p, 0);
            long now = FrostSkills.now(p);
            long deadline = FrostSkills.data(p).getLong("BoltReady");
            near(t, deadline - now, expected[i], "Native frost bolt configuration " + i);
            t.assertTrue(p.attackStrengthTicker < 100, "Successful bolt did not consume attack readiness");

            // Call the server cast path directly to isolate its cooldown guard from input throttling.
            p.attackStrengthTicker = 100;
            FrostSkills.shoot(p);
            near(t, FrostSkills.data(p).getLong("BoltReady"), deadline, "Blocked repeat must not reset deadline");
            near(t, p.attackStrengthTicker, 100, "Blocked repeat must not consume readiness");

            if (headband) accessory(t, p, "head", null);
            weapon(t, p, FrostContent.STAFF.get(), null);
            near(t, FrostSkills.data(p).getLong("BoltReady"), deadline, "Removing gear must not reset active cooldown");
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void modDaggerHealingFourWay(GameTestHelper t) {
        for (int i = 0; i < 4; i++) {
            var p = Accessories278GameTests.player(t);
            boolean rune = (i & 1) != 0;
            boolean necklace = (i & 2) != 0;
            weapon(t, p, ModItems.NIGHTINGALE_DAGGER.get(), rune ? "beast_hunger" : null);
            if (necklace) accessory(t, p, "necklace", "longevity_necklace");
            p.setHealth(10);
            double damage = hit(t, p);
            t.assertTrue(damage > 0, "Healing control attack did not land");
            double expected = rune ? Math.min(4, damage * .10) * (necklace ? 1.5 : 1) : 0;
            near(t, p.getHealth(), 10 + expected, "Healing configuration " + i);
            hit(t, p);
            near(t, p.getHealth(), 10 + expected, "Hunger cooldown or absent rune " + i);
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void modDaggerLoadoutDoesNotLeakAcrossPlayers(GameTestHelper t) {
        var a = Accessories278GameTests.player(t);
        var b = Accessories278GameTests.player(t);
        var dagger = ModItems.NIGHTINGALE_DAGGER.get();
        weapon(t, a, dagger, "trial_might");
        accessory(t, a, "belt", "heavyweight_belt");
        weapon(t, b, dagger, null);
        double base = hit(t, b);
        t.assertTrue(base > 0, "Control player attack did not land");
        near(t, hit(t, a), base * 1.43, "Equipped player bonus");
        near(t, hit(t, b), base, "Second player must not receive bonus");
        accessory(t, a, "belt", null);
        near(t, hit(t, a), base * 1.10, "Removing first player's belt");
        near(t, hit(t, b), base, "Second player unaffected by removal");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frostStaffCooldownExpiresNaturally(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        weapon(t, p, FrostContent.STAFF.get(), "trial_time");
        accessory(t, p, "head", "spellcaster_headband");
        p.attackStrengthTicker = 100;
        FrostSkills.action(p, 0);
        long first = FrostSkills.data(p).getLong("BoltReady");
        near(t, first - FrostSkills.now(p), 6, "First combined cooldown");
        accessory(t, p, "head", null);
        weapon(t, p, FrostContent.STAFF.get(), null);
        t.runAfterDelay(2, () -> {
            p.attackStrengthTicker = 100;
            FrostSkills.shoot(p);
            near(t, FrostSkills.data(p).getLong("BoltReady"), first, "Blocked before expiry after gear change");
        });
        t.runAfterDelay(8, () -> {
            t.assertTrue(FrostSkills.now(p) >= first, "World time did not advance");
            p.attackStrengthTicker = 100;
            FrostSkills.action(p, 0);
            near(t, FrostSkills.data(p).getLong("BoltReady") - FrostSkills.now(p), 16,
                    "New cast after natural expiry uses current unmodified loadout");
            t.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void modDaggerRuneDoesNotTransferToPlainStack(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var dagger = ModItems.NIGHTINGALE_DAGGER.get();
        var plain = weapon(t, p, dagger, null);
        double base = hit(t, p);
        t.assertTrue(base > 0, "Control attack did not land");
        var runed = weapon(t, p, dagger, "trial_might");
        accessory(t, p, "belt", "heavyweight_belt");
        near(t, hit(t, p), base * 1.43, "Runed stack with accessory");
        p.setItemSlot(EquipmentSlot.MAINHAND, plain);
        p.tick();
        p.doTick();
        near(t, hit(t, p), base * 1.30, "Plain stack with accessory");
        p.setItemSlot(EquipmentSlot.MAINHAND, runed);
        p.tick();
        p.doTick();
        near(t, hit(t, p), base * 1.43, "Returning original stack restores rune");
        t.assertTrue(!Runes.has(plain, "trial_might") && Runes.has(runed, "trial_might"),
                "Rune leaked between same-item stacks");
        t.succeed();
    }
}
