package org.slavicmyths.systems.storage;

import java.util.BitSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class StorageMenu extends AbstractContainerMenu {
    public static final int PAGE_SIZE = 27;
    public final StorageTier tier;
    public final BlockPos pos;
    private final Container storage;
    private final Inventory inventory;
    private final BitSet pins = new BitSet();
    public int page;
    public int sortMode;
    public boolean includeHotbar;
    public boolean autoSort;
    public boolean routing;
    public boolean blacklist;
    public int filterCount;
    public boolean overview;
    public int overviewPage;
    public int overviewPages = 1;
    private final DataSlot stockRevision = DataSlot.standalone();
    private final SimpleContainer overviewSlots = new SimpleContainer(PAGE_SIZE);
    private java.util.List<StorageRouting.Stock> stock = java.util.List.of();
    private java.util.List<StorageRouting.Stock> filteredStock = java.util.List.of();
    private long nextStockScan;
    private String query = "";

    public StorageMenu(int id, Inventory inventory, BlockPos pos, StorageTier tier) {
        this(id, inventory, pos, tier, new SimpleContainer(tier.slots));
    }
    public StorageMenu(int id, Inventory inventory, ImprovedStorageTile tile) {
        this(id, inventory, tile.getBlockPos(), tile.tier, tile);
    }
    private StorageMenu(int id, Inventory inventory, BlockPos pos, StorageTier tier, Container storage) {
        super(ImprovedStorage.MENU.get(), id);
        this.inventory = inventory;
        this.storage = storage;
        this.pos = pos;
        this.tier = tier;
        storage.startOpen(inventory.player);
        for (int i = 0; i < tier.slots; i++) {
            final int index = i;
            addSlot(new Slot(storage, i, 8 + i % 9 * 18, 54 + i % PAGE_SIZE / 9 * 18) {
                @Override public boolean isActive() { return !overview && index / PAGE_SIZE == page; }
                @Override public boolean mayPlace(ItemStack stack) { return isActive() && storage.canPlaceItem(index, stack); }
                @Override public boolean mayPickup(Player player) { return isActive() && stillValid(player); }
            });
        }
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 146 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 204));
        if (tier == StorageTier.WAREHOUSE) {
            for (int i = 0; i < PAGE_SIZE; i++) {
                addSlot(new Slot(overviewSlots, i, 8 + i % 9 * 18, 54 + i / 9 * 18) {
                    @Override public boolean isActive() { return overview; }
                    @Override public boolean mayPickup(Player player) { return false; }
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                });
            }
            addDataSlot(new DataSlot() {
                @Override public int get() { return overview ? 1 : 0; }
                @Override public void set(int value) { overview = value != 0; }
            });
            addDataSlot(new DataSlot() {
                @Override public int get() { return overviewPage; }
                @Override public void set(int value) { overviewPage = value; }
            });
            addDataSlot(new DataSlot() {
                @Override public int get() { return overviewPages; }
                @Override public void set(int value) { overviewPages = value; }
            });
            addDataSlot(stockRevision);
        }
        addDataSlot(new DataSlot() {
            @Override public int get() { return page; }
            @Override public void set(int value) { page = value; }
        });
        addDataSlot(new DataSlot() {
            @Override public int get() {
                if (storage instanceof ImprovedStorageTile tile)
                    return tile.sort.ordinal() | (tile.includeHotbar ? 4 : 0) | (tile.autoSort ? 8 : 0)
                            | (tile.blacklist ? 16 : 0) | tile.filterCount() << 5 | (tile.routing ? 512 : 0);
                return sortMode | (includeHotbar ? 4 : 0) | (autoSort ? 8 : 0)
                        | (blacklist ? 16 : 0) | filterCount << 5 | (routing ? 512 : 0);
            }
            @Override public void set(int value) {
                sortMode = value & 3;
                includeHotbar = (value & 4) != 0;
                autoSort = (value & 8) != 0;
                blacklist = (value & 16) != 0;
                filterCount = value >> 5 & 15;
                routing = (value & 512) != 0;
            }
        });
        for (int start = 0; start < tier.slots; start += 16) {
            final int offset = start;
            addDataSlot(new DataSlot() {
                @Override public int get() {
                    int bits = 0;
                    for (int i = 0; i < 16 && offset + i < tier.slots; i++)
                        if (isPinned(offset + i)) bits |= 1 << i;
                    return bits;
                }
                @Override public void set(int bits) {
                    for (int i = 0; i < 16 && offset + i < tier.slots; i++) pins.set(offset + i, (bits & 1 << i) != 0);
                }
            });
        }
    }
    public boolean isPinned(int slot) {
        return storage instanceof ImprovedStorageTile tile ? tile.pinned(slot) : pins.get(slot);
    }
    public boolean matches(int slot) { return StorageOperations.matches(storage.getItem(slot), query); }
    public void search(String text) {
        query = text.length() > 96 ? text.substring(0, 96) : text;
        if (overview) {
            filterStock(0);
            broadcastChanges();
            return;
        }
        if (!query.isBlank()) for (int i = 0; i < tier.slots; i++) if (matches(i)) {
            page = i / PAGE_SIZE;
            break;
        }
    }
    public int occupied() {
        int count = 0;
        for (int i = 0; i < tier.slots; i++) if (!storage.getItem(i).isEmpty()) count++;
        return count;
    }
    @Override public boolean stillValid(Player player) {
        return player.isAlive() && player.distanceToSqr(pos.getCenter()) <= 64
                && (storage instanceof ImprovedStorageTile tile ? tile.stillValid(player) && tile.canOpen(player)
                : player.level().getBlockState(pos).is(ImprovedStorage.BLOCKS.get(tier).get()));
    }
    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (!stillValid(player) || slot >= tier.slots + 36 || overview && slot >= 0 && slot < tier.slots
                || slot >= 0 && slot < tier.slots && !slots.get(slot).isActive()) return;
        super.clicked(slot, button, type, player);
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (overview || !stillValid(player) || index < 0 || index >= tier.slots + 36) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack original = slot.getItem().copy();
        ItemStack remaining = slot.getItem();
        if (index < tier.slots) {
            if (!moveItemStackTo(remaining, tier.slots, tier.slots + 36, true)) return ItemStack.EMPTY;
        } else if (StorageOperations.insert(storage, remaining, false, this::isPinned) == 0) return ItemStack.EMPTY;
        if (remaining.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, remaining);
        storage.setChanged();
        return original;
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (!stillValid(player) || !(storage instanceof ImprovedStorageTile tile)) return false;
        if ((button == 12 || button == 13 && overview) && tier == StorageTier.WAREHOUSE && getCarried().isEmpty()
                && player.level() instanceof net.minecraft.server.level.ServerLevel level) {
            if (button == 12 && overview) {
                overview = false;
                stock = java.util.List.of();
                filteredStock = java.util.List.of();
                query = "";
                filterStock(0);
            } else {
                if (level.getGameTime() < nextStockScan) return false;
                openWarehouse(level, tile);
            }
            broadcastChanges();
            return true;
        }
        if (overview) {
            if (button != 0 && button != 1) return false;
            overviewPage = Math.floorMod(overviewPage + (button == 0 ? -1 : 1), overviewPages);
            showStockPage();
            broadcastChanges();
            return true;
        }
        if (button == 0 || button == 1) page = Math.floorMod(page + (button == 0 ? -1 : 1), tier.pages());
        else if (button == 2) tile.sortContents();
        else if (button == 3) { tile.sort = StorageOperations.Sort.values()[(tile.sort.ordinal() + 1) % 4]; }
        else if (button == 4) tile.includeHotbar = !tile.includeHotbar;
        else if (button == 5 || button == 6) {
            for (int i = tile.includeHotbar ? 0 : 9; i < 36; i++) {
                ItemStack stack = inventory.getItem(i);
                StorageOperations.insert(storage, stack, button == 6, tile::pinned);
                if (stack.isEmpty()) inventory.setItem(i, ItemStack.EMPTY);
            }
            inventory.setChanged();
        } else if (button == 7) {
            for (int i = tile.includeHotbar ? 0 : 9; i < 36; i++) {
                ItemStack target = inventory.getItem(i);
                if (target.isEmpty()) continue;
                for (int j = 0; j < tier.slots && target.getCount() < target.getMaxStackSize(); j++) {
                    ItemStack source = storage.getItem(j);
                    if (tile.pinned(j) || !ItemStack.isSameItemSameComponents(source, target)) continue;
                    int moved = Math.min(source.getCount(), target.getMaxStackSize() - target.getCount());
                    target.grow(moved);
                    source.shrink(moved);
                }
            }
            inventory.setChanged();
        } else if (button == 8) tile.autoSort = !tile.autoSort;
        else if (button == 9) tile.toggleFilter(getCarried());
        else if (button == 10) tile.blacklist = !tile.blacklist;
        else if (button == 11 && tier.routingRadius() > 0) tile.routing = !tile.routing;
        else if (button >= 100 && button < 100 + tier.slots) tile.togglePin(button - 100);
        else return false;
        tile.setChanged();
        broadcastChanges();
        return true;
    }
    void openWarehouse(ServerLevel level, ImprovedStorageTile tile) {
        overview = true;
        nextStockScan = level.getGameTime() + 20;
        stock = StorageRouting.stock(level, tile);
        filterStock(0);
    }

    public int stockRevision() { return stockRevision.get(); }

    void withdraw(Player player, int slot, int amount, int revision) {
        if (!overview || !stillValid(player) || !getCarried().isEmpty() || slot < 0 || slot >= PAGE_SIZE
                || amount < -1 || amount > 4096 || !(storage instanceof ImprovedStorageTile tile)
                || !(player.level() instanceof ServerLevel level)) return;
        int index = overviewPage * PAGE_SIZE + slot;
        if (index >= filteredStock.size() || revision != stockRevision()) return;
        int taken = StorageRouting.withdraw(level, tile, filteredStock.get(index).sample(), amount, inventory);
        if (taken == 0) player.displayClientMessage(Component.translatable("storage.slavicmyths.warehouse.withdraw_failed"), true);
        stock = StorageRouting.stock(level, tile);
        filterStock(overviewPage);
        broadcastChanges();
    }

    private void filterStock(int preferredPage) {
        filteredStock = query.isBlank() ? stock : stock.stream()
                .filter(entry -> StorageOperations.matches(entry.sample(), query)).toList();
        overviewPages = Math.max(1, (filteredStock.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        overviewPage = Math.min(preferredPage, overviewPages - 1);
        showStockPage();
    }

    private void showStockPage() {
        stockRevision.set((stockRevision() + 1) & 0x7fff);
        overviewSlots.clearContent();
        int first = overviewPage * PAGE_SIZE;
        for (int i = first; i < Math.min(first + PAGE_SIZE, filteredStock.size()); i++) {
            var entry = filteredStock.get(i);
            var icon = entry.sample().copy();
            var previous = icon.getOrDefault(net.minecraft.core.component.DataComponents.LORE,
                    net.minecraft.world.item.component.ItemLore.EMPTY);
            var lines = new java.util.ArrayList<>(previous.lines());
            lines.add(net.minecraft.network.chat.Component.translatable("storage.slavicmyths.warehouse.count", entry.count()));
            icon.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(lines));
            overviewSlots.setItem(i - first, icon);
        }
    }

    @Override public void removed(Player player) {
        super.removed(player);
        storage.stopOpen(player);
    }
}
