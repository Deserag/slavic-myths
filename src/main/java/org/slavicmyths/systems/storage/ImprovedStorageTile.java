package org.slavicmyths.systems.storage;

import java.util.BitSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ImprovedStorageTile extends BaseContainerBlockEntity {
    public final StorageTier tier;
    private NonNullList<ItemStack> items;
    private final BitSet pinned = new BitSet();
    private boolean sorting;
    public boolean autoSort;
    public boolean routing;
    private int routingCursor;
    public boolean includeHotbar;
    public StorageOperations.Sort sort = StorageOperations.Sort.NAME;
    private int viewers;
    private float lid;
    private float previousLid;
    private boolean sortPending;
    private final NonNullList<ItemStack> filters = NonNullList.withSize(9, ItemStack.EMPTY);
    public boolean blacklist;

    public ImprovedStorageTile(BlockPos pos, BlockState state) {
        super(ImprovedStorage.TILE.get(), pos, state);
        tier = ((ImprovedStorageBlock) state.getBlock()).tier;
        routing = tier == StorageTier.WAREHOUSE;
        items = NonNullList.withSize(tier.slots, ItemStack.EMPTY);
    }

    @Override public int getContainerSize() { return tier.slots; }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> contents) { items = contents; }
    @Override protected Component getDefaultName() { return Component.translatable("block.slavicmyths." + tier.id); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        var menu = new StorageMenu(id, inventory, this);
        if (tier == StorageTier.WAREHOUSE && level instanceof net.minecraft.server.level.ServerLevel server)
            menu.openWarehouse(server, this);
        return menu;
    }
    public boolean pinned(int slot) { return pinned.get(slot); }
    public boolean hasViewers() { return viewers > 0; }
    public int filterCount() { return (int) filters.stream().filter(stack -> !stack.isEmpty()).count(); }
    public float lid(float partial) { return net.minecraft.util.Mth.lerp(partial, previousLid, lid); }
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(0.5);
    }
    public void toggleFilter(ItemStack sample) {
        if (sample.isEmpty()) { filters.clear(); setChanged(); return; }
        for (int i = 0; i < filters.size(); i++) {
            if (ItemStack.isSameItemSameComponents(filters.get(i), sample)) {
                filters.set(i, ItemStack.EMPTY);
                setChanged();
                return;
            }
        }
        for (int i = 0; i < filters.size(); i++) if (filters.get(i).isEmpty()) {
            filters.set(i, sample.copyWithCount(1));
            setChanged();
            return;
        }
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (pinned(slot) && (items.get(slot).isEmpty()
                || !ItemStack.isSameItemSameComponents(items.get(slot), stack))) return false;
        boolean configured = filters.stream().anyMatch(value -> !value.isEmpty());
        boolean matches = filters.stream().anyMatch(value -> ItemStack.isSameItemSameComponents(value, stack));
        return !configured || (blacklist ? !matches : matches);
    }
    public void tick() {
        if (level.isClientSide) {
            previousLid = lid;
            lid = net.minecraft.util.Mth.clamp(lid + (viewers > 0 ? 0.1F : -0.1F), 0.0F, 1.0F);
            return;
        }
        if (autoSort && sortPending && viewers == 0 && level.getGameTime() % 10 == 0) {
            sortContents();
            sortPending = false;
        }
        if (routing && tier.routingRadius() > 0 && level instanceof net.minecraft.server.level.ServerLevel server
                && viewers == 0 && Math.floorMod(level.getGameTime() + worldPosition.asLong(), 60) == 0
                && !isEmpty() && StorageRouting.unlocked(this)) {
            routingCursor = StorageRouting.tick(server, this, routingCursor);
        }
    }
    public void togglePin(int slot) {
        if (slot < 0 || slot >= tier.slots) return;
        pinned.flip(slot);
        setChanged();
    }
    public void sortContents() {
        if (sorting) return;
        sorting = true;
        try { StorageOperations.sort(this, this::pinned, sort); }
        finally { sorting = false; }
        setChanged();
    }
    @Override public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide && !sorting) {
            sortPending = true;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }
    @Override public void startOpen(Player player) {
        if (!player.isSpectator()) {
            if (viewers++ == 0) sound(true);
            notifyViewers();
        }
    }
    @Override public void stopOpen(Player player) {
        if (!player.isSpectator() && viewers > 0) {
            if (--viewers == 0) sound(false);
            notifyViewers();
        }
    }
    private void notifyViewers() {
        if (level != null && !level.isClientSide) level.blockEvent(worldPosition, getBlockState().getBlock(), 1, viewers);
    }
    @Override public boolean triggerEvent(int event, int value) {
        if (event != 1) return super.triggerEvent(event, value);
        viewers = Math.max(0, value);
        return true;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Viewers", viewers);
        return tag;
    }
    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        viewers = Math.max(0, tag.getInt("Viewers"));
    }
    private void sound(boolean opening) {
        if (level != null && !level.isClientSide) level.playSound(null, worldPosition,
                opening ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, 1.0F);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("StorageVersion", 1);
        ContainerHelper.saveAllItems(tag, items, provider);
        tag.putLongArray("PinnedSlots", pinned.toLongArray());
        tag.putBoolean("AutoSort", autoSort);
        tag.putBoolean("NetworkRouting", routing);
        tag.putBoolean("IncludeHotbar", includeHotbar);
        tag.putString("Sort", sort.name());
        CompoundTag filterTag = new CompoundTag();
        ContainerHelper.saveAllItems(filterTag, filters, provider);
        tag.put("StorageFilters", filterTag);
        tag.putBoolean("FilterBlacklist", blacklist);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        items = NonNullList.withSize(tier.slots, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, provider);
        pinned.clear();
        pinned.or(BitSet.valueOf(tag.getLongArray("PinnedSlots")));
        pinned.clear(tier.slots, Math.max(tier.slots, pinned.length()));
        autoSort = tag.getBoolean("AutoSort");
        routing = tier.routingRadius() > 0 && (tag.contains("NetworkRouting")
                ? tag.getBoolean("NetworkRouting") : tier == StorageTier.WAREHOUSE);
        routingCursor = 0;
        includeHotbar = tag.getBoolean("IncludeHotbar");
        try { sort = StorageOperations.Sort.valueOf(tag.getString("Sort")); }
        catch (IllegalArgumentException ignored) { sort = StorageOperations.Sort.NAME; }
        filters.clear();
        ContainerHelper.loadAllItems(tag.getCompound("StorageFilters"), filters, provider);
        blacklist = tag.getBoolean("FilterBlacklist");
        sortPending = true;
    }
}
