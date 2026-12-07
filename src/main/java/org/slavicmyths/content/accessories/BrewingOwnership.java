package org.slavicmyths.content.accessories;
import org.slavicmyths.content.accessories.PeacefulAccessories;
import org.slavicmyths.content.accessories.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.Level;

/** Conservative one-batch ownership. Automation, another player's changes and reload invalidate a claim. */
public final class BrewingOwnership {
    private record Batch(UUID player,List<ItemStack> inputs){}
    public record Attempt(ItemStack ingredient,List<ItemStack> before,boolean save){}
    private static final Map<BrewingStandBlockEntity,Batch> batches=new WeakHashMap<>();
    public static List<ItemStack> snapshot(BrewingStandBlockEntity stand){
        List<ItemStack> s=new ArrayList<>();for(int i=0;i<4;i++)s.add(stand.getItem(i).copy());return s;
    }
    private static boolean same(List<ItemStack> a,List<ItemStack> b){for(int i=0;i<4;i++)if(!ItemStack.matches(a.get(i),b.get(i)))return false;return true;}
    public static void changed(ServerPlayer p,BrewingStandBlockEntity stand,List<ItemStack> before){
        var after=snapshot(stand);if(same(before,after))return;
        var old=batches.remove(stand);
        if(!PeacefulAccessories.wears(p,"alchemist_headband")||p.isCreative()||p.isSpectator()||after.get(3).isEmpty())return;
        var a=before.get(3);var b=after.get(3);
        boolean added=!ItemStack.isSameItemSameComponents(a,b)||b.getCount()>a.getCount();
        if(added||old!=null&&old.player.equals(p.getUUID())&&same(old.inputs,before))batches.put(stand,new Batch(p.getUUID(),after));
    }
    public static void validate(BrewingStandBlockEntity stand){
        var b=batches.get(stand);if(b!=null&&!same(b.inputs,snapshot(stand)))batches.remove(stand);
    }
    public static Attempt start(Level level,BlockPos pos){
        if(!(level instanceof ServerLevel l)||!(l.getBlockEntity(pos) instanceof BrewingStandBlockEntity stand))return null;
        var batch=batches.remove(stand);if(batch==null||!same(batch.inputs,snapshot(stand)))return null;
        var p=l.getServer().getPlayerList().getPlayer(batch.player);
        if(p==null||p.level()!=l||p.distanceToSqr(pos.getCenter())>64||p.isCreative()||p.isSpectator()||!PeacefulAccessories.wears(p,"alchemist_headband"))return null;
        var reagent=stand.getItem(3).copy();if(reagent.isEmpty()||reagent.hasCraftingRemainingItem())return null;
        return new Attempt(reagent,snapshot(stand),p.getRandom().nextFloat()<.15F);
    }
    public static void finish(Level level,BlockPos pos,Attempt a){
        if(a==null||!a.save||!(level.getBlockEntity(pos) instanceof BrewingStandBlockEntity stand))return;
        boolean changed=false;for(int i=0;i<3;i++)if(!ItemStack.matches(a.before.get(i),stand.getItem(i)))changed=true;
        var current=stand.getItem(3);
        if(!changed||current.getCount()!=a.ingredient.getCount()-1||!current.isEmpty()&&!ItemStack.isSameItemSameComponents(a.ingredient,current))return;
        if(current.isEmpty())stand.setItem(3,a.ingredient.copyWithCount(1));else{current.grow(1);stand.setChanged();}
    }
    private BrewingOwnership(){}
}
