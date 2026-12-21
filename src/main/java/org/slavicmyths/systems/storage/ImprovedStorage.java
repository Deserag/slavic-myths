package org.slavicmyths.systems.storage;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.registry.ModBlocks;
import org.slavicmyths.registry.ModItems;
import org.slavicmyths.registry.ModTiles;
import org.slavicmyths.rpg.RpgMenu;

public final class ImprovedStorage {
    public static final Map<StorageTier, DeferredHolder<Block, ? extends Block>> BLOCKS = new EnumMap<>(StorageTier.class);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ImprovedStorageTile>> TILE =
            ModTiles.TILES.register("improved_storage", () -> BlockEntityType.Builder.of(ImprovedStorageTile::new,
                    BLOCKS.values().stream().map(DeferredHolder::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<StorageMenu>> MENU = RpgMenu.MENUS.register(
            "improved_storage", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
                    new StorageMenu(id, inventory, buffer.readBlockPos(), StorageTier.values()[buffer.readVarInt()])));

    public static void init(IEventBus bus) {
        for (StorageTier tier : StorageTier.values()) {
            var block = ModBlocks.BLOCKS.register(tier.id, () -> new ImprovedStorageBlock(tier));
            BLOCKS.put(tier, block);
            ModItems.ITEMS.register(tier.id, () -> new BlockItem(block.get(), new Item.Properties()));
            if (tier != StorageTier.WAREHOUSE)
                ModItems.ITEMS.register(tier.id + "_upgrade", () -> new StorageUpgradeItem(tier, new Item.Properties()));
        }
        bus.addListener(ImprovedStorage::capabilities);
        bus.addListener(StorageNetwork::register);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.bus.api.EventPriority.LOWEST, StorageUpgradeItem::interact);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TILE.get(), (tile, side) -> new InvWrapper(tile));
    }

    private ImprovedStorage() {}
}
