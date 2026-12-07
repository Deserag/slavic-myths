package org.slavicmyths.ships;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Server state of a DETACHED, moving rigid ship. This class is intentionally
 * independent from FirstShipEntity so the existing native ship is never
 * silently converted into a half-implemented moving mode.
 *
 * The caller must persist save() with its owning entity before detaching the
 * source blocks. The saved cargo never lives inside the world's chunks while
 * sailing. Unloaded chunks are treated as solid, not teleported through.
 */
public final class ShipMovingContraption {
    public enum TravelMode { WATER, AIR }
    private final FirstShipBlockHull.MotionSnapshot snapshot;
    private final ShipBuildConfiguration modular;
    private final int firstTurn;
    private final ListTag cargo;
    private final Map<BlockPos, BlockState> palette;
    private double hullEfficiency;
    private double rigEfficiency;
    private double rudderEfficiency;
    private double extraMass;
    private final Set<BlockPos> openDoors = new HashSet<>();
    private int waterlineY;
    private TravelMode mode;
    private double airY, verticalSpeed, fuelReserve;
    private double flightSize = 1D, sailHelp;
    public double height() { return mode == TravelMode.AIR ? airY : waterlineY; }
    public boolean startFlight() {
        if (modular == null || !detached || parked) return false;
        if (mode == TravelMode.AIR) return true;
        if (palette.values().stream().noneMatch(s -> s.is(org.slavicmyths.infernalfurnace.InfernalFurnace.BLOCK.get()))) return false;
        if (mode != TravelMode.AIR) { configureFlight(); airY = waterlineY; mode = TravelMode.AIR; motion.enableFlightSpeed(); }
        return true;
    }
    public boolean needsCoal() { return fuelReserve <= 0D; }
    public void addFlightCoal() { fuelReserve += 1D; }
    public boolean flightPowered() { return fuelReserve > 0D; }
    public void advanceFlight(ServerLevel world, int lift, boolean cruising) {
        if (mode != TravelMode.AIR) return;
        boolean powered = flightPowered();
        double floor = powered ? world.getMinBuildHeight()
                : ShipMovingClearance.airContactHeight(world, spatialPose(), palette);
        var step = ShipAirMotion.advance(airY, verticalSpeed, lift, powered, floor,
            (from, to) -> from == to || ShipMovingClearance.clearAirSweep(world,
                new ShipRigidMotion.SpatialPose(pose().x(), from, pose().z(), pose().yaw(), 0, 0),
                new ShipRigidMotion.SpatialPose(pose().x(), to, pose().z(), pose().yaw(), 0, 0), palette));
        airY = step.y(); verticalSpeed = step.velocity();
        if (lift < 0 || verticalSpeed < 0D) tryWaterLanding(world);
        if (powered) fuelReserve = Math.max(0D, fuelReserve -
            ShipAirMotion.fuelPerTick(flightSize, sailHelp, cruising, lift > 0));
    }
    /**
     * Land at the actual current water level, not just at the height of the
     * departure point. The full existing water clearance must still pass.
     * Never teleport a ship down from altitude or materialize it on land.
     */
    public boolean tryWaterLanding(ServerLevel world) {
        if (mode != TravelMode.AIR || !detached || parked) return false;
        int target = (int)Math.round(airY);
        if (Math.abs(airY - target) > ShipAirMotion.MAX_RISE) return false;
        BlockPos below = BlockPos.containing(pose().x(), target - 1, pose().z());
        if (!world.hasChunkAt(below)
                || !world.getFluidState(below).is(net.minecraft.tags.FluidTags.WATER)
                || !ShipMovingClearance.clearPose(world, pose(), target, palette)) return false;
        waterlineY = target;
        mode = TravelMode.WATER;
        airY = target;
        verticalSpeed = 0D;
        motion.disableFlightSpeed();
        return true;
    }

    public boolean tryWaterLandingAtRest(ServerLevel world) {
        return Math.abs(verticalSpeed) <= .02D && tryWaterLanding(world);
    }

