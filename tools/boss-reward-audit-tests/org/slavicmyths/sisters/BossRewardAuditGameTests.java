package org.slavicmyths.sisters;

import java.util.ArrayList;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.viy.ViyContent;

@GameTestHolder("slavicmyths_marine_armor")
@PrefixGameTestTemplate(false)
public final class BossRewardAuditGameTests {
    private static LivingDropsEvent playerDrop(GameTestHelper t, LivingEntity victim) {
        var player = FakePlayerFactory.get(t.getLevel(), new GameProfile(UUID.randomUUID(), "RewardAudit"));
        return new LivingDropsEvent(victim, t.getLevel().damageSources().playerAttack(player), new ArrayList<>(), true);
    }
    private static int count(LivingDropsEvent e, Item item) {
        return e.getDrops().stream().filter(d -> d.getItem().is(item)).mapToInt(d -> d.getItem().getCount()).sum();
    }
    private static void range(GameTestHelper t, LivingDropsEvent e, Item item, int min, int max) {
        int n = count(e, item);
        t.assertTrue(n >= min && n <= max, item + ": expected " + min + ".." + max + ", got " + n);
    }
    @GameTest(template="empty")
    public static void sistersAwardOnce(GameTestHelper t) {
        var types = java.util.List.of(SistersContent.TRYASEYA.get(), SistersContent.GNETEYA.get(),
            SistersContent.LEDEYA.get(), SistersContent.AGNEYA.get(), SistersContent.NEVEYA.get(), SistersContent.LOMEYA.get());
        var ingots = java.util.List.of(SistersContent.TRYASEYA_INGOT.get(), SistersContent.GNETEYA_INGOT.get(),
            SistersContent.LEDEYA_INGOT.get(), SistersContent.AGNEYA_INGOT.get(), SistersContent.NEVEYA_INGOT.get(), SistersContent.LOMEYA_INGOT.get());
        var shards = java.util.List.of(SistersContent.TRYASEYA_SHARD.get(), SistersContent.GNETEYA_SHARD.get(),
            SistersContent.LEDEYA_SHARD.get(), SistersContent.AGNEYA_SHARD.get(), SistersContent.NEVEYA_SHARD.get(), SistersContent.LOMEYA_SHARD.get());
        for (int i = 0; i < types.size(); i++) {
            var boss = types.get(i).create(t.getLevel());
            var event = playerDrop(t, boss);
            BossLootV25.drops(event);
            range(t, event, ingots.get(i), 2, 3);
            range(t, event, shards.get(i), 1, 3);
            range(t,event,SistersContent.NETHER_SOUL_IV.get(),0,0);
            range(t,event,SistersContent.NETHER_SOUL_V.get(),0,0);
            t.assertTrue(org.slavicmyths.content.runes.SoulRules.bossTier(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()).getPath())==4,"Sister canonical soul tier");
            if (i == 4) range(t, event, SistersContent.NEVEYA_SCYTHE.get(), 1, 1);
            if (i == 5) {
                range(t, event, SistersContent.LOMEYA_HAMMER.get(), 1, 1);
                range(t, event, SistersContent.LOMEYA_HAMMER_OFFHAND.get(), 1, 1);
                range(t, event, SistersContent.HUNTER_BOW_CORE.get(), 1, 1);
            }
            var replay = playerDrop(t, boss);
            BossLootV25.drops(replay);
            t.assertTrue(replay.getDrops().isEmpty(), "Repeated event grants rewards");
            boss.discard();
        }
        t.succeed();
    }
    @GameTest(template="empty")
    public static void viyKeepsUniqueRewards(GameTestHelper t) {
        var boss = ViyContent.VIY.get().create(t.getLevel());
        var event = playerDrop(t, boss);
        BossLootV25.drops(event);
        range(t, event, ViyContent.VIY_EYE.get(), 1, 1);
        range(t, event, ViyContent.VIY_RING.get(), 1, 1);
        range(t, event, ViyContent.VIY_SHARD.get(), 1, 1);
        range(t,event,SistersContent.NETHER_SOUL_IV.get(),0,0);
        t.assertTrue(org.slavicmyths.content.runes.SoulRules.bossTier("viy")==4,"Viy canonical soul tier");
        range(t,event,SistersContent.NETHER_SOUL_V.get(),0,0);
        boss.discard();
        t.succeed();
    }
    @GameTest(template="empty")
    public static void guardsAndExistingDrops(GameTestHelper t) {
        var boss = SistersContent.GNETEYA.get().create(t.getLevel());
        var environmental = new LivingDropsEvent(boss, t.getLevel().damageSources().generic(), new ArrayList<>(), false);
        BossLootV25.drops(environmental);
        t.assertTrue(environmental.getDrops().isEmpty(), "Uncredited death grants rewards");
        var canceled = playerDrop(t, boss);
        canceled.setCanceled(true);
        BossLootV25.drops(canceled);
        t.assertTrue(canceled.getDrops().isEmpty(), "Canceled drops grant rewards");
        for (String key : java.util.List.of("SlavicBossLoot25Awarded", "SlavicMythsV25BossLootAwarded", "SlavicViySummoned")) {
            boss.getPersistentData().putBoolean(key, true);
            var replay = playerDrop(t, boss);
            BossLootV25.drops(replay);
            t.assertTrue(replay.getDrops().isEmpty(), "Ignored guard " + key);
            boss.getPersistentData().remove(key);
        }
        var existing = playerDrop(t, boss);
        existing.getDrops().add(new ItemEntity(t.getLevel(), boss.getX(), boss.getY(), boss.getZ(), new ItemStack(SistersContent.GNETEYA_INGOT.get(), 2)));
        BossLootV25.drops(existing);
        range(t, existing, SistersContent.GNETEYA_INGOT.get(), 2, 2);
        range(t, existing, SistersContent.GNETEYA_SHARD.get(), 1, 3);
        boss.discard();
        t.succeed();
    }
}
