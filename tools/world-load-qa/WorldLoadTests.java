package org.slavicmyths.loadqa;

import com.google.gson.GsonBuilder;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jdk.jfr.Configuration;
import jdk.jfr.Recording;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Isolated server fixture only; no production hooks or balance edits. */
@GameTestHolder("slavicmyths_loadqa")
@PrefixGameTestTemplate(false)
@EventBusSubscriber(modid = "slavicmyths")
public final class WorldLoadTests {
    private static Session active;
    private static long tickStart;
    private static long cpuStart;
    private static final java.lang.management.ThreadMXBean CPU = ManagementFactory.getThreadMXBean();
    private static final int WARMUP = 60;
    private static final int SAMPLES = 160;

    @SubscribeEvent public static void pre(ServerTickEvent.Pre event) {
        tickStart = System.nanoTime();
        cpuStart = CPU.isCurrentThreadCpuTimeSupported() ? CPU.getCurrentThreadCpuTime() : 0;
    }
    @SubscribeEvent public static void post(ServerTickEvent.Post event) {
        Session session = active;
        if (session != null && session.measure && session.times.size() < SAMPLES) {
            session.times.add((System.nanoTime() - tickStart) / 1_000_000.0);
            session.cpu.add(CPU.isCurrentThreadCpuTimeSupported()
                    ? (CPU.getCurrentThreadCpuTime() - cpuStart) / 1_000_000.0 : -1.0);
        }
    }

    private static final class FixtureConnection extends Connection {
        private final io.netty.channel.embedded.EmbeddedChannel channel = new io.netty.channel.embedded.EmbeddedChannel();
        FixtureConnection() { super(PacketFlow.SERVERBOUND); }
        @Override public io.netty.channel.Channel channel() { return channel; }
    }
    private static final class Listener extends ServerGamePacketListenerImpl {
        Listener(ServerPlayer player) {
            super(player.getServer(), new FixtureConnection(), player,
                    CommonListenerCookie.createInitial(player.getGameProfile(), false));
        }
        @Override public void send(Packet<?> packet) {}
        @Override public void send(Packet<?> packet, PacketSendListener listener) {}
    }
    private record Case(String label, boolean mod, int population) {}
    private static final Case[] CASES = {
            new Case("baseline", false, 0), new Case("vanilla_64", false, 64),
            new Case("mod_64", true, 64), new Case("vanilla_128", false, 128),
            new Case("mod_128", true, 128), new Case("mod_256", true, 256),
            new Case("cleanup_recovery", false, 0)
    };
    private static long gcCount() { return ManagementFactory.getGarbageCollectorMXBeans().stream()
            .mapToLong(bean -> Math.max(0, bean.getCollectionCount())).sum(); }
    private static long gcMillis() { return ManagementFactory.getGarbageCollectorMXBeans().stream()
            .mapToLong(bean -> Math.max(0, bean.getCollectionTime())).sum(); }
    private static long heap() { return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed(); }