    public boolean canPackGrounded(ServerLevel world) {
        return mode == TravelMode.AIR && detached && !parked
                && Math.abs(verticalSpeed) <= .02D
                && Math.abs(motion.speed()) <= .006D
                && Math.abs(motion.angularVelocity()) <= .12D
                && ShipMovingClearance.groundedForPacking(world, spatialPose(), palette);
    }

    private final ShipRigidMotion motion;
    private boolean detached;
    private boolean parked;

    private ShipMovingContraption(FirstShipBlockHull.MotionSnapshot snapshot,
            int surfaceY, ShipRigidMotion motion, boolean detached) {
        this.snapshot = snapshot;
        this.modular = null;
        this.firstTurn = snapshot.turn();
        this.cargo = snapshot.cargo();
        this.waterlineY = surfaceY;
        this.mode = TravelMode.WATER;
        this.motion = motion;
        this.palette = FirstShipBlockHull.localMotionPalette(snapshot);
        this.hullEfficiency = 1D;
        this.rigEfficiency = 1D;
        this.rudderEfficiency = 1D;
        this.extraMass = 0D;
        this.detached = detached;
    }

    private ShipMovingContraption(ShipBuildConfiguration modular, ListTag cargo,
            int turns, int surfaceY, ShipRigidMotion motion, boolean detached) {
        this.snapshot = null;
        this.modular = modular;
        this.firstTurn = Math.floorMod(turns, 4);
        this.cargo = cargo.copy();
        this.waterlineY = surfaceY;
        this.mode = TravelMode.WATER;
        this.motion = motion;
        this.palette = new LinkedHashMap<>(
                ShipModularBlockHull.localMotionPalette(modular, cargo));
        updateDamageState();
        this.extraMass = calculateExtraMass(modular, cargo, palette);
        configureFlight();
        if (this.palette.isEmpty()) throw new IllegalArgumentException("Invalid modular palette");
        this.detached = detached;
    }

    private void configureFlight() {
        double fittings = 0D;
        for (int i=0; i<cargo.size(); i++) {
            var row=cargo.getCompound(i);
            if (row.getInt("Kind")==5) continue;
            var state=palette.get(new BlockPos(row.getInt("X"),row.getInt("Y"),row.getInt("Z")));
            if (state!=null) fittings+=addedBlockMass(state);
        }
        flightSize = Math.max(1D, Math.sqrt(modular.width()*modular.length()/77D))
                * (1D + .15D*(modular.decks()-1) + (modular.cabin()?.1D:0D)
                    + (modular.bridge()?.1D:0D)) + fittings/100D;
        sailHelp = Math.min(.35D, modular.sailTiers().stream().mapToInt(Integer::intValue).sum()*.035D)
                * rigEfficiency;
    }

    private void updateDamageState() {
        var layout = ShipHullVoxelLayout.generate(modular.structure());
        double maximum = 0D, missing = 0D;
        double rigMaximum = 0D, rigMissing = 0D;
        boolean helmMissing = false;
        for (var part : layout.values()) {
            maximum += damageWeight(part);
            if (part == ShipHullVoxelLayout.Part.MAST
                    || part == ShipHullVoxelLayout.Part.SAIL
                    || part == ShipHullVoxelLayout.Part.YARD) rigMaximum++;
        }
        for (int i = 0; i < cargo.size(); i++) {
            var row = cargo.getCompound(i);
            if (row.getInt("Kind") != 5) continue;
            var cell = new ShipHullVoxelLayout.Cell(row.getInt("X"),
                    row.getInt("Y"), row.getInt("Z"));
            var part = layout.get(cell);
            if (part != null) {
                missing += damageWeight(part);
                if (part == ShipHullVoxelLayout.Part.MAST
                        || part == ShipHullVoxelLayout.Part.SAIL
                        || part == ShipHullVoxelLayout.Part.YARD) rigMissing++;
                if (part == ShipHullVoxelLayout.Part.HELM) helmMissing = true;
            }
        }
        double integrity = maximum == 0D ? 0D
                : Math.max(0D, 1D - missing / maximum);
        hullEfficiency = integrity >= .90D ? 1D
                : integrity >= .70D ? .85D
                : integrity >= .50D ? .65D
                : integrity >= .30D ? .40D
                : integrity >= .15D ? .15D : 0D;
        rigEfficiency = rigMaximum == 0D ? 1D
                : Math.max(.25D, 1D - .75D * rigMissing / rigMaximum);
        rudderEfficiency = helmMissing ? .25D : 1D;
    }

