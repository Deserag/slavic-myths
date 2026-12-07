package org.slavicmyths.verify;

import java.util.UUID;
import java.nio.file.Files;
import java.io.IOException;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slavicmyths.ships.FirstShipEntity;
import org.slavicmyths.ships.FirstShipBlockHull;
import org.slavicmyths.ships.FirstShipItem;
import org.slavicmyths.ships.FirstShipHull;
import org.slavicmyths.ships.ShipRigidMotion;
import org.slavicmyths.ships.ShipBuildConfiguration;
import org.slavicmyths.ships.ShipDeckContact;
import org.slavicmyths.ships.ShipModularBlockHull;
import org.slavicmyths.ships.ShipSectionPlan;
import org.slavicmyths.ships.ShipyardModular;
import org.slavicmyths.ships.RaftContent;

/** Disposable real-client input/network probe; excluded from production JAR. */
@EventBusSubscriber(modid = "slavicmyths", value = Dist.CLIENT)
public final class Ocean26ClientProbe {
    private static final boolean REVERSE = Boolean.getBoolean("ocean26.reverse");
    private static final boolean RELOAD = Boolean.getBoolean("ocean26.reload");
    private static final boolean SAVE_MOVING = Boolean.getBoolean("ocean26.saveMoving");
    private static final boolean RAIL = Boolean.getBoolean("ocean26.rail");
    private static final boolean HOLD = Boolean.getBoolean("ocean26.hold");
    private static final boolean VISUAL = Boolean.getBoolean("ocean26.visual");
    private static final boolean MODULAR_VISUAL = Boolean.getBoolean("ocean26.modularVisual");
    private static final boolean CAMERA_CHECKS = Boolean.getBoolean("ocean26.cameraChecks");
    private static final boolean CAMERA_MATRIX = Boolean.getBoolean("ocean26.cameraMatrix");
    private static final java.util.concurrent.atomic.AtomicInteger MATRIX_INDEX=new java.util.concurrent.atomic.AtomicInteger();
    private static final boolean LONG_FORWARD = Boolean.getBoolean("ocean26.longForward");
    private static volatile boolean modularSetupRequested, modularReady;
    private static int phase;
    private static volatile int elapsed;
    private static UUID shipId;
    private static double startX, startZ;
    private static double walkStartX, walkStartZ, jumpPeak;
    private static double reverseStartX, reverseStartZ;
    private static float reverseStartYaw;
    private static double holdStartY, holdPeakY;
    private static double previousMotionX, previousMotionZ, largestMotionStep;
    private static float previousMotionYaw;
    private static double largestYawStep;
    private static int zeroMotionFrames, motionSamples;
    private static int reverseMotionFrames;
    private static int cameraFrames, reverseCameraFrames;
    private static double previousCameraX, previousCameraZ, maximumCameraSeatError;
    private static int dismountCameraFrames;
    private static double dismountLocalX, dismountLocalZ, maximumDismountCameraStep;
    private static int turnFrames;
    private static int extraTurnTicks,extraDismountTicks;
    private static int dismountInputTicks;
    private static volatile boolean serverDismounted;
    private static int exitSettleTicks;
    private static double maximumTurnSeatError;
    private static double mostNegativeForwardStep;
    private static boolean holdReachedDeck, holdExited;
    private static long tickStartNanos, shipTickNanos, emptyTickNanos;
    private static int shipTicks, emptyTicks;

