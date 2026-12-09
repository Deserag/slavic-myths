package org.slavicmyths.znakharstvo;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;

public final class ZnakharMenu extends AbstractContainerMenu {
    private static final int PLAYER = 14;
    public static final int SELECT_RECIPE = 100;
    private static final int MAIN_INVENTORY = 36;
    private final Player owner;
    private final BlockPos pos;
    private final SimpleContainer inputs = new SimpleContainer(13);
    private final SimpleContainer result = new SimpleContainer(1);
    public int selected;
    public ZnakharMenu(int id, Inventory inv, BlockPos pos) {
        super(ZnakharContent.MENU.get(), id); this.owner = inv.player; this.pos = pos;
        addDataSlot(new DataSlot() { public int get() { return selected; } public void set(int i) { selected = i; } });
        for (int i=0;i<9;i++) addSlot(new Slot(inputs,i,90+i%3*18,43+i/3*18));
        for (int i=0;i<4;i++) addSlot(new Slot(inputs,i+9,32,37+i*18));
        addSlot(new Slot(result,0,182,61) { @Override public boolean mayPlace(ItemStack s) { return false; } });
        for (int row=0;row<3;row++) for (int col=0;col<9;col++) addSlot(new Slot(inv,9+row*9+col,32+col*18,149+row*18));
        for (int col=0;col<9;col++) addSlot(new Slot(inv,col,32+col*18,207));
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
    public boolean ready() { return ready(recipe()); }
    private boolean ready(ZnakharRecipes.Recipe r) {
        if(!ZnakharRecipes.station(r).isEmpty()||!ZnakharRecipes.valid(r))return false;
        ItemStack made=preparedResult(r), current=result.getItem(0);
        if(made.isEmpty())return false;
        return matches(r.input(),0,9,true)&&matches(r.catalysts(),9,13,false)&&r.catalysts().stream().allMatch(this::usableCatalyst)&&
            (current.isEmpty()||(ItemStack.isSameItemSameComponents(current,made)&&current.getCount()+made.getCount()<=current.getMaxStackSize()));
    }
    // A transfer is planned against copies; no real stack changes on an impossible recipe.
    private record FillPlan(ItemStack[] grid,ItemStack[] inventory){}
    private static boolean eligiblePart(ZnakharRecipes.Recipe r,ZnakharRecipes.Part part,ItemStack stack,boolean catalyst){
        if(!part.matches(stack))return false;
        if(catalyst&&r.id().equals("doll_bound")&&part.id().equals("slavicmyths:znakhar_ritual_needle")&&!ZnakharDolls.hasSample(stack))return false;
        return !catalyst||part.mode()!=ZnakharRecipes.CatalystMode.DAMAGE
            ||stack.isDamageableItem()&&stack.getMaxDamage()-stack.getDamageValue()>=part.count();
    }
    private static boolean transferPart(ZnakharRecipes.Recipe r,ZnakharRecipes.Part part,boolean catalyst,
            ItemStack[] pool,ItemStack[] grid,int begin,int end){
        int need=catalyst&&part.mode()==ZnakharRecipes.CatalystMode.DAMAGE?1:part.count();
        for(int i=0;i<pool.length&&need>0;i++){
            ItemStack from=pool[i];
            if(!eligiblePart(r,part,from,catalyst))continue;
            for(int j=begin;j<end&&need>0&&!from.isEmpty();j++){
                ItemStack to=grid[j];
                if(!to.isEmpty()&&!ItemStack.isSameItemSameComponents(to,from))continue;
                int take=Math.min(need,Math.min(from.getCount(),from.getMaxStackSize()-to.getCount()));
                if(take<=0)continue;
                if(to.isEmpty())grid[j]=from.copyWithCount(take);else to.grow(take);
                from.shrink(take);need-=take;
            }
        }
        return need==0;
    }
    private static boolean returnToInventory(ItemStack from,ItemStack[] inv){
        if(from.isEmpty())return true;
        for(int i=0;i<inv.length&&!from.isEmpty();i++){
            ItemStack to=inv[i];
            if(to.isEmpty()||!ItemStack.isSameItemSameComponents(to,from))continue;
            int n=Math.min(from.getCount(),to.getMaxStackSize()-to.getCount());
            if(n>0){to.grow(n);from.shrink(n);}
        }
        for(int i=0;i<inv.length&&!from.isEmpty();i++){
            if(!inv[i].isEmpty())continue;
            int n=Math.min(from.getCount(),from.getMaxStackSize());
            inv[i]=from.copyWithCount(n);from.shrink(n);
        }
        return from.isEmpty();
    }
    private FillPlan plan(ZnakharRecipes.Recipe r){
        if(!ZnakharRecipes.station(r).isEmpty()||!ZnakharRecipes.valid(r))return null;
        ItemStack[] pool=new ItemStack[13+MAIN_INVENTORY],grid=new ItemStack[13];
        Arrays.fill(grid,ItemStack.EMPTY);
        for(int i=0;i<13;i++)pool[i]=inputs.getItem(i).copy();
        for(int i=0;i<MAIN_INVENTORY;i++)pool[13+i]=owner.getInventory().getItem(i).copy();
        // Allocate special catalysts first, so an ordinary demand cannot consume them.
        for(var part:r.catalysts())if(!transferPart(r,part,true,pool,grid,9,13))return null;
        for(var part:r.input())if(!transferPart(r,part,false,pool,grid,0,9))return null;
        ItemStack[] inv=Arrays.copyOfRange(pool,13,pool.length);
        for(int i=0;i<13;i++)if(!returnToInventory(pool[i],inv))return null;
        return new FillPlan(grid,inv);
    }
    public boolean canFill(ZnakharRecipes.Recipe r){return ready(r)||plan(r)!=null;}
    private void select(Player player,int index){
        selected=index;
        var r=recipe();
        if(ready(r)||!getCarried().isEmpty())return;
        FillPlan p=plan(r);if(p==null)return;
        for(int i=0;i<13;i++)inputs.setItem(i,p.grid()[i]);
        for(int i=0;i<MAIN_INVENTORY;i++)player.getInventory().setItem(i,p.inventory()[i]);
        player.getInventory().setChanged();
        inputs.setChanged();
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
        if(action>=SELECT_RECIPE&&action-SELECT_RECIPE<n){
            select(player,action-SELECT_RECIPE);
        } else if (action==1||action==2) {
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
            if(player instanceof net.minecraft.server.level.ServerPlayer p)org.slavicmyths.progression.RegionalAdvancements.craftedZnakhar(p,r.id());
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