    public static double damageWeight(ShipHullVoxelLayout.Part part) {
        return switch (part) {
            case KEEL -> 5D;
            case HULL, FRAME -> 4D;
            case DECK, BRIDGE -> 2D;
            case MAST, HELM -> 3D;
            case SAIL, YARD -> 1.5D;
            case RAIL, LADDER, STAIR, CABIN_WALL, WINDOW, DOOR,
                    BOWSPRIT, GUNPORT_SHUTTER -> .5D;
            case LANTERN, HANGING_LANTERN, TRIM -> .05D;
        };
    }

    private static double calculateExtraMass(ShipBuildConfiguration config,
            ListTag cargo, Map<BlockPos, BlockState> palette) {
        var fixture = ShipModularBlockHull.localPalette(config);
        double mass = 0D;
        for (int i = 0; i < cargo.size(); i++) {
            var row = cargo.getCompound(i);
            if (row.getInt("Kind") == 5) continue;
            BlockPos local = new BlockPos(row.getInt("X"), row.getInt("Y"), row.getInt("Z"));
            BlockState state = palette.get(local);
            if (state != null && state.hasBlockEntity())
                mass += storedItemsMass(row.getCompound("BlockEntity"));
            if (!fixture.containsKey(local)) {
                if (state != null) mass += addedBlockMass(state);
            }
        }
        return mass;
    }

    private static double storedItemsMass(CompoundTag blockEntity) {
        if (!blockEntity.contains("Items", Tag.TAG_LIST)) return 0D;
        ListTag items = blockEntity.getList("Items", Tag.TAG_COMPOUND);
        double mass = 0D;
        for (int i = 0; i < Math.min(items.size(), 54); i++) {
            CompoundTag stack = items.getCompound(i);
            int count = stack.contains("count", Tag.TAG_ANY_NUMERIC)
                    ? stack.getInt("count") : stack.getInt("Count");
            if (count > 0) mass += Math.min(count, 99) / 64D;
        }
        return mass;
    }

    /** Read-only cargo mass for validation and shipyard previews. */
    public static double addedCargoMass(ShipBuildConfiguration config, ListTag cargo) {
        if (config == null || cargo == null
                || !ShipModularBlockHull.validPackedCargo(config, cargo)) return 0D;
        return calculateExtraMass(config, cargo,
                ShipModularBlockHull.localMotionPalette(config, cargo));
    }

