package org.slavicmyths.woodcarving;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slavicmyths.rpg.RpgMenu;

public final class WoodcarvingMenu extends AbstractContainerMenu {
    public static final DeferredHolder<MenuType<?>, MenuType<WoodcarvingMenu>> TYPE =
            RpgMenu.MENUS.register("woodcarving", () -> IMenuTypeExtension.create((id, inv, buf) -> new WoodcarvingMenu(id, inv, buf.readBlockPos())));
    public static void register() {}
    private final BlockPos pos;
    private final Player owner;
    private final SimpleContainer output = new SimpleContainer(1);
    private final DataSlot selected = DataSlot.standalone();
    private final SimpleContainer input = new SimpleContainer(1) {
        @Override public void setChanged() {
            super.setChanged();
            if (owner != null && !owner.level().isClientSide) refresh();
        }
    };
    private boolean closing;
    public WoodcarvingMenu(int id, Inventory inv, BlockPos pos) {
        super(TYPE.get(), id);
        this.pos = pos;
        this.owner = inv.player;
        selected.set(-1);
        addDataSlot(selected);
        addSlot(new Slot(input,0,20,45) {
            @Override public boolean mayPlace(ItemStack stack) { return Woodcarving.accepts(stack); }
        });
        addSlot(new Slot(output,0,143,45) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player player) { return stillValid(player) && validResult(); }
            @Override public void onTake(Player player, ItemStack stack) {
                if (!player.level().isClientSide && stillValid(player) && Woodcarving.accepts(input.getItem(0))) {
                    input.removeItem(0,1);
                    player.level().playSound(null,pos,SoundEvents.WOOD_BREAK,SoundSource.BLOCKS,.45F,1.3F);
                    refresh();
                }
                super.onTake(player,stack);
            }
        });
        for (int row=0; row<3; row++) for (int col=0; col<9; col++)
            addSlot(new Slot(inv,9+row*9+col,8+col*18,96+row*18));
        for (int col=0; col<9; col++) addSlot(new Slot(inv,col,8+col*18,154));
    }
    public int selection() { return selected.get(); }
    public ItemStack preview(int index) { return Woodcarving.result(input.getItem(0),index); }
    private boolean validResult() {
        ItemStack expected = preview(selected.get());
        ItemStack actual = output.getItem(0);
        return !expected.isEmpty() && actual.getCount()==1 && ItemStack.isSameItemSameComponents(expected,actual);
    }
    private void refresh() {
        if (closing) return;
        if (!Woodcarving.accepts(input.getItem(0))) selected.set(-1);
        output.setItem(0,preview(selected.get()));
        broadcastChanges();
    }
    @Override public boolean stillValid(Player player) {
        return player.isAlive() && player.distanceToSqr(pos.getCenter())<=64 && player.level().getBlockState(pos).is(Woodcarving.BENCH.get());
    }
    @Override public boolean clickMenuButton(Player player, int action) {
        if (!(player instanceof ServerPlayer) || !stillValid(player) || preview(action).isEmpty()) return false;
        selected.set(action);
        refresh();
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index<0 || index>=slots.size() || !stillValid(player)) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), copy = stack.copy();
        if (index==1) {
            if (!moveItemStackTo(stack,2,slots.size(),true)) return ItemStack.EMPTY;
            slot.set(ItemStack.EMPTY);
            slot.onTake(player,copy);
            return copy;
        }
        boolean moved = index==0 ? moveItemStackTo(stack,2,slots.size(),true)
                : Woodcarving.accepts(stack) ? moveItemStackTo(stack,0,1,false) : false;
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player,copy);
        return copy;
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            closing = true;
            output.clearContent();
            clearContainer(player,input);
        }
    }
}
