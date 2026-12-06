package org.slavicmyths.ships;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;

/**
 * Server-only, versioned full-block construction of modular wooden vessels.
 * No existing V2-V8 ship is touched. Every mutation is preflighted and uses
 * a snapshot; malformed source or obstructed destination is left unchanged.
 */
public final class ShipModularBlockHull {
    private static final int UPDATE = 2 | 16;
    private static final int MAX_BLOCKS = 50000;
    private static final int MISSING_HULL = 5;
    private static final int GENERAL_CARGO = 6;
    private record Cargo(int x, int y, int z, int kind, BlockState state, CompoundTag data) {}
    private record Snapshot(Map<BlockPos, BlockState> hull, List<Cargo> cargo) {}

    private static BlockState state(ShipHullVoxelLayout.Part part,
            int turns, int y, int x, ShipBuildConfiguration config) {
        return ShipWoodTypes.apply(switch (part) {
            case KEEL -> Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(
                    RotatedPillarBlock.AXIS, turns % 2 == 0 ? Direction.Axis.Z : Direction.Axis.X);
            case HULL, DECK -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            case FRAME, MAST -> Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
            case RAIL -> Blocks.SPRUCE_FENCE.defaultBlockState();
            case LADDER -> Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,
                    switch (Math.floorMod(turns, 4)) {
                        case 0 -> Direction.EAST;
                        case 1 -> Direction.SOUTH;
                        case 2 -> Direction.WEST;
                        default -> Direction.NORTH;
                    });
            case STAIR -> Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(
                    // The upper half points toward the stern (-Z). All
                    // modular flights now climb the same local direction.
                    StairBlock.FACING, switch (Math.floorMod(turns, 4)) {
                        case 0 -> Direction.NORTH;
                        case 1 -> Direction.EAST;
                        case 2 -> Direction.SOUTH;
                        default -> Direction.WEST;
                    });
            case YARD -> Blocks.DARK_OAK_LOG.defaultBlockState().setValue(
                    RotatedPillarBlock.AXIS,
                    turns % 2 == 0 ? Direction.Axis.X : Direction.Axis.Z);
            case SAIL -> Blocks.WHITE_WOOL.defaultBlockState();
            case CABIN_WALL -> Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
            // Full glass blocks render consistently regardless of whether surrounding
            // walls were placed before or after the windows.
            case WINDOW -> Blocks.GLASS.defaultBlockState();
            case DOOR -> Blocks.OAK_DOOR.defaultBlockState()
                    .setValue(DoorBlock.HALF,
                            y == 6 || y == 12 && config.hullRevision() != 4
                                    || y == 13 && config.hullRevision() == 4
                                    || y == 17 && config.shipClass() == ShipSectionPlan.ShipClass.LARGE
                                            && config.hullRevision() == 3
                                    ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER)
                    .setValue(DoorBlock.FACING, switch (Math.floorMod(turns, 4)) {
                        case 0 -> Direction.SOUTH;
                        case 1 -> Direction.WEST;
                        case 2 -> Direction.NORTH;
                        default -> Direction.EAST;
                    });
            case BRIDGE -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case HELM -> Blocks.DARK_OAK_FENCE.defaultBlockState();
            case LANTERN -> Blocks.LANTERN.defaultBlockState();
            case HANGING_LANTERN -> Blocks.LANTERN.defaultBlockState()
                    .setValue(LanternBlock.HANGING, true);
            case TRIM -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            case GUNPORT_SHUTTER -> Blocks.AIR.defaultBlockState();
            case BOWSPRIT -> Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(
                    RotatedPillarBlock.AXIS, turns % 2 == 0 ? Direction.Axis.Z : Direction.Axis.X);
        },part==ShipHullVoxelLayout.Part.RAIL?"original":config.wood());
    }

    public static Map<BlockPos, BlockState> localPalette(ShipBuildConfiguration config) {
        if (config == null || config.withdrawn()) return Map.of();
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (var entry : ShipHullVoxelLayout.generate(config.structure()).entrySet()) {
            if (entry.getValue() == ShipHullVoxelLayout.Part.SAIL
                    || entry.getValue() == ShipHullVoxelLayout.Part.GUNPORT_SHUTTER) continue;
            var c = entry.getKey();
            blocks.put(new BlockPos(c.x(), c.y(), c.z()),
                    state(entry.getValue(), 0, c.y(), c.x(), config));
        }
        connectFenceRails(blocks);
        blocks.replaceAll((p,s)->s.is(Blocks.SPRUCE_FENCE)?ShipWoodTypes.apply(s,config.wood()):s);
        return java.util.Collections.unmodifiableMap(blocks);
    }

    /** Complete local collision/renderer palette, including attached containers. */
    public static Map<BlockPos, BlockState> localMotionPalette(
            ShipBuildConfiguration config, ListTag cargo) {
        if (config == null || config.withdrawn()) return Map.of();
        List<Cargo> unpacked = decode(config, cargo);
        if (unpacked == null) return Map.of();
        Map<BlockPos, BlockState> result = new LinkedHashMap<>(localPalette(config));
        for (Cargo entry : unpacked) {
            BlockPos local = new BlockPos(entry.x(), entry.y(), entry.z());
            if (entry.kind() == MISSING_HULL) result.remove(local);
            else result.put(local, entry.state());
        }
        return java.util.Collections.unmodifiableMap(result);
    }

    /**
     * Public cosmetic moving-cargo data only. Compatibility: older saves and
     * tracked ships may still send four- or five-field rows without properties.
     * The sixth field carries public state properties, never inventory NBT.
     */
    public static ListTag decodeVisibleCargo(String view) {
        ListTag cargo = new ListTag();
        if (view == null || view.isBlank()) return cargo;
        for (String token : view.split(";")) {
            String[] fields = token.split(",", -1);
            if (fields.length < 4 || fields.length > 6) continue;
            try {
                CompoundTag row = new CompoundTag();
                row.putInt("X", Integer.parseInt(fields[0]));
                row.putInt("Y", Integer.parseInt(fields[1]));
                row.putInt("Z", Integer.parseInt(fields[2]));
                row.putInt("Kind", Integer.parseInt(fields[3]));
                if (fields.length >= 5 && !fields[4].isEmpty())
                    row.putString("BlockId", fields[4]);
                if (fields.length == 6) {
                    CompoundTag props = new CompoundTag();
                    for (String pair : fields[5].split("\\|")) {
                        int equals = pair.indexOf('=');
                        if (equals <= 0 || equals == pair.length() - 1) continue;
                        props.putString(pair.substring(0, equals), pair.substring(equals + 1));
                    }
                    row.put("State", props);
                }
                // Legacy moving hulls require a present compound to display
                // their four native cargo kinds. No actual inventory is sent.
                row.put("BlockEntity", new CompoundTag());
                cargo.add(row);
            } catch (NumberFormatException invalid) {
                // Ignore client metadata tokens with invalid coordinates.
            }
        }
        return cargo;
    }

    /** Client collision uses public block types, never private inventory NBT. */
    public static Map<BlockPos, BlockState> localVisualPalette(
            ShipBuildConfiguration config, ListTag visibleCargo) {
        if (config == null || config.withdrawn()) return Map.of();
        Map<BlockPos, BlockState> result = new LinkedHashMap<>(localPalette(config));
        for (int i = 0; i < visibleCargo.size(); i++) {
            CompoundTag row = visibleCargo.getCompound(i);
            int x = row.getInt("X"), y = row.getInt("Y"), z = row.getInt("Z");
            if (Math.abs(x) > config.width() / 2 || Math.abs(z) > config.length() / 2
                    || y < 1 || y > 48) continue;
            BlockPos local = new BlockPos(x, y, z);
            int type = row.getInt("Kind");
            if (type == 7) {
                BlockState door = result.get(local);
                if (door != null && door.getBlock() instanceof DoorBlock)
                    result.put(local, door.setValue(DoorBlock.OPEN, true));
                continue;
            }
            if (type == MISSING_HULL) {
                result.remove(local);
                continue;
            }
            BlockState state;
            if (type >= 1 && type <= 4) state = kindState(type);
            else if (type == GENERAL_CARGO) {
                ResourceLocation id = ResourceLocation.tryParse(row.getString("BlockId"));
                if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) continue;
                state = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
            } else continue;
            if (row.contains("State", Tag.TAG_COMPOUND)) {
                CompoundTag props = row.getCompound("State");
                for (Property<?> property : state.getProperties())
                    if (props.contains(property.getName(), Tag.TAG_STRING)) {
                        try {
                            state = withProperty(state, property,
                                    props.getString(property.getName()));
                        } catch (RuntimeException invalid) {
                            // Leave the unaffected vanilla state intact.
                        }
                    }
            }
            result.putIfAbsent(local, state);
        }
        return java.util.Collections.unmodifiableMap(result);
    }

    private static Map<BlockPos, BlockState> worldPalette(ShipBuildConfiguration config,
            BlockPos anchor, int turns) {
        return worldPaletteFromLayout(config, anchor, turns,
                ShipHullVoxelLayout.generate(config.structure()));
    }

    private static Map<BlockPos, BlockState> worldPaletteFromLayout(
            ShipBuildConfiguration config, BlockPos anchor, int turns,
            Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> layout) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        for (var entry : layout.entrySet()) {
            if (entry.getValue() == ShipHullVoxelLayout.Part.SAIL
                    || entry.getValue() == ShipHullVoxelLayout.Part.GUNPORT_SHUTTER) continue;
            var c = entry.getKey();
            blocks.put(FirstShipBlockHull.world(anchor, turns, c.x(), c.y(), c.z()),
                    state(entry.getValue(), turns, c.y(), c.x(), config));
        }
        if (blocks.size() > MAX_BLOCKS) throw new IllegalArgumentException("Oversized ship hull");
        connectFenceRails(blocks);
        blocks.replaceAll((p,s)->s.is(Blocks.SPRUCE_FENCE)?ShipWoodTypes.apply(s,config.wood()):s);
        return blocks;
    }

    /**
     * Ships placed before full-glass windows used GLASS_PANE. Accept those
     * legacy panes only where the current blueprint expects a glass window;
     * the next pack/restore or rebuild installs full glass blocks instead.
     */
    private static boolean matchesHullBlock(BlockState existing, BlockState expected) {
        if (expected.getBlock() instanceof DoorBlock)
            return existing.getBlock() == expected.getBlock()
                    && existing.getValue(DoorBlock.HALF) == expected.getValue(DoorBlock.HALF)
                    && existing.getValue(DoorBlock.FACING) == expected.getValue(DoorBlock.FACING);
        return existing.getBlock() == expected.getBlock()
                || expected.is(Blocks.GLASS) && existing.is(Blocks.GLASS_PANE);
    }

    private static boolean matchesPhysicalHull(ServerLevel level,
            Map<BlockPos, BlockState> expected) {
        for (var entry : expected.entrySet())
            if (!level.hasChunkAt(entry.getKey())
                    || !matchesHullBlock(level.getBlockState(entry.getKey()),
                            entry.getValue())) return false;
        return true;
    }

    private static void connectFenceRails(Map<BlockPos, BlockState> blocks) {
        for (var entry : blocks.entrySet()) {
            if (!(entry.getValue().getBlock() instanceof FenceBlock) || entry.getValue().is(Blocks.DARK_OAK_FENCE)) continue;
            BlockPos p = entry.getKey();
            BlockState state = entry.getValue()
                    .setValue(net.minecraft.world.level.block.FenceBlock.NORTH,
                            blocks.containsKey(p.north()) && blocks.get(p.north()).getBlock()==entry.getValue().getBlock())
                    .setValue(net.minecraft.world.level.block.FenceBlock.SOUTH,
                            blocks.containsKey(p.south()) && blocks.get(p.south()).getBlock()==entry.getValue().getBlock())
                    .setValue(net.minecraft.world.level.block.FenceBlock.EAST,
                            blocks.containsKey(p.east()) && blocks.get(p.east()).getBlock()==entry.getValue().getBlock())
                    .setValue(net.minecraft.world.level.block.FenceBlock.WEST,
                            blocks.containsKey(p.west()) && blocks.get(p.west()).getBlock()==entry.getValue().getBlock());
            entry.setValue(state);
        }
    }

    private static boolean allowedSimple(BlockState state) {
        Block block = state.getBlock();
        if (ShipCargoPlacementGuard.forbidden(state)) return false;
        return block instanceof BedBlock || block instanceof CraftingTableBlock
                || block instanceof SlabBlock || block instanceof StairBlock
                || block instanceof FenceBlock || block instanceof TrapDoorBlock
                || block instanceof LanternBlock || block.getClass() == Block.class;
    }

    private static int kind(BlockState state, BlockEntity blockEntity) {
        if (ShipCargoPlacementGuard.forbidden(state)) return 0;
        if (state.is(Blocks.CHEST)) return 1;
        if (state.is(Blocks.BARREL)) return 2;
        if (state.is(Blocks.CRAFTING_TABLE)) return 3;
        if (state.is(Blocks.FURNACE)) return 4;
        if (blockEntity instanceof Container) return GENERAL_CARGO;
        if (allowedSimple(state)) return GENERAL_CARGO;
        return 0;
    }

    private static BlockState kindState(int type) {
        return switch (type) {
            case 1 -> Blocks.CHEST.defaultBlockState();
            case 2 -> Blocks.BARREL.defaultBlockState();
            case 3 -> Blocks.CRAFTING_TABLE.defaultBlockState();
            case 4 -> Blocks.FURNACE.defaultBlockState();
            case MISSING_HULL -> Blocks.AIR.defaultBlockState();
            default -> throw new IllegalArgumentException("Invalid attached block kind");
        };
    }

    private static boolean cargoCell(Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> plan,
            int x, int y, int z, boolean iv) {
        // A freestanding container may occupy any clear part of a deck, not a
        // mast, rail, hatch or cabin wall.
        var cell = new ShipHullVoxelLayout.Cell(x, y, z);
        if (plan.containsKey(cell)) return false;
        var below = plan.get(new ShipHullVoxelLayout.Cell(x, y - 1, z));
        boolean supported = below == ShipHullVoxelLayout.Part.DECK
                || below == ShipHullVoxelLayout.Part.BRIDGE
                || below == ShipHullVoxelLayout.Part.HULL;
        if (!supported) {
            // Engine rooms need a furnace, downward hopper and fuel chest
            // stacked above the same load-bearing floor on every hull.
            // Occupied hull cells and stair/door approaches remain excluded.
            // Vanilla placement still checks the actual support block below.
            for (int depth = 2; depth <= 5 && !supported; depth++) {
                var floor = plan.get(new ShipHullVoxelLayout.Cell(x, y - depth, z));
                supported = floor == ShipHullVoxelLayout.Part.DECK
                        || floor == ShipHullVoxelLayout.Part.BRIDGE
                        || floor == ShipHullVoxelLayout.Part.HULL;
            }
        }
        if (!supported) return false;
        if (iv) {
            // Allow ordinary building/decorating on every supported IV deck.
            // Only occupied stair lanes and the actual door/helm approaches
            // remain protected; a fixture on a different floor is irrelevant.
            for (int dy = y - 3; dy <= y + 2; dy++)
                if (plan.get(new ShipHullVoxelLayout.Cell(x, dy, z))
                        == ShipHullVoxelLayout.Part.STAIR) return false;
            // Block the exact lower approaches and upper landings of each
            // flight, without declaring nearby decorative deck cells illegal.
            if (plan.get(new ShipHullVoxelLayout.Cell(x, y, z - 1))
                            == ShipHullVoxelLayout.Part.STAIR
                    || plan.get(new ShipHullVoxelLayout.Cell(x, y - 1, z + 1))
                            == ShipHullVoxelLayout.Part.STAIR) return false;
            for (int dz = -1; dz <= 1; dz++)
                for (int dy = y; dy <= y + 1; dy++) {
                    var fixture = plan.get(new ShipHullVoxelLayout.Cell(x, dy, z + dz));
                    if (fixture == ShipHullVoxelLayout.Part.DOOR
                            || fixture == ShipHullVoxelLayout.Part.HELM) return false;
                }
            return true;
        }
        // Keep the whole approach, stair, and one-cell landing available,
        // including the player's headroom. No cargo may seal the new path.
        for (int dz = -1; dz <= 1; dz++)
            for (int dy = y - 3; dy <= y + 2; dy++)
                if (plan.get(new ShipHullVoxelLayout.Cell(x, dy, z + dz))
                        == ShipHullVoxelLayout.Part.STAIR) return false;
        // A cargo block must not obstruct an active door, ladder or helm
        // on its own floor. Fixtures BELOW the supporting deck cannot be
        // blocked by a crate ABOVE that deck; rejecting them also broke
        // previously valid medium-ship cargo during rebuild.
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                for (int dy = y; dy <= y + 2; dy++) {
                    var fixture = plan.get(new ShipHullVoxelLayout.Cell(
                            x + dx, dy, z + dz));
                    if (fixture == ShipHullVoxelLayout.Part.DOOR
                            || fixture == ShipHullVoxelLayout.Part.HELM
                            || fixture == ShipHullVoxelLayout.Part.LADDER)
                        return false;
                }
        return true;
    }

    /** Preview of the same supported, clear stair-safe cargo cell rule. */
    public static boolean movingCargoCell(ShipBuildConfiguration config, BlockPos local) {
        return config != null && !config.withdrawn() && local != null
                && cargoCell(ShipHullVoxelLayout.generate(config.structure()),
                        local.getX(), local.getY(), local.getZ(),
                        config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                && config.hullRevision() == 4);
    }

    private static Map<BlockPos, BlockState> previousLightingWorldPalette(
            ShipBuildConfiguration config, BlockPos anchor, int turns) {
        Map<BlockPos, BlockState> result =
                new LinkedHashMap<>(worldPalette(config, anchor, turns));
        for (var e : ShipHullVoxelLayout.generate(config.structure()).entrySet()) {
            if (e.getValue() != ShipHullVoxelLayout.Part.HANGING_LANTERN) continue;
            var c = e.getKey();
            result.remove(FirstShipBlockHull.world(anchor, turns, c.x(), c.y(), c.z()));
        }
        for (var e : ShipHullVoxelLayout.previousLightingLayout(config.structure()).entrySet()) {
            if (e.getValue() != ShipHullVoxelLayout.Part.HANGING_LANTERN) continue;
            var c = e.getKey();
            result.put(FirstShipBlockHull.world(anchor, turns, c.x(), c.y(), c.z()),
                    state(e.getValue(), turns, c.y(), c.x(), config));
        }
        return result;
    }

    private static Map<BlockPos, BlockState> previousDeckRefitIVWorldPalette(
            ShipBuildConfiguration config, BlockPos anchor, int turns) {
        return worldPaletteFromLayout(config, anchor, turns,
                ShipHullVoxelLayout.previousDeckRefitFrigateIVLayout(config.structure()));
    }

    private static Map<BlockPos, BlockState> previousRecentIVWorldPalette(
            ShipBuildConfiguration config, BlockPos anchor, int turns) {
        return worldPaletteFromLayout(config, anchor, turns,
                ShipHullVoxelLayout.previousRecentFrigateIVLayout(config.structure()));
    }

    private static Map<BlockPos, BlockState> previousIVWorldPalette(
            ShipBuildConfiguration config, BlockPos anchor, int turns,
            boolean previousLighting) {
        return worldPaletteFromLayout(config, anchor, turns,
                ShipHullVoxelLayout.previousFrigateIVLayout(config.structure(), previousLighting));
    }

    private static ShipHullVoxelLayout.Cell missingHullCell(ServerLevel level,
            BlockPos anchor, int turns, Map<BlockPos, BlockState> expected) {
        ShipHullVoxelLayout.Cell missing = null;
        for (var e : expected.entrySet()) {
            BlockPos pos = e.getKey();
            if (!level.hasChunkAt(pos)) return null;
            if (matchesHullBlock(level.getBlockState(pos), e.getValue())) continue;
            if (missing != null || !(level.getBlockState(pos).isAir()
                    || level.getBlockState(pos).is(Blocks.WATER))) return null;
            int wx = pos.getX() - anchor.getX(), wz = pos.getZ() - anchor.getZ();
            int x = switch (Math.floorMod(turns, 4)) {
                case 0 -> wx;
                case 1 -> wz;
                case 2 -> -wx;
                default -> -wz;
            };
            int z = switch (Math.floorMod(turns, 4)) {
                case 0 -> wz;
                case 1 -> -wx;
                case 2 -> -wz;
                default -> wx;
            };
            missing = new ShipHullVoxelLayout.Cell(x, pos.getY() - anchor.getY(), z);
        }
        return missing;
    }

    /** Recovery-only scan: no per-motion-tick damage scans. */
    private static List<ShipHullVoxelLayout.Cell> recoveryDamage(ServerLevel level,
            BlockPos anchor, int turns, Map<BlockPos, BlockState> expected) {
        List<ShipHullVoxelLayout.Cell> missing = new ArrayList<>();
        for (var entry : expected.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.hasChunkAt(pos)) return null;
            BlockState actual = level.getBlockState(pos);
            if (matchesHullBlock(actual, entry.getValue())) continue;
            if ((!actual.isAir() && !actual.is(Blocks.WATER))
                    || entry.getValue().getBlock() instanceof DoorBlock) return null;
            BlockState above = expected.get(pos.above());
            if (above != null && above.getBlock() instanceof DoorBlock) return null;
            int wx = pos.getX() - anchor.getX(), wz = pos.getZ() - anchor.getZ();
            int x = switch (Math.floorMod(turns, 4)) {
                case 0 -> wx; case 1 -> wz; case 2 -> -wx; default -> -wz;
            };
            int z = switch (Math.floorMod(turns, 4)) {
                case 0 -> wz; case 1 -> -wx; case 2 -> -wz; default -> wx;
            };
            missing.add(new ShipHullVoxelLayout.Cell(x, pos.getY() - anchor.getY(), z));
        }
        return missing.size() < expected.size() ? missing : null;
    }

    private static Snapshot inspect(ServerLevel level, BlockPos anchor, int turns,
            ShipBuildConfiguration config) {
        return inspect(level, anchor, turns, config, false);
    }

    private static Snapshot inspect(ServerLevel level, BlockPos anchor, int turns,
            ShipBuildConfiguration config, boolean keyRecovery) {
        if (config == null || config.withdrawn()) return null;
        Map<BlockPos, BlockState> source = worldPalette(config, anchor, turns);
        ShipHullVoxelLayout.Cell missingCell = null;
        Set<ShipHullVoxelLayout.Cell> recoveredDamage = new HashSet<>();
        if (!matchesPhysicalHull(level, source)) {
            boolean frigateIV = config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                    && config.hullRevision() == 4;
            boolean modular = frigateIV
                    || config.shipClass() == ShipSectionPlan.ShipClass.LARGE
                            && config.hullRevision() == 3;
            if (!modular && !keyRecovery) return null;
            // Prefer the CURRENT topology before legacy subsets. A pre-rail
            // IV palette can match most of a new physical ship while omitting
            // all of its new stair/railing cells; selecting it first incorrectly
            // classifies those extra fixtures as illegal cargo after one damage.
            List<Map<BlockPos, BlockState>> candidates = new ArrayList<>();
            candidates.add(source);
            if (modular) candidates.add(previousLightingWorldPalette(config, anchor, turns));
            if (frigateIV) {
                candidates.add(previousDeckRefitIVWorldPalette(config, anchor, turns));
                candidates.add(previousRecentIVWorldPalette(config, anchor, turns));
                candidates.add(previousIVWorldPalette(config, anchor, turns, false));
                candidates.add(previousIVWorldPalette(config, anchor, turns, true));
            }
            boolean found = false;
            // Do not mistake a damaged current hull for a smaller historic
            // palette and restore its missing fixtures for free.
            if (keyRecovery) {
                List<ShipHullVoxelLayout.Cell> damaged =
                        recoveryDamage(level, anchor, turns, source);
                if (damaged != null) {
                    recoveredDamage.addAll(damaged);
                    source = new LinkedHashMap<>(source);
                    for (var cell : recoveredDamage)
                        source.remove(FirstShipBlockHull.world(anchor, turns,
                                cell.x(), cell.y(), cell.z()));
                    found = true;
                }
            }
            if (!found) for (var candidate : candidates) {
                if (!matchesPhysicalHull(level, candidate)) continue;
                source = candidate;
                found = true;
                break;
            }
            if (!found && modular && !keyRecovery) {
                List<ShipHullVoxelLayout.Cell> damaged =
                        recoveryDamage(level, anchor, turns, source);
                if (damaged != null) {
                    recoveredDamage.addAll(damaged);
                    source = new LinkedHashMap<>(source);
                    for (var cell : recoveredDamage)
                        source.remove(FirstShipBlockHull.world(anchor, turns,
                                cell.x(), cell.y(), cell.z()));
                    found = true;
                }
            }
            if (!found) {
                // Also support exactly one damaged hull block in either
                // historical layout, without treating missing new rails as damage.
                for (var candidate : candidates) {
                    ShipHullVoxelLayout.Cell missing =
                            missingHullCell(level, anchor, turns, candidate);
                    if (missing == null) continue;
                    BlockPos missingPos = FirstShipBlockHull.world(anchor, turns,
                            missing.x(), missing.y(), missing.z());
                    // A lone door half is never a valid damaged ship state.
                    // Vanilla door physics requires BOTH halves to exist.
                    if (candidate.get(missingPos).getBlock() instanceof DoorBlock) return null;
                    missingCell = missing;
                    source = new LinkedHashMap<>(candidate);
                    source.remove(FirstShipBlockHull.world(anchor, turns,
                            missing.x(), missing.y(), missing.z()));
                    found = true;
                    break;
                }
            }
            if (!found) return null;
        }
        List<Cargo> cargo = new ArrayList<>();
        if (missingCell != null) recoveredDamage.add(missingCell);
        for (var cell : recoveredDamage)
            cargo.add(new Cargo(cell.x(), cell.y(), cell.z(),
                    MISSING_HULL, Blocks.AIR.defaultBlockState(), new CompoundTag()));
        ShipSuperstructurePlan structure = config.structure();
        Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> cargoPlan =
                ShipHullVoxelLayout.generate(structure);
        int halfWidth = config.width() / 2, halfLength = config.length() / 2;
        int maxY = config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                && config.hullRevision() == 4 ? 48
                : Math.max(24, 4 + config.decks() * 4);
        for (int z = -halfLength; z <= halfLength; z++)
            for (int x = -halfWidth; x <= halfWidth; x++)
                for (int y = 1; y <= maxY; y++) {
                    if (Math.abs(x) > ShipHullVoxelLayout.halfBeam(structure, z))
                        continue;
                    BlockPos world = FirstShipBlockHull.world(anchor, turns, x, y, z);
                    if (!level.hasChunkAt(world)) return null;
                    if (!recoveredDamage.isEmpty()
                            && recoveredDamage.contains(new ShipHullVoxelLayout.Cell(x, y, z))) continue;
                    if (source.containsKey(world)) continue;
                    BlockState state = level.getBlockState(world);
                    if (state.isAir() || keyRecovery && state.is(Blocks.WATER)) continue;
                    BlockEntity blockEntity = level.getBlockEntity(world);
                    int type = kind(state, blockEntity);
                    if (type == 0 || !cargoCell(cargoPlan, x, y, z,
                            config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                    && config.hullRevision() == 4)) return null;
                    if (state.hasBlockEntity() && blockEntity == null) return null;
                    CompoundTag data = blockEntity == null ? new CompoundTag()
                            : blockEntity.saveWithFullMetadata(level.registryAccess());
                    cargo.add(new Cargo(x, y, z, type, state, data));
                }
        return new Snapshot(source, cargo);
    }

    private static List<Cargo> decode(ShipBuildConfiguration config, ListTag entries) {
        if (entries == null) return null;
        List<Cargo> result = new ArrayList<>();
        Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> cargoPlan =
                ShipHullVoxelLayout.generate(config.structure());
        int maxCargo = config.width() * config.length() * config.decks();
        if (entries.size() > maxCargo + cargoPlan.size()) return null;
        Set<String> occupied = new HashSet<>();
        int cargoCount = 0;
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            int x = entry.getInt("X"), y = entry.getInt("Y"), z = entry.getInt("Z");
            int kind = entry.getInt("Kind");
            boolean damage = kind == MISSING_HULL;
            var part = cargoPlan.get(new ShipHullVoxelLayout.Cell(x, y, z));
            if (kind < 1 || kind > GENERAL_CARGO
                    || (damage && (part == null || part == ShipHullVoxelLayout.Part.DOOR
                            || part == ShipHullVoxelLayout.Part.SAIL
                            || part == ShipHullVoxelLayout.Part.GUNPORT_SHUTTER
                            || cargoPlan.get(new ShipHullVoxelLayout.Cell(x, y + 1, z))
                                    == ShipHullVoxelLayout.Part.DOOR))
                    || (!damage && ++cargoCount > maxCargo)
                    || (!damage && !cargoCell(cargoPlan, x, y, z,
                            config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                    && config.hullRevision() == 4))
                    || !occupied.add(x + ":" + y + ":" + z)
                    || !entry.contains("State", Tag.TAG_COMPOUND)
                    || (kind != 3 && !damage && !(entry.contains("BlockEntity", Tag.TAG_COMPOUND)
                            || entry.contains("Data", Tag.TAG_COMPOUND))))
                return null;
            BlockState state;
            if (kind == GENERAL_CARGO) {
                if (!entry.contains("BlockId", Tag.TAG_STRING)) return null;
                ResourceLocation id = ResourceLocation.tryParse(entry.getString("BlockId"));
                if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) return null;
                state = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
            } else state = kindState(kind);
            if (entry.contains("State", Tag.TAG_COMPOUND)) {
                CompoundTag properties = entry.getCompound("State");
                for (Property<?> property : state.getProperties()) {
                    if (!properties.contains(property.getName(), Tag.TAG_STRING)) return null;
                    try {
                        state = withProperty(state, property, properties.getString(property.getName()));
                    } catch (RuntimeException invalid) { return null; }
                }
            }
            // Saved NBT may be edited independently of live placement events.
            // Reject farm blocks and crops even when they carry a BlockEntity.
            if (!damage && ShipCargoPlacementGuard.forbidden(state)) return null;
            if (kind == GENERAL_CARGO && !state.hasBlockEntity()
                    && !allowedSimple(state)) return null;
            result.add(new Cargo(x, y, z, kind, state,
                    entry.getCompound(entry.contains("BlockEntity", Tag.TAG_COMPOUND) ? "BlockEntity" : "Data").copy()));
        }
        return result;
    }

    private static <T extends Comparable<T>> String stateProperty(
            BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    private static <T extends Comparable<T>> BlockState withProperty(
            BlockState state, Property<T> property, String encoded) {
        T value = property.getValue(encoded).orElseThrow(
                () -> new IllegalArgumentException("Invalid cargo block state"));
        return state.setValue(property, value);
    }

    private static ListTag encode(List<Cargo> cargo) {
        ListTag result = new ListTag();
        for (Cargo entry : cargo) {
            CompoundTag row = new CompoundTag();
            row.putInt("X", entry.x());
            row.putInt("Y", entry.y());
            row.putInt("Z", entry.z());
            row.putInt("Kind", entry.kind());
            if (entry.kind() == GENERAL_CARGO)
                row.putString("BlockId", BuiltInRegistries.BLOCK.getKey(
                        entry.state().getBlock()).toString());
            CompoundTag properties = new CompoundTag();
            for (Property<?> property : entry.state().getProperties())
                properties.putString(property.getName(), stateProperty(entry.state(), property));
            row.put("State", properties);
            row.put("BlockEntity", entry.data().copy());
            result.add(row);
        }
        return result;
    }

    /**
     * Append real block cargo to a detached modular hull without touching
     * world chunks. This is the same validated NBT format as ordinary
     * on-deck cargo, so rotation, parking, saves and chest inventory all use
     * the existing restore path. A bed is placed atomically as two blocks.
     */
    public static ListTag withAddedMovingCargo(ServerLevel level,
            ShipBuildConfiguration config, ListTag entries,
            BlockPos local, BlockState requested) {
        return withAddedMovingCargo(level, config, entries, local, requested, true);
    }

    public static ListTag withAddedMovingCargo(ServerLevel level,
            ShipBuildConfiguration config, ListTag entries,
            BlockPos local, BlockState requested, boolean mergeChest) {
        if (level == null || config == null || config.withdrawn()
                || entries == null || local == null || requested == null
                || requested.isAir() || ShipCargoPlacementGuard.forbidden(requested))
            return null;
        List<Cargo> old = decode(config, entries);
        if (old == null) return null;
        for (Cargo entry : old)
            if (entry.kind() == MISSING_HULL && entry.x() == local.getX()
                    && entry.y() == local.getY() && entry.z() == local.getZ()) {
                BlockState expected = localPalette(config).get(local);
                if (expected == null || expected.getBlock() != requested.getBlock())
                    return null;
                List<Cargo> repaired = new ArrayList<>(old);
                repaired.remove(entry);
                return encode(repaired);
            }
        Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> plan =
                ShipHullVoxelLayout.generate(config.structure());
        List<Map.Entry<BlockPos, BlockState>> pieces = new ArrayList<>();
        if (requested.getBlock() instanceof BedBlock) {
            BlockState foot = requested.setValue(BedBlock.PART, BedPart.FOOT);
            Direction facing = foot.getValue(BedBlock.FACING);
            pieces.add(Map.entry(local, foot));
            pieces.add(Map.entry(local.relative(facing),
                    foot.setValue(BedBlock.PART, BedPart.HEAD)));
        } else pieces.add(Map.entry(local, requested));
        if (old.size() + pieces.size()
                > config.width() * config.length() * config.decks()) return null;
        List<Cargo> next = new ArrayList<>(old);
        for (var piece : pieces) {
            BlockPos p = piece.getKey();
            BlockState state = piece.getValue();
            if (p.getY() < 1 || p.getY() > 48
                    || !cargoCell(plan, p.getX(), p.getY(), p.getZ(),
                            config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                    && config.hullRevision() == 4)
                    || next.stream().anyMatch(c -> c.x() == p.getX()
                            && c.y() == p.getY() && c.z() == p.getZ()))
                return null;
            BlockEntity blockEntity = state.getBlock() instanceof EntityBlock entity
                    ? entity.newBlockEntity(p, state) : null;
            if (state.hasBlockEntity() && blockEntity == null) return null;
            int type = kind(state, blockEntity);
            if (type == 0) return null;
            CompoundTag data = blockEntity == null ? new CompoundTag()
                    : blockEntity.saveWithFullMetadata(level.registryAccess());
            next.add(new Cargo(p.getX(), p.getY(), p.getZ(), type, state, data));
        }
        if (mergeChest && requested.is(Blocks.CHEST)) joinChest(next, local);
        ListTag encoded = encode(next);
        return decode(config, encoded) == null ? null : encoded;
    }

    private static boolean at(Cargo cargo, BlockPos cell) {
        return cargo.x() == cell.getX() && cargo.y() == cell.getY() && cargo.z() == cell.getZ();
    }

    private static Cargo withChestType(Cargo cargo, ChestType type) {
        return new Cargo(cargo.x(), cargo.y(), cargo.z(), cargo.kind(),
                cargo.state().setValue(ChestBlock.TYPE, type), cargo.data());
    }

    /** Join only one adjacent single chest facing the same way; never create triples. */
    private static void joinChest(List<Cargo> cargo, BlockPos local) {
        int added = -1;
        for (int i = 0; i < cargo.size(); i++) if (at(cargo.get(i), local)) { added = i; break; }
        if (added < 0) return;
        Cargo placed = cargo.get(added);
        if (!placed.state().is(Blocks.CHEST) || placed.state().getValue(ChestBlock.TYPE) != ChestType.SINGLE) return;
        Direction facing = placed.state().getValue(ChestBlock.FACING);
        int found = -1;
        ChestType newType = ChestType.SINGLE;
        for (int i = 0; i < cargo.size(); i++) {
            Cargo candidate = cargo.get(i);
            if (!candidate.state().is(Blocks.CHEST)
                    || candidate.state().getValue(ChestBlock.TYPE) != ChestType.SINGLE
                    || candidate.state().getValue(ChestBlock.FACING) != facing) continue;
            ChestType side = at(candidate, local.relative(facing.getClockWise())) ? ChestType.LEFT
                    : at(candidate, local.relative(facing.getCounterClockWise())) ? ChestType.RIGHT : ChestType.SINGLE;
            if (side == ChestType.SINGLE) continue;
            if (found >= 0) return;
            found = i;
            newType = side;
        }
        if (found < 0) return;
        cargo.set(added, withChestType(placed, newType));
        cargo.set(found, withChestType(cargo.get(found), newType == ChestType.LEFT ? ChestType.RIGHT : ChestType.LEFT));
    }

    /** Creative editing of a detached ship uses the same validated cargo format. */
    public static ListTag withoutMovingBlock(ShipBuildConfiguration config,
            ListTag entries, BlockPos local) {
        if (config == null || entries == null || local == null) return null;
        List<Cargo> old = decode(config, entries);
        if (old == null) return null;
        List<Cargo> next = new ArrayList<>(old);
        Cargo placed = null;
        for (Cargo entry : old)
            if (entry.x() == local.getX() && entry.y() == local.getY()
                    && entry.z() == local.getZ() && entry.kind() != MISSING_HULL) {
                placed = entry;
                break;
            }
        if (placed != null) {
            next.remove(placed);
            if (placed.state().getBlock() instanceof BedBlock) {
                Block bedBlock = placed.state().getBlock();
                Direction facing = placed.state().getValue(BedBlock.FACING);
                BlockPos partner = placed.state().getValue(BedBlock.PART) == BedPart.FOOT
                        ? local.relative(facing) : local.relative(facing.getOpposite());
                next.removeIf(entry -> entry.x() == partner.getX()
                        && entry.y() == partner.getY() && entry.z() == partner.getZ()
                        && entry.state().getBlock() == bedBlock);
            } else if (placed.state().is(Blocks.CHEST)) {
                ChestType type = placed.state().getValue(ChestBlock.TYPE);
                Direction facing = placed.state().getValue(ChestBlock.FACING);
                if (type != ChestType.SINGLE) {
                    BlockPos partner = local.relative(type == ChestType.LEFT
                            ? facing.getClockWise() : facing.getCounterClockWise());
                    for (int i = 0; i < next.size(); i++) {
                        Cargo other = next.get(i);
                        if (at(other, partner) && other.state().is(Blocks.CHEST)
                                && other.state().getValue(ChestBlock.FACING) == facing
                                && other.state().getValue(ChestBlock.TYPE)
                                    == (type == ChestType.LEFT ? ChestType.RIGHT : ChestType.LEFT)) {
                            next.set(i, withChestType(other, ChestType.SINGLE));
                            break;
                        }
                    }
                }
            }
        } else {
            Map<BlockPos, BlockState> fixture = localPalette(config);
            BlockState supported = fixture.get(local.above());
            if (!fixture.containsKey(local)
                    || fixture.get(local).getBlock() instanceof DoorBlock
                    || supported != null && supported.getBlock() instanceof DoorBlock) return null;
            next.add(new Cargo(local.getX(), local.getY(), local.getZ(),
                    MISSING_HULL, Blocks.AIR.defaultBlockState(), new CompoundTag()));
        }
        ListTag result = encode(next);
        return decode(config, result) == null ? null : result;
    }

    /** Rotate saved cargo states when a moving hull parks on a new heading. */
    public static ListTag rotateCargo(ShipBuildConfiguration config, ListTag entries,
            int oldTurn, int newTurn) {
        List<Cargo> source = decode(config, entries);
        if (source == null) return null;
        int steps = Math.floorMod(newTurn - oldTurn, 4);
        List<Cargo> rotated = new ArrayList<>(source.size());
        for (Cargo entry : source) {
            BlockState state = entry.state();
            for (int n = 0; n < steps; n++) state = state.rotate(Rotation.CLOCKWISE_90);
            rotated.add(new Cargo(entry.x(), entry.y(), entry.z(),
                    entry.kind(), state, entry.data()));
        }
        return encode(rotated);
    }

    private static boolean validateRestore(ServerLevel level, BlockPos anchor, int turns,
            List<Cargo> cargo, Map<BlockPos, BlockState> target) {
        for (Cargo entry : cargo) {
            if (entry.kind() == MISSING_HULL) continue;
            if (target.containsKey(FirstShipBlockHull.world(
                    anchor, turns, entry.x(), entry.y(), entry.z()))) return false;
            if (!entry.state().hasBlockEntity()) continue;
            BlockPos pos = FirstShipBlockHull.world(anchor, turns,
                    entry.x(), entry.y(), entry.z());
            BlockEntity loaded = BlockEntity.loadStatic(pos, entry.state(),
                    entry.data(), level.registryAccess());
            if (loaded == null || entry.kind() == GENERAL_CARGO
                    && !(loaded instanceof Container)
                    && !allowedSimple(entry.state())) return false;
        }
        return true;
    }

    private static boolean finalizeDoorPairs(ServerLevel level,
            Map<BlockPos, BlockState> blocks) {
        for (var entry : blocks.entrySet()) {
            BlockState expected = entry.getValue();
            if (!(expected.getBlock() instanceof DoorBlock)
                    || expected.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) continue;
            BlockPos lowerPos = entry.getKey();
            BlockPos upperPos = lowerPos.above();
            BlockState lower = level.getBlockState(lowerPos);
            BlockState upper = level.getBlockState(upperPos);
            if (!blocks.containsKey(upperPos)
                    || !(lower.getBlock() instanceof DoorBlock)
                    || upper.getBlock() != lower.getBlock()
                    || lower.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER
                    || upper.getValue(DoorBlock.HALF) != DoubleBlockHalf.UPPER
                    || lower.getValue(DoorBlock.FACING) != upper.getValue(DoorBlock.FACING))
                return false;
            // The bulk restoration deliberately skips immediate shape updates.
            // Notify both halves only after the complete door and its supporting
            // deck exist, so vanilla open/close and neighbor synchronization work.
            level.updateNeighborsAt(lowerPos, lower.getBlock());
            level.updateNeighborsAt(upperPos, upper.getBlock());
            if (!matchesHullBlock(level.getBlockState(lowerPos), expected)
                    || !matchesHullBlock(level.getBlockState(upperPos),
                            blocks.get(upperPos))) return false;
        }
        return true;
    }

    private static boolean clearSpace(ServerLevel level, BlockPos anchor,
            Map<BlockPos, BlockState> planned, Set<BlockPos> owned,
            ShipBuildConfiguration config, int turns) {
        for (BlockPos pos : planned.keySet()) {
            if (!level.hasChunkAt(pos) || !level.hasChunkAt(pos.below())) return false;
            if (owned.contains(pos)) continue;
            if (level.getBlockEntity(pos) != null) return false;
            if (pos.getY() == anchor.getY()) {
                if (!level.getFluidState(pos).is(FluidTags.WATER)
                        || !level.getFluidState(pos).isSource()
                        || !level.getFluidState(pos.below()).is(FluidTags.WATER)) return false;
            } else if (!level.getBlockState(pos).isAir()) return false;
        }
        // Check interior AIR too. A hollow ship must never engulf terrain,
        // existing buildings or unloaded chunks between its timber supports.
        int half = config.length() / 2;
        int maxY = config.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                && config.hullRevision() == 4 ? 48
                : Math.max(24, 4 + config.decks() * 4);
        for (int z = -half; z <= half; z++)
            for (int x = -ShipHullVoxelLayout.halfBeam(config.structure(), z);
                 x <= ShipHullVoxelLayout.halfBeam(config.structure(), z); x++)
                for (int y = 1; y <= maxY; y++) {
                    BlockPos p = FirstShipBlockHull.world(anchor, turns, x, y, z);
                    if (!level.hasChunkAt(p)) return false;
                    if (!planned.containsKey(p) && !owned.contains(p)
                            && !level.getBlockState(p).isAir()) return false;
                }
        return true;
    }

    private static boolean placeBlocks(ServerLevel level,
            Map<BlockPos, BlockState> blocks, List<Cargo> cargo,
            BlockPos anchor, int turns) {
        List<Map.Entry<BlockPos, BlockState>> ordered = new ArrayList<>(blocks.entrySet());
        ordered.sort(Comparator.comparingInt(x -> x.getKey().getY()));
        // Place the supporting hull first, then BOTH door halves together.
        // This avoids an orphaned door after unpack, sailing, rotation or load.
        for (var entry : ordered)
            if (!(entry.getValue().getBlock() instanceof DoorBlock)
                    && !level.setBlock(entry.getKey(), entry.getValue(), UPDATE)) return false;
        for (var entry : ordered)
            if (entry.getValue().getBlock() instanceof DoorBlock
                    && !level.setBlock(entry.getKey(), entry.getValue(), UPDATE)) return false;
        // Restore hand-built stacked decorations bottom-up. A lantern or
        // trapdoor must see its support after packing and sailing.
        List<Cargo> orderedCargo = new ArrayList<>(cargo);
        orderedCargo.sort(Comparator.comparingInt(Cargo::y));
        for (Cargo entry : orderedCargo) {
            if (entry.kind() == MISSING_HULL) continue;
            BlockPos pos = FirstShipBlockHull.world(anchor, turns,
                    entry.x(), entry.y(), entry.z());
            if (!level.setBlock(pos, entry.state(), UPDATE)) return false;
            if (entry.state().hasBlockEntity()) {
                BlockEntity be = BlockEntity.loadStatic(
                        pos, entry.state(), entry.data(), level.registryAccess());
                if (be == null) return false;
                level.setBlockEntity(be);
                be.setChanged();
            }
        }
        return finalizeDoorPairs(level, blocks);
    }

    private static void removeDamage(Map<BlockPos, BlockState> blocks,
            List<Cargo> cargo, BlockPos anchor, int turns) {
        for (Cargo entry : cargo)
            if (entry.kind() == MISSING_HULL)
                blocks.remove(FirstShipBlockHull.world(anchor, turns,
                        entry.x(), entry.y(), entry.z()));
    }

    private static boolean clearBlocks(ServerLevel level, BlockPos anchor,
            Map<BlockPos, BlockState> owned, List<Cargo> cargo, int turns) {
        Set<BlockPos> positions = new HashSet<>(owned.keySet());
        for (Cargo entry : cargo) {
            if (entry.kind() == MISSING_HULL) continue;
            BlockPos pos = FirstShipBlockHull.world(anchor, turns,
                    entry.x(), entry.y(), entry.z());
            level.removeBlockEntity(pos);
            positions.add(pos);
        }
        List<BlockPos> ordered = new ArrayList<>(positions);
        ordered.sort(Comparator.comparingInt((BlockPos p) -> p.getY()).reversed());
        boolean success = true;
        for (BlockPos pos : ordered) {
            if (!level.setBlock(pos, pos.getY() == anchor.getY()
                    ? Blocks.WATER.defaultBlockState()
                    : Blocks.AIR.defaultBlockState(), UPDATE)) success = false;
        }
        return success;
    }

    public static boolean place(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config, ListTag packedCargo) {
        if (level == null || anchor == null || config == null || config.withdrawn())
            return false;
        List<Cargo> cargo = decode(config, packedCargo);
        if (cargo == null) return false;
        Map<BlockPos, BlockState> blocks = worldPalette(config, anchor, turns);
        if (!validateRestore(level, anchor, turns, cargo, blocks)
                || !clearSpace(level, anchor, blocks, Set.of(), config, turns)) return false;
        for (Cargo entry : cargo) {
            if (entry.kind() == MISSING_HULL) continue;
            BlockPos pos = FirstShipBlockHull.world(anchor, turns,
                    entry.x(), entry.y(), entry.z());
            if (!level.getBlockState(pos).isAir() || level.getBlockEntity(pos) != null)
                return false;
        }
        removeDamage(blocks, cargo, anchor, turns);
        if (placeBlocks(level, blocks, cargo, anchor, turns)) return true;
        // All target positions were water/air before this operation.
        clearBlocks(level, anchor, blocks, cargo, turns);
        return false;
    }

    /** Capture the entire validated cargo payload, returning null on tampering. */
    public static ListTag pack(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config) {
        Snapshot source = inspect(level, anchor, turns, config);
        return source == null ? null : encode(source.cargo());
    }

    /** One-time tolerant packing, separate from ordinary motion/rebuild checks. */
    /** Item loading must use the same validated damage/cargo limits as packing. */
    public static boolean validPackedCargo(ShipBuildConfiguration config, ListTag cargo) {
        return config != null && decode(config, cargo) != null;
    }

    public static ListTag packForKey(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config) {
        Snapshot source = inspect(level, anchor, turns, config, true);
        if (source == null) return null;
        ListTag encoded = encode(source.cargo());
        return decode(config, encoded) == null ? null : encoded;
    }

    public static boolean removeForKey(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config) {
        return removeSnapshot(level, anchor, turns, config, true);
    }

    public static boolean remove(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config) {
        return removeSnapshot(level, anchor, turns, config, false);
    }

    private static boolean removeSnapshot(ServerLevel level, BlockPos anchor,
            int turns, ShipBuildConfiguration config, boolean keyRecovery) {
        Snapshot source = inspect(level, anchor, turns, config, keyRecovery);
        if (source == null || keyRecovery && decode(config, encode(source.cargo())) == null) return false;
        if (clearBlocks(level, anchor, source.hull(), source.cargo(), turns))
            return true;
        if (!placeBlocks(level, source.hull(), source.cargo(), anchor, turns))
            throw new IllegalStateException("Failed to restore modular hull after incomplete removal");
        return false;
    }

    /**
     * Single server-thread transaction, including arbitrary legal cargo.
     * No world changes occur before all source/destination checks succeed.
     */
    public static boolean rebuild(ServerLevel level, BlockPos oldAnchor, int oldTurn,
            ShipBuildConfiguration previous, BlockPos target, int nextTurn,
            ShipBuildConfiguration next) {
        if (previous == null || next == null
                || previous.shipClass() != next.shipClass()) return false;
        if (next == null || next.withdrawn()) return false;
        Snapshot source = inspect(level, oldAnchor, oldTurn, previous);
        if (source == null) return false;
        Map<BlockPos, BlockState> targetHull = worldPalette(next, target, nextTurn);
        Set<BlockPos> owned = new HashSet<>(source.hull().keySet());
        for (Cargo entry : source.cargo()) owned.add(FirstShipBlockHull.world(
                oldAnchor, oldTurn, entry.x(), entry.y(), entry.z()));
        int rotation = Math.floorMod(nextTurn - oldTurn, 4);
        List<Cargo> transported = new ArrayList<>();
        Map<ShipHullVoxelLayout.Cell, ShipHullVoxelLayout.Part> cargoPlan =
                ShipHullVoxelLayout.generate(next.structure());
        for (Cargo entry : source.cargo()) {
            if (entry.kind() == MISSING_HULL && !cargoPlan.containsKey(
                    new ShipHullVoxelLayout.Cell(entry.x(), entry.y(), entry.z()))) return false;
            if (entry.kind() != MISSING_HULL
                    && !cargoCell(cargoPlan, entry.x(), entry.y(), entry.z(),
                            next.shipClass() == ShipSectionPlan.ShipClass.LARGEST
                                    && next.hullRevision() == 4)) return false;
            BlockState state = entry.state();
            for (int n = 0; n < rotation; n++) state = state.rotate(Rotation.CLOCKWISE_90);
            transported.add(new Cargo(entry.x(), entry.y(), entry.z(),
                    entry.kind(), state, entry.data()));
        }
        if (!validateRestore(level, target, nextTurn, transported, targetHull)
                || !clearSpace(level, target, targetHull, owned, next, nextTurn)) return false;
        for (Cargo entry : transported) {
            if (entry.kind() == MISSING_HULL) continue;
            BlockPos p = FirstShipBlockHull.world(target, nextTurn,
                    entry.x(), entry.y(), entry.z());
            if (!owned.contains(p) && !level.getBlockState(p).isAir()) return false;
        }
        if (!clearBlocks(level, oldAnchor, source.hull(), source.cargo(), oldTurn)) {
            if (!placeBlocks(level, source.hull(), source.cargo(), oldAnchor, oldTurn))
                throw new IllegalStateException("Failed to restore modular hull after failed clear");
            return false;
        }
        removeDamage(targetHull, transported, target, nextTurn);
        if (placeBlocks(level, targetHull, transported, target, nextTurn)) return true;
        clearBlocks(level, target, targetHull, transported, nextTurn);
        if (!placeBlocks(level, source.hull(), source.cargo(), oldAnchor, oldTurn))
            throw new IllegalStateException("Failed to restore original modular hull after rebuild failure");
        return false;
    }

    private ShipModularBlockHull() {}
}