    public static double addedBlockMass(BlockState state) {
        if (state.is(Blocks.IRON_BLOCK) || state.is(Blocks.GOLD_BLOCK)
                || state.is(Blocks.COPPER_BLOCK)) return 4D;
        if (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.STONE_BRICKS) || state.is(Blocks.DEEPSLATE)) return 2.5D;
        return 1D;
    }

    /** Include the actual forward knyavdiged tip in the turning sweep radius. */
    private static double collisionRadius(ShipBuildConfiguration configuration) {
        return configuration.physicalRadius();
    }

    public static ShipMovingContraption prepare(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration configuration) {
        ListTag cargo = ShipModularBlockHull.pack(level, anchor, turns, configuration);
        if (cargo == null) return null;
        double radius = collisionRadius(configuration);
        ShipRigidMotion motion = new ShipRigidMotion(new ShipRigidMotion.Pose(
                anchor.getX() + .5D, anchor.getZ() + .5D, turns * 90D), radius,
                configuration.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                        && configuration.hullRevision() == 4
                        ? ShipRigidMotion.MAX_IV_FORWARD : ShipRigidMotion.MAX_FORWARD);
        return new ShipMovingContraption(configuration, cargo, turns,
                anchor.getY(), motion, false);
    }

    public ShipBuildConfiguration modularConfiguration() { return modular; }
    public ListTag cargo() { return cargo.copy(); }

    /** Validate but DO NOT remove the real ship. */
    public static ShipMovingContraption prepare(ServerLevel level, BlockPos anchor,
            int turns, int rig, int fabric, int geometry) {
        FirstShipBlockHull.MotionSnapshot source =
                FirstShipBlockHull.captureForMotion(level, anchor, turns, rig, fabric, geometry);
        if (source == null) return null;
        ShipRigidMotion motion = new ShipRigidMotion(new ShipRigidMotion.Pose(
                anchor.getX() + .5D, anchor.getZ() + .5D, turns * 90D));
        return new ShipMovingContraption(source, anchor.getY(), motion, false);
    }

    /** Stage 2 of assemble: the caller must already own a durable checkpoint. */
    public boolean detach(ServerLevel level, BlockPos original) {
        if (detached || parked) return false;
        if (Math.abs(motion.pose().x() - (original.getX() + .5D)) > 1E-4D
                || Math.abs(motion.pose().z() - (original.getZ() + .5D)) > 1E-4D) return false;
        if (modular != null) {
            ListTag actual = ShipModularBlockHull.pack(level, original, firstTurn, modular);
            if (actual == null || !actual.equals(cargo)
                    || !ShipModularBlockHull.remove(level, original, firstTurn, modular))
                return false;
        } else if (!FirstShipBlockHull.detachForMotion(level, original, snapshot)) return false;
        detached = true;
        return true;
    }

    public ShipRigidMotion.Frame tick(ServerLevel world, ShipRigidMotion.Control helm) {
        if (!detached || parked) throw new IllegalStateException("Cannot move an attached hull");
        if (mode == TravelMode.AIR) {
            ShipRigidMotion.Control airControl = flightPowered() ? helm : ShipRigidMotion.Control.IDLE;
            if (!flightPowered()) motion.restore(motion.pose(), 0D, 0D);
            return motion.advance(airControl, candidate -> ShipMovingClearance.clearAirSweep(world,
                spatialPose(), new ShipRigidMotion.SpatialPose(candidate.x(), airY, candidate.z(), candidate.yaw(), 0, 0), palette),
                hullEfficiency, rudderEfficiency);
        }
        ShipRigidMotion.Frame frame = motion.advance(helm,
                pose -> ShipMovingClearance.clearPose(world, pose, waterlineY, palette),
                hullEfficiency * rigEfficiency / (1D + extraMass / 1000D),
                rudderEfficiency);
        if (!frame.blocked() && !frame.before().equals(frame.after()))
            ShipMovingClearance.clearSoftObstacles(world, frame.after(), waterlineY, palette);
        return frame;
    }

    /**
     * Restores ordinary physical blocks only at a safe integer anchor and a
     * cardinal heading. Between angles the ship remains a moving contraption;
     * it is never silently rounded ninety degrees while underway.
     */
    public boolean park(ServerLevel world) {
        if (mode == TravelMode.AIR || !detached || parked || Math.abs(motion.speed()) > .006D
                || Math.abs(motion.angularVelocity()) > .12D) return false;
        ShipRigidMotion.Pose pose = motion.pose();
        int turn = Math.floorMod((int)Math.round(pose.yaw() / 90D), 4);
        if (Math.abs(ShipRigidMotion.wrapDegrees(pose.yaw() - turn * 90D)) > 1.25D)
            return false;
        BlockPos target = BlockPos.containing(pose.x(), waterlineY, pose.z());
        if (Math.abs(pose.x() - (target.getX() + .5D)) > .20D
                || Math.abs(pose.z() - (target.getZ() + .5D)) > .20D) return false;
        if (modular != null) {
            ListTag rotated = ShipModularBlockHull.rotateCargo(modular, cargo, firstTurn, turn);
            if (rotated == null || !ShipModularBlockHull.place(world, target, turn, modular, rotated))
                return false;
            cargo.clear();
            cargo.addAll(rotated);
        } else if (!FirstShipBlockHull.restoreFromMotion(world, target, turn, snapshot())) return false;
        parked = true;
        detached = false;
        return true;
    }

    public ShipRigidMotion.Pose pose() { return motion.pose(); }
    public TravelMode mode() { return mode; }
    public ShipRigidMotion.SpatialPose spatialPose() {
        ShipRigidMotion.Pose current = motion.pose();
        return new ShipRigidMotion.SpatialPose(current.x(), height(),
                current.z(), current.yaw(), 0D, 0D);
    }
    public ShipRigidMotion motion() { return motion; }
    public FirstShipBlockHull.MotionSnapshot snapshot() {
        if (snapshot == null) return null;
        return new FirstShipBlockHull.MotionSnapshot(cargo, snapshot.geometry(),
                snapshot.rig(), snapshot.fabric(), snapshot.turn());
    }
    /**
     * Add blocks to the moving rigid body itself, never to the water/air
     * underneath it. All changes are committed atomically after cargo and
     * swept-volume validation, and persist in the normal ship save payload.
     */
    public boolean placeMovingCargo(ServerLevel world, BlockPos local, BlockState state) {
        return placeMovingCargo(world, local, state, true);
    }

    public boolean placeMovingCargo(ServerLevel world, BlockPos local, BlockState state,
            boolean mergeChest) {
        if (mode == TravelMode.AIR || modular == null || world == null || !detached || parked
                || local == null || state == null) return false;
        ListTag next = ShipModularBlockHull.withAddedMovingCargo(
                world, modular, cargo, local, state, mergeChest);
        if (next == null) return false;
        Map<BlockPos, BlockState> nextPalette =
                ShipModularBlockHull.localMotionPalette(modular, next);
        if (nextPalette.isEmpty()) return false;
        if (mode == TravelMode.AIR ? !ShipMovingClearance.clearAirSweep(world, spatialPose(), spatialPose(), nextPalette)
                : !ShipMovingClearance.clearPose(world, motion.pose(), waterlineY, nextPalette)) return false;
        cargo.clear();
        cargo.addAll(next);
        updateDamageState();
        palette.clear();
        palette.putAll(nextPalette);
        extraMass = calculateExtraMass(modular, cargo, palette);
        for (BlockPos door : openDoors) {
            for (BlockPos half : new BlockPos[]{door, door.above()}) {
                BlockState piece = palette.get(half);
                if (piece != null && piece.getBlock() instanceof DoorBlock)
                    palette.put(half, piece.setValue(DoorBlock.OPEN, true));
            }
        }
        return true;
    }

    public boolean toggleTrapdoor(BlockPos local) {
        if (modular == null || !detached || parked || local == null) return false;
        BlockState state = palette.get(local);
        if (state == null || !(state.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock)
                || state.is(net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR)) return false;
        var property = net.minecraft.world.level.block.TrapDoorBlock.OPEN;
        BlockState changed = state.setValue(property, !state.getValue(property));
        for (int i = 0; i < cargo.size(); i++) {
            CompoundTag row = cargo.getCompound(i).copy();
            if (row.getInt("Kind") != 6 || row.getInt("X") != local.getX()
                    || row.getInt("Y") != local.getY() || row.getInt("Z") != local.getZ()) continue;
            CompoundTag properties = row.getCompound("State");
            properties.putString("open", Boolean.toString(changed.getValue(property)));
            row.put("State", properties);
            cargo.set(i, row);
            palette.put(local, changed);
            return true;
        }
        return false;
    }

    public boolean toggleDoor(BlockPos local) {
        if (modular == null || !detached || parked || local == null) return false;
        BlockState state = palette.get(local);
        if (state == null || !(state.getBlock() instanceof DoorBlock)) return false;
        BlockPos lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                ? local : local.below();
        BlockState bottom = palette.get(lower), top = palette.get(lower.above());
        if (bottom == null || top == null || !(bottom.getBlock() instanceof DoorBlock)
                || top.getBlock() != bottom.getBlock()) return false;
        boolean open = !openDoors.contains(lower);
        if (open) openDoors.add(lower); else openDoors.remove(lower);
        palette.put(lower, bottom.setValue(DoorBlock.OPEN, open));
        palette.put(lower.above(), top.setValue(DoorBlock.OPEN, open));
        return true;
    }

    public boolean removeMovingBlock(BlockPos local) {
        if (mode == TravelMode.AIR || modular == null || !detached || parked || local == null) return false;
        ListTag next = ShipModularBlockHull.withoutMovingBlock(modular, cargo, local);
        if (next == null) return false;
        Map<BlockPos, BlockState> nextPalette =
                ShipModularBlockHull.localMotionPalette(modular, next);
        if (nextPalette.isEmpty()) return false;
        cargo.clear();
        cargo.addAll(next);
        updateDamageState();
        palette.clear();
        palette.putAll(nextPalette);
        extraMass = calculateExtraMass(modular, cargo, palette);
        for (BlockPos door : openDoors) {
            for (BlockPos half : new BlockPos[]{door, door.above()}) {
                BlockState piece = palette.get(half);
                if (piece != null && piece.getBlock() instanceof DoorBlock)
                    palette.put(half, piece.setValue(DoorBlock.OPEN, true));
            }
        }
        return true;
    }

    public Set<BlockPos> openDoors() { return Set.copyOf(openDoors); }

    public int cargoCount() { return cargo.size(); }
    public CompoundTag cargoEntry(int index) {
        return index < 0 || index >= cargo.size() ? null : cargo.getCompound(index).copy();
    }
    public boolean updateCargoEntry(int index, CompoundTag blockEntity) {
        if (index < 0 || index >= cargo.size() || blockEntity == null) return false;
        CompoundTag entry = cargo.getCompound(index).copy();
        if (!entry.contains("BlockEntity", Tag.TAG_COMPOUND)) return false;
        entry.put("BlockEntity", blockEntity.copy());
        cargo.set(index, entry);
        if (modular != null) extraMass = calculateExtraMass(modular, cargo, palette);
        return true;
    }
    public Map<BlockPos, BlockState> palette() {
        return Collections.unmodifiableMap(palette);
    }
    public int waterlineY() { return waterlineY; }
    public boolean detached() { return detached; }
    public boolean parked() { return parked; }

    /**
     * Entity-save payload; all numerical motion state and every container NBT
     * field survive reload. A missing/malformed payload is rejected rather than
     * silently manufacturing an empty vessel.
     */
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", 1);
        tag.putString("TravelMode", mode().name());
        tag.putInt("Waterline", waterlineY);
        tag.putDouble("AirY", airY); tag.putDouble("VerticalSpeed", verticalSpeed);
        tag.putDouble("FlightFuel", fuelReserve);
        tag.putDouble("FlightSize", flightSize); tag.putDouble("SailHelp", sailHelp);
        tag.putInt("Geometry", snapshot == null ? 9 : snapshot.geometry());
        tag.putInt("Rig", snapshot == null ? 0 : snapshot.rig());
        tag.putInt("Fabric", snapshot == null ? 0 : snapshot.fabric());
        tag.putInt("OriginalTurn", firstTurn);
        if (modular != null) tag.put(ShipBuildConfiguration.NBT_KEY, modular.save());
        tag.put("Cargo", cargo.copy());
        tag.putDouble("X", motion.pose().x());
        tag.putDouble("Z", motion.pose().z());
        tag.putDouble("Yaw", motion.pose().yaw());
        tag.putDouble("Speed", motion.speed());
        tag.putDouble("TurnSpeed", motion.angularVelocity());
        tag.putBoolean("Detached", detached);
        tag.putBoolean("Parked", parked);
        int[] doors = new int[openDoors.size() * 3];
        int index = 0;
        for (BlockPos door : openDoors) {
            doors[index++] = door.getX();
            doors[index++] = door.getY();
            doors[index++] = door.getZ();
        }
        tag.putIntArray("OpenDoors", doors);
        return tag;
    }

    public static ShipMovingContraption load(CompoundTag tag) {
        if (tag == null || tag.getInt("Version") != 1
                || tag.contains("TravelMode", Tag.TAG_STRING)
                    && !TravelMode.WATER.name().equals(tag.getString("TravelMode"))
                    && !TravelMode.AIR.name().equals(tag.getString("TravelMode"))
                || !tag.contains("Cargo", Tag.TAG_LIST)
                || !tag.contains("X", Tag.TAG_DOUBLE)
                || !tag.contains("Z", Tag.TAG_DOUBLE)
                || !tag.contains("Yaw", Tag.TAG_DOUBLE)) return null;
        try {
            ShipRigidMotion.Pose pose = new ShipRigidMotion.Pose(
                    tag.getDouble("X"), tag.getDouble("Z"), tag.getDouble("Yaw"));
            boolean detached = tag.getBoolean("Detached") && !tag.getBoolean("Parked");
            if (tag.contains(ShipBuildConfiguration.NBT_KEY, Tag.TAG_COMPOUND)) {
                ShipBuildConfiguration config = ShipBuildConfiguration.load(
                        tag.getCompound(ShipBuildConfiguration.NBT_KEY));
                double radius = collisionRadius(config);
                ShipRigidMotion modularMotion = new ShipRigidMotion(pose, radius,
                        config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                && config.hullRevision() == 4
                                ? ShipRigidMotion.MAX_IV_FORWARD : ShipRigidMotion.MAX_FORWARD);
                modularMotion.restore(pose, tag.getDouble("Speed"), tag.getDouble("TurnSpeed"));
                ShipMovingContraption body = new ShipMovingContraption(config,
                        tag.getList("Cargo", Tag.TAG_COMPOUND), tag.getInt("OriginalTurn"),
                        tag.getInt("Waterline"), modularMotion, detached);
                if (TravelMode.AIR.name().equals(tag.getString("TravelMode"))) {
                    if (!tag.contains("AirY",Tag.TAG_DOUBLE) || !tag.contains("VerticalSpeed",Tag.TAG_DOUBLE)
                            || !tag.contains("FlightFuel",Tag.TAG_DOUBLE) || !tag.contains("FlightSize",Tag.TAG_DOUBLE)
                            || !tag.contains("SailHelp",Tag.TAG_DOUBLE)) return null;
                    body.mode = TravelMode.AIR;
                    body.motion.enableFlightSpeed();
                    body.motion.restore(pose, tag.getDouble("Speed"), tag.getDouble("TurnSpeed"));
                    body.airY = tag.getDouble("AirY");
                    body.verticalSpeed = tag.getDouble("VerticalSpeed");
                    body.fuelReserve = tag.getDouble("FlightFuel");
                    body.flightSize = tag.getDouble("FlightSize"); body.sailHelp = tag.getDouble("SailHelp");
                    if (!Double.isFinite(body.airY) || !Double.isFinite(body.verticalSpeed)
                        || !Double.isFinite(body.fuelReserve) || body.fuelReserve < 0D || body.fuelReserve > 1D
                        || !Double.isFinite(body.flightSize) || body.flightSize < 1D
                        || !Double.isFinite(body.sailHelp) || body.sailHelp < 0D || body.sailHelp > .35D) return null;
                }
                if (body.mode == TravelMode.WATER && tag.contains("FlightFuel", Tag.TAG_DOUBLE)) {
                    body.fuelReserve = tag.getDouble("FlightFuel");
                    if (!Double.isFinite(body.fuelReserve) || body.fuelReserve < 0D || body.fuelReserve > 1D) return null;
                }
                int[] doors = tag.getIntArray("OpenDoors");
                if (doors.length % 3 != 0 || doors.length > 192) return null;
                for (int i = 0; i < doors.length; i += 3)
                    if (!body.toggleDoor(new BlockPos(doors[i], doors[i + 1], doors[i + 2])))
                        return null;
                return body;
            }
            ShipRigidMotion motion = new ShipRigidMotion(pose);
            motion.restore(pose, tag.getDouble("Speed"), tag.getDouble("TurnSpeed"));
            FirstShipBlockHull.MotionSnapshot snapshot = new FirstShipBlockHull.MotionSnapshot(
                    tag.getList("Cargo", Tag.TAG_COMPOUND), tag.getInt("Geometry"),
                    tag.getInt("Rig"), tag.getInt("Fabric"), tag.getInt("OriginalTurn"));
            return new ShipMovingContraption(snapshot, tag.getInt("Waterline"), motion, detached);
        } catch (RuntimeException invalid) {
            return null;
        }
    }
}
