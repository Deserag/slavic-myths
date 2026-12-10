package org.slavicmyths.ships.client;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slavicmyths.ships.FirstShipBlockHull;
import org.slavicmyths.ships.FirstShipEntity;
import org.slavicmyths.ships.ShipModularBlockHull;

/** Renderer-local visible palette cache. Never used for server collision or cargo. */
final class ShipVisualPalette {
    private final Map<String, Map<BlockPos, BlockState>> paletteCache =
            new LinkedHashMap<>(8, .75F, true) {
                @Override protected boolean removeEldestEntry(
                        Map.Entry<String, Map<BlockPos, BlockState>> eldest) {
                    return size() > 8;
                }
            };

    Map<BlockPos, BlockState> movingPalette(FirstShipEntity ship) {
        var config = ship.modularConfiguration();
        String key = ship.isCursedShip() + ":" + ship.geometryVersion() + ":" + ship.rigLevel() + ":"
                + ship.fabricQuality() + ":" + ship.movingCargoView()
                + ":" + (config == null ? "" : config.wire());
        Map<BlockPos, BlockState> cached = paletteCache.get(key);
        if (cached != null) return cached;
        ListTag cargo = ShipModularBlockHull.decodeVisibleCargo(
                ship.movingCargoView());
        Map<BlockPos, BlockState> palette;
        try {
            if (config != null)
                palette = ShipModularBlockHull.localVisualPalette(config, cargo);
            else {
                var snapshot = new FirstShipBlockHull.MotionSnapshot(cargo,
                        ship.geometryVersion(), ship.rigLevel(), ship.fabricQuality(), 0);
                palette = FirstShipBlockHull.localMotionPalette(snapshot);
            }
        } catch (RuntimeException invalid) {
            palette = Map.of();
        }
        if (ship.isCursedShip() && config != null && !palette.isEmpty())
            palette = org.slavicmyths.marine.cursedship.CursedShipHull.decorate(config, palette);
        // Calculate hidden cells only when the ship palette changes. Doing
        // six neighbour lookups for every cube on every rendered frame would
        // replace GPU pressure with avoidable render-thread CPU work.
        if (!palette.isEmpty()) {
            Map<BlockPos, BlockState> source = palette;
            Map<BlockPos, BlockState> visible = new LinkedHashMap<>();
            for (var entry : source.entrySet())
                if (!hiddenOpaque(entry.getKey(), entry.getValue(), source))
                    visible.put(entry.getKey(), entry.getValue());
            palette = java.util.Collections.unmodifiableMap(visible);
        }
        paletteCache.put(key, palette);
        return palette;
    }

    /**
     * An enclosed opaque cube contributes no visible faces. Unlike disabling
     * collision cells, renderer-only culling leaves cargo, physics and world
     * restoration untouched. Exclude stairs, rails, windows, chests and other
     * partial/interactive blocks from both the candidate and its neighbours.
     */
    private static boolean fullOpaque(BlockState state) {
        return state.is(net.minecraft.tags.BlockTags.PLANKS)
                || state.is(net.minecraft.tags.BlockTags.LOGS)
                || state.is(Blocks.SPRUCE_PLANKS)
                || state.is(Blocks.DARK_OAK_PLANKS)
                || state.is(Blocks.STRIPPED_SPRUCE_LOG)
                || state.is(Blocks.STRIPPED_DARK_OAK_LOG)
                || state.is(Blocks.DARK_OAK_LOG)
                || state.is(Blocks.WHITE_WOOL)
                || state.is(Blocks.POLISHED_BLACKSTONE_BRICKS)
                || state.is(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)
                || state.is(Blocks.DARK_PRISMARINE)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.BONE_BLOCK);
    }

    private static boolean hiddenOpaque(BlockPos pos, BlockState state,
            Map<BlockPos, BlockState> palette) {
        return fullOpaque(state)
                && fullOpaque(palette.getOrDefault(pos.above(), Blocks.AIR.defaultBlockState()))
                && fullOpaque(palette.getOrDefault(pos.below(), Blocks.AIR.defaultBlockState()))
                && fullOpaque(palette.getOrDefault(pos.north(), Blocks.AIR.defaultBlockState()))
                && fullOpaque(palette.getOrDefault(pos.south(), Blocks.AIR.defaultBlockState()))
                && fullOpaque(palette.getOrDefault(pos.east(), Blocks.AIR.defaultBlockState()))
                && fullOpaque(palette.getOrDefault(pos.west(), Blocks.AIR.defaultBlockState()));
    }

}
