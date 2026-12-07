package org.slavicmyths.village;

import java.util.*;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.entity.animal.*;
import org.slavicmyths.husbandry.*;
import net.minecraft.tags.FluidTags;

/** Native WORK behavior; MoveToTargetSink owns all movement. No replacement Brain or tick event. */
public final class VillageWork extends Behavior<Villager> {
    private final VillageWorkNavigation navigation=new VillageWorkNavigation();
    private final VillageWorkPlanner planner=new VillageWorkPlanner(navigation);
    private final VillageWorkSession session=new VillageWorkSession();
    public VillageWork(){super(ImmutableMap.of(MemoryModuleType.JOB_SITE,MemoryStatus.VALUE_PRESENT,MemoryModuleType.WALK_TARGET,MemoryStatus.VALUE_ABSENT),WorkLimits.TRAVEL_TIMEOUT+120);}
    public static WorkState state(Villager v){return v.getData(VillageRoles.WORK_STATE);}
    public static boolean eligible(ServerLevel level,Villager v){return v.isAlive()&&!v.isBaby()&&!v.isTrading()&&!v.isSleeping()&&v.getVillagerData().getProfession()!=VillagerProfession.NONE&&v.getVillagerData().getProfession()!=VillagerProfession.NITWIT
        &&v.getBrain().isActive(Activity.WORK)&&!v.getBrain().isActive(Activity.PANIC)&&!v.getBrain().isActive(Activity.RAID)&&!v.getBrain().isActive(Activity.PRE_RAID)&&!v.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);}
    static boolean grief(ServerLevel level,Villager v){return net.neoforged.neoforge.event.EventHooks.canEntityGrief(level,v);}
    @Override protected boolean checkExtraStartConditions(ServerLevel level,Villager v){return planner.select(level,v);}
    @Override protected void start(ServerLevel level,Villager v,long now){session.start(v,now,planner.target(),navigation.approach(),planner.task());}
    @Override protected boolean canStillUse(ServerLevel level,Villager v,long now){return eligible(level,v)&&planner.target()!=null&&level.hasChunkAt(planner.target())&&VillageWorkNavigation.validJob(level,v,planner.anchor())&&now-session.began()<WorkLimits.TRAVEL_TIMEOUT+(planner.task().equals("FISH")?120:0)&&(!planner.task().equals("FISH")||VillageWorkNavigation.fishingSpot(level,planner.target()));}
    @Override protected void tick(ServerLevel level,Villager v,long now){if(!canStillUse(level,v,now)){doStop(level,v,now);return;}
        if(planner.animal()!=null){if(!planner.animal().isAlive()||!v.hasLineOfSight(planner.animal())||v.distanceToSqr(planner.animal())>WorkLimits.INTERACTION_DISTANCE_SQUARED)return;}else if(planner.task().equals("FARM_APPROACH")?v.distanceToSqr(planner.target().getCenter())>=1:!VillageWorkNavigation.close(v,planner.target()))return;
        if(planner.task().equals("FARM_APPROACH")){doStop(level,v,now);return;}
        if(planner.task().equals("FISH")&&!session.fishingReady(v,now))return;
        WorkState s=state(v);String result="NONE";
        if(planner.task().equals("DEPOSIT")||planner.task().equals("EXTRACT")){
            // Type, loaded chunk, proximity and real contents rechecked at the point of transaction.
            if(!(level.getBlockEntity(planner.target()) instanceof SettlementChest chest)){s.storage=null;result="NO_STORAGE";}
            else if(planner.task().equals("DEPOSIT")){result="STORAGE_FULL";for(int i=0;i<v.getInventory().getContainerSize();i++){int n=VillageWorkPlanner.depositCount(v,i);if(n==0)continue;ItemStack clean=WorkPolicy.clean(v.getInventory().getItem(i).copyWithCount(n));var copy=InventoryTransactions.snapshot(chest);if(InventoryTransactions.insert(copy,clean,chest.getMaxStackSize())){v.getInventory().removeItem(i,n);InventoryTransactions.commit(chest,copy);result="DEPOSITED";break;}}}
            else {result="NO_INPUT";int taken=0;for(int i=0;i<chest.getContainerSize()&&taken<4;i++){ItemStack stack=chest.getItem(i);int wanted=WorkPolicy.wanted(v,stack);if(wanted>0&&InventoryTransactions.transfer(chest,i,v.getInventory(),Math.min(wanted,stack.getCount()))){taken++;result="EXTRACTED";}}}
        }else if(planner.task().equals("FISH")){
            int rod=VillageWorkPlanner.findItem(v,Items.FISHING_ROD);if(rod<0)result="NO_INPUT";else {ItemStack catchStack=WorkPolicy.harvest(new ItemStack(org.slavicmyths.water.WaterFishing.fish(level,planner.target(),v.getRandom())));
                if(InventoryTransactions.canInsert(v.getInventory(),catchStack)){v.getInventory().addItem(catchStack);damage(v,rod);s.nextFishing=now+6000;result="CAUGHT";}else result="PERSONAL_INVENTORY_FULL";}
        }else if(planner.task().equals("SHEAR")&&planner.animal() instanceof Sheep sheep){
            int shears=VillageWorkPlanner.findItem(v,Items.SHEARS);if(shears<0)result="NO_INPUT";else if(!grief(level,v))result="MOB_GRIEFING_DISABLED";else if(sheep.readyForShearing()){
                // Vanilla shearing event/loot with actual wool item entities, then native inventory capacity.
                Set<java.util.UUID> before=new HashSet<>();for(var item:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,sheep.getBoundingBox().inflate(2)))before.add(item.getUUID());
                sheep.shear(net.minecraft.sounds.SoundSource.NEUTRAL);damage(v,shears);
                for(var item:level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,sheep.getBoundingBox().inflate(2)))if(!before.contains(item.getUUID())&&item.getItem().is(net.minecraft.tags.ItemTags.WOOL))item.setItem(WorkPolicy.harvest(item.getItem()));result="SHEARED";
            }
        }else if(planner.task().equals("TEND")&&planner.animal()!=null){
            if(!grief(level,v))result="MOB_GRIEFING_DISABLED";else if(planner.animal() instanceof YardAnimal y&&y.eggReady()&&InventoryTransactions.canInsert(v.getInventory(),y.egg())){v.getInventory().addItem(y.egg());y.resetEgg();result="COLLECTED";}
            else {result="NO_INPUT";for(int i=0;i<v.getInventory().getContainerSize();i++){ItemStack food=v.getInventory().getItem(i);if(planner.animal().isFood(food)&&(planner.animal().isBaby()||planner.animal().getHealth()<planner.animal().getMaxHealth())){planner.animal().heal(2);if(planner.animal().isBaby())planner.animal().ageUp(20,true);v.getInventory().removeItem(i,1);if(planner.animal() instanceof YardAnimal y)y.eatAnimation();result="FED";break;}}}
        }else if(planner.task().equals("GATHER")){
            var block=level.getBlockState(planner.target());if(!grief(level,v))result="MOB_GRIEFING_DISABLED";
            else if(block.getBlock() instanceof org.slavicmyths.garden.PerennialBush bush&&block.getValue(org.slavicmyths.garden.PerennialBush.PHASE)==4){
                int min=bush.kind<3?2:1,max=bush.kind==1?5:bush.kind<3?4:3;ItemStack berries=new ItemStack(org.slavicmyths.garden.Gardens.berry(bush.kind),min+v.getRandom().nextInt(max-min+1));
                if(!InventoryTransactions.canInsert(v.getInventory(),berries))result="PERSONAL_INVENTORY_FULL";else if(bush.growTo(level,planner.target(),1)){v.getInventory().addItem(berries);result="GATHERED";}
            }else result="NO_VALID_TARGET";
        }else if(planner.task().equals("WORKSTATION"))result=grief(level,v)?VillageProduction.process(level,v,level.getBlockEntity(planner.target())):"MOB_GRIEFING_DISABLED";
        s.actions++;s.failure=result;s.available=v.getInventory().getItems().toString();if(!result.startsWith("NO_")&&!result.endsWith("FULL")&&!result.equals("PROCESSING")){v.playWorkSound();v.swing(InteractionHand.MAIN_HAND);}doStop(level,v,now);
    }
    private static void damage(Villager v,int slot){v.getInventory().getItem(slot).hurtAndBreak(1,(ServerLevel)v.level(),v,item->v.playSound(net.minecraft.sounds.SoundEvents.ITEM_BREAK,.6F,1));v.getInventory().setChanged();}
    @Override protected void stop(ServerLevel level,Villager v,long now){
        session.release(v);
        planner.clear();state(v).target=null;if(!eligible(level,v))state(v).failure="OUTSIDE_WORK_TIME";
    }
}
