package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.farming.*;
import org.slavicmyths.brewing.HopsCrop;
import org.slavicmyths.garden.*;
import org.slavicmyths.item.ItemState;
import org.slavicmyths.storage.*;
import org.slavicmyths.storage.Household.Kind;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class HomesteadQA {
    private static net.minecraft.server.level.ServerPlayer player(GameTestHelper t){
        var p=FakePlayerFactory.get(t.getLevel(),new GameProfile(UUID.randomUUID(),"HomesteadQA"));
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();p.getInventory().selected=0;p.getAbilities().instabuild=false;
        p.setShiftKeyDown(false);p.moveTo(t.absoluteVec(new Vec3(3,3,3)));
        return p;
    }
    private static BlockHitResult hit(BlockPos pos){return new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);}
    private static InteractionResult use(net.minecraft.server.level.ServerPlayer p,BlockPos pos){
        return p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(pos)));
    }
    private static void held(net.minecraft.server.level.ServerPlayer p,Item item,int count){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item,count));}
    private static int quantity(List<ItemStack> stacks,Item item){return stacks.stream().filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();}
    private static List<ItemEntity> drops(GameTestHelper t,BlockPos pos){return t.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(2));}
    private static void clean(GameTestHelper t,BlockPos pos){drops(t,pos).forEach(Entity::discard);}
    private static void air(GameTestHelper t,BlockPos pos){t.getLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),3);}
    private static StorageBlock storage(Kind kind){return (StorageBlock)Household.BLOCKS.get(kind).get();}
    private static StorageTile place(GameTestHelper t,Kind kind,BlockPos pos,Direction face){
        var w=t.getLevel();var b=storage(kind);var state=b.defaultBlockState().setValue(StorageBlock.FACING,face);
        for(int part:b.parts())air(t,b.position(state,pos,part));
        w.setBlock(pos,state,2);b.setPlacedBy(w,pos,state,null,new ItemStack(b));
        var tile=b.tile(w,pos,w.getBlockState(pos));t.assertTrue(tile!=null,"Missing storage master "+kind);
        return tile;
    }
    @GameTest(template="empty",batch="farm_seeds")
    public static void plantGrowHarvestThirteenCrops(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));
        var crops=Farming.crops();var seeds=Farming.seeds();t.assertTrue(crops.size()==13&&seeds.size()==13,"Crop catalog changed");
        try{
            for(int i=0;i<crops.size();i++){
                var crop=(CropBlock)crops.get(i);var ground=pos.below();String id=BuiltInRegistries.BLOCK.getKey(crop).toString();
                air(t,pos);clean(t,pos);
                w.setBlock(ground,(crop instanceof CrimsonPepperCrop?Blocks.CRIMSON_NYLIUM:Blocks.FARMLAND).defaultBlockState(),3);
                held(p,seeds.get(i),2);use(p,ground);
                t.assertTrue(w.getBlockState(pos).is(crop)&&p.getMainHandItem().getCount()==1,"Planting or seed consumption "+id);
                var meal=new ItemStack(Items.BONE_MEAL,32);
                for(int n=0;n<8&&!crop.isMaxAge(w.getBlockState(pos));n++)
                    t.assertTrue(BoneMealItem.growCrop(meal,w,pos),"Bone meal refused "+id);
                t.assertTrue(crop.isMaxAge(w.getBlockState(pos)),"Crop not mature "+id);
                clean(t,pos);held(p,ModItems.SICKLE.get(),1);
                t.assertTrue(use(p,pos).consumesAction()&&w.getBlockState(pos).is(crop)&&!crop.isMaxAge(w.getBlockState(pos)),"Sickle harvest/replant "+id);
                t.assertTrue(p.getMainHandItem().getDamageValue()==1,"Sickle wear "+id);
                int first=drops(t,pos).stream().mapToInt(e->e.getItem().getCount()).sum();
                t.assertTrue(first>0,"Mature harvest gave no items "+id);
                use(p,pos);
                t.assertTrue(p.getMainHandItem().getDamageValue()==1&&drops(t,pos).stream().mapToInt(e->e.getItem().getCount()).sum()==first,"Immature repeat produced loot or wear "+id);
            }
            System.out.println("HOMESTEAD crops=13 planting, seed charge, maturity, harvest, replant, repeat rejection");
        }finally{air(t,pos);clean(t,pos);p.getInventory().clearContent();}
        t.succeed();
    }
    @GameTest(template="empty",batch="farm_fertilizer")
    public static void fertilizerNineCellsOneChargeAndNoMatureWaste(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));var crop=(CropBlock)ModBlocks.RYE_CROP.get();
        var cells=new ArrayList<BlockPos>();
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var at=pos.offset(x,0,z);cells.add(at);w.setBlock(at.below(),Blocks.FARMLAND.defaultBlockState(),3);w.setBlock(at,crop.getStateForAge(1),3);
        }
        var outside=pos.east(2);w.setBlock(outside.below(),Blocks.FARMLAND.defaultBlockState(),3);w.setBlock(outside,crop.getStateForAge(1),3);
        held(p,ModItems.ORGANIC_FERTILIZER.get(),3);
        t.assertTrue(use(p,pos).consumesAction()&&p.getMainHandItem().getCount()==2,"Fertilizer charge");
        t.assertTrue(cells.stream().allMatch(at->crop.getAge(w.getBlockState(at))==2)&&crop.getAge(w.getBlockState(outside))==1,"Fertilizer area not 3x3");
        for(var at:cells)w.setBlock(at,crop.getStateForAge(crop.getMaxAge()),3);
        t.assertTrue(!use(p,pos).consumesAction()&&p.getMainHandItem().getCount()==2,"Mature crops wasted fertilizer");
        for(var at:cells)air(t,at);air(t,outside);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty",batch="farm_water")
    public static void wateringCanChargesAndMoistureBoundaries(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));var cells=new ArrayList<BlockPos>();
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){var at=pos.offset(x,0,z);cells.add(at);air(t,at.above());w.setBlock(at,Blocks.FARMLAND.defaultBlockState(),3);}
        var outside=pos.east(2);air(t,outside.above());w.setBlock(outside,Blocks.FARMLAND.defaultBlockState(),3);
        held(p,ModItems.WATERING_CAN.get(),1);var can=p.getMainHandItem();
        t.assertTrue(can.getOrDefault(ItemState.WATER_CHARGES.get(),0)==0&&!use(p,pos).consumesAction(),"Empty can watered");
        can.set(ItemState.WATER_CHARGES.get(),2);
        t.assertTrue(use(p,pos).consumesAction()&&can.getOrDefault(ItemState.WATER_CHARGES.get(),0)==1,"Wrong water charge");
        t.assertTrue(cells.stream().allMatch(at->w.getBlockState(at).getValue(FarmBlock.MOISTURE)==7)&&w.getBlockState(outside).getValue(FarmBlock.MOISTURE)==0,"Hydration radius");
        t.assertTrue(!use(p,pos).consumesAction()&&can.getOrDefault(ItemState.WATER_CHARGES.get(),0)==1,"Wet soil wasted charge");
        p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty")
    public static void matureGrainFortuneCappedAndSeedsUnchanged(GameTestHelper t){
        var w=t.getLevel();var pos=t.absolutePos(new BlockPos(1,2,1));
        var fortune=w.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        var normal=new ItemStack(ModItems.SICKLE.get());var enchanted=normal.copy();enchanted.enchant(fortune,3);
        var crops=List.of(ModBlocks.RYE_CROP.get(),ModBlocks.BARLEY_CROP.get(),ModBlocks.OAT_CROP.get());
        var grain=List.of(ModItems.RYE_GRAIN.get(),ModItems.BARLEY_GRAIN.get(),ModItems.OAT_GRAIN.get());
        var seeds=List.of(ModItems.RYE_SEEDS.get(),ModItems.BARLEY_SEEDS.get(),ModItems.OAT_SEEDS.get());
        for(int i=0;i<3;i++){
            var crop=(CropBlock)crops.get(i);int base=0,boost=0,max=0;
            for(int n=0;n<256;n++){
                var a=Block.getDrops(crop.getStateForAge(crop.getMaxAge()),w,pos,null,null,normal);
                var b=Block.getDrops(crop.getStateForAge(crop.getMaxAge()),w,pos,null,null,enchanted);
                int x=quantity(a,grain.get(i)),y=quantity(b,grain.get(i)),s=quantity(b,seeds.get(i));
                t.assertTrue(x>=2&&x<=4&&y>=2&&y<=7&&s>=1&&s<=2,"Grain/seed bounds "+i+" "+x+"/"+y+"/"+s);
                base+=x;boost+=y;max=Math.max(max,y);
                var early=Block.getDrops(crop.getStateForAge(1),w,pos,null,null,enchanted);
                t.assertTrue(quantity(early,grain.get(i))==0,"Immature crop yielded grain");
            }
            t.assertTrue(boost>base*1.2&&max>4,"Fortune bonus missing "+i);
            System.out.println("HOMESTEAD grain="+i+" base="+base+" fortune="+boost);
        }
        t.succeed();
    }
    @GameTest(template="empty",batch="farm_berries")
    public static void raspberryTwoHalvesHarvestOnceAndRespectObstruction(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));var bush=(PerennialBush)Gardens.block("raspberry_bush");
        air(t,pos);air(t,pos.above());w.setBlock(pos.below(),Blocks.DIRT.defaultBlockState(),3);w.setBlock(pos,bush.defaultBlockState(),3);
        w.setBlock(pos.above(),Blocks.STONE.defaultBlockState(),3);
        t.assertTrue(!bush.growTo(w,pos,1)&&w.getBlockState(pos.above()).is(Blocks.STONE),"Bush overwrote obstruction");
        air(t,pos.above());t.assertTrue(bush.growTo(w,pos,4),"Raspberry maturity failed");
        t.assertTrue(w.getBlockState(pos.above()).is(bush)&&w.getBlockState(pos.above()).getValue(PerennialBush.HALF)==DoubleBlockHalf.UPPER,"Upper half absent");
        clean(t,pos);p.getInventory().clearContent();
        bush.useWithoutItem(w.getBlockState(pos.above()),w,pos.above(),p,hit(pos.above()));
        int count=drops(t,pos).stream().filter(e->e.getItem().is(Gardens.berry(0))).mapToInt(e->e.getItem().getCount()).sum();
        t.assertTrue(count>=2&&count<=4,"Raspberry yield "+count);
        t.assertTrue(w.getBlockState(pos).getValue(PerennialBush.PHASE)==1&&w.getBlockState(pos.above()).getValue(PerennialBush.PHASE)==1,"Halves not synchronized after harvest");
        bush.useWithoutItem(w.getBlockState(pos),w,pos,p,hit(pos));
        t.assertTrue(drops(t,pos).stream().filter(e->e.getItem().is(Gardens.berry(0))).mapToInt(e->e.getItem().getCount()).sum()==count,"Second half duplicated berries");
        air(t,pos);clean(t,pos);t.succeed();
    }
    @GameTest(template="empty",batch="farm_hops")
    public static void hopsUpperHarvestAndBlockedGrowth(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));
        var crop=(HopsCrop)BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","hops_crop"));
        air(t,pos);air(t,pos.above());w.setBlock(pos.below(),Blocks.FARMLAND.defaultBlockState(),3);w.setBlock(pos,crop.getStateForAge(2),3);
        w.setBlock(pos.above(),Blocks.STONE.defaultBlockState(),3);
        t.assertTrue(!crop.growTo(w,pos,3)&&w.getBlockState(pos.above()).is(Blocks.STONE),"Hops overwrote obstruction");
        air(t,pos.above());t.assertTrue(crop.growTo(w,pos,5),"Hops maturity failed");
        t.assertTrue(w.getBlockState(pos.above()).getValue(HopsCrop.HALF)==DoubleBlockHalf.UPPER&&crop.isMaxAge(w.getBlockState(pos.above())),"Hops upper half");
        held(p,ModItems.SICKLE.get(),1);clean(t,pos);
        t.assertTrue(use(p,pos.above()).consumesAction()&&crop.getAge(w.getBlockState(pos))==1&&w.getBlockState(pos.above()).isAir(),"Upper harvest did not reset entire crop");
        int count=drops(t,pos).stream().mapToInt(e->e.getItem().getCount()).sum();
        t.assertTrue(count>0&&p.getMainHandItem().getDamageValue()==1,"Hops yield/wear");
        use(p,pos);t.assertTrue(p.getMainHandItem().getDamageValue()==1&&drops(t,pos).stream().mapToInt(e->e.getItem().getCount()).sum()==count,"Immature repeat duplicated hops");
        air(t,pos);clean(t,pos);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty",batch="storage_sack")
    public static void sackQuickMoveConservationAndTagFilter(GameTestHelper t){
        var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));var tile=place(t,Kind.SACK,pos,Direction.NORTH);
        var menu=new SackMenu(1,p.getInventory(),pos,tile);
        p.getInventory().setItem(9,new ItemStack(Items.WHEAT,64));p.getInventory().setItem(10,new ItemStack(Items.DIAMOND,5));
        t.assertTrue(!menu.quickMoveStack(p,5).isEmpty()&&tile.getItem(0).is(Items.WHEAT)&&tile.getItem(0).getCount()==64&&p.getInventory().getItem(9).isEmpty(),"Sack wheat transfer");
        t.assertTrue(menu.quickMoveStack(p,6).isEmpty()&&p.getInventory().getItem(10).getCount()==5,"Sack accepted diamond");
        t.assertTrue(t.getLevel().getBlockState(pos).getValue(StorageBlock.FILL)==1,"Sack fill state");
        t.assertTrue(!menu.quickMoveStack(p,0).isEmpty()&&tile.isEmpty()&&p.getInventory().countItem(Items.WHEAT)==64,"Sack return conservation");
        t.assertTrue(t.getLevel().getBlockState(pos).getValue(StorageBlock.FILL)==0,"Sack empty fill state");
        p.getInventory().clearContent();air(t,pos);t.succeed();
    }
    @GameTest(template="empty",batch="storage_barrel")
    public static void barrelSingleResourcePolicyAndNbt(GameTestHelper t){
        var pos=t.absolutePos(new BlockPos(3,3,3));var tile=place(t,Kind.BARREL,pos,Direction.NORTH);var lookup=t.getLevel().registryAccess();
        var apple=new ItemStack(Items.APPLE,17);var berries=new ItemStack(Gardens.berry(0),3);
        t.assertTrue(tile.canPlaceItem(0,apple)&&tile.canPlaceItem(0,berries)&&!tile.canPlaceItem(0,new ItemStack(Items.DIAMOND)),"Barrel tag policy");
        tile.setItem(0,apple);
        t.assertTrue(tile.canPlaceItem(1,new ItemStack(Items.APPLE))&&!tile.canPlaceItem(1,berries),"Mixed resource accepted");
        var saved=tile.saveWithoutMetadata(lookup);var copy=new StorageTile(pos,tile.getBlockState());copy.loadWithComponents(saved,lookup);
        t.assertTrue(copy.getItem(0).is(Items.APPLE)&&copy.getItem(0).getCount()==17&&!copy.canPlaceItem(1,berries),"Barrel roundtrip or resource policy");
        tile.clearContent();air(t,pos);t.succeed();
    }
    @GameTest(template="empty",batch="storage_drying")
    public static void dryingRealRecipePersistsAndCompletesExactlyOnce(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var pos=t.absolutePos(new BlockPos(3,3,3));var tile=place(t,Kind.DRY,pos,Direction.NORTH);
        var at=new BlockHitResult(Vec3.atCenterOf(pos).add(-.3,0,0),Direction.NORTH,pos,false);
        held(p,Items.RED_MUSHROOM,2);tile.interact(p,InteractionHand.MAIN_HAND,at);
        t.assertTrue(tile.getItem(0).is(Items.RED_MUSHROOM)&&tile.getItem(0).getCount()==1&&p.getMainHandItem().getCount()==1&&tile.time[0]>0,"Drying recipe not started or consumption");
        int duration=tile.time[0];tile.progress[0]=duration-2;
        var saved=tile.saveWithoutMetadata(w.registryAccess());
        var copy=new StorageTile(pos,tile.getBlockState());copy.setLevel(w);copy.loadWithComponents(saved,w.registryAccess());
        t.assertTrue(copy.time[0]==duration&&copy.progress[0]==duration-2&&copy.getItem(0).is(Items.RED_MUSHROOM),"Drying progress lost");
        for(int i=0;i<4;i++)StorageTile.tick(w,pos,copy.getBlockState(),copy);
        var result=BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("slavicmyths","dried_mushrooms"));
        t.assertTrue(copy.getItem(0).is(result)&&copy.getItem(0).getCount()==1&&copy.time[0]==0&&copy.progress[0]==0,"Drying output duplicated or missing");
        t.assertTrue(copy.results[0].isEmpty(),"Completed slot retained pending output");
        tile.clearContent();air(t,pos);clean(t,pos);p.getInventory().clearContent();t.succeed();
    }
    @GameTest(template="empty",batch="storage_multiblock")
    public static void shelfAndDryingRackAllRotationsDropOnce(GameTestHelper t){
        var w=t.getLevel();var pos=t.absolutePos(new BlockPos(3,3,3));
        for(var kind:List.of(Kind.SHELF,Kind.DRY))for(var face:List.of(Direction.NORTH,Direction.EAST,Direction.SOUTH,Direction.WEST)){
            clean(t,pos);var tile=place(t,kind,pos,face);var b=storage(kind);var state=w.getBlockState(pos);
            for(int part:b.parts()){
                var at=b.position(state,pos,part);var s=w.getBlockState(at);
                t.assertTrue(s.is(b)&&b.master(s,at).equals(pos)&&b.tile(w,at,s)==tile,"Incorrect part or tile routing "+kind+" "+face+" "+part);
            }
            tile.setItem(0,new ItemStack(Items.APPLE));
            int last=b.parts()[b.parts().length-1];w.removeBlock(b.position(state,pos,last),false);
            for(int part:b.parts())t.assertTrue(!w.getBlockState(b.position(state,pos,part)).is(b),"Orphan part "+kind+" "+face);
            var items=drops(t,pos).stream().map(ItemEntity::getItem).toList();
            t.assertTrue(quantity(items,b.asItem())==1&&quantity(items,Items.APPLE)==1,"Multi-block drop duplicated or lost "+kind+" "+face);
            clean(t,pos);
        }
        t.succeed();
    }
}