    @SubscribeEvent
    public static void measureCamera(RenderLevelStageEvent event) {
        if (phase != 2 || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            return;
        boolean forwardWindow = LONG_FORWARD && elapsed >= 32 && elapsed <= 95;
        boolean turnWindow = !LONG_FORWARD && (!MODULAR_VISUAL || CAMERA_CHECKS)
                && elapsed >= 20 && elapsed <= 40;
        boolean dismountWindow = !LONG_FORWARD && (!MODULAR_VISUAL || CAMERA_CHECKS)
                && elapsed >= 54 && elapsed <= 88;
        if (!forwardWindow && !dismountWindow && !turnWindow) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        FirstShipEntity ship;
        if (forwardWindow || turnWindow) {
            if (!(mc.player.getVehicle() instanceof FirstShipEntity mounted)) return;
            ship = mounted;
        } else {
            ship = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(48D, 50D, 48D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (ship == null || mc.player.isPassenger()) return;
        }
        if (!ship.isMoving()) return;
        double partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double x = net.minecraft.util.Mth.lerp(partial, ship.xo, ship.getX());
        double z = net.minecraft.util.Mth.lerp(partial, ship.zo, ship.getZ());
        double yaw = net.minecraft.util.Mth.rotLerp((float)partial,
                ship.yRotO, ship.getYRot());
        var camera = event.getCamera().getPosition();
        if (turnWindow) {
            double playerX = net.minecraft.util.Mth.lerp(partial, mc.player.xo, mc.player.getX());
            double playerZ = net.minecraft.util.Mth.lerp(partial, mc.player.zo, mc.player.getZ());
            FirstShipHull.Point seat = FirstShipHull.toLocal(playerX, playerZ, x, z, yaw);
            maximumTurnSeatError = Math.max(maximumTurnSeatError,
                    Math.hypot(seat.x(), seat.z() - ship.helmSeatZ()));
            turnFrames++;
            return;
        }
        FirstShipHull.Point local = FirstShipHull.toLocal(camera.x, camera.z,
                x, z, yaw);
        if (dismountWindow) {
            try{
                var currentLocal=FirstShipHull.toLocal(mc.player.getX(),mc.player.getZ(),ship.getX(),ship.getZ(),ship.getYRot());
                var previousLocal=FirstShipHull.toLocal(mc.player.xo,mc.player.zo,ship.xo,ship.zo,ship.yRotO);
                String kind=ship.modularConfiguration()==null?"LEGACY":ship.modularConfiguration().shipClass().name();
                if(dismountCameraFrames==0)Files.writeString(mc.gameDirectory.toPath().resolve("camera-"+kind+"-trace.csv"),"nanoTime,scenarioTick,partial,poseFrame,cameraLocalX,cameraLocalZ,playerLocalX,playerLocalZ,previousLocalX,previousLocalZ,shipX,shipZ,shipYaw,shipPreviousX,shipPreviousZ,shipPreviousYaw,playerX,playerZ,playerPreviousX,playerPreviousZ\n");
                Files.writeString(mc.gameDirectory.toPath().resolve("camera-"+kind+"-trace.csv"),System.nanoTime()+","+elapsed+","+partial+","+ship.clientPoseFrame()+","+local.x()+","+local.z()+","+currentLocal.x()+","+currentLocal.z()+","+previousLocal.x()+","+previousLocal.z()+","+ship.getX()+","+ship.getZ()+","+ship.getYRot()+","+ship.xo+","+ship.zo+","+ship.yRotO+","+mc.player.getX()+","+mc.player.getZ()+","+mc.player.xo+","+mc.player.zo+"\n",java.nio.file.StandardOpenOption.CREATE,java.nio.file.StandardOpenOption.APPEND);
            }catch(IOException error){throw new IllegalStateException("Cannot record camera trace",error);}
            if (dismountCameraFrames > 0)
                maximumDismountCameraStep = Math.max(maximumDismountCameraStep,
                        Math.hypot(local.x() - dismountLocalX, local.z() - dismountLocalZ));
            dismountLocalX = local.x();
            dismountLocalZ = local.z();
            dismountCameraFrames++;
            return;
        }
        maximumCameraSeatError = Math.max(maximumCameraSeatError,
                Math.hypot(local.x(), local.z() - ship.helmSeatZ()));
        if (cameraFrames > 0) {
            double heading = Math.toRadians(ship.getYRot());
            double forward = -(camera.x - previousCameraX) * Math.sin(heading)
                    + (camera.z - previousCameraZ) * Math.cos(heading);
            if (forward < -.003D) reverseCameraFrames++;
        }
        previousCameraX = camera.x;
        previousCameraZ = camera.z;
        cameraFrames++;
    }

    @SubscribeEvent
    public static void serverTickStart(ServerTickEvent.Pre event) {
        tickStartNanos = System.nanoTime();
    }

    @SubscribeEvent
    public static void serverTickEnd(ServerTickEvent.Post event) {
        long duration = System.nanoTime() - tickStartNanos;
        if (elapsed >= 150 && elapsed < 195) {
            shipTickNanos += duration;
            shipTicks++;
        } else if (elapsed >= 205 && elapsed < 255) {
            emptyTickNanos += duration;
            emptyTicks++;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if(phase==-2){
            if(exitSettleTicks>1){exitSettleTicks--;return;}
            if(exitSettleTicks==1){exitSettleTicks=0;var client=Minecraft.getInstance();var server=client.getSingleplayerServer();if(server==null)client.stop();else server.execute(()->{server.saveEverything(true,false,true);client.execute(client::stop);});}
            return;
        }
        if (Boolean.getBoolean("shipqa.respawn") || Boolean.getBoolean("shipqa.visual") || Boolean.getBoolean("shipyard.preview") || !System.getProperty("shipqa.role", "").isEmpty() || phase < 0) return;
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null) return;
        if (phase == 0) {
            if (MODULAR_VISUAL && !modularSetupRequested) {
                modularSetupRequested = true;
                UUID playerId = mc.player.getUUID();
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                    var level = server.getLevel(Level.OVERWORLD);
                    if (player == null || level == null) return;
                    if(CAMERA_MATRIX){player.stopRiding();player.setGameMode(GameType.CREATIVE);player.getAbilities().flying=false;player.onUpdateAbilities();player.getInventory().clearContent();}
                    BlockPos anchor = player.blockPosition().offset(64,
                            Math.max(70, player.getBlockY() + 30) - player.getBlockY(), 0);
                    var shipClass = CAMERA_MATRIX?ShipSectionPlan.ShipClass.values()[MATRIX_INDEX.get()]:ShipSectionPlan.ShipClass.valueOf(
                            System.getProperty("ocean26.shipClass", "MEDIUM"));
                    var config = ShipBuildConfiguration.initial(shipClass);
                    if (shipClass != ShipSectionPlan.ShipClass.SMALL)
                        config = config.resize(1, 1).withSail(1, 2).withDecks(2)
                                .withBridge(true).withCabin(true);
                    int basin=(int)Math.ceil(config.physicalRadius())+30;
                    for (int x = -basin; x <= basin; x++)
                        for (int z = -basin; z <= basin; z++) {
                            BlockPos pos = anchor.offset(x, 0, z);
                            level.setBlock(pos.below(), Blocks.WATER.defaultBlockState(), 2);
                            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
                            for (int y = 1; y <= 25; y++)
                                level.setBlock(pos.above(y), Blocks.AIR.defaultBlockState(), 2);
                        }
                    boolean oldCreative = player.getAbilities().instabuild;
                    player.getAbilities().instabuild = true;
                    var item = ShipyardModular.build(player, config);
                    player.getAbilities().instabuild = oldCreative;
                    if (item.isEmpty() || !(item.getItem() instanceof FirstShipItem shipItem)) return;
                    player.setItemInHand(InteractionHand.MAIN_HAND, item.copy());
                    player.teleportTo(anchor.getX() + .5D, anchor.getY() + 2D,
                            anchor.getZ() - 2.5D);
                    player.setYRot(0F);
                    player.setXRot(55F);
                    shipItem.use(level, player, InteractionHand.MAIN_HAND);
                    FirstShipEntity ship = level.getEntitiesOfClass(FirstShipEntity.class,
                            new AABB(anchor).inflate(8D, 20D, 8D)).stream()
                            .filter(s -> s.isNativeHull() && s.modularConfiguration() != null
                                    && s.modularConfiguration().shipClass() == shipClass)
                            .findFirst().orElse(null);
                    if (ship == null) return;
                    int joinedRails = 0;
                    for (BlockPos local : ShipModularBlockHull.localPalette(config).keySet()) {
                        BlockPos world = FirstShipBlockHull.world(ship.blockAnchor(),
                                ship.quarterTurns(), local.getX(), local.getY(), local.getZ());
                        var rail = level.getBlockState(world);
                        if (rail.is(Blocks.SPRUCE_FENCE)
                                && (rail.getValue(net.minecraft.world.level.block.FenceBlock.NORTH)
                                    || rail.getValue(net.minecraft.world.level.block.FenceBlock.SOUTH)
                                    || rail.getValue(net.minecraft.world.level.block.FenceBlock.EAST)
                                    || rail.getValue(net.minecraft.world.level.block.FenceBlock.WEST)))
                            joinedRails++;
                    }
                    System.out.println("OCEAN26_SPAWN_RAILS class=" + shipClass
                            + " joined=" + joinedRails);
                    // Accepted modular hulls deliberately omit deck fences.
                    // Validate connected rails only if this blueprint contains them.
                    boolean expectsRails=ShipModularBlockHull.localPalette(config).values().stream().anyMatch(state->state.is(Blocks.SPRUCE_FENCE));
                    if (expectsRails && joinedRails == 0) return;
                    if (SAVE_MOVING) {
                        BlockPos chestPos = org.slavicmyths.ships.FirstShipBlockHull.world(
                                ship.blockAnchor(), ship.quarterTurns(), 2, 5, 0);
                        if (!level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2)
                                || !(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) return;
                        chest.setItem(0, new ItemStack(Items.DIAMOND, 7));
                    }
                    shipId = ship.getUUID();
                    player.teleportTo(ship.getX(), ship.deckY() + 2D, ship.getZ() - 6D);
                    modularReady = true;
                });
                return;
            }
            if (MODULAR_VISUAL && !modularReady) {
                if (++elapsed > 400) fail(mc, "modular visual fixture could not be created");
                return;
            }
            for (FirstShipEntity ship : mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))) {
                if (!ship.isNativeHull()) continue;
                if (MODULAR_VISUAL && !ship.getUUID().equals(shipId)) continue;
                if (RELOAD && !ship.isMoving()) continue;
                if (MODULAR_VISUAL && ship.modularConfiguration() == null) {
                    fail(mc, "modular blueprint did not synchronize to client");
                    return;
                }
                if (RELOAD) {
                    phase = 5;
                    UUID reloadedId = ship.getUUID();
                    server.execute(() -> {
                        FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                                .getEntity(reloadedId);
                        net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
                        if (body != null) body.saveWithoutId(saved);
                        var motion = org.slavicmyths.ships.ShipMovingContraption.load(
                                saved.getCompound("FirstShipMovingBody"));
                        boolean cargoIntact = false;
                        if (motion != null && motion.cargo().size() == 1) {
                            var stored = motion.cargo().getCompound(0)
                                    .getCompound("BlockEntity")
                                    .getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND);
                            if (stored.size() == 1) {
                                ItemStack diamonds = ItemStack.parseOptional(
                                        server.registryAccess(), stored.getCompound(0));
                                cargoIntact = diamonds.is(Items.DIAMOND)
                                        && diamonds.getCount() == 7;
                            }
                        }
                        boolean passed = body != null && body.isMoving()
                                && (body.modularConfiguration() != null || body.rigLevel() > 0)
                                && cargoIntact;
                        System.out.println("OCEAN26_RELOAD_RESULT ship=" + reloadedId
                                + " moving=" + (body != null && body.isMoving())
                                + " cargoIntact=" + cargoIntact
                                + " pass=" + passed);
                        mc.execute(() -> {
                            if (passed) finish(mc, true, "reload");
                            else fail(mc, "moving ship or cargo did not survive world reload");
                        });
                    });
                    return;
                }
                shipId = ship.getUUID();
                startX = ship.getX();
                startZ = ship.getZ();
                if (SAVE_MOVING) {
                    phase = 4;
                    elapsed = 0;
                    UUID playerId = mc.player.getUUID();
                    server.execute(() -> {
                        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                        FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                                .getEntity(shipId);
                        if (player != null && body != null) {
                            player.teleportTo(body.getX(), body.deckY(),
                                    body.getZ() + body.helmSeatZ());
                            player.startRiding(body);
                        }
                    });
                    return;
                }
                if (VISUAL) {
                    phase = 3;
                    elapsed = 0;
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    return;
                }
                UUID playerId = mc.player.getUUID();
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                    FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                            .getEntity(shipId);
                    if (player != null && body != null) {
                        boolean mounted;
                        if (body.modularConfiguration() != null) {
                            var seat = FirstShipHull.toWorld(0D, body.helmSeatZ(),
                                    body.getX(), body.getZ(), body.getYRot());
                            player.teleportTo(seat.x(), body.getY() + body.helmSeatHeight(), seat.z());
                            BlockPos helm = body.physicalHelmBlock();
                            mounted = body.tryHelmFromBlock(player, helm);
                        } else {
                            player.teleportTo(body.getX(), body.deckY() + .02D,
                                    body.getZ() - 3D);
                            mounted = player.startRiding(body);
                        }
                        System.out.println("OCEAN26_CLIENT_MOUNT mounted=" + mounted
                                + " moving=" + body.isMoving() + " x=" + body.getX());
                    }
                });
                phase = 1;
                break;
            }
            if (++elapsed > 400) fail(mc, "ship not found in copied world");
            return;
        }
        if (phase == 1) {
            if (!(mc.player.getVehicle() instanceof FirstShipEntity)) {
                if (++elapsed > 500) fail(mc, "mount not synchronized");
                return;
            }
            elapsed = 0;
            phase = 2;
        }
        if (phase == 3) {
            visualTick(mc, server);
            return;
        }
        if (phase == 4) {
            elapsed++;
            UUID playerId = mc.player.getUUID();
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player != null && body != null && player.getVehicle() == body)
                    body.helmStep(player, org.slavicmyths.ships.FirstShipNetwork.FORWARD);
            });
            if (elapsed == 60) {
                FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                        new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                        .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
                boolean passed = body != null && body.isMoving()
                        && Math.hypot(body.getX() - startX, body.getZ() - startZ) > .1D;
                System.out.println("OCEAN26_SAVE_MOVING_RESULT pass=" + passed);
                if (passed) finish(mc, true, "saveMoving");
                else fail(mc, "moving fixture did not sail before world save");
            }
            return;
        }
        if (phase != 2) return;
        // Large hulls can render fewer frames than game ticks. Keep exercising
        // the same turn/contact until enough actual rendered samples exist;
        // retain all numerical error and per-physical-tick motion thresholds.
        boolean holdTurn=CAMERA_CHECKS&&elapsed==30&&turnFrames<16&&extraTurnTicks++<100;
        boolean holdDismount=CAMERA_CHECKS&&elapsed==70&&dismountCameraFrames<30&&extraDismountTicks++<100;
        boolean holdDismountInput=CAMERA_CHECKS&&elapsed==43&&(!serverDismounted||mc.player.isPassenger());
        if(holdDismountInput){
            if(++dismountInputTicks>100){fail(mc,"native Shift did not dismount captain");return;}
            if(dismountInputTicks%20==0)System.out.println("OCEAN26_DISMOUNT_INPUT ticks="+dismountInputTicks+" key="+mc.options.keyShift.isDown()+" playerShift="+mc.player.isShiftKeyDown()+" passenger="+mc.player.isPassenger()+" serverAck="+serverDismounted);
            var playerId=mc.player.getUUID();server.execute(()->{var player=server.getPlayerList().getPlayer(playerId);serverDismounted=player!=null&&!player.isPassenger();});
        }
        if(!holdTurn&&!holdDismount&&!holdDismountInput)elapsed++;
        if (elapsed >= 18 && elapsed <= (LONG_FORWARD ? 115 : 42)) {
            FirstShipEntity measured = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (measured != null) {
                if (motionSamples > 0) {
                    double step = Math.hypot(measured.getX() - previousMotionX,
                            measured.getZ() - previousMotionZ);
                    double heading = Math.toRadians(measured.getYRot());
                    double forwardStep = -(measured.getX() - previousMotionX) * Math.sin(heading)
                            + (measured.getZ() - previousMotionZ) * Math.cos(heading);
                    mostNegativeForwardStep = Math.min(mostNegativeForwardStep, forwardStep);
                    if (forwardStep < -.005D) reverseMotionFrames++;
                    System.out.println("OCEAN26_MOTION_STEP tick=" + elapsed
                            + " step=" + step + " x=" + measured.getX()
                            + " z=" + measured.getZ());
                    largestMotionStep = Math.max(largestMotionStep, step);
                    largestYawStep = Math.max(largestYawStep, Math.abs(
                            ShipRigidMotion.wrapDegrees(measured.getYRot() - previousMotionYaw)));
                    if (step < .001D) zeroMotionFrames++;
                }
                previousMotionX = measured.getX();
                previousMotionZ = measured.getZ();
                previousMotionYaw = measured.getYRot();
                motionSamples++;
            }
            if (elapsed == (LONG_FORWARD ? 115 : 42)) {
                System.out.println("OCEAN26_MOTION_CADENCE samples=" + motionSamples
                        + " zeroFrames=" + zeroMotionFrames
                        + " reverseFrames=" + reverseMotionFrames
                        + " mostNegativeForwardStep=" + mostNegativeForwardStep
                        + " maxStep=" + largestMotionStep
                        + " maxYawStep=" + largestYawStep);
                if (!LONG_FORWARD && (!MODULAR_VISUAL || CAMERA_CHECKS)) {
                    System.out.println("OCEAN26_TURN_SEAT frames=" + turnFrames
                            + " maxError=" + maximumTurnSeatError);
                    if (turnFrames < 10) {
                        fail(mc, "insufficient rendered turn samples: " + turnFrames);
                        return;
                    }
                    if (maximumTurnSeatError > .04D) {
                        fail(mc, "captain and wheel diverged during rendered turn");
                        return;
                    }
                }
                var measuredConfig=measured==null?null:measured.modularConfiguration();
                boolean frigate=measuredConfig!=null&&measuredConfig.shipClass()==ShipSectionPlan.ShipClass.LARGEST&&measuredConfig.hullRevision()==4;
                double forwardLimit=frigate?ShipRigidMotion.MAX_IV_FORWARD:ShipRigidMotion.MAX_FORWARD;
                double angularLimit=frigate?.85D:ShipRigidMotion.MAX_ANGULAR;
                System.out.println("OCEAN26_PHYSICAL_LIMITS forward="+forwardLimit+" angular="+angularLimit);
                if (reverseMotionFrames > 0
                        || largestMotionStep > forwardLimit + .011D
                        || largestYawStep > angularLimit + .11D) {
                    fail(mc, "client motion jumped beyond the physical speed limit");
                    return;
                }
            }
        }
        if (elapsed == 18 && !LONG_FORWARD)
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (elapsed == 24 && mc.player.getVehicle() instanceof FirstShipEntity body)
            mc.player.setYRot(body.getYRot() + 90F);
        if (elapsed == 31 && !LONG_FORWARD) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if (mc.player.getVehicle() instanceof FirstShipEntity body)
                mc.player.setYRot(body.getYRot());
        }
        if (elapsed == 50 && !LONG_FORWARD && (!MODULAR_VISUAL || CAMERA_CHECKS))
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        if (elapsed == 20 || elapsed == 65)
            Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    message -> System.out.println("OCEAN26_SCREENSHOT tick=" + elapsed
                            + " result=" + message.getString()));
        if (elapsed == 29)
            Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    message -> System.out.println("OCEAN26_CAPTAIN_POSE_SCREENSHOT "
                            + message.getString()));
        boolean throttle = elapsed <= (LONG_FORWARD ? 120 : 42);
        mc.options.keyUp.setDown(throttle);
        mc.options.keyShift.setDown(!LONG_FORWARD && elapsed >= 42 && elapsed <= 44
                || REVERSE && elapsed >= 173 && elapsed <= 175);
        mc.options.keyRight.setDown(!LONG_FORWARD && elapsed >= 20 && elapsed <= 35);
        mc.options.keyDown.setDown(MODULAR_VISUAL && elapsed >= 112 && elapsed <= 120
                || REVERSE && elapsed >= 145 && elapsed <= 170);
        // From the starboard handoff cell, walking right heads into the mast.
        // Walk outward along the clear rail when checking free deck movement.
        mc.options.keyLeft.setDown(!MODULAR_VISUAL && elapsed >= 112 && elapsed <= (RAIL ? 155 : 120)
                || REVERSE && elapsed >= 150 && elapsed <= 165);
        mc.options.keyJump.setDown(elapsed >= 102 && elapsed <= 104);
        if (HOLD && elapsed >= 160 && elapsed <= 250) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (body != null) {
                FirstShipHull.Point local = FirstShipHull.toLocal(mc.player.getX(),
                        mc.player.getZ(), body.getX(), body.getZ(), body.getYRot());
                if (mc.player.getY() >= body.deckY() - .05D) holdReachedDeck = true;
                if (holdReachedDeck && local.z() >= 2.8D
                        && local.x() >= -.9D
                        && FirstShipHull.mainDeckSupports(local.x(), local.z()))
                    holdExited = true;
                if (!holdExited) {
                    float angle = holdReachedDeck ? -60F : (float)Math.max(45D,
                            Math.min(135D, 90D + (local.z() - 2D) * 100D));
                    mc.player.setYRot(body.getYRot() + angle);
                    mc.options.keyUp.setDown(true);
                    mc.options.keyJump.setDown(true);
                }
            }
        }
        if (HOLD && elapsed >= 155 && elapsed <= 260)
            holdPeakY = Math.max(holdPeakY, mc.player.getY());
        if (elapsed == 108) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (body != null) mc.player.setYRot(body.getYRot());
        }
        if (elapsed >= 100 && elapsed <= 140)
            jumpPeak = Math.max(jumpPeak, mc.player.getY());
        if (elapsed <= 195 && (elapsed % 10 == 0 || elapsed == 1
                || elapsed >= 40 && elapsed <= 55)) {
            FirstShipEntity clientShip = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (clientShip == null) { fail(mc, "client ship disappeared"); return; }
            UUID playerId = mc.player.getUUID();
            int tick = elapsed;
            System.out.println("OCEAN26_CLIENT_TICK tick=" + tick
                    + " geometry=" + clientShip.geometryVersion()
                    + " x=" + clientShip.getX() + " z=" + clientShip.getZ()
                    + " yaw=" + clientShip.getYRot() + " moving=" + clientShip.isMoving()
                    + " rider=" + (mc.player.getVehicle() == clientShip)
                    + " player=" + mc.player.position()
                    + " velocity=" + mc.player.getDeltaMovement()
                    + " local=" + FirstShipHull.toLocal(mc.player.getX(), mc.player.getZ(),
                            clientShip.getX(), clientShip.getZ(), clientShip.getYRot()));
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player != null && body != null)
                    System.out.println("OCEAN26_SERVER_TICK tick=" + tick
                            + " x=" + body.getX() + " z=" + body.getZ()
                            + " yaw=" + body.getYRot() + " moving=" + body.isMoving()
                            + " speed=" + body.serverMovingSpeed()
                            + " rider=" + (body.getFirstPassenger() == player)
                            + " player=" + player.position()
                            + " velocity=" + player.getDeltaMovement()
                            + " local=" + FirstShipHull.toLocal(player.getX(), player.getZ(),
                                    body.getX(), body.getZ(), body.getYRot()));
            });
        }
        if (elapsed == 100) {
            if (!LONG_FORWARD && (!MODULAR_VISUAL || CAMERA_CHECKS)) {
                System.out.println("OCEAN26_DISMOUNT_CAMERA frames=" + dismountCameraFrames
                        + " maxLocalStep=" + maximumDismountCameraStep);
                if (dismountCameraFrames < 20) {
                    fail(mc, "insufficient dismount camera samples: " + dismountCameraFrames);
                    return;
                }
                if (maximumDismountCameraStep > .12D) {
                    fail(mc, "dismounted camera jerked relative to moving deck");
                    return;
                }
            }
            FirstShipEntity clientShip = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId))
                    .findFirst().orElse(null);
            double traveled = clientShip == null ? 0D : Math.hypot(
                    clientShip.getX() - startX, clientShip.getZ() - startZ);
            FirstShipHull.Point local = clientShip == null ? null : FirstShipHull.toLocal(
                    mc.player.getX(), mc.player.getZ(), clientShip.getX(),
                    clientShip.getZ(), clientShip.getYRot());
            if (LONG_FORWARD) {
                System.out.println("OCEAN26_LONG_FORWARD traveled=" + traveled
                        + " reverseFrames=" + reverseMotionFrames
                        + " cameraFrames=" + cameraFrames
                        + " reverseCameraFrames=" + reverseCameraFrames
                        + " maximumCameraSeatError=" + maximumCameraSeatError
                        + " seatZ=" + (clientShip == null ? 0D : clientShip.helmSeatZ()));
                if (clientShip != null && traveled > 5D && reverseMotionFrames == 0
                        && cameraFrames > 20 && reverseCameraFrames == 0
                        && maximumCameraSeatError < .12D
                        && (clientShip.modularConfiguration() != null
                            || Math.abs(clientShip.helmSeatZ() + 4D) < .001D))
                    finish(mc, true, "longForward");
                else fail(mc, "sustained forward motion reversed or stalled");
                return;
            }
            boolean supported = clientShip != null && local != null
                    && (MODULAR_VISUAL
                        ? ShipDeckContact.contactFloor(clientShip, local.x(), local.z(),
                                mc.player.getY()) >= 0
                        : FirstShipHull.mainDeckSupports(local.x(), local.z())
                            && Math.abs(local.x() - 1D) < .6D
                            && Math.abs(local.z() + 2D) < 1D
                            && mc.player.getY() >= clientShip.deckY() - .1D);
            boolean passed = clientShip != null && traveled > 1D
                    && !mc.player.isPassenger() && supported;
            System.out.println("OCEAN26_CLIENT_RESULT traveled=" + traveled
                    + " player=" + mc.player.position() + " local=" + local
                    + " fps=" + mc.getFps() + " pass=" + passed);
            if (!passed) {
                fail(mc, "motion or deck handoff assertion failed");
                return;
            }
            walkStartX = mc.player.getX();
            walkStartZ = mc.player.getZ();
        }
        if (elapsed == 140) {
            double walked = Math.hypot(mc.player.getX() - walkStartX,
                    mc.player.getZ() - walkStartZ);
            FirstShipEntity jumpingShip = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            double deckSurface = jumpingShip == null ? 67D
                    : jumpingShip.getY() + (MODULAR_VISUAL ? jumpingShip.helmSeatHeight() : 5D);
            boolean passed = (MODULAR_VISUAL || jumpPeak > deckSurface + .4D)
                    && (HOLD || walked > .25D)
                    && mc.player.getY() >= deckSurface - .1D;
            System.out.println("OCEAN26_WALK_JUMP walked=" + walked
                    + " peakY=" + jumpPeak + " finalY=" + mc.player.getY()
                    + " pass=" + passed);
            if (!passed) { fail(mc, "deck walk or jump assertion failed"); return; }
            if (REVERSE) {
                UUID playerId = mc.player.getUUID();
                server.execute(() -> {
                    ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                    FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                            .getEntity(shipId);
                    if (player != null && body != null) {
                        reverseStartX = body.getX();
                        reverseStartZ = body.getZ();
                        reverseStartYaw = body.getYRot();
                        System.out.println("OCEAN26_REBOARD mounted=" + player.startRiding(body));
                    }
                });
            }
        }
        if (RAIL && elapsed == 165) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            FirstShipHull.Point local = body == null ? null : FirstShipHull.toLocal(
                    mc.player.getX(), mc.player.getZ(), body.getX(), body.getZ(), body.getYRot());
            boolean passed = body != null && local != null
                    && FirstShipHull.mainDeckSupports(local.x(), local.z())
                    && mc.player.getY() >= body.deckY() - .1D;
            System.out.println("OCEAN26_RAIL_RESULT local=" + local
                    + " y=" + mc.player.getY() + " pass=" + passed);
            if (!passed) { fail(mc, "rail collision did not retain deck walker"); return; }
            finish(mc, true, "rail");
        }
        if (HOLD && elapsed == 145) {
            UUID playerId = mc.player.getUUID();
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player != null && body != null) {
                    FirstShipHull.Point point = FirstShipHull.toWorld(-.65D, 2D,
                            body.getX(), body.getZ(), body.getYRot());
                    holdStartY = body.holdY();
                    player.connection.teleport(point.x(), holdStartY + .02D, point.z(),
                            body.getYRot(), 0F);
                }
            });
        }
        if (HOLD && elapsed == 155) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (body != null) mc.player.setYRot(body.getYRot() + 90F);
            System.out.println("OCEAN26_HOLD_ENTRY y=" + mc.player.getY()
                    + " expected=" + holdStartY + " ladder=" + mc.player.onClimbable());
        }
        if (HOLD && elapsed == 260) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            FirstShipHull.Point local = body == null ? null : FirstShipHull.toLocal(
                    mc.player.getX(), mc.player.getZ(), body.getX(), body.getZ(), body.getYRot());
            boolean passed = body != null && holdReachedDeck && holdExited
                    && local != null && FirstShipHull.mainDeckSupports(local.x(), local.z())
                    && mc.player.getY() >= body.deckY() - .1D;
            System.out.println("OCEAN26_HOLD_LADDER peakY=" + holdPeakY
                    + " floorY=" + holdStartY + " finalY=" + mc.player.getY()
                    + " local=" + local + " reachedDeck=" + holdReachedDeck
                    + " pass=" + passed);
            if (!passed) { fail(mc, "hold or ladder movement failed"); return; }
            finish(mc, true, "hold");
        }
        if (REVERSE && elapsed == 190) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            double traveled = body == null ? 0D : Math.hypot(body.getX() - reverseStartX,
                    body.getZ() - reverseStartZ);
            double turned = body == null ? 0D : Math.abs(body.getYRot() - reverseStartYaw);
            boolean passed = body != null && traveled > .3D && turned > 2D
                    && !mc.player.isPassenger();
            System.out.println("OCEAN26_REVERSE_RESULT traveled=" + traveled
                    + " turned=" + turned + " pass=" + passed);
            if (!passed) { fail(mc, "reverse or reboard assertion failed"); return; }
            finish(mc, true, "reverse");
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 145) {
            UUID playerId = mc.player.getUUID();
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player != null && body != null) {
                    player.setGameMode(GameType.SPECTATOR);
                    player.teleportTo(body.getX() + 12D, body.deckY() + 2D,
                            body.getZ() + 5D);
                }
            });
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 155) {
            mc.player.setYRot(112F);
            mc.player.setXRot(5F);
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 165)
            Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    message -> System.out.println("OCEAN26_EXTERNAL_SCREENSHOT "
                            + message.getString()));
        if (!REVERSE && !RAIL && !HOLD && elapsed == 170) {
            UUID playerId = mc.player.getUUID();
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player != null && body != null) {
                    FirstShipHull.Point side = FirstShipHull.toWorld(10D, -1D,
                            body.getX(), body.getZ(), body.getYRot());
                    player.teleportTo(side.x(), body.deckY() + 2D, side.z());
                }
            });
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 180) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (body != null) {
                mc.player.setYRot((float)Math.toDegrees(Math.atan2(
                        mc.player.getX() - body.getX(), body.getZ() - mc.player.getZ())));
                mc.player.setXRot(5F);
            }
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 185)
            Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    message -> System.out.println("OCEAN26_SIDE_SCREENSHOT "
                            + message.getString()));
        if (!REVERSE && !RAIL && !HOLD && elapsed == 195) {
            System.out.println("OCEAN26_PERF_WITH_SHIP fps=" + mc.getFps()
                    + " mspt=" + (shipTicks == 0 ? -1D
                    : shipTickNanos / 1_000_000D / shipTicks));
            server.execute(() -> {
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (body != null) body.discard();
            });
        }
        if (!REVERSE && !RAIL && !HOLD && elapsed == 260) {
            System.out.println("OCEAN26_PERF_WITHOUT_SHIP fps=" + mc.getFps()
                    + " mspt=" + (emptyTicks == 0 ? -1D
                    : emptyTickNanos / 1_000_000D / emptyTicks));
            System.out.println("OCEAN26_OFFBOARD player=" + mc.player.position());
            finish(mc, true, "main");
        }
    }

    private static void visualTick(Minecraft mc, MinecraftServer server) {
        int tick = elapsed++;
        int view = tick / 25;
        int frame = tick % 25;
        double[][] stations = MODULAR_VISUAL
                ? new double[][]{{0D, 21D, 6D}, {16D, 0D, 6D},
                        {0D, -21D, 6D}, {-16D, 0D, 6D}, {0D, 30D, 10D},
                        {0D, -7D, 0D}, {0D, -11D, 5D}}
                : new double[][]{{0D, 11D, 3D}, {11D, 0D, 3D},
                        {0D, -11D, 3D}, {-11D, 0D, 3D}, {0D, 20D, 6D}};
        String[] names = {"bow", "starboard", "stern", "port", "distance",
                "cabin", "bridge"};
        if (view >= stations.length) {
            finish(mc, true, "visual");
            return;
        }
        if (frame == 0) {
            UUID playerId = mc.player.getUUID();
            double[] station = stations[view];
            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(playerId);
                FirstShipEntity body = (FirstShipEntity)server.getLevel(Level.OVERWORLD)
                        .getEntity(shipId);
                if (player == null || body == null) return;
                player.setGameMode(GameType.SPECTATOR);
                FirstShipHull.Point point = FirstShipHull.toWorld(station[0], station[1],
                        body.getX(), body.getZ(), body.getYRot());
                player.teleportTo(point.x(), body.deckY() + station[2], point.z());
            });
        }
        if (frame == 12 || frame == 17) {
            FirstShipEntity body = mc.level.getEntitiesOfClass(FirstShipEntity.class,
                    new AABB(mc.player.blockPosition()).inflate(128D, 32D, 128D))
                    .stream().filter(s -> s.getUUID().equals(shipId)).findFirst().orElse(null);
            if (body == null) { fail(mc, "visual ship missing"); return; }
            double dx = body.getX() - mc.player.getX();
            double dz = body.getZ() - mc.player.getZ();
            mc.player.setYRot((float)Math.toDegrees(Math.atan2(-dx, dz)));
            mc.player.setXRot((float)-Math.toDegrees(Math.atan2(
                    body.deckY() + 2D - mc.player.getEyeY(), Math.hypot(dx, dz))));
            if (frame == 17) {
                System.out.println("OCEAN26_VISUAL_VIEW " + names[view]
                        + " fps=" + mc.getFps() + " ship=" + body.position());
                Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                        message -> System.out.println("OCEAN26_VISUAL_SCREENSHOT "
                                + names[view] + " " + message.getString()));
            }
        }
    }

    private static void fail(Minecraft mc, String reason) {
        phase = -1;
        System.out.println("OCEAN26_CLIENT_FAIL " + reason);
        finish(mc, false, reason);
    }

    private static void finish(Minecraft mc, boolean passed, String detail) {
        try {
            if(CAMERA_MATRIX){
                var kind=ShipSectionPlan.ShipClass.values()[MATRIX_INDEX.get()];
                Files.writeString(mc.gameDirectory.toPath().resolve("camera-"+kind+"-result.txt"),(passed?"PASS ":"FAIL ")+detail+" maxStep="+largestMotionStep+" zeroMotion="+zeroMotionFrames+" samples="+motionSamples+" turnFrames="+turnFrames+" turnError="+maximumTurnSeatError+" dismountFrames="+dismountCameraFrames+" dismountStep="+maximumDismountCameraStep);
                if(passed&&MATRIX_INDEX.incrementAndGet()<4){
                    mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);
                    for(var field:Ocean26ClientProbe.class.getDeclaredFields()){
                        if(!java.lang.reflect.Modifier.isStatic(field.getModifiers())||java.lang.reflect.Modifier.isFinal(field.getModifiers()))continue;
                        var type=field.getType();if(type==int.class)field.setInt(null,0);else if(type==long.class)field.setLong(null,0L);else if(type==float.class)field.setFloat(null,0F);else if(type==double.class)field.setDouble(null,0D);else if(type==boolean.class)field.setBoolean(null,false);else field.set(null,null);
                    }
                    Files.writeString(mc.gameDirectory.toPath().resolve("ocean26-probe-result.txt"),"RUNNING camera matrix completed="+MATRIX_INDEX.get()+"/4");return;
                }
            }
            Files.writeString(mc.gameDirectory.toPath().resolve("ocean26-probe-result.txt"),
                    (passed ? "PASS " : "FAIL ") + detail);
        } catch (IOException | IllegalAccessException error) {
            throw new IllegalStateException("Cannot record client probe result", error);
        }
        mc.options.keyUp.setDown(false);mc.options.keyDown.setDown(false);mc.options.keyLeft.setDown(false);mc.options.keyRight.setDown(false);mc.options.keyShift.setDown(false);mc.options.keyJump.setDown(false);mc.options.keySprint.setDown(false);
        phase=-2;exitSettleTicks=200;
    }
}
