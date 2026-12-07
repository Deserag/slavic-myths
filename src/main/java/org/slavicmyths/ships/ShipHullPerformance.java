package org.slavicmyths.ships;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Existing hull integrity, cargo mass and flight sizing policy; no world mutation. */
final class ShipHullPerformance {
    private ShipHullPerformance() {}

    record Flight(double flightSize, double sailHelp) {}
    record Integrity(double hullEfficiency, double rigEfficiency, double rudderEfficiency) {}

    static Flight flight(ShipBuildConfiguration modular, ListTag cargo, Map<BlockPos, BlockState> palette,
            double rigEfficiency) {
        double fittings = 0D;
        for (int i=0; i<cargo.size(); i++) {
            var row=cargo.getCompound(i);
            if (row.getInt("Kind")==5) continue;
            var state=palette.get(new BlockPos(row.getInt("X"),row.getInt("Y"),row.getInt("Z")));
            if (state!=null) fittings+=addedBlockMass(state);
        }
        double flightSize = Math.max(1D, Math.sqrt(modular.width()*modular.length()/77D))
                * (1D + .15D*(modular.decks()-1) + (modular.cabin()?.1D:0D)
                    + (modular.bridge()?.1D:0D)) + fittings/100D;
        double sailHelp = Math.min(.35D, modular.sailTiers().stream().mapToInt(Integer::intValue).sum()*.035D)
                * rigEfficiency;
        return new Flight(flightSize, sailHelp);
    }

    static Integrity integrity(ShipBuildConfiguration modular, ListTag cargo) {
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
        double hullEfficiency = integrity >= .90D ? 1D
                : integrity >= .70D ? .85D
                : integrity >= .50D ? .65D
                : integrity >= .30D ? .40D
                : integrity >= .15D ? .15D : 0D;
        double rigEfficiency = rigMaximum == 0D ? 1D
                : Math.max(.25D, 1D - .75D * rigMissing / rigMaximum);
        double rudderEfficiency = helmMissing ? .25D : 1D;
        return new Integrity(hullEfficiency, rigEfficiency, rudderEfficiency);
    }

    static double damageWeight(ShipHullVoxelLayout.Part part) {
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

    static double calculateExtraMass(ShipBuildConfiguration config,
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
    static double addedCargoMass(ShipBuildConfiguration config, ListTag cargo) {
        if (config == null || cargo == null
                || !ShipModularBlockHull.validPackedCargo(config, cargo)) return 0D;
        return calculateExtraMass(config, cargo,
                ShipModularBlockHull.localMotionPalette(config, cargo));
    }

    static double addedBlockMass(BlockState state) {
        if (state.is(Blocks.IRON_BLOCK) || state.is(Blocks.GOLD_BLOCK)
                || state.is(Blocks.COPPER_BLOCK)) return 4D;
        if (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.STONE_BRICKS) || state.is(Blocks.DEEPSLATE)) return 2.5D;
        return 1D;
    }

}
