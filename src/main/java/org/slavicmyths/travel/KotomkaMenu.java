package org.slavicmyths.travel;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BundleItem;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.rpg.RpgMenu;

/** One menu owns one exact stack reference. Never save a detached stack or trust a client item. */
public final class KotomkaMenu extends AbstractContainerMenu {
    public static final int OFFHAND = -1, EQUIPPED = -2;
    private static final int SIZE = KotomkaItem.CAPACITY;
    public static final DeferredHolder<MenuType<?>, MenuType<KotomkaMenu>> TYPE = RpgMenu.MENUS.register(
            "kotomka", () -> IMenuTypeExtension.create((id, inv, buffer) -> new KotomkaMenu(id, inv, buffer.readVarInt())));
    public static void register() {}

    private final Inventory inventory;
    private final int source;
    private final ItemStack bag;
    private final SimpleContainer storage = new SimpleContainer(SIZE);

    private static ItemStack source(Inventory inv, int index) {
        if (index == EQUIPPED) return KotomkaItem.equipped(inv.player);
        if (index == OFFHAND) return inv.player.getOffhandItem();
        return index >= 0 && index < 9 ? inv.getItem(index) : ItemStack.EMPTY;
    }

    public static void open(ServerPlayer player, InteractionHand hand) {
        open(player, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : OFFHAND);
    }

    public static boolean allowed(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof KotomkaItem)
                && !(stack.getItem() instanceof BundleItem) && stack.getItem().canFitInsideContainerItems()
                && !stack.has(DataComponents.CONTAINER) && !stack.has(DataComponents.BUNDLE_CONTENTS)
                && !stack.has(ItemState.KOTOMKA_CONTENTS.get()) && !stack.has(ItemState.TROPHIES.get())
                && !stack.has(ItemState.FLIGHT_CARGO.get()) && !stack.has(ItemState.FINIST_QUIVER.get())
                && !stack.is(ModItems.MESHOCHEK_TROFEEV.get());
    }

    public static void open(ServerPlayer player, int source) {
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu || !KotomkaItem.isBag(source(player.getInventory(), source))) return;
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new KotomkaMenu(id, inv, source),
                Component.translatable("container.slavicmyths.kotomka")), buffer -> buffer.writeVarInt(source));
    }

    public KotomkaMenu(int id, Inventory inv, int source) {
        super(TYPE.get(), id);
        this.inventory = inv;
        this.source = source;
        this.bag = inv.player.level().isClientSide ? ItemStack.EMPTY : source(inv, source);
        if (KotomkaItem.isBag(bag)) {
            var contents = KotomkaItem.contents(bag);
            for (int i = 0; i < SIZE; i++) storage.setItem(i, contents.get(i));
        }
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(storage, row * 9 + col, 8 + col * 18, 18 + row * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return allowed(stack); }
            });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 85 + row * 18));
        for (int col = 0; col < 9; col++) {
            final boolean locked = source == col;
            addSlot(new Slot(inv, col, 8 + col * 18, 143) {
                @Override public boolean mayPickup(Player player) { return !locked; }
                @Override public boolean mayPlace(ItemStack stack) { return !locked; }
            });
        }
    }

    @Override public boolean stillValid(Player player) {
        if (player.level().isClientSide) return true;
        return player == inventory.player && player.isAlive() && !player.isSpectator()
                && KotomkaItem.isBag(bag) && source(inventory, source) == bag
                && (source < 0 || inventory.selected == source);
    }

    private boolean locked(int slot) { return source >= 0 && slot == SIZE + 27 + source; }

    private void save(Player player) {
        if (player.level().isClientSide || !stillValid(player)) return;
        NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) items.set(i, storage.getItem(i).copy());
        bag.set(ItemState.KOTOMKA_CONTENTS.get(), ItemContainerContents.fromItems(items));
        inventory.setChanged();
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (!stillValid(player) || locked(slot)) return;
        if (type == ClickType.CLONE && !player.isCreative()) return;
        if (type == ClickType.SWAP && (source >= 0 && button == source || source == OFFHAND && button == 40)) return;
        super.clicked(slot, button, type, player);
        save(player);
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size() || locked(index)) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < SIZE) {
            if (!moveItemStackTo(stack, SIZE, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!allowed(stack) || !moveItemStackTo(stack, 0, SIZE, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        save(player);
        return original;
    }

    // Every successful transaction is persisted immediately; never flush an old snapshot on close.
}
