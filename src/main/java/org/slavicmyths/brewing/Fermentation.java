package org.slavicmyths.brewing;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import org.slavicmyths.kitchen.KitchenTile;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
/** Per-vessel state; no manager, unloaded blocks cannot age. Legacy NBT is unchanged. */
public final class Fermentation {
 public String beverage="";public int age,servings;private java.util.UUID starter;private boolean journeyAwarded;
 public void completed(net.minecraft.server.level.ServerLevel world){if(!journeyAwarded&&starter!=null&&active()&&BrewRules.quality(age).equals("ready")&&(java.util.Arrays.asList(Brewing.BEERS).contains(beverage)||DrinkCatalog.get(beverage)!=null&&DrinkCatalog.get(beverage).kind()==DrinkCatalog.Kind.BEER)){journeyAwarded=org.slavicmyths.progression.AdvancementJourney.beerReady(world,starter,beverage);}}
 public boolean active(){return servings>0;}

    public enum AgeStep {
        IDLE, ADVANCED, QUALITY_CHANGED
    }

    /** Advance an active loaded vessel by exactly one tick; caller owns dirty marking and world effects. */
    public AgeStep advanceAge() {
        if (!active() || age >= BrewRules.MAX_AGE_TICKS) {
            return AgeStep.IDLE;
        }
        String before = BrewRules.quality(age);
        age++;
        return before.equals(BrewRules.quality(age)) ? AgeStep.ADVANCED : AgeStep.QUALITY_CHANGED;
    }

 public void save(CompoundTag n){if(active()){CompoundTag b=new CompoundTag();b.putString("Beverage",beverage);b.putInt("Age",age);b.putInt("Servings",servings);if(starter!=null)b.putUUID("JourneyStarter",starter);b.putBoolean("JourneyAwarded",journeyAwarded);n.put("Fermentation",b);}}
 public void load(CompoundTag n){var ids=new java.util.HashSet<>(Brewing.BATCHES.values());for(var d:DrinkCatalog.ALL)if(d.fermented())ids.add(d.id());load(n,ids);}
 void load(CompoundTag n,java.util.Collection<String> beverages){CompoundTag b=n.getCompound("Fermentation");starter=b.hasUUID("JourneyStarter")?b.getUUID("JourneyStarter"):null;journeyAwarded=b.getBoolean("JourneyAwarded");beverage=b.getString("Beverage");age=Math.max(0,Math.min(BrewRules.MAX_AGE_TICKS,b.getInt("Age")));servings=Math.max(0,Math.min(8,b.getInt("Servings")));if(!beverages.contains(beverage)){servings=0;beverage="";}}
 public boolean interact(BlockEntity tile,Player p,InteractionHand hand,boolean allowStart){ItemStack held=p.getItemInHand(hand);String batch=DrinkCatalog.batchBeverage(held);
  if(!active()){if(!allowStart||batch==null||!((Container)tile).isEmpty())return false;if(!p.level().isClientSide){beverage=batch;age=0;servings=DrinkCatalog.servings(batch);starter=p instanceof net.minecraft.server.level.ServerPlayer sp&&org.slavicmyths.progression.AdvancementMilestones.eligible(sp)?p.getUUID():null;journeyAwarded=false;held.consume(1,p);tile.setChanged();}return true;}
  if(!p.level().isClientSide){String container=Brewing.key(held),q=BrewRules.quality(age),b=q.equals("spoiled")?"spoiled_brew":beverage;int n=BrewRules.pourCount(container,BeverageItem.pitcherAllowed(beverage),BeverageItem.mugAllowed(beverage),servings);
   if(n>0){ItemStack out=BeverageItem.filled(b,q,container,n);held.shrink(1);servings-=n;if(servings==0)beverage="";tile.setChanged();BeverageItem.obtained(p,out);KitchenTile.give(p,out);}else p.displayClientMessage(Component.translatable("brewing.slavicmyths.status",Component.translatable("brewing.slavicmyths."+q),servings),true);
  }return true;
 }
 /** Preserve every remaining serving when either vessel is broken. Clear before spawning. */
 public void dropAll(BlockEntity tile){String b=BrewRules.quality(age).equals("spoiled")?"spoiled_brew":beverage,q=BrewRules.quality(age);int count=servings;servings=0;beverage="";age=0;for(int i=0;i<count;i++)Block.popResource(tile.getLevel(),tile.getBlockPos(),BeverageItem.filled(b,q,BeverageItem.mugAllowed(b)?"wooden_mug":"dark_bottle",1));}
}
