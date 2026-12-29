package org.slavicmyths.entity.boss.savanna;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slavicmyths.entity.boss.shared.RegionalBossRecovery;
import org.slavicmyths.registry.ModEntities;

@GameTestHolder("slavicmyths_accessories278")
@PrefixGameTestTemplate(false)
public final class BossRecoveryGameTests {
    private static final class ProbeConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel = new io.netty.channel.embedded.EmbeddedChannel();
        ProbeConnection() { super(PacketFlow.SERVERBOUND); }
        @Override public io.netty.channel.Channel channel() { return channel; }
    }
    private static final class ProbeListener extends ServerGamePacketListenerImpl {
        ProbeListener(ServerPlayer player) { super(player.getServer(), new ProbeConnection(), player, CommonListenerCookie.createInitial(player.getGameProfile(), false)); }
        @Override public void send(Packet<?> packet) {}
        @Override public void send(Packet<?> packet, PacketSendListener listener) {}
    }
    private static ServerPlayer player(GameTestHelper helper, UUID id) {
        var player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(id, "RecoveryProbe"), ClientInformation.createDefault());
        player.connection = new ProbeListener(player);
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(helper.absoluteVec(new Vec3(4, 3, 4)));
        player.setNoGravity(true);
        for (int i = 0; i < 61; i++) player.tick();
        return player;
    }
    private static Polkan boss(GameTestHelper helper) {
        var boss = ModEntities.POLKAN.get().create(helper.getLevel());
        if (boss == null) throw new IllegalStateException("No Polkan");
        boss.moveTo(helper.absoluteVec(new Vec3(4, 3, 8)));
        boss.setNoAi(true);
        boss.setNoGravity(true);
        helper.getLevel().addFreshEntity(boss);
        return boss;
    }
    private static void death(ServerPlayer player) {
        player.setHealth(0);
        player.die(player.damageSources().generic());
    }

    @GameTest(template = "empty")
    public static void captainBarShowsHealthAfterReturningToTracking(GameTestHelper helper) throws ReflectiveOperationException {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", "ship_captain"));
        var captain = (org.slavicmyths.entity.boss.winter.captain.ShipCaptain) type.create(helper.getLevel());
        captain.moveTo(helper.absoluteVec(new Vec3(4, 3, 8)));
        captain.setNoAi(true);
        captain.setHealth(captain.getMaxHealth() / 2);
        var field = captain.getClass().getDeclaredField("bar");field.setAccessible(true);
        var bar = (net.minecraft.server.level.ServerBossEvent) field.get(captain);
        var first = player(helper, UUID.randomUUID());
        captain.startSeenByPlayer(first);
        captain.tick();
        helper.assertTrue(bar.getPlayers().contains(first) && bar.getProgress() == .5F && bar.getName().getString().endsWith(" HP"), "Captain bar missing name or health");
        death(first);
        captain.tick();
        helper.assertTrue(bar.getPlayers().isEmpty(), "Dead player still sees the bar");
        captain.stopSeenByPlayer(first);
        var returned = player(helper, first.getUUID());
        captain.startSeenByPlayer(returned);
        helper.assertTrue(bar.getPlayers().equals(java.util.Set.of(returned)) && bar.getProgress() == .5F, "Returning player did not regain the current bar");
        captain.stopSeenByPlayer(returned);
        captain.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fourthSoloDeathHealsSamePolkan(GameTestHelper helper) {
        var boss = boss(helper);
        UUID playerId = UUID.randomUUID(), bossId = boss.getUUID();
        boss.setHealth(123);
        for (int i = 1; i <= 4; i++) {
            // A new player entity with the same UUID models respawn/reconnect.
            var player = player(helper, playerId);
            boss.provoke(player);
            death(player);
            helper.assertTrue(boss.getHealth() == (i == 4 ? boss.getMaxHealth() : 123), "Incorrect solo death threshold " + i);
        }
        helper.assertTrue(boss.isAlive() && boss.getUUID().equals(bossId) && helper.getLevel().getEntity(bossId) == boss, "Boss was replaced");
        helper.assertTrue(boss.action() == Polkan.IDLE && boss.getTarget() == null && !boss.spearOut(), "Attack state survived recovery");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(Polkan.class, boss.getBoundingBox().inflate(4)).size() == 1, "A second Polkan appeared");
        boss.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void partySharesSixDeathsAndBystandersAreIgnored(GameTestHelper helper) {
        var boss = boss(helper);
        var ids = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        for (var id : ids) boss.provoke(player(helper, id));
        boss.setHealth(125);
        death(player(helper, UUID.randomUUID()));
        helper.assertTrue(boss.getHealth() == 125, "Bystander death spent a life");
        for (int i = 1; i <= 6; i++) {
            var player = player(helper, ids.get((i - 1) % ids.size()));
            boss.provoke(player);
            death(player);
            helper.assertTrue(boss.getHealth() == (i == 6 ? boss.getMaxHealth() : 125), "Incorrect pooled party threshold " + i);
        }
        boss.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recoveryBudgetSurvivesBossSaveLoad(GameTestHelper helper) {
        var boss = boss(helper);
        UUID id = UUID.randomUUID();
        boss.setHealth(130);
        for (int i = 0; i < 3; i++) { var player = player(helper, id); boss.provoke(player); death(player); }
        var data = boss.saveWithoutId(new CompoundTag());
        boss.discard();
        var restored = ModEntities.POLKAN.get().create(helper.getLevel());
        if (restored == null) throw new IllegalStateException("No restored Polkan");
        restored.load(data);
        helper.getLevel().addFreshEntity(restored);
        var player = player(helper, id);
        restored.provoke(player);
        death(player);
        helper.assertTrue(restored.getHealth() == restored.getMaxHealth(), "Saved three deaths were lost");
        restored.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void totemDoesNotSpendDeathBudget(GameTestHelper helper) {
        var boss = boss(helper);
        var id = UUID.randomUUID();
        boss.setHealth(135);
        for (int i = 0; i < 3; i++) { var player = player(helper, id); boss.provoke(player); death(player); }
        var player = player(helper, id);
        boss.provoke(player);
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        player.hurt(player.damageSources().generic(), 100);
        helper.assertTrue(player.isAlive() && player.getOffhandItem().isEmpty(), "Totem was not used");
        helper.assertTrue(boss.getHealth() == 135, "Totem incorrectly spent the fourth death");
        boss.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void canceledDeathDoesNotSpendDeathBudget(GameTestHelper helper) {
        var boss = boss(helper);
        var id = UUID.randomUUID();
        boss.setHealth(137);
        for (int i = 0; i < 3; i++) { var player = player(helper, id); boss.provoke(player); death(player); }
        var player = player(helper, id);
        boss.provoke(player);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingDeathEvent> cancel = event -> {
            if (event.getEntity() == player) event.setCanceled(true);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(cancel);
        try {
            death(player);
            helper.assertTrue(boss.getHealth() == 137, "Canceled death spent the fourth attempt");
        } finally {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(cancel);
            boss.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allRegionalTypesRecoverWithoutReplacement(GameTestHelper helper) {
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths", "regional_boss_recovery"));
        int checked = 0;
        for (var holder : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(tag)) {
            var entity = holder.value().create(helper.getLevel());
            helper.assertTrue(entity instanceof net.minecraft.world.entity.Mob, "Recovery tag contains a non-mob");
            var mob = (net.minecraft.world.entity.Mob) entity;
            UUID id = mob.getUUID();
            mob.setHealth(mob.getMaxHealth() / 2);
            RegionalBossRecovery.recover(mob);
            helper.assertTrue(mob.getHealth() == mob.getMaxHealth() && mob.getUUID().equals(id), "Failed recovery for " + holder.getRegisteredName());
            mob.discard();
            checked++;
        }
        helper.assertTrue(checked >= 51, "Regional recovery catalogue is incomplete");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void herdReservationSurvivesUnloadedLeader(GameTestHelper helper) {
        var leader = boss(helper);
        var guard = ModEntities.POLKAN_TARPAN.get().create(helper.getLevel());
        if (guard == null) throw new IllegalStateException("No guard");
        var ledger = PolkanHerd.get(helper.getLevel());
        ledger.register(leader.getUUID(), List.of(guard));
        ledger.track(leader);
        var restored = PolkanHerd.load(ledger.save(new CompoundTag(), helper.getLevel().registryAccess()), helper.getLevel().registryAccess());
        var position = leader.blockPosition();
        UUID original = leader.getUUID();
        leader.remove(net.minecraft.world.entity.Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.assertTrue(restored.occupied(UUID.randomUUID(), position), "Unloaded living leader no longer reserves its site");
        helper.assertTrue(!restored.occupied(original, position), "Original leader blocked itself");
        helper.assertTrue(!restored.occupied(UUID.randomUUID(), position.offset(256, 0, 0)), "Distant encounter blocked");
        restored.finish(original);
        helper.assertTrue(!restored.occupied(UUID.randomUUID(), position), "Defeated encounter still reserves its site");
        ledger.finish(original);
        guard.discard();
        helper.succeed();
    }
}
