package org.slavicmyths.village;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.entity.animal.*;
import org.slavicmyths.husbandry.YardAnimal;

/** Native work admission and target selection. Never performs inventory or production transactions. */
final class VillageWorkPlanner {
    private final VillageWorkNavigation navigation;
    private BlockPos anchor,target;
    private String task;
    private Animal animal;
    VillageWorkPlanner(VillageWorkNavigation navigation){this.navigation=navigation;}
    BlockPos anchor(){return anchor;}
    BlockPos target(){return target;}
    String task(){return task;}
    Animal animal(){return animal;}
    void clear(){target=null;animal=null;}
    boolean select(ServerLevel level,Villager v){
        WorkState s=VillageWork.state(v);long now=level.getGameTime();if(org.slavicmyths.military.Military.guard(v))return false;if(!VillageWork.eligible(level,v)){s.failure="OUTSIDE_WORK_TIME";return false;}if(now<s.nextAttempt)return false;
        var wanted=v.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM);if(wanted.isPresent()&&wanted.get().distanceToSqr(v)<16&&v.wantsToPickUp(wanted.get().getItem()))return false;
        s.nextAttempt=now+WorkLimits.ACTION_COOLDOWN+Math.floorMod(v.getUUID().hashCode(),40);animal=null;var job=v.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
        if(job==null||!job.dimension().equals(level.dimension())){s.failure="NO_WORKSTATION";return false;}anchor=job.pos();if(!VillageWorkNavigation.validJob(level,v,anchor)){s.failure="NO_WORKSTATION";return false;}
        s.workstationReachable=VillageWorkNavigation.close(v,anchor)||navigation.reachable(v,anchor);if(!s.workstationReachable){s.failure="WORKSTATION_UNREACHABLE";return false;}
        if(s.storage!=null&&(s.storage.distSqr(anchor)>WorkLimits.STORAGE_RADIUS*WorkLimits.STORAGE_RADIUS||!level.hasChunkAt(s.storage)||!(level.getBlockEntity(s.storage) instanceof SettlementChest)))s.storage=null;
        // Deposit real surplus first. Farmer keeps a planting reserve in every seed stack.
        boolean cargo=false;for(int i=0;i<v.getInventory().getContainerSize();i++)if(depositCount(v,i)>0){cargo=true;break;}
        if(cargo){if(chooseStorage(level,v,true))return choose(s.storage,"DEPOSIT",v);if(s.failure.equals("STORAGE_FULL"))return false;}
        String role=WorkPolicy.role(v);
        s.required="tag="+WorkPolicy.tag("inputs",role).location();s.available=v.getInventory().getItems().toString();
        var tile=level.getBlockEntity(anchor);s.pending=tile instanceof org.slavicmyths.kitchen.KitchenTile k?k.pending+" potServings="+k.servings:tile instanceof org.slavicmyths.brewing.BrewTile b?b.pending+" progress="+b.progress+"/"+b.total:tile instanceof org.slavicmyths.textile.TextileStation t?t.npcOutput().toString():"none";
        if(role.equals("farmer")){
            if(!VillageWork.grief(level,v)){s.failure="MOB_GRIEFING_DISABLED";return false;}
            BlockPos crop=navigation.findBlock(level,v,anchor,WorkLimits.FIELD_RADIUS,(p,b)->b.getBlock() instanceof CropBlock c&&c.isMaxAge(b));
            if(crop!=null&&v.distanceToSqr(crop.getCenter())>=1)return choose(crop,"FARM_APPROACH",v);
            // Native HarvestFarmland does harvest/replant/pickup and food sharing remains untouched.
            s.task="NATIVE_FARMING";return false;
        }
        if(role.equals("fisherman")&&now>=s.nextFishing&&findItem(v,Items.FISHING_ROD)>=0){
            BlockPos shore=navigation.findBlock(level,v,anchor,WorkLimits.ANIMAL_RADIUS,(p,b)->VillageWorkNavigation.fishingSpot(level,p));
            if(shore!=null)return choose(shore,"FISH",v);s.failure="NO_VALID_TARGET";
        }
        if(role.equals("shepherd")&&findItem(v,Items.SHEARS)>=0&&VillageWork.grief(level,v)){
            s.searches++;for(Sheep sheep:level.getEntitiesOfClass(Sheep.class,new net.minecraft.world.phys.AABB(anchor).inflate(WorkLimits.ANIMAL_RADIUS),Sheep::readyForShearing))if(navigation.reachable(v,sheep.blockPosition())){animal=sheep;return choose(sheep.blockPosition(),"SHEAR",v);}
        }
        if(role.equals("herder")&&VillageWork.grief(level,v)){
            s.searches++;var animals=level.getEntitiesOfClass(Animal.class,new net.minecraft.world.phys.AABB(anchor).inflate(WorkLimits.ANIMAL_RADIUS),a->a instanceof YardAnimal||a instanceof Cow||a instanceof Pig||a instanceof Chicken);
            for(Animal a:animals)if((a instanceof YardAnimal y&&y.eggReady()||(a.isBaby()||a.getHealth()<a.getMaxHealth())&&v.getInventory().getItems().stream().anyMatch(a::isFood))&&navigation.reachable(v,a.blockPosition())){animal=a;return choose(a.blockPosition(),"TEND",v);}
            // No breeding is initiated: native feeder care avoids an unbounded population entirely.
        }
        if(role.equals("hunter")&&VillageWork.grief(level,v)&&v.getInventory().getItems().stream().noneMatch(x->WorkPolicy.input(v,x))){
            BlockPos berry=navigation.findBlock(level,v,anchor,WorkLimits.AUXILIARY_RADIUS,(p,b)->b.getBlock() instanceof org.slavicmyths.garden.PerennialBush&&b.getValue(org.slavicmyths.garden.PerennialBush.PHASE)==4&&b.getValue(org.slavicmyths.garden.PerennialBush.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER);
            if(berry!=null)return choose(berry,"GATHER",v);
        }
        if(needsInput(v)&&chooseStorage(level,v,false))return choose(s.storage,"EXTRACT",v);
        if(role.equals("weaver")){
            s.textileStations.removeIf(p->!level.hasChunkAt(p)||p.distSqr(anchor)>WorkLimits.AUXILIARY_RADIUS*WorkLimits.AUXILIARY_RADIUS||!(level.getBlockEntity(p) instanceof org.slavicmyths.textile.TextileStation));
            VillageWorkNavigation.BlockTest usable=(p,b)->level.getBlockEntity(p) instanceof org.slavicmyths.textile.TextileStation t&&(t.hasFlaxToBreak()||!t.npcOutput().isEmpty()||v.getInventory().getItems().stream().anyMatch(t::accepts));
            for(BlockPos p:s.textileStations)if(usable.test(p,level.getBlockState(p))&&navigation.reachable(v,p))return choose(p,"WORKSTATION",v);
            BlockPos station=navigation.findBlock(level,v,anchor,WorkLimits.AUXILIARY_RADIUS,usable);
            if(station!=null){if(s.textileStations.size()<8)s.textileStations.add(station);return choose(station,"WORKSTATION",v);}
        }
        if(role.equals("fisherman")||role.equals("shepherd"))return false;
        return choose(anchor,"WORKSTATION",v);
    }
    private static boolean needsInput(Villager v){String r=WorkPolicy.role(v);if(r.equals("fisherman"))return findItem(v,Items.FISHING_ROD)<0;if(r.equals("shepherd"))return findItem(v,Items.SHEARS)<0;
        return VillageWork.state(v).failure.equals("NO_INPUT")||v.getInventory().getItems().stream().noneMatch(x->WorkPolicy.input(v,x));}
    static int findItem(Villager v,Item item){for(int i=0;i<v.getInventory().getContainerSize();i++)if(v.getInventory().getItem(i).is(item))return i;return -1;}
    private boolean choose(BlockPos p,String action,Villager v){target=p;task=action;if(!navigation.lastReachable(p)&&!VillageWorkNavigation.close(v,p)&&!navigation.reachable(v,p))return false;VillageWork.state(v).target=p;VillageWork.state(v).task=action;return true;}
    private boolean chooseStorage(ServerLevel level,Villager v,boolean deposit){WorkState s=VillageWork.state(v);long now=level.getGameTime();
        if(s.storage!=null&&suitable(level,v,s.storage,deposit)){s.storageReachable=navigation.reachable(v,s.storage);if(s.storageReachable)return true;s.storage=null;}
        if(now<s.nextSearch)return false;s.nextSearch=now+WorkLimits.SEARCH_COOLDOWN;s.searches++;
        var candidates=level.getPoiManager().getInRange(h->h.is(SettlementStorage.POI.getKey()),anchor,WorkLimits.STORAGE_RADIUS,PoiManager.Occupancy.ANY).map(r->r.getPos()).filter(level::hasChunkAt).sorted(Comparator.comparingDouble(p->p.distSqr(v.blockPosition()))).limit(8).toList();
        boolean suitable=false;BlockPos full=null;for(BlockPos p:candidates){if(suitable(level,v,p,deposit)){suitable=true;if(navigation.reachable(v,p)){s.storage=p;s.storageReachable=true;return true;}}else if(deposit&&full==null&&level.getBlockEntity(p) instanceof SettlementChest chest&&chest.isFull()&&navigation.reachable(v,p))full=p;}
        s.storage=full;s.storageReachable=full!=null;s.failure=candidates.isEmpty()?"NO_STORAGE":full!=null?"STORAGE_FULL":suitable?"STORAGE_UNREACHABLE":deposit?"STORAGE_FULL":"NO_INPUT";return false;
    }
    static int depositCount(Villager v,int slot){ItemStack stack=v.getInventory().getItem(slot);if(!WorkPolicy.deposit(v,stack))return 0;String role=WorkPolicy.role(v);if(role.equals("weaver")&&(stack.is(org.slavicmyths.textile.Textiles.item("flax_fiber"))||stack.is(org.slavicmyths.textile.Textiles.item("linen_thread"))))return 0;return role.equals("farmer")?Math.max(0,stack.getCount()-8):stack.getCount();}
    private static boolean suitable(ServerLevel level,Villager v,BlockPos p,boolean deposit){if(!level.hasChunkAt(p)||!(level.getBlockEntity(p) instanceof SettlementChest chest))return false;
        if(deposit){for(int i=0;i<v.getInventory().getContainerSize();i++)if(depositCount(v,i)>0&&chest.hasSpace(WorkPolicy.clean(v.getInventory().getItem(i).copyWithCount(depositCount(v,i)))))return true;}
        else for(int i=0;i<chest.getContainerSize();i++){ItemStack stack=chest.getItem(i);int wanted=WorkPolicy.wanted(v,stack);if(wanted>0&&InventoryTransactions.canInsert(v.getInventory(),stack.copyWithCount(Math.min(wanted,stack.getCount()))))return true;}return false;
    }
}