    private static final class Session {
        final GameTestHelper helper;
        final ServerLevel world;
        final BlockPos origin;
        final ServerPlayer player;
        final List<Map<String, Object>> results = new ArrayList<>();
        final List<Double> times = new ArrayList<>();
        final List<Double> cpu = new ArrayList<>();
        final Recording recording;
        int phase = -1;
        int phaseTick;
        boolean measure;
        boolean done;
        long startHeap, startGc, startGcMillis;
        Session(GameTestHelper helper) throws Exception {
            this.helper = helper;
            world = helper.getLevel();
            origin = helper.absolutePos(new BlockPos(0, 2, 0));
            world.getServer().setDifficulty(Difficulty.NORMAL, true);
            world.setDayTime(18000);
            world.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, world.getServer());
            world.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, world.getServer());
            world.getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(false, world.getServer());
            world.getGameRules().getRule(GameRules.RULE_MOBGRIEFING).set(false, world.getServer());
            world.getGameRules().getRule(GameRules.RULE_MAX_ENTITY_CRAMMING).set(0, world.getServer());
            for (int x = 0; x < 48; x++) for (int z = 0; z < 48; z++) {
                world.setBlock(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
                if (x == 0 || z == 0 || x == 47 || z == 47) for (int y = 0; y < 4; y++)
                    world.setBlock(origin.offset(x, y, z), Blocks.BARRIER.defaultBlockState(), 2);
            }
            player = new ServerPlayer(world.getServer(), world,
                    new com.mojang.authlib.GameProfile(UUID.randomUUID(), "LoadQA"), ClientInformation.createDefault());
            player.connection = new Listener(player);
            player.setGameMode(GameType.SURVIVAL);
            player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
            player.setHealth(1000);
            player.moveTo(Vec3.atBottomCenterOf(origin.offset(40, 0, 40)));
            world.addNewPlayer(player);
            recording = new Recording(Configuration.getConfiguration("profile"));
            recording.start();
            next();
        }
        void cleanup() {
            List<Entity> remove = new ArrayList<>();
            for (Entity entity : world.getAllEntities())
                if (entity instanceof Mob || entity instanceof Projectile || entity instanceof ItemEntity) remove.add(entity);
            remove.forEach(Entity::discard);
        }
        long livingMobs() {
            long count = 0;
            for (Entity entity : world.getAllEntities()) if (entity instanceof Mob && !entity.isRemoved()) count++;
            return count;
        }
        void next() throws Exception {
            measure = false;
            cleanup();
            if (++phase == CASES.length) { finish(); return; }
            Case scenario = CASES[phase];
            String[] ids = {"leshy", "kikimora", "polevik", "igosha", "bannik"};
            for (int i = 0; i < scenario.population; i++) {
                EntityType<?> type = scenario.mod ? BuiltInRegistries.ENTITY_TYPE.get(
                        ResourceLocation.fromNamespaceAndPath("slavicmyths", ids[i % ids.length]))
                        : (i % 2 == 0 ? EntityType.ZOMBIE : EntityType.HUSK);
                Entity entity = type.create(world);
                if (!(entity instanceof Mob mob)) throw new IllegalStateException("Not a mob: " + type);
                mob.moveTo(Vec3.atBottomCenterOf(origin.offset(4 + i % 16 * 2, 0, 4 + i / 16 * 2)));
                mob.setPersistenceRequired();
                if (!world.addFreshEntity(mob)) throw new IllegalStateException("Spawn rejected: " + type);
                mob.hurt(player.damageSources().playerAttack(player), 0.1F);
                mob.setTarget(player);
            }
            if (livingMobs() < scenario.population) throw new IllegalStateException("Population not installed");
            phaseTick = 0;
            times.clear(); cpu.clear();
            System.out.println("LOAD_QA_BEGIN " + scenario.label + " population=" + livingMobs());
        }
        void step() {
            if (done) return;
            try {
                player.setHealth(1000);
                player.setDeltaMovement(Vec3.ZERO);
                player.moveTo(Vec3.atBottomCenterOf(origin.offset(40, 0, 40)));
                if (++phaseTick == WARMUP) {
                    startHeap = heap(); startGc = gcCount(); startGcMillis = gcMillis(); measure = true;
                }
                if (times.size() == SAMPLES) {
                    measure = false;
                    double[] values = times.stream().mapToDouble(Double::doubleValue).sorted().toArray();
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("scenario", CASES[phase].label); row.put("requested_population", CASES[phase].population);
                    row.put("remaining_mobs", livingMobs()); row.put("sample_ticks", values.length);
                    row.put("mean_mspt", Arrays.stream(values).average().orElseThrow());
                    row.put("p95_mspt", values[(int) Math.ceil(values.length * .95) - 1]);
                    row.put("max_mspt", values[values.length - 1]);
                    row.put("ticks_over_50ms", times.stream().filter(value -> value > 50).count());
                    row.put("mean_server_cpu_ms", cpu.stream().mapToDouble(Double::doubleValue).average().orElseThrow());
                    row.put("heap_start_bytes", startHeap); row.put("heap_end_bytes", heap());
                    row.put("gc_collections", gcCount() - startGc); row.put("gc_pause_ms", gcMillis() - startGcMillis);
                    results.add(row);
                    System.out.println("LOAD_QA_RESULT " + new GsonBuilder().create().toJson(row));
                    save("RUNNING");
                    next();
                }
            } catch (Throwable failure) {
                measure = false; done = true;
                try { save("FAILED: " + failure); recording.stop(); recording.dump(output().resolve("load.jfr")); }
                catch (Exception ignored) {}
                failure.printStackTrace();
                cleanup(); player.discard(); active = null;
                helper.fail(failure.toString());
            }
        }
        Path output() throws Exception {
            Path path = Path.of(System.getProperty("slavicmyths.loadqa.output")); Files.createDirectories(path); return path;
        }
        void save(String status) throws Exception {
            Map<String, Object> report = new LinkedHashMap<>();
            report.put("status", status); report.put("java", System.getProperty("java.version"));
            report.put("head", System.getProperty("slavicmyths.loadqa.head", "unknown"));
            report.put("warmup_ticks", WARMUP); report.put("sample_ticks_per_case", SAMPLES);
            report.put("note", "MSPT includes the test fixture and JFR; no client/FPS test. Heap endpoints are not leak proof.");
            report.put("results", results);
            Files.writeString(output().resolve("measurements.json"), new GsonBuilder().setPrettyPrinting().create().toJson(report));
        }
        void finish() throws Exception {
            done = true;
            if (livingMobs() != 0) throw new IllegalStateException("Entities remain after cleanup");
            save("PASS");
            recording.stop(); recording.dump(output().resolve("load.jfr")); recording.close();
            player.discard(); active = null;
            System.out.println("LOAD_QA_COMPLETE scenarios=" + results.size());
            helper.succeed();
        }
    }
    @GameTest(template = "empty", timeoutTicks = 2400)
    public static void populationAndCleanup(GameTestHelper helper) throws Exception {
        active = new Session(helper);
        helper.onEachTick(active::step);
    }
}
