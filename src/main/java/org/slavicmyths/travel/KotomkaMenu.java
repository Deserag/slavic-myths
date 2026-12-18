package org.slavicmyths.travel;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.rpg.RpgMenu;

/** The held stack is the sole persistent owner. Never restore a detached snapshot on close. */
public final class KotomkaMenu extends AbstractContainerMenu {
    public static final DeferredHolder<MenuType<?>, MenuType<KotomkaMenu>> TYPE =
            RpgMenu.MENUS.register("kotomka", () -> IMenuTypeExtension.create(
                    (id, inventory, buffer) -> new KotomkaMenu(id, inventory,
                            buffer.readBoolean() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND)));
    private static final int CAPACITY = KotomkaItem.CAPACITY;
    private static final int HOTBAR_START = CAPACITY + 27;

    private final Inventory inventory;
    private final InteractionHand hand;
    private final int selected;
    private final ItemStack ownerStack;
    private final SimpleContainer storage;
    private boolean loading = true;

    public static void register() { }

    public static void open(ServerPlayer player, InteractionHand hand) {
        player.openMenu(new SimpleMenuProvider((id, inventory, ignored) -> new KotomkaMenu(id, inventory, hand),
                Component.translatable("container.slavicmyths.kotomka")),
                buffer -> buffer.writeBoolean(hand == InteractionHand.OFF_HAND));
    }

    public KotomkaMenu(int id, Inventory inventory, InteractionHand hand) {
        super(TYPE.get(), id);
        this.inventory = inventory;
        this.hand = hand;
        this.selected = inventory.selected;
        this.ownerStack = inventory.player.getItemInHand(hand);
        this.storage = new SimpleContainer(CAPACITY) {
            @Override public void setChanged() {
                super.setChanged();
                if (!loading) persist();
            }
        };
        // The client receives the slots from the server. It never writes to the item.
        if (!inventory.player.level().isClientSide) {
            var items = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
            ownerStack.getOrDefault(ItemState.KOTOMKA_CONTENTS.get(), ItemContainerContents.EMPTY).copyInto(items);
            for (int i = 0; i < CAPACITY; i++) storage.setItem(i, items.get(i));
        }
        loading = false;
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(storage, row * 9 + col, 8 + col * 18, 18 + row * 18) {
                @Override public boolean mayPlace(ItemStack stack) { return allowed(stack); }
            });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 85 + row * 18));
        for (int col = 0; col < 9; col++) {
            boolean locked = hand == InteractionHand.MAIN_HAND && col == selected;
            addSlot(new Slot(inventory, col, 8 + col * 18, 143) {
                @Override public boolean mayPickup(Player player) { return !locked; }
                @Override public boolean mayPlace(ItemStack stack) { return !locked; }
            });
        }
    }

    public static boolean allowed(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().canFitInsideContainerItems()
                && !(stack.getItem() instanceof KotomkaItem);
    }

    private boolean ownsStack(Player player) {
        return player == inventory.player && player.isAlive()
                && player.getItemInHand(hand) == ownerStack
                && ownerStack.getItem() instanceof KotomkaItem && ownerStack.getCount() == 1
                && (hand == InteractionHand.OFF_HAND || inventory.selected == selected);
    }

    @Override public boolean stillValid(Player player) {
        return player.level().isClientSide || ownsStack(player);
    }

    private void persist() {
        if (loading || inventory.player.level().isClientSide || !ownsStack(inventory.player)) return;
        var items = NonNullList.withSize(CAPACITY, ItemStack.EMPTY);
        for (int i = 0; i < CAPACITY; i++) items.set(i, storage.getItem(i).copy());
        ownerStack.set(ItemState.KOTOMKA_CONTENTS.get(), ItemContainerContents.fromItems(items));
        inventory.setChanged();
    }

    @Override public void clicked(int slot, int button, ClickType type, Player player) {
        if (!stillValid(player)) return;
        if (hand == InteractionHand.MAIN_HAND && slot == HOTBAR_START + selected) return;
        if (type == ClickType.SWAP && (button == 40 ||
                (hand == InteractionHand.MAIN_HAND && button == selected))) return;
        super.clicked(slot, button, type, player);
        persist();
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), original = stack.copy();
        if (index < CAPACITY) {
            if (!moveItemStackTo(stack, CAPACITY, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!allowed(stack) || !moveItemStackTo(stack, 0, CAPACITY, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        persist();
        return original;
    }

    // AbstractContainerMenu returns any carried stack on close. Contents were persisted on mutation.
    @Override public void removed(Player player) {
        super.removed(player);
    }
}
