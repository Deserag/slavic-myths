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
        for (int row=0;row<3;row++) for (int col=0;col<9;col++) addSlot(new Slot(inv,9+row*9+col,43+col*18,151+row*18));
        for (int col=0;col<9;col++) addSlot(new Slot(inv,col,43+col*18,209));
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
        var r=recipe(); if(!ZnakharRecipes.station(r).isEmpty())return false;
        ItemStack made=preparedResult(r), current=result.getItem(0);
        if(made.isEmpty())return false;
        return matches(r.input(),0,9,true)&&matches(r.catalysts(),9,13,false)&&r.catalysts().stream().allMatch(this::usableCatalyst)&&
            (current.isEmpty()||(ItemStack.isSameItemSameComponents(current,made)&&current.getCount()+made.getCount()<=current.getMaxStackSize()));
    }
    private ItemStack sampledNeedle(){
        for(int i=9;i<13;i++)if(inputs.getItem(i).is(ZnakharContent.item("ritual_needle"))&&ZnakharDolls.hasSample(inputs.getItem(i)))return inputs.getItem(i);
        return ItemStack.EMPTY;
    }
    private ItemStack preparedResult(ZnakharRecipes.Recipe recipe){
        if(!recipe.id().equals("doll_bound"))return recipe.result();
        ItemStack needle=sampledNeedle();
        return needle.isEmpty()?ItemStack.EMPTY:ZnakharDolls.bound(recipe.result(),needle);
    }
    private boolean usableCatalyst(ZnakharRecipes.Part part) {
        if(part.mode()!=ZnakharRecipes.CatalystMode.DAMAGE)return true;
        for(int i=9;i<13;i++){
            ItemStack s=inputs.getItem(i);
            if(part.matches(s)&&s.isDamageableItem()&&s.getMaxDamage()-s.getDamageValue()>=part.count())return true;
        }
        return false;
    }
    private void spendCatalyst(Player player,ZnakharRecipes.Part part) {
        if(part.mode()==ZnakharRecipes.CatalystMode.KEEP)return;
        int remaining=part.count();
        for(int i=9;i<13&&remaining>0;i++){
            ItemStack s=inputs.getItem(i);
            if(!part.matches(s))continue;
            if(part.mode()==ZnakharRecipes.CatalystMode.DAMAGE){
                if(!s.isDamageableItem()||s.getMaxDamage()-s.getDamageValue()<remaining)continue;
                int damage=s.getDamageValue()+remaining;
                if(damage>=s.getMaxDamage())inputs.setItem(i,ItemStack.EMPTY);else s.setDamageValue(damage);
                inputs.setChanged();return;
            }
            int take=Math.min(remaining,s.getCount());
            for(int j=0;j<take;j++)giveRemainder(player,s);
            inputs.removeItem(i,take);remaining-=take;
        }
    }
    private static void giveRemainder(Player player,ItemStack s){
        ItemStack rem=s.getCraftingRemainingItem();
        if(!rem.isEmpty()&&!player.getInventory().add(rem))player.drop(rem,false);
    }
    @Override public boolean clickMenuButton(Player player,int action) {
        if (player.level().isClientSide || !stillValid(player)) return false;
        int n=ZnakharRecipes.all().size();
        if (action==1||action==2) {
            int category=ZnakharRecipes.category(recipe()), step=action==1?-1:1;
            for(int i=1;i<=n;i++){int candidate=Math.floorMod(selected+i*step,n);if(ZnakharRecipes.category(ZnakharRecipes.all().get(candidate))==category){selected=candidate;break;}}
        } else if(action==3){
            int category=(ZnakharRecipes.category(recipe())+1)%ZnakharRecipes.CATEGORIES.size();
            for(int i=0;i<n;i++)if(ZnakharRecipes.category(ZnakharRecipes.all().get(i))==category){selected=i;break;}
        } else if (action==0) {
            if (!ready()) return false;
            var r=recipe();
            ItemStack made=preparedResult(r);
            if(made.isEmpty())return false;
            if(r.id().equals("doll_bound"))ZnakharDolls.clearSample(sampledNeedle());
            for (var part:r.input()) {
                int remaining=part.count();
                for (int i=0;i<9 && remaining>0;i++) if (part.matches(inputs.getItem(i))) {
                    int take=Math.min(remaining,inputs.getItem(i).getCount());
                    for(int j=0;j<take;j++)giveRemainder(player,inputs.getItem(i));
                    inputs.removeItem(i,take);remaining-=take;
                }
            }
            for(var catalyst:r.catalysts())spendCatalyst(player,catalyst);
            ItemStack current=result.getItem(0);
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
