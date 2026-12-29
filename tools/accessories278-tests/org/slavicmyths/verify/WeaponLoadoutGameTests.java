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

    // These controls use an actual released arrow and a native collision. A fixed
    // post-release trajectory removes random spread and speed as confounders.
    private static net.minecraft.world.entity.monster.Pillager rangedTarget(GameTestHelper t, ServerPlayer p) {
        p.moveTo(p.getX(), 200, p.getZ());
        p.setYRot(0);
        p.setXRot(0);
        p.setShiftKeyDown(false);
        var target = EntityType.PILLAGER.create(t.getLevel());
        t.assertTrue(target != null, "Ranged target creation failed");
        target.moveTo(p.getX(), p.getY(), p.getZ() + 5);
        target.setNoAi(true);
        target.setNoGravity(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        target.getAttribute(Attributes.ARMOR).setBaseValue(0);
        target.setHealth(1000);
        t.getLevel().getChunk(target.blockPosition());
        t.assertTrue(t.getLevel().addFreshEntity(target), "Ranged target spawn failed");
        return target;
    }

    private static java.util.List<net.minecraft.world.entity.projectile.AbstractArrow> arrows(
            GameTestHelper t, ServerPlayer p) {
        return t.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.AbstractArrow.class,
                p.getBoundingBox().inflate(10), a -> a.getOwner() == p && !a.isRemoved());
    }

    private static double finistShot(GameTestHelper t, String launchRune, String impactRune, boolean ring) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        var bow = weapon(t, p, org.slavicmyths.finist.FinistItems.BOW.get(), launchRune);
        if (ring) accessory(t, p, "ring", "archer_ring");
        p.getInventory().setItem(9, new ItemStack(net.minecraft.world.item.Items.ARROW, 2));
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var world = t.getLevel();
        try {
            t.assertTrue(bow.getItem().use(world, p, hand).getResult().consumesAction() && p.isUsingItem(),
                    "Finist bow did not start native use");
            bow.getItem().releaseUsing(bow, world, p, bow.getUseDuration(p) - 18);
            p.stopUsingItem();
            var shots = arrows(t, p);
            t.assertTrue(shots.size() == 1, "Expected exactly one released arrow, got " + shots.size());
            var arrow = shots.getFirst();
            try {
                t.assertTrue(p.getInventory().getItem(9).getCount() == 1, "Expected one ordinary arrow consumed");
                t.assertTrue(bow.getDamageValue() == 1, "Expected one point of bow durability consumed");
                t.assertTrue(!arrow.isCritArrow() && arrow.getDeltaMovement().length() > 0.1,
                        "Partial draw must launch a moving noncritical arrow");
                var aim = target.getBoundingBox().getCenter().subtract(arrow.position()).normalize();
                t.assertTrue(arrow.getDeltaMovement().normalize().dot(aim) > .85, "Arrow launched away from target");
                // Real release, owner, ammo, weapon snapshot and base damage remain intact.
                // Only standardize aim/speed so all four cases use the same impact.
                arrow.setDeltaMovement(aim.scale(2));
                if (!java.util.Objects.equals(launchRune, impactRune))
                    weapon(t, p, org.slavicmyths.finist.FinistItems.BOW.get(), impactRune);
                for (int tick = 0; tick < 16 && !arrow.isRemoved() && target.getHealth() == 1000; tick++)
                    arrow.tick();
                double damage = 1000 - target.getHealth();
                t.assertTrue(damage > 0, "Released arrow did not hit native target");
                // Both cooldowns start before the random effect roll. Check eligibility deterministically.
                if ("frost".equals(launchRune) || "frost".equals(impactRune)
                        || "waning".equals(launchRune) || "waning".equals(impactRune)) {
                    long now = world.getGameTime();
                    long frost = p.getPersistentData().getLong("FrostRuneReady");
                    long waning = target.getPersistentData().getLong("Night192RuneReady");
                    System.out.println("WINTER_RUNE_HIT launch=" + launchRune + " impact=" + impactRune
                            + " frost=" + frost + " waning=" + waning + " now=" + now);
                    t.assertTrue(frost == ("frost".equals(launchRune) ? now + 12 : 0), "Wrong frost weapon snapshot");
                    t.assertTrue(waning == ("waning".equals(launchRune) ? now + 20 : 0), "Wrong waning weapon snapshot");
                }
                System.out.println("WEAPON_LOADOUT_FINIST launch=" + launchRune + " impact=" + impactRune
                        + " archerRing=" + ring + " actualHP=" + damage);
                return damage;
            } finally { arrow.discard(); }
        } finally { target.discard(); }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void finistBowRuneAndArcherRingFourWay(GameTestHelper t) {
        double base = finistShot(t, null, null, false);
        near(t, finistShot(t, "trial_might", "trial_might", false), base * 1.10, "Bow rune alone");
        near(t, finistShot(t, null, null, true), base + 2, "Archer ring alone");
        near(t, finistShot(t, "trial_might", "trial_might", true), (base + 2) * 1.10,
                "Bow rune and archer ring exactly once");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void finistBowRuneSnapshotAfterSwitch(GameTestHelper t) {
        double plain = finistShot(t, null, null, true);
        near(t, finistShot(t, "trial_might", null, true), plain * 1.10,
                "Runed arrow keeps launch rune after switching to plain bow");
        near(t, finistShot(t, null, "trial_might", true), plain,
                "Plain arrow must not borrow a later equipped rune");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frostArrowUsesLaunchWeapon(GameTestHelper t) {
        finistShot(t, "frost", null, false);
        finistShot(t, null, "frost", false);
        finistShot(t, "frost", "waning", true);
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void waningArrowUsesLaunchWeapon(GameTestHelper t) {
        finistShot(t, "waning", null, false);
        finistShot(t, null, "waning", false);
        finistShot(t, "waning", "frost", true);
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void finistBowNoAmmoAndShortDraw(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        var bow = weapon(t, p, org.slavicmyths.finist.FinistItems.BOW.get(), "trial_might");
        accessory(t, p, "ring", "archer_ring");
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var world = t.getLevel();
        try {
            t.assertTrue(!bow.getItem().use(world, p, hand).getResult().consumesAction() && !p.isUsingItem(),
                    "Bow started without ammo or quiver");
            t.assertTrue(arrows(t, p).isEmpty() && bow.getDamageValue() == 0,
                    "Rejected use created a projectile or consumed durability");
            p.getInventory().setItem(9, new ItemStack(net.minecraft.world.item.Items.ARROW, 2));
            t.assertTrue(bow.getItem().use(world, p, hand).getResult().consumesAction() && p.isUsingItem(),
                    "Bow refused available ammo");
            bow.getItem().releaseUsing(bow, world, p, bow.getUseDuration(p) - 1);
            p.stopUsingItem();
            t.assertTrue(arrows(t, p).isEmpty() && bow.getDamageValue() == 0
                    && p.getInventory().getItem(9).getCount() == 2 && target.getHealth() == 1000,
                    "Undercharged shot spent resources or damaged target");
        } finally { target.discard(); }
        t.succeed();
    }

    private static double frostShot(GameTestHelper t, String launchRune, String impactRune, String slot, String id) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        weapon(t, p, FrostContent.STAFF.get(), launchRune);
        if (id != null) accessory(t, p, slot, id);
        p.attackStrengthTicker = 100;
        try {
            FrostSkills.action(p, 0);
            t.assertTrue(FrostSkills.data(p).getLong("BoltReady") > FrostSkills.now(p),
                    "Native cast did not set cooldown");
            var shots = t.getLevel().getEntitiesOfClass(
                    org.slavicmyths.entity.boss.winter.morozko.FrostShard.class,
                    p.getBoundingBox().inflate(10), a -> a.getOwner() == p && !a.isRemoved());
            t.assertTrue(shots.size() == 1, "Expected exactly one native FrostShard");
            var shot = shots.getFirst();
            try {
                if (!java.util.Objects.equals(launchRune, impactRune))
                    weapon(t, p, FrostContent.STAFF.get(), impactRune);
                for (int tick = 0; tick < 16 && !shot.isRemoved() && target.getHealth() == 1000; tick++)
                    shot.tick();
                double damage = 1000 - target.getHealth();
                t.assertTrue(damage > 0, "Frost bolt failed native collision");
                near(t, org.slavicmyths.morozko.FrostCold.data(target).getDouble("Value"), 11,
                        "Native frost bolt cold accumulation");
                System.out.println("WEAPON_LOADOUT_FROST launch=" + launchRune + " impact=" + impactRune
                        + " accessory=" + id + " actualHP=" + damage);
                return damage;
            } finally { shot.discard(); }
        } finally { target.discard(); }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frostBoltRuneAndWinterNecklaceFourWay(GameTestHelper t) {
        double base = frostShot(t, null, null, null, null);
        near(t, base, 26, "Base frost bolt damage");
        near(t, frostShot(t, "trial_ice", "trial_ice", null, null), base * 1.30, "Ice rune alone");
        near(t, frostShot(t, null, null, "necklace", "eternal_winter_necklace"),
                base * 1.35, "Winter necklace alone");
        near(t, frostShot(t, "trial_ice", "trial_ice", "necklace", "eternal_winter_necklace"),
                base * 1.30 * 1.35, "Ice rune and winter necklace exactly once");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void frostBoltRuneSnapshotAfterSwitch(GameTestHelper t) {
        double base = frostShot(t, null, null, "necklace", "eternal_winter_necklace");
        near(t, frostShot(t, "trial_ice", null, "necklace", "eternal_winter_necklace"), base * 1.30,
                "Delayed frost projectile must retain launch rune");
        near(t, frostShot(t, null, "trial_ice", "necklace", "eternal_winter_necklace"), base,
                "Delayed plain frost projectile must not acquire later rune");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void damageAccessoryDoesNotCrossWeaponCategories(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        weapon(t, p, ModItems.NIGHTINGALE_DAGGER.get(), "trial_might");
        double base = hit(t, p);
        t.assertTrue(base > 0, "Melee control attack did not land");
        accessory(t, p, "ring", "archer_ring");
        near(t, hit(t, p), base, "Archer ring must not boost dagger");
        double frost = frostShot(t, "trial_ice", "trial_ice", null, null);
        near(t, frostShot(t, "trial_ice", "trial_ice", "belt", "heavyweight_belt"), frost,
                "Physical belt must not boost tagged frost magic");
        near(t, frostShot(t, "trial_ice", "trial_ice", "ring", "archer_ring"), frost,
                "Arrow ring must not boost non-arrow frost magic");
        t.succeed();
    }

    private static double sulitsaShot(GameTestHelper t, boolean runeAtLaunch, boolean runeAfterLaunch,
                                       String accessorySlot, String accessoryId) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", "iron_sulitsa"));
        t.assertTrue(item instanceof org.slavicmyths.combat.ThrowingWeaponItem, "Iron sulitsa registry mismatch");
        var stack = weapon(t, p, item, runeAtLaunch ? "trial_might" : null);
        if (accessoryId != null) accessory(t, p, accessorySlot, accessoryId);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var world = t.getLevel();
        try {
            t.assertTrue(item.use(world, p, hand).getResult().consumesAction() && p.isUsingItem(),
                    "Sulitsa did not begin use");
            item.releaseUsing(stack, world, p, stack.getUseDuration(p) - 20);
            p.stopUsingItem();
            var shots = world.getEntitiesOfClass(org.slavicmyths.combat.WeaponProjectile.class,
                    p.getBoundingBox().inflate(10), a -> a.getOwner() == p && !a.isRemoved());
            t.assertTrue(stack.isEmpty() && shots.size() == 1, "Throw must transfer exactly one stack");
            var shot = shots.getFirst();
            try {
                var origin = shot.getPickupItemStackOrigin().copy();
                t.assertTrue(origin.is(item) && origin.getDamageValue() == 1
                        && Runes.has(origin, "trial_might") == runeAtLaunch, "Thrown weapon lost component state");
                t.assertTrue(p.getCooldowns().isOnCooldown(item), "Throw cooldown absent");
                weapon(t, p, ModItems.NIGHTINGALE_DAGGER.get(), runeAfterLaunch ? "trial_might" : null);
                var aim = target.getBoundingBox().getCenter().subtract(shot.position()).normalize();
                t.assertTrue(shot.getDeltaMovement().normalize().dot(aim) > .85, "Sulitsa launched in wrong direction");
                shot.setDeltaMovement(aim.scale(2.5));
                for (int tick = 0; tick < 16 && !shot.isRemoved() && target.getHealth() == 1000; tick++)
                    shot.tick();
                double damage = 1000 - target.getHealth();
                t.assertTrue(damage > 0 && !shot.isRemoved(), "Sulitsa native collision or recovery failed");
                // Force the recovery-ready state only after the actual hit, as in the older pickup regression.
                shot.setNoPhysics(true);
                shot.shakeTime = 0;
                shot.playerTouch(p);
                shot.playerTouch(p);
                t.assertTrue(shot.isRemoved() && p.getInventory().countItem(item) == 1, "Repeated pickup duplicated weapon");
                var recovered = p.getInventory().items.stream().filter(x -> x.is(item)).findFirst().orElseThrow();
                t.assertTrue(ItemStack.matches(origin, recovered), "Recovered weapon lost rune or durability");
                System.out.println("WEAPON_LOADOUT_SULITSA launch=" + runeAtLaunch + " current=" + runeAfterLaunch
                        + " accessory=" + accessoryId + " actualHP=" + damage);
                return damage;
            } finally { shot.discard(); }
        } finally { target.discard(); }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void sulitsaRuneAndHeavyweightFourWay(GameTestHelper t) {
        double base = sulitsaShot(t, false, false, null, null);
        near(t, base, 7, "Iron sulitsa base projectile damage");
        near(t, sulitsaShot(t, true, false, null, null), base * 1.10, "Thrown rune with empty original hand");
        near(t, sulitsaShot(t, false, false, "belt", "heavyweight_belt"), base * 1.30, "Throw with physical belt");
        near(t, sulitsaShot(t, true, false, "belt", "heavyweight_belt"), base * 1.43,
                "Thrown rune and belt exactly once");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void sulitsaDoesNotBorrowRuneOrArcherRing(GameTestHelper t) {
        double base = sulitsaShot(t, false, false, null, null);
        near(t, sulitsaShot(t, false, true, null, null), base, "Throw must not borrow a later dagger rune");
        near(t, sulitsaShot(t, true, false, "ring", "archer_ring"), base * 1.10,
                "Arrow-only ring must not boost thrown melee weapon");
        t.succeed();
    }

    private static ItemStack chargeCrossbow(GameTestHelper t, ServerPlayer p, String id, String rune) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
        t.assertTrue(item instanceof net.minecraft.world.item.CrossbowItem, "Crossbow registry mismatch " + id);
        var crossbow = weapon(t, p, item, rune);
        p.getInventory().setItem(9, new ItemStack(net.minecraft.world.item.Items.ARROW, 2));
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        t.assertTrue(item.use(t.getLevel(), p, hand).getResult().consumesAction() && p.isUsingItem(),
                "Crossbow did not begin loading " + id);
        // Follow the item's own complete use window and onUseTick hook, rather than assuming
        // a vanilla 30-tick charge for a custom crossbow.
        int duration = crossbow.getUseDuration(p);
        t.assertTrue(duration > 1 && duration < 200, "Unexpected charge duration " + duration);
        for (int left = duration; left > 1; left--) item.onUseTick(t.getLevel(), p, crossbow, left);
        item.releaseUsing(crossbow, t.getLevel(), p, 1);
        p.stopUsingItem();
        boolean charged = net.minecraft.world.item.CrossbowItem.isCharged(crossbow);
        int ammo = p.getInventory().countItem(net.minecraft.world.item.Items.ARROW);
        int spawned = arrows(t, p).size();
        System.out.println("WEAPON_LOADOUT_CHARGE id=" + id + " duration=" + duration
                + " charged=" + charged + " arrowsRemaining=" + ammo + " spawned=" + spawned);
        t.assertTrue(charged && ammo == 1 && spawned == 0,
                "Native charge must consume one arrow, without firing: " + id + " duration=" + duration
                        + " charged=" + charged + " ammo=" + ammo + " spawned=" + spawned);
        return crossbow;
    }

    private static double serpentCrossbowShot(GameTestHelper t, String rune, boolean ring) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        try {
            var stack = chargeCrossbow(t, p, "serpent_crossbow", rune);
            if (ring) accessory(t, p, "ring", "archer_ring");
            stack.getItem().use(t.getLevel(), p, net.minecraft.world.InteractionHand.MAIN_HAND);
            var shots = arrows(t, p);
            t.assertTrue(shots.size() == 1 && !net.minecraft.world.item.CrossbowItem.isCharged(stack)
                    && p.getInventory().countItem(net.minecraft.world.item.Items.ARROW) == 1
                    && stack.getDamageValue() == 1, "Crossbow fire count, charge or durability mismatch");
            var shot = shots.getFirst();
            try {
                var aim = target.getBoundingBox().getCenter().subtract(shot.position()).normalize();
                t.assertTrue(shot.getDeltaMovement().normalize().dot(aim) > .85, "Crossbow fired away from target");
                shot.setCritArrow(false);
                shot.setDeltaMovement(aim.scale(2));
                for (int tick = 0; tick < 16 && !shot.isRemoved() && target.getHealth() == 1000; tick++) shot.tick();
                double damage = 1000 - target.getHealth();
                t.assertTrue(damage > 0, "Crossbow did not hit");
                System.out.println("WEAPON_LOADOUT_CROSSBOW rune=" + rune + " ring=" + ring + " actualHP=" + damage);
                return damage;
            } finally { shot.discard(); }
        } finally { target.discard(); }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void serpentCrossbowRuneAndArcherFourWay(GameTestHelper t) {
        double base = serpentCrossbowShot(t, null, false);
        t.assertTrue(base >= 32, "Regular serpent crossbow lost its minimum 32 HP");
        near(t, serpentCrossbowShot(t, "trial_might", false), base * 1.10, "Crossbow rune");
        near(t, serpentCrossbowShot(t, null, true), base + 2, "Crossbow ring");
        near(t, serpentCrossbowShot(t, "trial_might", true), (base + 2) * 1.10, "Crossbow combined bonuses");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void threeBreathCrossbowModesAndVolleyAccounting(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        try {
            var stack = chargeCrossbow(t, p, "three_breath_crossbow", "trial_might");
            accessory(t, p, "ring", "archer_ring");
            var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
            p.setShiftKeyDown(true);
            for (int expected : new int[]{1, 2, 0}) {
                stack.getItem().use(t.getLevel(), p, hand);
                t.assertTrue(org.slavicmyths.gorynych.SerpentCrossbow.state(stack).getInt("Mode") == expected
                        && net.minecraft.world.item.CrossbowItem.isCharged(stack)
                        && stack.getDamageValue() == 0 && arrows(t, p).isEmpty(),
                        "Shift mode selection consumed loaded ammo or fired");
            }
            p.setShiftKeyDown(false);
            stack.getItem().use(t.getLevel(), p, hand);
            var shots = arrows(t, p);
            try {
                t.assertTrue(shots.size() == 3 && !net.minecraft.world.item.CrossbowItem.isCharged(stack)
                        && p.getInventory().countItem(net.minecraft.world.item.Items.ARROW) == 1
                        && stack.getDamageValue() == 3, "Special fan must fire 3 rounds from one charge");
                var lanes = new java.util.HashSet<Integer>();
                var volleyIds = new java.util.HashSet<java.util.UUID>();
                for (var shot : shots) {
                    var n = shot.getPersistentData();
                    t.assertTrue(n.hasUUID(org.slavicmyths.gorynych.CrossbowDamage.VOLLEY)
                            && n.getInt("GorynychImpactMode") == 1, "Volley identity or mode missing");
                    int lane = n.getInt("GorynychMuzzleLane");
                    lanes.add(lane);
                    volleyIds.add(n.getUUID(org.slavicmyths.gorynych.CrossbowDamage.VOLLEY));
                    t.assertTrue(lane == 0 || shot.pickup == net.minecraft.world.entity.projectile.AbstractArrow.Pickup.CREATIVE_ONLY,
                            "Bonus arrow can be recovered in survival");
                }
                t.assertTrue(lanes.equals(java.util.Set.of(0, 1, 2)) && volleyIds.size() == 1,
                        "Fan volley needs three distinct lanes and one shared identity");
            } finally { shots.forEach(x -> x.discard()); }
        } finally { target.discard(); }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void weaponRuneCompatibilityInventory(GameTestHelper t) {
        var catalog = org.slavicmyths.content.weapons.RegisteredWeaponCatalog.all();
        var seen = new java.util.HashSet<String>();
        int noSlots = 0, noCompatible = 0;
        var gson = new com.google.gson.Gson();
        for (var entry : catalog) {
            var stack = entry.newStack();
            t.assertTrue(seen.add(entry.id()) && !stack.isEmpty(), "Duplicate or missing registered weapon " + entry.id());
            int capacity = Runes.capacity(stack);
            t.assertTrue(capacity >= 0, "Negative rune capacity for " + entry.id());
            var compatible = new java.util.ArrayList<String>();
            for (String rune : Runes.IDS) {
                if (Runes.compatible(stack, rune)
                        && Runes.installationReason(1, capacity, 1, List.of(), rune, true).isEmpty()) compatible.add(rune);
            }
            boolean normal = entry.descriptor().role() == org.slavicmyths.content.weapons.WeaponDefinitionCatalog.Role.WEAPON;
            if (normal && capacity == 0) noSlots++;
            if (normal && compatible.isEmpty()) noCompatible++;
            var row = new java.util.LinkedHashMap<String,Object>();
            row.put("id", entry.id());
            row.put("family", entry.family().name());
            row.put("role", entry.descriptor().role().name());
            row.put("category", Runes.category(stack));
            row.put("capacity", capacity);
            row.put("explicitNoReforging", Runes.tagged(stack, "no_reforging"));
            row.put("compatibleRunes", compatible);
            System.out.println("WEAPON_LOADOUT_COMPAT " + gson.toJson(row));
        }
        t.assertTrue(seen.equals(org.slavicmyths.content.weapons.WeaponDefinitionCatalog.ids()) && !seen.isEmpty(),
                "Rune admission inventory missed declared IDs");
        System.out.println("WEAPON_LOADOUT_COMPAT_COMPLETE ids=" + seen.size()
                + " weaponRoleWithoutSlots=" + noSlots + " weaponRoleWithoutCompatibleRunes=" + noCompatible);
        // Missing admission is reported for independent review, not silently converted into a product defect.
        t.succeed();
    }

    // Independent historical review list (38). This tests transaction integrity,
    // not whether the design should grant sockets to each weapon.
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void regionalWeaponRuneAdmissionTransactions(GameTestHelper t) {
        var ids = List.of(
                "badlands_aspid_furnace","badlands_axe","badlands_berdysh","badlands_clay_heart","badlands_copper_crown","badlands_gold_tongs",
                "badlands_mace","badlands_malachite_gauntlets","badlands_scythe","badlands_spear","badlands_sword","badlands_wind_horn",
                "buried_hammer","colony_scepter","desert_glass_blade","dune_mace","four_winds_fists","hala_solar_staff","lamya_weapon",
                "quicksand_whip","sand_sling","scorpion_double_sting","stinger_dagger",
                "div_claws","div_staff","hyena_knuckles","jackal_daggers","polkan_axe","polkan_spear","skarapeya_blade","skarapeya_gusli","skarapeya_needle","skarapeya_whip",
                "northern_beast_claws","silence_blades","fire_healing_staff","ice_healing_staff","seven_seas_staff");
        t.assertTrue(ids.size()==38 && new java.util.HashSet<>(ids).size()==38,"Regional review list incomplete");
        var p=Accessories278GameTests.player(t);
        var gson=new com.google.gson.Gson();
        int excluded=0,forgeable=0,installed=0;
        for(String id:ids){
            p.giveExperienceLevels(100);
            var stack=runeContractStack(t,id,1);var original=stack.copy();
            int capacity=Runes.capacity(stack);int slots=Runes.slots(stack);
            t.assertTrue(capacity>=0&&slots==0&&Runes.list(stack).isEmpty(),"Unexpected fresh weapon state "+id);
            var inv=new net.minecraft.world.SimpleContainer(2);
            inv.setItem(0,stack);inv.setItem(1,new ItemStack(net.minecraft.world.item.Items.IRON_INGOT,3));
            var compatible=new java.util.ArrayList<String>();
            for(String rune:Runes.IDS)if(Runes.compatible(stack,rune))compatible.add(rune);
            if(capacity==0){
                excluded++;
                t.assertTrue(compatible.isEmpty(),id+" zero capacity admits a rune");
                int xp=p.experienceLevel;
                t.assertTrue(Runes.blocker(p,inv,0)!=null&&Runes.preview(inv,0).isEmpty(),id+" zero capacity allows forging");
                Runes.operation(p,inv,0);
                t.assertTrue(inv.getItem(1).getCount()==3&&p.experienceLevel==xp&&ItemStack.isSameItemSameComponents(stack,original),id+" refused forge mutated resources");
                for(String runeId:List.of("rune_of_waning","frost_rune","rune_rift_v")){
                    inv.setItem(1,runeContractStack(t,runeId,2));
                    t.assertTrue(Runes.blocker(p,inv,1)!=null&&Runes.preview(inv,1).isEmpty(),id+" allows "+runeId);
                    Runes.operation(p,inv,1);
                    t.assertTrue(inv.getItem(1).getCount()==2&&p.experienceLevel==xp&&ItemStack.isSameItemSameComponents(stack,original),id+" refused installation mutated resources");
                }
            }else{
                forgeable++;
                t.assertTrue(Runes.blocker(p,inv,0)==null&&Runes.slots(Runes.preview(inv,0))==1&&ItemStack.isSameItemSameComponents(stack,original),id+" valid first socket preview inconsistent");
                Runes.operation(p,inv,0);
                t.assertTrue(Runes.slots(stack)==1&&inv.getItem(1).isEmpty(),id+" actual first socket not created or wrong cost");
                // Pick a real registered admitted rune; do not invent a family-specific design.
                for(String rune:compatible){
                    var key=ResourceLocation.fromNamespaceAndPath("slavicmyths",Runes.itemId(rune));
                    if(!BuiltInRegistries.ITEM.containsKey(key))continue;
                    var material=new ItemStack(BuiltInRegistries.ITEM.get(key),2);
                    inv.setItem(1,material);
                    if(Runes.blocker(p,inv,1)!=null)continue;
                    t.assertTrue(Runes.list(Runes.preview(inv,1)).equals(List.of(rune))&&Runes.list(stack).isEmpty(),id+" installation preview mutated source");
                    Runes.operation(p,inv,1);
                    t.assertTrue(Runes.list(stack).equals(List.of(rune))&&inv.getItem(1).getCount()==1,id+" actual rune installation mismatch");
                    installed++;break;
                }
            }
            System.out.println("REGIONAL_RUNE_REVIEW "+gson.toJson(java.util.Map.of(
                    "id",id,"category",Runes.category(stack),"capacity",capacity,"compatible",compatible,
                    "no_reforging",Runes.tagged(stack,"no_reforging"),"design","REVIEW_REQUIRED")));
        }
        t.assertTrue(excluded+forgeable==38,"Regional admission coverage incomplete");
        System.out.println("REGIONAL_RUNE_REVIEW_COMPLETE ids=38 zero="+excluded+" positive="+forgeable+" installations="+installed);
        t.succeed();
    }

    // Independent values from docs/balance/weapon-audit-20261204/README.md.
    // Native server actions with fixed aimed target, not visual/catalog discovery.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void steppePairedDashDamageAndCooldown(GameTestHelper t) {
        var right=org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        String[] ids={"jackal_daggers","hyena_knuckles","hyena_knuckles","div_claws"};
        double[] hp={1000,1000,400,1000},damage={18,18,24,28};
        for(int i=0;i<ids.length;i++){
            var p=Accessories278GameTests.player(t);
            p.moveTo(p.getX(),240,p.getZ());p.setYRot(0);p.setXRot(0);p.setNoGravity(true);
            var held=weapon(t,p,runeContractStack(t,ids[i],1).getItem(),null);
            // 1.75 blocks is inside aim range; the short movement branch avoids a fake teleport.
            var target=endCombatTarget(t,p,0,1.75);
            try{
                target.setHealth((float)hp[i]);int wear=held.getDamageValue();
                var key="SteppeCD_"+ids[i]+"_"+right.id();
                long now=p.serverLevel().getGameTime();
                endSkillCast(t,p,held,right);
                near(t,hp[i]-target.getHealth(),damage[i],ids[i]+" direct ПКМ damage at "+hp[i]);
                near(t,held.getDamageValue()-wear,1,ids[i]+" direct cast wear");
                near(t,p.getPersistentData().getLong(key)-now,100,ids[i]+" direct cast cooldown");
                target.invulnerableTime=0;
                endSkillCast(t,p,held,right);
                near(t,hp[i]-target.getHealth(),damage[i],ids[i]+" refused cooldown did not damage");
                near(t,held.getDamageValue()-wear,1,ids[i]+" refused cooldown did not consume wear");
                System.out.println("STEPPE_ACTION_RECEIPT "+ids[i]+" right hp="+hp[i]+" damage="+damage[i]+" wear=1 cooldown=100");
            }finally{target.discard();}
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void hyenaNativeWoundedThreshold(GameTestHelper t) {
        var p=Accessories278GameTests.player(t);
        p.moveTo(p.getX(),240,p.getZ());p.setNoGravity(true);
        var held=weapon(t,p,runeContractStack(t,"hyena_knuckles",1).getItem(),null);
        var target=endCombatTarget(t,p,0,1.5);
        try{
            target.setHealth(800);double control=endNativeAttack(t,p,target);
            near(t,control,12,"Hyena base melee damage");
            target.setHealth(500);near(t,endNativeAttack(t,p,target),control,"Exactly half health is not wounded");
            target.setHealth(499);near(t,endNativeAttack(t,p,target),control*1.2,"Below half health gains twenty percent");
            weapon(t,p,net.minecraft.world.item.Items.IRON_SWORD,null);
            target.setHealth(800);double sword=endNativeAttack(t,p,target);
            target.setHealth(400);near(t,endNativeAttack(t,p,target),sword,"Wounded effect does not leak to iron sword");
            System.out.println("STEPPE_ACTION_RECEIPT hyena_knuckles native threshold 800/500/499 and iron sword control");
        }finally{target.discard();}
        t.succeed();
    }

    // EQ-W15: fixed inventory from the approved End/Academy four-socket contract,
    // not from the production classification used by capacity().
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endWeaponRuneCapacityContract(GameTestHelper t) {
        for (String id : List.of("end_kladenets", "end_watcher_lantern", "end_dream_grimoire",
                "end_primordial_bone", "end_whale_resonator", "end_world_eye",
                "end_oblivion_chain", "end_rift_rings", "end_void_gauntlet", "end_heaven_wing",
                "academy_dream_grimoire", "academy_reality_tome", "academy_mentor_bracers",
                "academy_archive_quill", "academy_alchemist_gauntlet", "academy_arsenal_ring")) {
            ItemStack stack = runeContractStack(t, id, 1);
            t.assertTrue(Runes.capacity(stack) == 4 && Runes.max(stack) == 4,
                    id + " must support four sockets, actual=" + Runes.capacity(stack));
        }
        for (String id : List.of("end_living_star_chalice", "end_sphere_choir")) {
            ItemStack stack = runeContractStack(t, id, 1);
            t.assertTrue(Runes.capacity(stack) == 0 && Runes.max(stack) == 0,
                    id + " is a support relic and must have no sockets");
            for (String rune : Runes.IDS) {
                t.assertTrue(!Runes.compatible(stack, rune), id + " wrongly admits " + rune);
            }
            var inv = new net.minecraft.world.SimpleContainer(2);
            inv.setItem(0, stack);
            inv.setItem(1, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 3));
            t.assertTrue(Runes.preview(inv, 0).isEmpty(), id + " must not preview a socket");
        }
        System.out.println("WEAPON_LOADOUT_END_CAPACITY attacking=16 support=2");
        t.succeed();
    }

    private static ItemStack runeContractStack(GameTestHelper t, String id, int count) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths", id));
        t.assertTrue(item != net.minecraft.world.item.Items.AIR, "Missing contract item " + id);
        return new ItemStack(item, count);
    }

    // EQ-W16: exercise the actual authoritative operation (not only a writable
    // ItemStack). Three pre-existing sockets are a fixture, not a forge test.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endWeaponFourthSocketIsLast(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.giveExperienceLevels(100);
        var blade = runeContractStack(t, "end_kladenets", 1);
        Runes.write(blade, 3, List.of());
        var inv = new net.minecraft.world.SimpleContainer(2);
        inv.setItem(0, blade);
        inv.setItem(1, new ItemStack(ModItems.PERUNITE.get(), 6));
        p.getInventory().setItem(9, new ItemStack(ModItems.OVINNIK_CLAW.get(), 2));
        t.assertTrue(Runes.blocker(p, inv, 0) == null, "Fourth socket must be forgeable");
        t.assertTrue(Runes.slots(Runes.preview(inv, 0)) == 4 && Runes.slots(blade) == 3,
                "Preview must offer four slots without modifying the input");
        Runes.operation(p, inv, 0);
        t.assertTrue(Runes.slots(blade) == 4 && Runes.list(blade).isEmpty(),
                "Actual forge must open exactly the fourth socket");
        int material = inv.getItem(1).getCount();
        int extra = p.getInventory().countItem(ModItems.OVINNIK_CLAW.get());
        int xp = p.experienceLevel;
        t.assertTrue(Runes.blocker(p, inv, 0) != null && Runes.preview(inv, 0).isEmpty(),
                "Fifth socket must be refused");
        Runes.operation(p, inv, 0);
        t.assertTrue(Runes.slots(blade) == 4 && inv.getItem(1).getCount() == material
                && p.getInventory().countItem(ModItems.OVINNIK_CLAW.get()) == extra
                && p.experienceLevel == xp, "Rejected fifth socket consumed resources or changed state");
        System.out.println("WEAPON_LOADOUT_END_FORGE slots=4 fifthRejected=true");
        t.succeed();
    }

    // EQ-W17: actual installation, rejection without loss, and removal. The
    // four already-open sockets isolate rune admission from socket forging.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endWeaponTierVInstallRejectRemove(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.giveExperienceLevels(100);
        var blade = runeContractStack(t, "end_kladenets", 1);
        Runes.write(blade, 4, List.of());
        blade.setDamageValue(17);
        var inv = new net.minecraft.world.SimpleContainer(2);
        inv.setItem(0, blade);
        inv.setItem(1, runeContractStack(t, "rune_rift_v", 2));
        t.assertTrue(Runes.blocker(p, inv, 1) == null, "Rift V must be installable on Kladenets");
        var preview = Runes.preview(inv, 1);
        t.assertTrue(Runes.list(preview).equals(List.of("rift_v")) && Runes.list(blade).isEmpty(),
                "Installation preview changed input or omitted rune");
        Runes.operation(p, inv, 1);
        t.assertTrue(Runes.list(blade).equals(List.of("rift_v")) && inv.getItem(1).getCount() == 1
                && blade.getDamageValue() == 17, "Installing V must consume exactly one rune and preserve damage");
        for (String rejected : List.of("rift_v", "displacement_v")) {
            inv.setItem(1, runeContractStack(t, "rune_" + rejected, 1));
            int xp = p.experienceLevel;
            t.assertTrue(Runes.blocker(p, inv, 1) != null && Runes.preview(inv, 1).isEmpty(),
                    "A second V rune must be refused: " + rejected);
            Runes.operation(p, inv, 1);
            t.assertTrue(Runes.list(blade).equals(List.of("rift_v")) && inv.getItem(1).getCount() == 1
                    && p.experienceLevel == xp && blade.getDamageValue() == 17,
                    "Rejected V installation changed inventory, experience or durability: " + rejected);
        }
        var returned = runeContractStack(t, "rune_rift_v", 1).getItem();
        int before = p.getInventory().countItem(returned);
        Runes.operation(p, inv, 2);
        t.assertTrue(Runes.list(blade).isEmpty() && Runes.slots(blade) == 4
                && blade.getDamageValue() == 17 && p.getInventory().countItem(returned) == before + 1,
                "Removal must return exactly one rune and preserve sockets/durability");
        int xp = p.experienceLevel;
        Runes.operation(p, inv, 2);
        t.assertTrue(p.getInventory().countItem(returned) == before + 1 && p.experienceLevel == xp,
                "Repeated removal must not duplicate a rune or consume XP");
        System.out.println("WEAPON_LOADOUT_END_V_TRANSACTION installed=1 rejected=2 removed=1");
        t.succeed();
    }

    // EQ-W18: isolate the independent IV/V conflict rule from item-category
    // admission. compatible=true intentionally tests the conflict layer only.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void tierFourAndFiveConflictBothDirections(GameTestHelper t) {
        for (String iv : List.of("earth_lord_iv", "perun_rage_iv", "mastery_iv")) {
            t.assertTrue(Runes.installationReason(1, 4, 4, List.of(), iv, true).isEmpty(),
                    "IV control must be a registered admissible identity: " + iv);
            t.assertTrue(Runes.installationReason(1, 4, 4, List.of(iv), "rift_v", true).equals("v_occupied"),
                    "IV then V must conflict: " + iv);
            t.assertTrue(Runes.installationReason(1, 4, 4, List.of("rift_v"), iv, true).equals("v_occupied"),
                    "V then IV must conflict: " + iv);
        }
        t.succeed();
    }


    // EQ-W19–23: actual damage event path; normalize vanilla charge and i-frames
    // to isolate per-hit rune behavior, not to measure natural sustained DPS.
    private static Item endCombatWeapon(GameTestHelper t) {
        return runeContractStack(t, "end_primordial_bone", 1).getItem();
    }

    private static net.minecraft.world.entity.monster.Pillager endCombatTarget(
            GameTestHelper t, ServerPlayer p, double x, double z) {
        var target = EntityType.PILLAGER.create(t.getLevel());
        t.assertTrue(target != null, "Pillager fixture unavailable");
        target.moveTo(p.getX() + x, p.getY(), p.getZ() + z);
        target.setNoAi(true);
        target.setNoGravity(true);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        target.getAttribute(Attributes.ARMOR).setBaseValue(0);
        target.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        target.setHealth(1000);
        target.setPersistenceRequired();
        t.getLevel().getChunk(target.blockPosition());
        t.assertTrue(t.getLevel().addFreshEntity(target), "End target spawn rejected");
        return target;
    }

    private static double endNativeAttack(GameTestHelper t, ServerPlayer p,
            net.minecraft.world.entity.LivingEntity target) {
        target.invulnerableTime = 0;
        p.setSprinting(false);
        p.fallDistance = 0;
        p.attackStrengthTicker = 100;
        float before = target.getHealth();
        p.attack(target);
        double loss = before - target.getHealth();
        t.assertTrue(loss > 0, "End native attack did not damage target");
        return loss;
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSoulLeechWithLongevityFourWay(GameTestHelper t) {
        for (int i = 0; i < 4; i++) {
            var p = Accessories278GameTests.player(t);
            p.moveTo(p.getX(), 200, p.getZ());
            boolean rune = (i & 1) != 0, necklace = (i & 2) != 0;
            weapon(t, p, endCombatWeapon(t), rune ? "stolen_soul_v" : null);
            if (necklace) accessory(t, p, "necklace", "longevity_necklace");
            var target = endCombatTarget(t, p, 2, 0);
            try {
                for (int hitIndex = 0; hitIndex < 2; hitIndex++) {
                    p.setHealth(10);
                    double loss = endNativeAttack(t, p, target);
                    near(t, loss, 49, "Bone primary damage");
                    double gain = rune ? Math.min(4, loss * .05) * (necklace ? 1.5 : 1) : 0;
                    near(t, p.getHealth(), 10 + gain, "Soul healing combination " + i + " hit " + hitIndex);
                }
                weapon(t, p, endCombatWeapon(t), null);
                p.setHealth(10);
                endNativeAttack(t, p, target);
                near(t, p.getHealth(), 10, "No leech after switching to plain stack");
            } finally { target.discard(); }
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSoulFifthHitAndHealingCap(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 200, p.getZ());
        weapon(t, p, endCombatWeapon(t), "stolen_soul_v");
        var target = endCombatTarget(t, p, 2, 0);
        try {
            for (int i = 1; i <= 6; i++) {
                p.setHealth(10);
                near(t, endNativeAttack(t, p, target), i == 5 ? 49 * 1.8 : 49, "Soul damage at hit " + i);
                near(t, p.getHealth(), 10 + 49 * .05, "Soul bonus must not recursively leech");
            }
            // Separate high-damage event; not a claim of a native 100 HP Bone swing.
            var capTarget = endCombatTarget(t, p, -2, 0);
            try {
                p.setHealth(10);
                t.assertTrue(capTarget.hurt(p.damageSources().playerAttack(p), 100F), "Cap control did not land");
                near(t, p.getHealth(), 14, "Soul healing cap");
            } finally { capTarget.discard(); }
        } finally { target.discard(); }
        t.succeed();
    }


    // ClassControl.resistant includes max health >=100; use a legal control
    // target and refill health between isolated hits, never weaken the rule.
    private static void endControlTarget(GameTestHelper t, ServerPlayer p,
            net.minecraft.world.entity.monster.Pillager target) {
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80);
        target.setHealth(80);
        t.assertTrue(!org.slavicmyths.combat.CombatTargeting.controlResistant(target)
                && org.slavicmyths.combat.CombatTargeting.canControl(p, target)
                && !org.slavicmyths.combat.CombatTargeting.bossMode(target),
                "Fixture must be a non-resistant controllable mob");
    }

    private static double endControlAttack(GameTestHelper t, ServerPlayer p,
            net.minecraft.world.entity.monster.Pillager target) {
        target.setHealth(80);
        target.setTarget(null);
        return endNativeAttack(t, p, target);
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSleepThirdHitAndTargetIsolation(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 200, p.getZ());
        weapon(t, p, endCombatWeapon(t), "eternal_sleep_v");
        var a = endCombatTarget(t, p, 2, 0);
        var b = endCombatTarget(t, p, -2, 0);
        endControlTarget(t, p, a); endControlTarget(t, p, b);
        var effect = org.slavicmyths.registry.ModEffects.DROWSINESS;
        try {
            endControlAttack(t, p, a);
            t.assertTrue(a.hasEffect(effect) && a.getEffect(effect).getAmplifier() == 0, "First mark");
            endControlAttack(t, p, a);
            t.assertTrue(a.getEffect(effect) != null && a.getEffect(effect).getAmplifier() == 1, "Second mark");
            endControlAttack(t, p, b);
            t.assertTrue(b.hasEffect(effect) && b.getEffect(effect).getAmplifier() == 0, "Target isolation");
            endControlAttack(t, p, b);
            endControlAttack(t, p, b);
            var sleep = b.getEffect(effect);
            t.assertTrue(sleep != null && sleep.getAmplifier() == 2 && sleep.getDuration() == 60, "Third hit sleep");
            b.removeEffect(effect);
            endControlAttack(t, p, b);
            t.assertTrue(!b.hasEffect(effect), "Target cooldown must block a fresh mark");
        } finally { a.discard(); b.discard(); }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endOblivionArmorStacksAndCap(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 200, p.getZ());
        weapon(t, p, endCombatWeapon(t), "oblivion_v");
        var target = endCombatTarget(t, p, 2, 0);
        target.getAttribute(Attributes.ARMOR).setBaseValue(20);
        try {
            for (int i = 1; i <= 6; i++) {
                endNativeAttack(t, p, target);
                var debuff = target.getEffect(org.slavicmyths.registry.ModEffects.END_OBLIVION);
                t.assertTrue(debuff != null && debuff.getDuration() == 100, "Five-second debuff");
                near(t, target.getAttributeValue(Attributes.ARMOR), 20 - Math.min(i, 5), "Armor at hit " + i);
            }
            target.removeEffect(org.slavicmyths.registry.ModEffects.END_OBLIVION);
            near(t, target.getAttributeValue(Attributes.ARMOR), 20, "Armor restored");
        } finally { target.discard(); }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endRiftThirdHitDelayedArea(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 200, p.getZ());
        weapon(t, p, endCombatWeapon(t), "rift_v");
        var target = endCombatTarget(t, p, 2, 0);
        var nearby = endCombatTarget(t, p, 2, 2);
        var outside = endCombatTarget(t, p, 2, 6);
        for (int i = 0; i < 3; i++)
            near(t, endNativeAttack(t, p, target), 49, "Rift primary hit " + i);
        final double after = target.getHealth();
        final long started = p.serverLevel().getServer().overworld().getGameTime();
        var root = org.slavicmyths.rpg.PathData.data(p).getCompound("EndRuneV");
        var pending = root.getCompound("rift_pending");
        t.assertTrue(pending.hasUUID("target") && pending.getUUID("target").equals(target.getUUID()), "Rift pending target missing after three hits");
        near(t, pending.getLong("due") - started, 40, "Rift delay");
        near(t, pending.getFloat("damage"), 29.4, "Rift pending damage");
        t.runAfterDelay(38, () -> {
            p.tick(); p.doTick();
            t.assertTrue(p.serverLevel().getServer().overworld().getGameTime() < started + 40, "Early checkpoint");
            near(t, target.getHealth(), after, "No rift before two seconds");
            near(t, nearby.getHealth(), 1000, "No early area damage");
            t.assertTrue(root.contains("rift_pending"), "Rift pending cleared before deadline");
        });
        t.runAfterDelay(42, () -> {
            try {
                System.out.println("WEAPON_LOADOUT_RIFT beforeTick alive=" + target.isAlive()
                        + " loaded=" + (p.serverLevel().getEntity(target.getUUID()) == target)
                        + " distance=" + p.distanceToSqr(target) + " pending=" + root.contains("rift_pending")
                        + " eligible=" + p.isAlive() + " now=" + p.serverLevel().getServer().overworld().getGameTime());
                p.tick(); p.doTick();
                System.out.println("WEAPON_LOADOUT_RIFT afterTick pending=" + root.contains("rift_pending") + " health=" + target.getHealth());
                t.assertTrue(p.serverLevel().getServer().overworld().getGameTime() >= started + 40, "Late checkpoint");
                near(t, after - target.getHealth(), 49 * .6, "Rift target receives 60 percent");
                near(t, 1000 - nearby.getHealth(), 49 * .6, "Rift damages nearby hostile");
                near(t, outside.getHealth(), 1000, "Outside radius");
            } finally { target.discard(); nearby.discard(); outside.discard(); }
            t.succeed();
        });
    }


    // EQ-W24: three real hits, 70% area bonus, no collateral beyond radius.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSkyResonanceThirdHitArea(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 240, p.getZ());
        weapon(t, p, endCombatWeapon(t), "sky_resonance_v");
        var target = endCombatTarget(t, p, 2, 0);
        var nearby = endCombatTarget(t, p, 2, 3);
        var outside = endCombatTarget(t, p, 2, 7);
        try {
            for (int i = 1; i <= 4; i++) {
                near(t, endNativeAttack(t, p, target), i == 3 ? 83.3 : 49, "Resonance hit " + i);
                near(t, nearby.getHealth(), i >= 3 ? 965.7 : 1000, "Nearby resonance hit " + i);
                near(t, outside.getHealth(), 1000, "Outside resonance radius");
            }
        } finally { target.discard(); nearby.discard(); outside.discard(); }
        t.succeed();
    }

    // EQ-W25: check the real teleport, not only a saved hit counter.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endDisplacementTenthHitAndCooldown(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 160, p.getZ());
        weapon(t, p, endCombatWeapon(t), "displacement_v");
        var target = endCombatTarget(t, p, 2, 0);
        var other = endCombatTarget(t, p, -2, 0);
        endControlTarget(t, p, target); endControlTarget(t, p, other);
        final double y = target.getY(), x = target.getX(), z = target.getZ();
        try {
            for (int i = 1; i <= 10; i++) {
                near(t, endControlAttack(t, p, target), 49, "Displacement hit " + i);
                near(t, target.getY(), i == 10 ? y + 100 : y, "Teleport threshold " + i);
            }
            near(t, target.getX(), x, "Teleport retains X");
            near(t, target.getZ(), z, "Teleport retains Z");
            near(t, target.fallDistance, 0, "No artificial fall distance");
            for (int i = 0; i < 10; i++) endControlAttack(t, p, other);
            near(t, other.getY(), y, "Cooldown must block teleport on another target");
            var state = org.slavicmyths.rpg.PathData.data(p).getCompound("EndRuneV");
            near(t, state.getLong("displacement_v_ready") - p.serverLevel().getServer().overworld().getGameTime(),
                    600, "Displacement cooldown duration");
        } finally { target.discard(); other.discard(); }
        t.succeed();
    }

    // EQ-W26: cone geometry and status. Does not claim periodic flame damage:
    // that requires a real player in the server player list.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endDragonFlameAndFifthHitCone(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 250, p.getZ());
        weapon(t, p, endCombatWeapon(t), "dragon_heritage_v");
        var target = endCombatTarget(t, p, 3, 0);
        var front = endCombatTarget(t, p, 5, 1);
        var rear = endCombatTarget(t, p, -1, 0);
        var flame = org.slavicmyths.registry.ModEffects.END_DRAGON_FLAME;
        try {
            for (int i = 1; i <= 5; i++) {
                near(t, endNativeAttack(t, p, target), i == 5 ? 78.4 : 49, "Dragon hit " + i);
                var status = target.getEffect(flame);
                t.assertTrue(status != null && status.getDuration() == 80, "Four-second dragon flame");
                near(t, front.getHealth(), i == 5 ? 970.6 : 1000, "Front cone damage");
                near(t, rear.getHealth(), 1000, "Rear entity outside cone");
            }
            t.assertTrue(front.hasEffect(flame) && !rear.hasEffect(flame), "Cone status targeting");
        } finally { target.discard(); front.discard(); rear.discard(); }
        t.succeed();
    }

    private static void endSkillCast(GameTestHelper t, ServerPlayer p, ItemStack held,
            org.slavicmyths.combat.WeaponInputHandler.Action action) {
        t.assertTrue(held == p.getMainHandItem()
                && held.getItem() instanceof org.slavicmyths.combat.WeaponInputHandler,
                "Invalid server skill fixture");
        var handler = (org.slavicmyths.combat.WeaponInputHandler) held.getItem();
        t.assertTrue(handler.intercepts(action), "Unsupported skill action " + action);
        p.setShiftKeyDown(action.shifted());
        handler.onWeaponAction(p, held, action);
    }

    // EQ-W27: fixed independent skill values plus documented rune multipliers.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSpecialSkillRuneMultipliers(GameTestHelper t) {
        var right = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        var shiftLeft = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_LEFT_CLICK;
        String[] ids = {"end_whale_resonator", "end_rift_rings", "end_void_gauntlet", "end_world_eye"};
        String[] runes = {"sky_resonance_v", "rift_v", "rift_v", "constellations_v"};
        double[] base = {44, 42, 45, 36};
        double[] multiplier = {1.5, 1.25, 1.25, 1.3};
        for (int i = 0; i < ids.length; i++) {
            for (boolean runed : new boolean[]{false, true}) {
                var p = Accessories278GameTests.player(t);
                p.moveTo(p.getX(), 260, p.getZ());
                p.setYRot(0); p.setXRot(0);
                var held = weapon(t, p, runeContractStack(t, ids[i], 1).getItem(), runed ? runes[i] : null);
                var target = endCombatTarget(t, p, 0, 5);
                try {
                    endSkillCast(t, p, held, i == 2 ? shiftLeft : right);
                    near(t, 1000 - target.getHealth(), base[i] * (runed ? multiplier[i] : 1),
                            ids[i] + " skill damage runed=" + runed);
                    t.assertTrue(held.getDamageValue() == 1, "Successful skill consumes one durability");
                    float health = target.getHealth();
                    target.invulnerableTime = 0;
                    endSkillCast(t, p, held, i == 2 ? shiftLeft : right);
                    near(t, target.getHealth(), health, "Blocked skill cannot damage target");
                    t.assertTrue(held.getDamageValue() == 1, "Blocked skill consumes no durability");
                } finally { target.discard(); }
            }
        }
        t.succeed();
    }

    // EQ-W28: native successful active skills must cause three actual rain hits.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endConstellationsThreeSkillsAndRain(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 230, p.getZ());
        p.setYRot(0); p.setXRot(0);
        var held = weapon(t, p, endCombatWeapon(t), "constellations_v");
        var target = endCombatTarget(t, p, 0, 5);
        var right = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        var leftShift = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_LEFT_CLICK;
        var rightShift = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_RIGHT_CLICK;
        var root = org.slavicmyths.rpg.PathData.data(p);
        endSkillCast(t, p, held, right);
        near(t, 1000 - target.getHealth(), 62, "Bone first active skill");
        t.assertTrue(!root.getCompound("EndRuneV").contains("constellation_rain"), "One skill must not proc");
        target.invulnerableTime = 0;
        endSkillCast(t, p, held, right);
        t.assertTrue(held.getDamageValue() == 1, "Repeated cooldown action must not count");
        endSkillCast(t, p, held, leftShift);
        t.assertTrue(held.getDamageValue() == 2
                && !root.getCompound("EndRuneV").contains("constellation_rain"), "Two skills must not proc");
        target.invulnerableTime = 0;
        endSkillCast(t, p, held, rightShift);
        near(t, 1000 - target.getHealth(), 147, "Three active skills before rain");
        t.assertTrue(held.getDamageValue() == 3, "Three successful casts");
        target.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        final double before = target.getHealth();
        final long time = p.serverLevel().getServer().overworld().getGameTime();
        near(t, root.getCompound("EndRuneV").getLong("constellations_v_ready") - time, 400, "Rain cooldown");
        for (int i = 1; i <= 3; i++) {
            final int wave = i;
            t.runAfterDelay(3 + 11 * (i - 1), () -> {
                p.tick(); p.doTick();
                near(t, before - target.getHealth(), wave * 12, "Star rain hit " + wave);
                if (wave == 3) {
                    t.assertTrue(!root.getCompound("EndRuneV").contains("constellation_rain"), "Rain must finish after three hits");
                    target.discard();
                    t.succeed();
                }
            });
        }
    }

    // EQ-W29: verify actual Mor status spread and the maximum of five
    // neighbours. Periodic damage itself needs a real player-list owner.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endPrimordialMorSpreadBound(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 270, p.getZ());
        weapon(t, p, endCombatWeapon(t), "primordial_mor_v");
        var target = endCombatTarget(t, p, 2, 0);
        var neighbours = new java.util.ArrayList<net.minecraft.world.entity.monster.Pillager>();
        for (int i = 0; i < 6; i++)
            neighbours.add(endCombatTarget(t, p, 2 + i * .5, 2));
        var outside = endCombatTarget(t, p, 2, 8);
        var mor = org.slavicmyths.registry.ModEffects.VOID_BLIGHT;
        try {
            for (int i = 1; i <= 3; i++) {
                endNativeAttack(t, p, target);
                var e = target.getEffect(mor);
                t.assertTrue(e != null && e.getDuration() == 120, "Mor duration after hit " + i);
                long infected = neighbours.stream().filter(n -> n.hasEffect(mor)).count();
                near(t, infected, i == 3 ? 5 : 0, "Mor spread cap at hit " + i);
                t.assertTrue(!outside.hasEffect(mor), "Mor must not spread outside radius");
            }
        } finally { target.discard(); neighbours.forEach(n -> n.discard()); outside.discard(); }
        t.succeed();
    }


    // EQ-W30–34: combinations across independently occupied Curios/armor slots.
    private static ItemStack endArmorFixture(GameTestHelper t, ServerPlayer p,
            EquipmentSlot slot, String id, String rune) {
        var stack = id == null ? ItemStack.EMPTY : runeContractStack(t, id, 1);
        if (rune != null) {
            t.assertTrue(Runes.compatible(stack, rune), "Illegal armor rune: " + rune);
            Runes.write(stack, 1, List.of(rune));
        }
        p.setItemSlot(slot, stack);
        p.tick(); p.doTick();
        return stack;
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endSoulTwoAccessoriesEightWay(GameTestHelper t) {
        for (int mask = 0; mask < 8; mask++) {
            var p = Accessories278GameTests.player(t);
            p.moveTo(p.getX(), 200, p.getZ());
            boolean soul = (mask & 1) != 0, belt = (mask & 2) != 0, necklace = (mask & 4) != 0;
            weapon(t, p, endCombatWeapon(t), soul ? "stolen_soul_v" : null);
            if (belt) accessory(t, p, "belt", "heavyweight_belt");
            if (necklace) accessory(t, p, "necklace", "longevity_necklace");
            var target = endCombatTarget(t, p, 2, 0);
            try {
                double damage = 49 * (belt ? 1.3 : 1);
                p.setHealth(10);
                near(t, endNativeAttack(t, p, target), damage, "Three-factor damage mask " + mask);
                near(t, p.getHealth(), 10 + (soul ? Math.min(4, damage * .05) * (necklace ? 1.5 : 1) : 0),
                        "Three-factor healing mask " + mask);
                accessory(t, p, "belt", null);
                p.setHealth(10);
                near(t, endNativeAttack(t, p, target), 49, "Belt removal leaves baseline damage");
                near(t, p.getHealth(), 10 + (soul ? 2.45 * (necklace ? 1.5 : 1) : 0),
                        "Belt removal must retain other bonuses");
                accessory(t, p, "necklace", null);
                p.setHealth(10);
                near(t, endNativeAttack(t, p, target), 49, "Necklace removal leaves damage");
                near(t, p.getHealth(), 10 + (soul ? 2.45 : 0), "Necklace removal leaves soul only");
                weapon(t, p, endCombatWeapon(t), null);
                p.setHealth(10);
                near(t, endNativeAttack(t, p, target), 49, "Plain weapon");
                near(t, p.getHealth(), 10, "No healing after all removals");
            } finally { target.discard(); }
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endLordLeggingsAndWeaponMasterRing(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        weapon(t, p, endCombatWeapon(t), "stolen_soul_v");
        double base = p.getAttributeValue(Attributes.ATTACK_SPEED);
        near(t, base, .95, "Bone attack speed");
        endArmorFixture(t, p, EquipmentSlot.LEGS, "end_lord_leggings", null);
        // ADD_MULTIPLIED_BASE acts on the post-addition attribute subtotal.
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), .95 * 1.15, "Lord leggings");
        accessory(t, p, "ring", "weapon_master_ring");
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), .95 * 1.15 * 1.25, "Leggings and ring");
        for (int i = 0; i < 4; i++) { p.tick(); p.doTick(); }
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), .95 * 1.15 * 1.25, "No duplicate modifiers");
        endArmorFixture(t, p, EquipmentSlot.LEGS, null, null);
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), .95 * 1.25, "Only ring remains");
        accessory(t, p, "ring", null);
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), .95, "Attack speed restored");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endArmorHealthAndVitalityBelt(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        weapon(t, p, endCombatWeapon(t), "stolen_soul_v");
        double base = p.getMaxHealth();
        endArmorFixture(t, p, EquipmentSlot.CHEST, "academy_magister_chestplate", null);
        near(t, p.getMaxHealth(), base + 10, "Magister chestplate HP");
        accessory(t, p, "belt", "vitality_belt");
        near(t, p.getMaxHealth(), (base + 10) * 1.30, "Chestplate and vitality");
        p.setHealth(p.getMaxHealth());
        endArmorFixture(t, p, EquipmentSlot.CHEST, null, null);
        near(t, p.getMaxHealth(), base * 1.30, "Only vitality remains");
        t.assertTrue(p.getHealth() <= p.getMaxHealth(), "Removing armor clamps health");
        accessory(t, p, "belt", null);
        near(t, p.getMaxHealth(), base, "Original maximum restored");
        t.assertTrue(p.getHealth() <= base, "Removing belt clamps health");
        t.succeed();
    }

    // EQ-W33: tooltip promises -25% for magical active skills and -10% for
    // weapon skills from the leggings. Independent contract; do not lower
    // this expectation just because an End cast currently uses another path.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endMagisterAndSpellcasterCooldownMatrix(GameTestHelper t) {
        int[] expected = {160, 144, 120, 108};
        var action = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        for (int i = 0; i < 4; i++) {
            var p = Accessories278GameTests.player(t);
            p.moveTo(p.getX(), 200, p.getZ());
            var held = weapon(t, p, runeContractStack(t, "end_whale_resonator", 1).getItem(), "sky_resonance_v");
            if ((i & 1) != 0) endArmorFixture(t, p, EquipmentSlot.LEGS, "academy_magister_leggings", null);
            if ((i & 2) != 0) accessory(t, p, "head", "spellcaster_headband");
            var target = endCombatTarget(t, p, 0, 5);
            try {
                endSkillCast(t, p, held, action);
                near(t, 1000 - target.getHealth(), 66, "Successful resonator cast");
                var key = "EndWeapon_end_whale_resonator_1";
                var data = held.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
                long ready = data.getLong(key);
                near(t, ready - p.serverLevel().getGameTime(), expected[i], "End cooldown configuration " + i);
                endArmorFixture(t, p, EquipmentSlot.LEGS, null, null);
                accessory(t, p, "head", null);
                target.invulnerableTime = 0;
                endSkillCast(t, p, held, action);
                near(t, target.getHealth(), 934, "Removing modifiers must not bypass existing cooldown");
                t.assertTrue(held.getDamageValue() == 1, "Blocked repeat does not consume durability");
            } finally { target.discard(); }
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endPhaseTrailBootsAndRemoval(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 200, p.getZ());
        weapon(t, p, endCombatWeapon(t), "stolen_soul_v");
        double base = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
        endArmorFixture(t, p, EquipmentSlot.FEET, "academy_magister_boots", "phase_trail_v");
        near(t, p.getAttributeValue(Attributes.MOVEMENT_SPEED), base * 1.15 * 1.15, "Boot speed and passive rune");
        var attacker = endCombatTarget(t, p, 2, 0);
        try {
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 200));
            p.invulnerableTime = 0;
            t.assertTrue(p.hurt(p.damageSources().mobAttack(attacker), 10F), "Hostile hit must land");
            p.tick(); p.doTick();
            t.assertTrue(!p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "Phase removes slowness");
            near(t, p.getAttributeValue(Attributes.MOVEMENT_SPEED), base * 1.15 * 1.75, "Four-second phase speed");
            endArmorFixture(t, p, EquipmentSlot.FEET, "academy_magister_boots", null);
            near(t, p.getAttributeValue(Attributes.MOVEMENT_SPEED), base * 1.15, "Plain boots remove rune modifier");
            endArmorFixture(t, p, EquipmentSlot.FEET, null, null);
            near(t, p.getAttributeValue(Attributes.MOVEMENT_SPEED), base, "All speed modifiers removed");
        } finally { attacker.discard(); }
        t.succeed();
    }


    // EQ-W35–39: preserve authoritative item components while changing forms.
    // Skarapeya rune admission is unresolved; do not manufacture illegal sockets.
    private static ItemStack markedFormWeapon(GameTestHelper t, ServerPlayer p, String id, String rune) {
        var s = weapon(t, p, runeContractStack(t, id, 1).getItem(), rune);
        s.setDamageValue(37);
        s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal("QA form " + id));
        s.enchant(t.getLevel().registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING), 1);
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                s, n -> n.putString("QAForeign", "preserve"));
        return s;
    }

    private static void assertFormComponents(GameTestHelper t, ItemStack actual, ItemStack original, int damage) {
        var dc = net.minecraft.core.component.DataComponents.CUSTOM_NAME;
        var ench = net.minecraft.core.component.DataComponents.ENCHANTMENTS;
        t.assertTrue(actual.is(original.getItem()) && actual.getCount() == 1, "Original item identity/count");
        t.assertTrue(actual.getDamageValue() == damage, "Expected durability " + damage);
        t.assertTrue(java.util.Objects.equals(actual.get(dc), original.get(dc)), "Custom name lost");
        t.assertTrue(java.util.Objects.equals(actual.get(ench), original.get(ench)), "Enchantments lost");
        t.assertTrue(org.slavicmyths.item.ItemState.runes(actual).equals(org.slavicmyths.item.ItemState.runes(original)),
                "Rune state changed during form switch");
        t.assertTrue(actual.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getString("QAForeign").equals("preserve"),
                "Unrelated custom data lost");
    }

    private static ItemStack formRoundTrip(GameTestHelper t, ItemStack s) {
        var decoded = ItemStack.parseOptional(t.getLevel().registryAccess(), (net.minecraft.nbt.CompoundTag) s.saveOptional(t.getLevel().registryAccess()));
        t.assertTrue(ItemStack.matches(decoded, s), "Serialized stack did not round-trip");
        return decoded;
    }

    private static void formTick(ServerPlayer p) { p.tick(); p.doTick(); }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void skarapeyaBladeSplitRoundTrip(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var s = markedFormWeapon(t, p, "skarapeya_blade", null);
        var original = s.copy();
        var action = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_RIGHT_CLICK;
        var steppe = org.slavicmyths.content.weapons.steppe.SteppeWeapons.kind(s);
        t.assertTrue(steppe != null && !org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Combined blade");
        // Preserve an unrelated attribute in addition to the components above.
        var marker = ResourceLocation.fromNamespaceAndPath("slavicmyths", "qa_form_marker");
        var attributes = s.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        s.set(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                attributes.withModifierAdded(Attributes.LUCK,
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(marker, 2,
                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND));
        formTick(p);
        double reach = p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        near(t, p.getAttributeValue(Attributes.ATTACK_DAMAGE), 32, "Combined damage");
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), 1.25, "Combined speed");
        endSkillCast(t, p, s, action);
        formTick(p);
        t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Split form not applied");
        assertFormComponents(t, s, original, 37);
        near(t, p.getAttributeValue(Attributes.ATTACK_DAMAGE), 24, "Split damage");
        near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), 2, "Split speed");
        near(t, p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), reach - .75, "Split removes reach bonus");
        near(t, p.getAttributeValue(Attributes.LUCK), 2, "Foreign attribute survives");
        endSkillCast(t, p, s, action);
        t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Cooldown bypassed");
        var saved = formRoundTrip(t, s);
        p.setItemSlot(EquipmentSlot.MAINHAND, saved);
        formTick(p);
        t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(saved), "Split not saved");
        t.runAfterDelay(12, () -> {
            endSkillCast(t, p, saved, action);
            formTick(p);
            t.assertTrue(!org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(saved), "Combined form not restored");
            assertFormComponents(t, saved, original, 37);
            near(t, p.getAttributeValue(Attributes.ATTACK_DAMAGE), 32, "Restored damage");
            near(t, p.getAttributeValue(Attributes.ATTACK_SPEED), 1.25, "Restored speed");
            near(t, p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), reach, "Restored reach");
            near(t, p.getAttributeValue(Attributes.LUCK), 2, "Foreign attribute after round trip");
            near(t, p.getInventory().countItem(saved.getItem()), 1, "Exactly one blade in inventory");
            t.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void skarapeyaBladePairedThrowConservation(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        p.moveTo(p.getX(), 220, p.getZ());
        var s = markedFormWeapon(t, p, "skarapeya_blade", null);
        var original = s.copy();
        var split = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_RIGHT_CLICK;
        var right = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(net.minecraft.world.item.Items.SHIELD));
        endSkillCast(t, p, s, split);
        t.assertTrue(!org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Occupied offhand must block split");
        p.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        endSkillCast(t, p, s, split);
        t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Split must succeed with free offhand");
        endSkillCast(t, p, s, right);
        var shots = org.slavicmyths.combat.WeaponProjectile.pairedInFlight(p);
        t.assertTrue(shots.size() == 2, "Exactly two visual returning projectiles");
        assertFormComponents(t, s, original, 39);
        near(t, p.getInventory().countItem(s.getItem()), 1, "Throw retains exactly one owned blade");
        for (var shot : shots) {
            assertFormComponents(t, shot.getPickupItemStackOrigin(), original, 37);
            t.assertTrue(shot.pickup == net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED,
                    "Visual blade copy must never be recoverable as inventory loot");
            shot.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            shot.setNoGravity(true);
        }
        endSkillCast(t, p, s, right);
        near(t, org.slavicmyths.combat.WeaponProjectile.pairedInFlight(p).size(), 2, "No duplicate throw on cooldown");
        t.runAfterDelay(12, () -> {
            endSkillCast(t, p, s, split);
            t.assertTrue(org.slavicmyths.content.weapons.steppe.SteppeWeapons.split(s), "Cannot merge while pair in flight");
            shots.forEach(x -> { x.recallPair(); x.tick(); });
            // Synthetic player is not in player list: return resolves without a pickup.
            t.assertTrue(shots.stream().allMatch(x -> x.isRemoved()), "Paired copies must resolve");
            near(t, p.getInventory().countItem(s.getItem()), 1, "No duplication on resolution");
            assertFormComponents(t, s, original, 39);
            t.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void skarapeyaPoisonCycleKeepsComponents(GameTestHelper t) {
        var ids = List.of("skarapeya_gusli", "skarapeya_whip", "skarapeya_needle");
        var players = new java.util.ArrayList<ServerPlayer>();
        var stacks = new java.util.ArrayList<ItemStack>();
        var originals = new java.util.ArrayList<ItemStack>();
        var action = org.slavicmyths.combat.WeaponInputHandler.Action.SHIFT_RIGHT_CLICK;
        for (String id : ids) {
            var p = Accessories278GameTests.player(t);
            var s = markedFormWeapon(t, p, id, null);
            players.add(p); stacks.add(s); originals.add(s.copy());
            near(t, org.slavicmyths.content.weapons.steppe.SteppeWeapons.poison(s), 0, "Default poison");
            endSkillCast(t, p, s, action);
            endSkillCast(t, p, s, action);
            near(t, org.slavicmyths.content.weapons.steppe.SteppeWeapons.poison(s), 1, "Poison cooldown");
        }
        for (int n = 2; n <= 7; n++) {
            final int mode = n;
            t.runAfterDelay((n - 1) * 10, () -> {
                for (int i = 0; i < ids.size(); i++) {
                    var p = players.get(i); var s = stacks.get(i);
                    endSkillCast(t, p, s, action);
                    near(t, org.slavicmyths.content.weapons.steppe.SteppeWeapons.poison(s), mode % 7, "Seven poison modes");
                    assertFormComponents(t, s, originals.get(i), 37);
                    var saved = formRoundTrip(t, s);
                    near(t, org.slavicmyths.content.weapons.steppe.SteppeWeapons.poison(saved), mode % 7, "Poison serialization");
                }
                if (mode == 7) t.succeed();
            });
        }
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void academyRingModeAndRuneRoundTrip(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var s = markedFormWeapon(t, p, "academy_arsenal_ring", "rift_v");
        var original = s.copy();
        var action = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        var before = org.slavicmyths.content.weapons.academy.AcademyRewardState.active(p);
        endSkillCast(t, p, s, action);
        var after = org.slavicmyths.content.weapons.academy.AcademyRewardState.active(p);
        t.assertTrue(after != before && after != null, "Random switch must select different form");
        assertFormComponents(t, s, original, 37);
        var ledger = org.slavicmyths.content.weapons.academy.AcademyRewardState.ledger(p);
        long deadline = ledger.getLong("AcademyRingSwitch");
        near(t, deadline - org.slavicmyths.content.weapons.academy.AcademyRewardState.now(p), 300, "15 second switch cooldown");
        var saved = formRoundTrip(t, s);
        p.setItemSlot(EquipmentSlot.MAINHAND, saved);
        formTick(p);
        endSkillCast(t, p, saved, action);
        t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewardState.active(p) == after,
                "Same-player stack replacement cannot reset form cooldown");
        var other = Accessories278GameTests.player(t);
        weapon(t, other, s.getItem(), null);
        t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewardState.active(other)
                == org.slavicmyths.content.weapons.academy.AcademyRewardMode.DAGGER, "Other player starts in own form");
        t.runAfterDelay(302, () -> {
            endSkillCast(t, p, saved, action);
            t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewardState.active(p) != after,
                    "Natural cooldown expiry permits a different form");
            assertFormComponents(t, saved, original, 37);
            near(t, p.getInventory().countItem(saved.getItem()), 1, "One original ring");
            t.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void academyRingCopiedStackDoesNotTransferPlayerMode(GameTestHelper t) {
        var a = Accessories278GameTests.player(t);
        var b = Accessories278GameTests.player(t);
        var s = markedFormWeapon(t, a, "academy_arsenal_ring", "rift_v");
        var action = org.slavicmyths.combat.WeaponInputHandler.Action.RIGHT_CLICK;
        endSkillCast(t, a, s, action);
        var mode = org.slavicmyths.content.weapons.academy.AcademyRewardState.active(a);
        t.assertTrue(mode != org.slavicmyths.content.weapons.academy.AcademyRewardMode.DAGGER, "First player changes form");
        var moved = formRoundTrip(t, s);
        a.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        b.setItemSlot(EquipmentSlot.MAINHAND, moved);
        for (int i = 0; i < 6; i++) formTick(b);
        var initial = org.slavicmyths.content.weapons.academy.AcademyRewardMode.DAGGER;
        t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewardState.active(b) == initial, "Recipient owns mode");
        t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewards.mode(moved, initial) == initial,
                "Recipient stack must synchronize HUD mode");
        assertFormComponents(t, moved, s, 37);
        near(t, a.getInventory().countItem(s.getItem()), 0, "Sender no longer owns item");
        near(t, b.getInventory().countItem(s.getItem()), 1, "Recipient owns exactly one");
        endSkillCast(t, b, moved, action);
        t.assertTrue(org.slavicmyths.content.weapons.academy.AcademyRewardState.active(b) != initial,
                "Sender cooldown must not block recipient");
        t.succeed();
    }


    // EQ-W61: current registered IDs, not the historical 172-ID baseline.
    // The discovery report separates native use, packet interception and
    // declared HUD, including context-sensitive input and extra abilities.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void currentWeaponInputHudMatrix(GameTestHelper t) throws java.io.IOException {
        var rows = new com.google.gson.JsonArray();
        var ids = org.slavicmyths.content.weapons.WeaponDefinitionCatalog.ids();
        var actionTypes = org.slavicmyths.combat.WeaponInputHandler.Action.values();
        var hitTypes = net.minecraft.world.phys.HitResult.Type.values();
        int combinations = 0, explicitHud = 0, nativeFallback = 0;
        var flags = new org.slavicmyths.content.weapons.WeaponHudCatalog.Flags(false, false, false, false);
        for (String id : ids) {
            var key = ResourceLocation.fromNamespaceAndPath("slavicmyths", id);
            var entry = org.slavicmyths.content.weapons.RegisteredWeaponCatalog.find(key);
            t.assertTrue(entry != null && BuiltInRegistries.ITEM.getKey(entry.item()).equals(key),
                    "Missing registered canonical weapon " + id);
            var stack = entry.newStack();
            var row = new com.google.gson.JsonObject();
            row.addProperty("id", id);
            row.addProperty("role", entry.descriptor().role().name());
            row.addProperty("family", entry.family().name());
            row.addProperty("native_animation", entry.item().getUseAnimation(stack).name());
            var inputs = new com.google.gson.JsonArray();
            for (var action : actionTypes) {
                var cell = new com.google.gson.JsonObject();
                cell.addProperty("action", action.name());
                cell.addProperty("wire_id", action.id());
                cell.addProperty("extra", org.slavicmyths.combat.abilities.LegendaryAbilityLookup.supports(stack, action.spec()));
                for (var type : hitTypes) {
                    cell.addProperty(type.name(), stack.getItem() instanceof org.slavicmyths.combat.WeaponInputHandler handler
                            && handler.intercepts(stack, action, type));
                    combinations++;
                }
                inputs.add(cell);
            }
            row.add("inputs", inputs);
            var slots = org.slavicmyths.content.weapons.WeaponHudCatalog.slots(id, flags);
            row.addProperty("hud_source", slots == null ? "NATIVE_FALLBACK" : "CATALOG");
            if (slots == null) nativeFallback++; else explicitHud++;
            var hud = new com.google.gson.JsonArray();
            if (slots != null) for (var slot : slots) {
                var cell = new com.google.gson.JsonObject();
                cell.addProperty("icon", slot.icon()); cell.addProperty("label", slot.label());
                cell.addProperty("clock", slot.cooldown().kind().name());
                cell.add("keys", new com.google.gson.Gson().toJsonTree(slot.cooldown().keys()));
                hud.add(cell);
            }
            for (var extra : org.slavicmyths.combat.abilities.LegendaryAbilityLookup.skills(stack)) {
                var cell = new com.google.gson.JsonObject();
                cell.addProperty("icon", extra.icon); cell.addProperty("label", extra.label());
                cell.addProperty("clock", "EXTRA"); cell.addProperty("key", extra.key());
                hud.add(cell);
            }
            row.add("hud", hud); rows.add(row);
        }
        t.assertTrue(ids.size() >= 199 && rows.size() == ids.size(), "Current catalogue unexpectedly shrank");
        t.assertTrue(combinations == ids.size() * 4 * hitTypes.length, "Incomplete contextual input coverage");
        java.nio.file.Files.writeString(java.nio.file.Path.of("weapon-input-hud-matrix.json"),
                new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows));
        System.out.println("WEAPON_HUD_MATRIX ids=" + ids.size() + " contextCells=" + combinations
                + " explicitHud=" + explicitHud + " nativeFallback=" + nativeFallback);
        t.succeed();
    }

    private static void assertHudDeadline(GameTestHelper t,
            org.slavicmyths.content.weapons.WeaponHudSlot slot, String label, String key) {
        t.assertTrue(slot.label().equals(label) && slot.cooldown().kind()
                == org.slavicmyths.content.weapons.WeaponHudSlot.Kind.KEY
                && slot.cooldown().keys().equals(List.of(key)), "HUD binding " + label + " expected " + key + ": " + slot);
        near(t, slot.cooldown().remaining(k -> k.equals(key) ? 135 : 999, 100, k -> -1, k -> -1), 35, "Own deadline");
        near(t, slot.cooldown().remaining(k -> k.equals(key) ? 100 : 999, 100, k -> -1, k -> -1), 0, "Ready at deadline");
        near(t, slot.cooldown().remaining(k -> k.equals(key) ? 90 : 999, 100, k -> -1, k -> -1), -10, "Expired deadline");
    }

    // EQ-W62: independently enumerate the current End contract (44 skills).
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void endHudFourActionContracts(GameTestHelper t) {
        String[] full = {"end_kladenets","end_watcher_lantern","end_dream_grimoire","end_whale_resonator",
                "end_world_eye","end_living_star_chalice","end_sphere_choir","end_rift_rings"};
        String[] melee = {"end_primordial_bone","end_oblivion_chain","end_void_gauntlet","end_heaven_wing"};
        var labels = List.of("L","R","S+L","S+R");
        var flags = new org.slavicmyths.content.weapons.WeaponHudCatalog.Flags(false,false,false,false);
        for (var group : List.of(full, melee)) for (String id : group) {
            boolean four = group == full;
            var stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",id)));
            t.assertTrue(stack.getItem() instanceof org.slavicmyths.combat.WeaponInputHandler, "Missing handler " + id);
            var handler = (org.slavicmyths.combat.WeaponInputHandler)stack.getItem();
            var hud = org.slavicmyths.content.weapons.WeaponHudCatalog.slots(id,flags);
            t.assertTrue(hud != null && hud.size() == (four ? 4 : 3), "Incorrect HUD count " + id);
            for (var action : org.slavicmyths.combat.WeaponInputHandler.Action.values()) {
                int i = action.id();
                boolean expected = four || i != 0;
                for (var type : net.minecraft.world.phys.HitResult.Type.values())
                    t.assertTrue(handler.intercepts(stack,action,type) == expected, "Input mismatch " + id + "/" + action + "/" + type);
                if (!expected) continue;
                var slot = hud.get(i - (four ? 0 : 1));
                t.assertTrue(slot.icon().equals(id + "_skill_" + i), "Wrong icon " + id + "/" + i);
                assertHudDeadline(t,slot,labels.get(i),"EndWeapon_" + id + "_" + i);
            }
        }
        System.out.println("WEAPON_END_HUD_CONTRACT ids=12 active=44 nativeMelee=4");
        t.succeed();
    }

    // EQ-W63: all academy reward modes, including six ring and two armor forms.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void academyHudAllFormsContracts(GameTestHelper t) {
        String[][] icons = {
            {"DREAM","dream_moon_bolt","dream_mirror","dream_lullaby","dream_nightmare"},
            {"REALITY","reality_rune_bolt","reality_rune_ring","reality_elements","reality_rift"},
            {"MENTOR","mentor_fist","mentor_shock","mentor_counter","mentor_rage"},
            {"ARCHIVE","archive_quill","archive_books","archive_cage","archive_pages"},
            {"ALCHEMY","alchemy_flask","alchemy_cloud","alchemy_acid","alchemy_mix"},
            {"DAGGER","ring_dagger_daggers","ring_switch","ring_dagger_backstab","ring_dagger_dagger_throw"},
            {"SWORD","ring_sword_sword","ring_switch","ring_sword_sword_wave","ring_sword_parry"},
            {"HAMMER","ring_hammer_hammer","ring_switch","ring_hammer_hammer_crush","ring_hammer_hammer_wave"},
            {"AXE","ring_axe_axe","ring_switch","ring_axe_axe_break","ring_axe_axe_throw"},
            {"SPEAR","ring_spear_spear","ring_switch","ring_spear_spear_thrust","ring_spear_spear_throw"},
            {"STAFF","ring_staff_staff","ring_switch","ring_staff_staff_rift","ring_staff_staff_trap"},
            {"CREATOR","armor_creator_orb","armor_creator_summon","armor_creator_breath","armor_switch"},
            {"DEVOURER","armor_devourer_claws","armor_devourer_tentacles","armor_devourer_maw","armor_switch"}
        };
        var labels = List.of("L","R","S+L","S+R");
        var all = org.slavicmyths.content.weapons.academy.AcademyRewardMode.values();
        t.assertTrue(all.length == icons.length, "Academy forms changed; update explicit contract");
        for (var row : icons) {
            var mode = org.slavicmyths.content.weapons.academy.AcademyRewardMode.valueOf(row[0]);
            var hud = mode.hud();
            t.assertTrue(hud.size() == 4, "Four slots " + mode);
            for (int i=0;i<4;i++) {
                String icon=row[i+1], key=icon.equals("ring_switch")?"AcademyRingSwitch":
                        icon.equals("armor_switch")?"AcademyArmorSwitch":"AcademyReward_"+icon;
                t.assertTrue(hud.get(i).icon().equals("academy/"+icon),"Wrong academy icon "+mode+"/"+i);
                assertHudDeadline(t,hud.get(i),labels.get(i),key);
            }
            if (!mode.itemId().equals("academy_primordial_set")) {
                var stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("slavicmyths",mode.itemId())));
                t.assertTrue(stack.getItem() instanceof org.slavicmyths.combat.WeaponInputHandler, "Missing academy handler " + mode);
                var handler = (org.slavicmyths.combat.WeaponInputHandler)stack.getItem();
                for(var action:org.slavicmyths.combat.WeaponInputHandler.Action.values())
                    for(var type:net.minecraft.world.phys.HitResult.Type.values())
                        t.assertTrue(handler.intercepts(stack,action,type),"Academy input not intercepted "+mode+"/"+action);
            }
        }
        System.out.println("WEAPON_ACADEMY_HUD_CONTRACT modes=13 active=52");
        t.succeed();
    }

    // EQ-W64: independent effect numbers for all four actual Kladenets actions.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void kladenetsAllFourNativeEffects(GameTestHelper t) {
        double[] expected = {62,82,72,92,150};
        int[] cooldown = {15,160,300,600,600};
        var actions = org.slavicmyths.combat.WeaponInputHandler.Action.values();
        for (int i=0;i<expected.length;i++) {
            var p=Accessories278GameTests.player(t);
            p.moveTo(p.getX(),240,p.getZ());p.setYRot(0);p.setXRot(0);
            var s=weapon(t,p,runeContractStack(t,"end_kladenets",1).getItem(),null);
            var target=endCombatTarget(t,p,0,3);
            var action=actions[Math.min(i,3)];
            if(i==4)target.setHealth(200);
            float before=target.getHealth();
            p.setHealth(8);
            try {
                var handler=(org.slavicmyths.combat.WeaponInputHandler)s.getItem();
                p.setShiftKeyDown(!action.shifted());
                handler.onWeaponAction(p,s,action);
                near(t,target.getHealth(),before,"Wrong shift cannot cast");
                near(t,s.getDamageValue(),0,"Wrong shift cannot consume durability");
                endSkillCast(t,p,s,action);
                near(t,before-target.getHealth(),expected[i],"Kladenets "+action+" execution="+(i==4));
                near(t,p.getHealth(),i==2?20:8,"Kladenets heal only on Shift+L");
                near(t,s.getDamageValue(),1,"One successful wear");
                var key="EndWeapon_end_kladenets_"+action.id();
                long now=p.serverLevel().getGameTime();
                var tag=s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
                near(t,tag.getLong(key)-now,cooldown[i],"HUD deadline "+action);
                target.invulnerableTime=0;
                endSkillCast(t,p,s,action);
                near(t,before-target.getHealth(),expected[i],"Cooldown rejects repeat");
                near(t,s.getDamageValue(),1,"Cooldown rejects wear");
            } finally {target.discard();}
        }
        t.succeed();
    }

    // EQ-W65: switching stacks must not transfer or erase the real ledger.
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void kladenetsHudSwitchAndNaturalExpiry(GameTestHelper t) {
        var p=Accessories278GameTests.player(t);
        p.moveTo(p.getX(),240,p.getZ());p.setYRot(0);p.setXRot(0);p.setNoGravity(true);
        var s=weapon(t,p,runeContractStack(t,"end_kladenets",1).getItem(),null);
        var target=endCombatTarget(t,p,0,3);
        var action=org.slavicmyths.combat.WeaponInputHandler.Action.LEFT_CLICK;
        endSkillCast(t,p,s,action);
        near(t,target.getHealth(),938,"Initial hit");
        var key="EndWeapon_end_kladenets_0";
        var tag=s.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        long deadline=tag.getLong(key);
        var bone=weapon(t,p,endCombatWeapon(t),null);
        for(int i=0;i<6;i++)formTick(p);
        var btag=bone.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        t.assertTrue(!btag.contains(key),"Foreign weapon must not receive Kladenets deadline");
        var replacement=weapon(t,p,s.getItem(),null);
        for(int i=0;i<6;i++)formTick(p);
        var rtag=replacement.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        near(t,rtag.getLong(key),deadline,"Fresh stack receives original player deadline");
        target.invulnerableTime=0;
        endSkillCast(t,p,replacement,action);
        near(t,target.getHealth(),938,"Switch cannot reset cooldown");
        near(t,replacement.getDamageValue(),0,"Blocked replacement has no wear");
        t.runAfterDelay(18,()->{
            try {
                t.assertTrue(p.serverLevel().getGameTime()>=deadline,"Real deadline must expire");
                target.invulnerableTime=0;
                endSkillCast(t,p,replacement,action);
                near(t,target.getHealth(),876,"Successful repeat after natural deadline");
                near(t,replacement.getDamageValue(),1,"Repeat consumes one wear");
            } finally {target.discard();}
            t.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void pursuitRequiresThreeHitsWithinFourSeconds(GameTestHelper t) {
        var p = Accessories278GameTests.player(t);
        var target = rangedTarget(t, p);
        try {
            weapon(t, p, ModItems.NIGHTINGALE_DAGGER.get(), "pursuit");
            var state = new net.minecraft.nbt.CompoundTag();
            long now = org.slavicmyths.rewards.RewardEvents.now(p);
            // Simulate real elapsed time without waiting or touching the world clock.
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1, "First hit");
            state.putLong("PursuitAt", now - 60);
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1, "Second hit");
            state.putLong("PursuitFirst", now - 81);
            state.putLong("PursuitAt", now - 21);
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1, "Three hits spanning 81 ticks must not trigger");
            t.assertTrue(state.getLong("PursuitFirst") == now - 21, "Keep only the recent pair");
            state.putLong("PursuitFirst", now - 80);
            state.putLong("PursuitAt", now - 59);
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1.15, "Inclusive 80 tick boundary");
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1, "No bonus on fourth hit");
            weapon(t, p, ModItems.NIGHTINGALE_DAGGER.get(), null);
            near(t, org.slavicmyths.content.runes.rewards.RewardRuneEffects.pursuit(p,target,state,1F),
                    1, "Plain dagger must clear series");
            t.assertTrue(!state.contains("PursuitTarget") && !state.contains("PursuitFirst")
                    && !state.contains("PursuitAt") && !state.contains("PursuitCount"), "Residual pursuit state");
        } finally { target.discard(); }
        t.succeed();
    }
}
