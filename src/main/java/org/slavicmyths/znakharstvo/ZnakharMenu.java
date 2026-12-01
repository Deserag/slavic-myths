package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;

public final class ZnakharMenu extends AbstractContainerMenu {
    private static final int PLAYER = 14;
    private final Player owner;
    private final BlockPos pos;
    private final SimpleContainer inputs = new SimpleContainer(13);
    private final SimpleContainer result = new SimpleContainer(1);
    public int selected;
    public ZnakharMenu(int id, Inventory inv, BlockPos pos) {
        super(ZnakharContent.MENU.get(), id); this.owner = inv.player; this.pos = pos;
        addDataSlot(new DataSlot() { public int get() { return selected; } public void set(int i) { selected = i; } });
        for (int i=0;i<9;i++) addSlot(new Slot(inputs,i,80+i%3*18,40+i/3*18));
        for (int i=0;i<4;i++) addSlot(new Slot(inputs,i+9,21+i%2*18,40+i/2*18));
        addSlot(new Slot(result,0,169,58) { @Override public boolean mayPlace(ItemStack s) { return false; } });
        for (int row=0;row<3;row++) for (int col=0;col<9;col++) addSlot(new Slot(inv,9+row*9+col,43+col*18,167+row*18));
        for (int col=0;col<9;col++) addSlot(new Slot(inv,col,43+col*18,225));
    }
    public ZnakharRecipes.Recipe recipe() { return ZnakharRecipes.all().get(Math.max(0,Math.min(selected,ZnakharRecipes.all().size()-1))); }
    @Override public boolean stillValid(Player player) { return player.isAlive() && player.distanceToSqr(pos.getCenter()) <= 64 && player.level().getBlockState(pos).is(ZnakharContent.TABLE.get()); }
    private boolean matches(List<ZnakharRecipes.Part> parts, int first, int end, boolean exactTypes) {
        Map<String,Integer> needed = new HashMap<>();
        for (var p : parts) needed.merge(p.id(),p.count(),Integer::sum);
        Map<String,Integer> have = new HashMap<>();
        for (int i=first;i<end;i++) {
            ItemStack s=inputs.getItem(i);
            if (s.isEmpty()) continue;
            String id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            if (exactTypes && !needed.containsKey(id)) return false;
            have.merge(id,s.getCount(),Integer::sum);
        }
        return needed.entrySet().stream().allMatch(e -> have.getOrDefault(e.getKey(),0)>=e.getValue());
    }
    public boolean ready() {
        var r=recipe(); ItemStack made=r.result(), current=result.getItem(0);
        return matches(r.input(),0,9,true)&&matches(r.catalysts(),9,13,false)&&
            (current.isEmpty()||(ItemStack.isSameItemSameComponents(current,made)&&current.getCount()+made.getCount()<=current.getMaxStackSize()));
    }
    @Override public boolean clickMenuButton(Player player,int action) {
        if (player.level().isClientSide || !stillValid(player)) return false;
        int n=ZnakharRecipes.all().size();
        if (action==1) selected=(selected+n-1)%n;
        else if (action==2) selected=(selected+1)%n;
        else if (action==0) {
            if (!ready()) return false;
            var r=recipe();
            for (var part:r.input()) {
                int remaining=part.count();
                for (int i=0;i<9 && remaining>0;i++) if (part.matches(inputs.getItem(i))) {
                    int take=Math.min(remaining,inputs.getItem(i).getCount());
                    inputs.removeItem(i,take);remaining-=take;
                }
            }
            ItemStack made=r.result(), current=result.getItem(0);
            if (current.isEmpty()) result.setItem(0,made); else { current.grow(made.getCount());result.setChanged(); }
        } else return false;
        broadcastChanges();return true;
    }
    @Override public ItemStack quickMoveStack(Player player,int index) {
        if (index<0||index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        boolean moved=index<PLAYER?moveItemStackTo(stack,PLAYER,slots.size(),true):moveItemStackTo(stack,0,9,false);
        if(!moved)return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(player,copy);return copy;
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if(!player.level().isClientSide){clearContainer(player,inputs);clearContainer(player,result);}
    }
}
