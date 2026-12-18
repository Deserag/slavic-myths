package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.registry.*;
import org.slavicmyths.posad.*;
import org.slavicmyths.posad.PosadPopulationPlan.Role;
import org.slavicmyths.kitchen.*;
import org.slavicmyths.textile.*;
import org.slavicmyths.znakharstvo.*;
import org.slavicmyths.ritual.*;
import org.slavicmyths.progression.Knowledge;
import org.slavicmyths.rpg.classes.*;
import org.slavicmyths.tales.*;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class SurvivalChainQA {
    private static final class TestConnection extends net.minecraft.network.Connection{
        private final io.netty.channel.embedded.EmbeddedChannel channel=new io.netty.channel.embedded.EmbeddedChannel();
        TestConnection(){super(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);}
        @Override public io.netty.channel.Channel channel(){return channel;}
    }
    private static final class TestListener extends net.minecraft.server.network.ServerGamePacketListenerImpl{
        TestListener(ServerPlayer p){super(p.getServer(),new TestConnection(),p,net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false));}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p){}
        @Override public void send(net.minecraft.network.protocol.Packet<?> p,net.minecraft.network.PacketSendListener l){}
    }
    private static ServerPlayer player(GameTestHelper t){
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"SurvivalChainQA"),ClientInformation.createDefault());
        p.connection=new TestListener(p);p.setGameMode(GameType.SURVIVAL);p.setPos(t.absoluteVec(new Vec3(3,3,3)));return p;
    }
    private static Item item(String id){
        var key=ResourceLocation.parse(id);if(!BuiltInRegistries.ITEM.containsKey(key))throw new AssertionError("Missing item "+id);
        return BuiltInRegistries.ITEM.get(key);
    }
    private static Item mod(String id){return item("slavicmyths:"+id);}
    private static BlockPos pos(GameTestHelper t){return t.absolutePos(new BlockPos(3,3,3));}
    private static BlockHitResult hit(BlockPos p){return new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false);}
    private static int count(ServerPlayer p,Item item){return p.getInventory().countItem(item);}
    private static void give(GameTestHelper t,ServerPlayer p,ItemStack stack){
        if(stack.isEmpty())return;
        t.assertTrue(p.getInventory().add(stack)&&stack.isEmpty(),"Fixture inventory overflow");
    }
    private static void seed(GameTestHelper t,ServerPlayer p,Item item,int count){give(t,p,new ItemStack(item,count));}
    private static ItemStack take(GameTestHelper t,ServerPlayer p,Item item,int n){
        t.assertTrue(count(p,item)>=n,"Missing earned input "+item+" need "+n+" have "+count(p,item));
        int left=n;ItemStack result=ItemStack.EMPTY;
        for(int i=0;i<36&&left>0;i++){var s=p.getInventory().getItem(i);if(!s.is(item))continue;
            int k=Math.min(left,s.getCount());if(result.isEmpty())result=s.copyWithCount(k);else {t.assertTrue(ItemStack.isSameItemSameComponents(result,s),"Component mismatch");result.grow(k);}s.shrink(k);left-=k;
        }
        t.assertTrue(left==0,"Inventory transfer failed");p.getInventory().setChanged();return result;
    }
    private static void emptyHand(GameTestHelper t,ServerPlayer p){
        var prev=p.getMainHandItem().copy();p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        if(!prev.isEmpty()){
            // Keep the selected slot empty while returning the previous stack.
            int selected=p.getInventory().selected;p.getInventory().setItem(selected,new ItemStack(Items.BARRIER));
            give(t,p,prev);p.getInventory().setItem(selected,ItemStack.EMPTY);
        }
    }
    private static void hand(GameTestHelper t,ServerPlayer p,Item item,int n){emptyHand(t,p);p.setItemInHand(InteractionHand.MAIN_HAND,take(t,p,item,n));}
    private static void place(GameTestHelper t,BlockPos pos,Block block){t.getLevel().setBlockAndUpdate(pos,block.defaultBlockState());}
    private static void craft(GameTestHelper t,ServerPlayer p,BlockPos bench,Item output,int expected,Item... cells){
        var w=t.getLevel();t.assertTrue(cells.length==9&&w.getBlockState(bench).is(Blocks.CRAFTING_TABLE),"Invalid craft fixture");
        p.setPos(Vec3.atCenterOf(bench));var menu=new CraftingMenu(42,p.getInventory(),ContainerLevelAccess.create(w,bench));
        int old=count(p,output);
        for(int i=0;i<9;i++)if(cells[i]!=null)menu.getSlot(i+1).set(take(t,p,cells[i],1));
        t.assertTrue(menu.getSlot(0).getItem().is(output)&&menu.getSlot(0).getItem().getCount()==expected,"Native crafting result "+output+" actual "+menu.getSlot(0).getItem());
        menu.clicked(0,0,ClickType.PICKUP,p);
        var made=menu.getCarried();t.assertTrue(made.is(output)&&made.getCount()==expected,"Craft result pickup "+output);
        for(int i=1;i<=9;i++)t.assertTrue(menu.getSlot(i).getItem().isEmpty(),"Craft did not consume input "+output);
        menu.setCarried(ItemStack.EMPTY);give(t,p,made);menu.removed(p);
        t.assertTrue(count(p,output)==old+expected,"Craft inventory conservation "+output);
    }
    private static void gather(GameTestHelper t,ServerPlayer p,BlockPos pos){
        var entities=t.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1.7));
        for(var e:entities){give(t,p,e.getItem().copy());e.discard();}
    }
    private static long xp(ServerPlayer p){
        var d=ClassState.data(p);long total=d.getLong("Xp");for(int l=1;l<d.getInt("Level");l++)total+=ClassDefinitions.xpForLevel(l);return total;
    }
    private static void inventoryCraft(GameTestHelper t,ServerPlayer p,Item output,int amount,Item... cells){
        t.assertTrue(cells.length==4,"Invalid 2x2 input");
        var menu=p.inventoryMenu;int old=count(p,output);
        for(int i=0;i<4;i++)if(cells[i]!=null)menu.getSlot(i+1).set(take(t,p,cells[i],1));
        t.assertTrue(menu.getSlot(0).getItem().is(output)&&menu.getSlot(0).getItem().getCount()==amount,"Native 2x2 result missing "+output);
        menu.clicked(0,0,ClickType.PICKUP,p);
        var made=menu.getCarried();t.assertTrue(made.is(output)&&made.getCount()==amount,"Native 2x2 pickup failed "+output);
        for(int i=1;i<=4;i++)t.assertTrue(menu.getSlot(i).getItem().isEmpty(),"2x2 did not consume input");
        menu.setCarried(ItemStack.EMPTY);give(t,p,made);
        t.assertTrue(count(p,output)==old+amount,"2x2 inventory conservation "+output);
    }
    private static void harvestNative(GameTestHelper t,ServerPlayer p,BlockPos block,Block expected,Item drop){
        var level=t.getLevel();p.setPos(Vec3.atCenterOf(block.above()));
        t.assertTrue(level.getBlockState(block).is(expected),"Raw terrain fixture missing "+expected);
        int before=count(p,drop);
        t.assertTrue(p.gameMode.destroyBlock(block)&&level.getBlockState(block).isAir(),"Native survival break failed "+expected);
        for(var e:level.getEntitiesOfClass(ItemEntity.class,new AABB(block).inflate(1.7),v->v.getItem().is(drop))){
            e.setNoPickUpDelay();e.playerTouch(p);
        }
        t.assertTrue(count(p,drop)==before+1,"Native loot/pickup mismatch "+drop+" delta="+(count(p,drop)-before));
    }
    @GameTest(template="empty",batch="survival_zero_inventory",timeoutTicks=400)
    public static void emptyInventoryToToolsAndBirchBark(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var o=pos(t);var raw=o.north(3);var bench=o.east(3);
        p.getInventory().clearContent();
        t.assertTrue(p.getInventory().isEmpty()&&!p.isCreative(),"Start with empty survival inventory");
        // Raw terrain blocks only; no injected items, tools, crafting table or furnace.
        for(int i=0;i<6;i++){place(t,raw,Blocks.BIRCH_LOG);harvestNative(t,p,raw,Blocks.BIRCH_LOG,Items.BIRCH_LOG);}
        inventoryCraft(t,p,Items.BIRCH_PLANKS,4,Items.BIRCH_LOG,null,null,null);
        inventoryCraft(t,p,Items.CRAFTING_TABLE,1,Items.BIRCH_PLANKS,Items.BIRCH_PLANKS,Items.BIRCH_PLANKS,Items.BIRCH_PLANKS);
        hand(t,p,Items.CRAFTING_TABLE,1);place(t,bench.below(),Blocks.STONE);place(t,bench,Blocks.AIR);
        p.setPos(Vec3.atCenterOf(bench.west(2)));
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(bench.below())));
        t.assertTrue(w.getBlockState(bench).is(Blocks.CRAFTING_TABLE)&&count(p,Items.CRAFTING_TABLE)==0,"Earned crafting table placement failed");
        for(int i=0;i<2;i++)inventoryCraft(t,p,Items.BIRCH_PLANKS,4,Items.BIRCH_LOG,null,null,null);
        inventoryCraft(t,p,Items.STICK,4,Items.BIRCH_PLANKS,null,Items.BIRCH_PLANKS,null);
        craft(t,p,bench,Items.WOODEN_PICKAXE,1,Items.BIRCH_PLANKS,Items.BIRCH_PLANKS,Items.BIRCH_PLANKS,
                null,Items.STICK,null,null,Items.STICK,null);
        hand(t,p,Items.WOODEN_PICKAXE,1);
        for(int i=0;i<11;i++){place(t,raw,Blocks.STONE);harvestNative(t,p,raw,Blocks.STONE,Items.COBBLESTONE);}
        t.assertTrue(p.getMainHandItem().is(Items.WOODEN_PICKAXE)&&p.getMainHandItem().getDamageValue()==11,"Wooden pickaxe wear from actual mining");
        emptyHand(t,p);
        // The wooden pickaxe returns to inventory, not duplicated.
        craft(t,p,bench,Items.STONE_PICKAXE,1,Items.COBBLESTONE,Items.COBBLESTONE,Items.COBBLESTONE,
                null,Items.STICK,null,null,Items.STICK,null);
        craft(t,p,bench,Items.FURNACE,1,Items.COBBLESTONE,Items.COBBLESTONE,Items.COBBLESTONE,
                Items.COBBLESTONE,null,Items.COBBLESTONE,Items.COBBLESTONE,Items.COBBLESTONE,Items.COBBLESTONE);
        craft(t,p,bench,mod("birch_bark"),8,Items.BIRCH_LOG,Items.BIRCH_LOG,null,null,null,null,null,null,null);
        t.assertTrue(count(p,Items.BIRCH_LOG)==1&&count(p,Items.COBBLESTONE)==0&&count(p,Items.WOODEN_PICKAXE)==1
                &&count(p,Items.STONE_PICKAXE)==1&&count(p,Items.FURNACE)==1&&count(p,mod("birch_bark"))==8,"Final earned item conservation");
        System.out.println("SURVIVAL_ZERO_INVENTORY PASS logs=6 mined_stone=11 tools=2 furnace=1 birch_bark=8 no_supplied_items=true");
        place(t,bench,Blocks.AIR);t.succeed();
    }

    @GameTest(template="empty",batch="survival_food",timeoutTicks=300)
    public static void tradeSeedsFarmFlourAndBake(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var origin=pos(t);var bench=origin.east(3);var kitchen=origin.west(3);
        var coin=mod("ancient_coin");var seeds=mod("rye_seeds");var grain=mod("rye_grain");var flour=mod("rye_flour");var bread=mod("rye_bread");
        // Only raw starter stock and existing workstations. No grain, flour, seeds or bread are injected.
        seed(t,p,coin,8);seed(t,p,Items.BONE_MEAL,64);seed(t,p,ModItems.SICKLE.get(),1);seed(t,p,mod("rolling_pin"),1);seed(t,p,Items.WATER_BUCKET,1);
        place(t,bench,Blocks.CRAFTING_TABLE);place(t,kitchen,ModBlocks.KITCHEN_TABLE.get());
        var member=PosadPopulationPlan.roster().stream().filter(m->m.role()==Role.FARMER).findFirst().orElseThrow();
        var npc=ModEntities.POSAD_RESIDENT.get().create(w);
        npc.configure(new PosadPopulationPlan.WorldMember(UUID.randomUUID(),member,origin.getX(),origin.getZ()),UUID.randomUUID(),origin);
        npc.setPos(Vec3.atCenterOf(origin));npc.setNoAi(true);
        try{
            npc.interact(p,InteractionHand.MAIN_HAND);t.assertTrue(p.containerMenu instanceof MerchantMenu,"Farmer menu absent");
            var menu=(MerchantMenu)p.containerMenu;var offer=npc.getOffers().getFirst();
            t.assertTrue(offer.getCostA().is(coin)&&offer.getCostA().getCount()==8&&offer.getResult().is(seeds),"Unexpected starter seed trade");
            menu.setSelectionHint(0);menu.getSlot(0).set(take(t,p,coin,8));menu.clicked(2,0,ClickType.PICKUP,p);
            var paid=menu.getCarried();t.assertTrue(paid.is(seeds)&&paid.getCount()==8&&offer.getUses()==1&&count(p,coin)==0,"Trade not conserved");
            menu.setCarried(ItemStack.EMPTY);give(t,p,paid);p.closeContainer();
        }finally{if(p.containerMenu!=p.inventoryMenu)p.closeContainer();npc.discard();}
        var crop=(CropBlock)ModBlocks.RYE_CROP.get();
        for(int i=0;i<4;i++){
            var at=origin.offset(i%2,0,i/2);place(t,at.below(),Blocks.FARMLAND);place(t,at,Blocks.AIR);
            hand(t,p,seeds,1);p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(at.below())));
            t.assertTrue(w.getBlockState(at).is(crop)&&p.getMainHandItem().isEmpty(),"Paid seed planting failed");
            hand(t,p,Items.BONE_MEAL,12);var meal=p.getMainHandItem();
            for(int j=0;j<8&&!crop.isMaxAge(w.getBlockState(at));j++)t.assertTrue(BoneMealItem.growCrop(meal,w,at),"Bone meal refused");
            t.assertTrue(crop.isMaxAge(w.getBlockState(at)),"Crop not mature");
            hand(t,p,ModItems.SICKLE.get(),1);p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(at)));
            t.assertTrue(w.getBlockState(at).is(crop)&&!crop.isMaxAge(w.getBlockState(at)),"Harvest did not replant");
            gather(t,p,at);place(t,at,Blocks.AIR);
        }
        emptyHand(t,p);int harvested=count(p,grain);t.assertTrue(harvested>=8&&harvested<=16,"Unexpected grain total "+harvested);
        for(int i=0;i<3;i++)craft(t,p,bench,flour,1,grain,grain,null,null,null,null,null,null,null);
        t.assertTrue(count(p,grain)==harvested-6&&count(p,flour)==3,"Flour conversion");
        p.setPos(Vec3.atCenterOf(kitchen));var tile=(KitchenTile)w.getBlockEntity(kitchen);
        hand(t,p,mod("rolling_pin"),1);t.assertTrue(tile.install(p,InteractionHand.MAIN_HAND,0),"Rolling pin install");
        tile.inventory.setItem(2,take(t,p,flour,3));tile.inventory.setItem(3,take(t,p,Items.WATER_BUCKET,1));
        KitchenTile.tick(w,kitchen,tile.getBlockState(),tile);
        t.assertTrue(tile.busy()&&tile.inventory.getItem(2).isEmpty()&&tile.inventory.getItem(3).isEmpty(),"Dough inputs not committed");
        for(int i=0;i<60;i++)KitchenTile.tick(w,kitchen,tile.getBlockState(),tile);
        var restored=new KitchenTile(kitchen,tile.getBlockState());restored.setLevel(w);restored.loadWithComponents(tile.saveWithoutMetadata(w.registryAccess()),w.registryAccess());
        t.assertTrue(restored.progress==tile.progress&&restored.busy(),"Cooking checkpoint lost");
        for(int i=0;i<160;i++)KitchenTile.tick(w,kitchen,restored.getBlockState(),restored);
        t.assertTrue(restored.inventory.getItem(6).is(bread)&&restored.inventory.getItem(6).getCount()==1,"Bread not produced after resume");
        var km=restored.createMenu(43,p.getInventory(),p);
        t.assertTrue(!km.quickMoveStack(p,6).isEmpty()&&!km.quickMoveStack(p,7).isEmpty()&&count(p,bread)==1&&count(p,Items.BUCKET)==1,"Bread/bucket pickup");
        t.assertTrue(Knowledge.knows(p,"kitchen_meal"),"Cooking milestone absent");
        p.getFoodData().setFoodLevel(10);hand(t,p,bread,1);bread.finishUsingItem(p.getMainHandItem(),w,p);
        t.assertTrue(count(p,bread)==0&&p.getFoodData().getFoodLevel()>10,"Earned bread did not feed player");
        tile.inventory.clearContent();place(t,kitchen,Blocks.AIR);place(t,bench,Blocks.AIR);
        System.out.println("SURVIVAL_CHAIN trade_farm_food coins=8 seeds=8 crops=4 grain="+harvested+" flour=3 bread=1 bucket=1");t.succeed();
    }
    private static TextileStation station(GameTestHelper t,BlockPos at,String name){
        place(t,at,Textiles.BLOCKS.get(name).get());return (TextileStation)t.getLevel().getBlockEntity(at);
    }
    private static void feedStation(GameTestHelper t,ServerPlayer p,BlockPos at,Item input,int n){
        hand(t,p,input,n);var state=t.getLevel().getBlockState(at);var block=(StationBlock)state.getBlock();
        p.setShiftKeyDown(true);block.useItemOn(p.getMainHandItem(),state,t.getLevel(),at,p,InteractionHand.MAIN_HAND,hit(at));p.setShiftKeyDown(false);
        t.assertTrue(p.getMainHandItem().isEmpty(),"Station did not consume exact input "+input);
    }
    private static void herbal(GameTestHelper t,ServerPlayer p,ZnakharMenu m,String recipe,int resultCount){
        int index=-1;var list=ZnakharRecipes.all();for(int i=0;i<list.size();i++)if(list.get(i).id().equals(recipe)&&list.get(i).catalysts().isEmpty()){index=i;break;}
        t.assertTrue(index>=0&&m.clickMenuButton(p,ZnakharMenu.SELECT_RECIPE+index)&&m.ready(),"Herbal chain inputs unavailable "+recipe);
        t.assertTrue(m.clickMenuButton(p,0)&&m.getSlot(13).getItem().is(ZnakharContent.item(recipe))&&m.getSlot(13).getItem().getCount()==resultCount,"Herbal craft "+recipe);
        t.assertTrue(!m.quickMoveStack(p,13).isEmpty()&&m.getSlot(13).getItem().isEmpty(),"Herbal output transfer "+recipe);
    }
    @GameTest(template="empty",batch="survival_textile",timeoutTicks=300)
    public static void flaxToClothWorkshopAndHealing(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var o=pos(t);var bench=o.east(3);
        var stalk=mod("flax_stalk");var fiber=mod("flax_fiber");var thread=mod("linen_thread");var cloth=mod("linen_cloth");
        seed(t,p,stalk,24);seed(t,p,Items.CLAY_BALL,2);seed(t,p,Items.BOWL,1);seed(t,p,Items.OAK_PLANKS,4);seed(t,p,Items.BRICK,3);
        for(String herb:List.of("chamomile","yarrow","wild_aloe"))seed(t,p,mod(herb),1);
        place(t,bench,Blocks.CRAFTING_TABLE);
        var breaker=station(t,o,"flax_breaker");
        for(int i=0;i<6;i++){
            feedStation(t,p,o,stalk,4);
            for(int j=0;j<3;j++)breaker.workOrExtract(p);
        }
        t.assertTrue(count(p,stalk)==0&&count(p,fiber)==24,"Flax processing conservation");
        var wheelPos=o.south(2);var wheel=station(t,wheelPos,"spinning_wheel");
        feedStation(t,p,wheelPos,fiber,16);for(int i=0;i<800;i++)wheel.tick();wheel.workOrExtract(p);
        feedStation(t,p,wheelPos,fiber,8);for(int i=0;i<400;i++)wheel.tick();wheel.workOrExtract(p);
        t.assertTrue(count(p,fiber)==0&&count(p,thread)==12,"Spinning conversion");
        var loomPos=o.north(2);var loom=station(t,loomPos,"loom_table");feedStation(t,p,loomPos,thread,12);
        for(int i=0;i<480;i++)loom.tick();loom.workOrExtract(p);
        t.assertTrue(count(p,thread)==0&&count(p,cloth)==3,"Loom conversion");
        craft(t,p,bench,mod("znakhar_table"),1,Items.CLAY_BALL,Items.BOWL,Items.CLAY_BALL,Items.OAK_PLANKS,cloth,Items.OAK_PLANKS,Items.OAK_PLANKS,null,Items.OAK_PLANKS);
        craft(t,p,bench,ZnakharContent.item("clay_vessel"),2,Items.BRICK,Items.BRICK,null,null,Items.BRICK,null,null,null,null);
        var tablePos=o.west(3);hand(t,p,mod("znakhar_table"),1);place(t,tablePos.below(),Blocks.STONE);place(t,tablePos,Blocks.AIR);
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit(tablePos.below())));
        t.assertTrue(w.getBlockState(tablePos).is(ZnakharContent.TABLE.get())&&count(p,mod("znakhar_table"))==0,"Crafted workshop placement");
        p.setPos(Vec3.atCenterOf(tablePos));var menu=new ZnakharMenu(42,p.getInventory(),tablePos);
        var pressPos=o.west(1);place(t,pressPos,org.slavicmyths.brewing.Brewing.BLOCKS.get("fruit_press").get());
        var press=(org.slavicmyths.brewing.BrewTile)w.getBlockEntity(pressPos);
        for(var ingredient:List.of(ZnakharContent.item("clay_vessel"),mod("chamomile"),mod("yarrow"),mod("wild_aloe"))){
            int before=count(p,ingredient);hand(t,p,ingredient,1);press.interact(p,InteractionHand.MAIN_HAND);
            t.assertTrue(count(p,ingredient)==before-1,"Press did not consume "+ingredient);
        }
        emptyHand(t,p);press.interact(p,InteractionHand.MAIN_HAND);
        t.assertTrue(press.total==160&&press.pending.is(ZnakharContent.item("healing_extract")),"Press did not start healing extract");
        for(int i=0;i<160;i++)org.slavicmyths.brewing.BrewTile.tick(press);
        var extract=press.getItem(1);t.assertTrue(extract.is(ZnakharContent.item("healing_extract"))&&extract.getCount()==1&&press.total==0,"Press output missing");
        give(t,p,press.removeItem(1,1));
        t.assertTrue(press.getItem(1).isEmpty(),"Extract duplicated");
        herbal(t,p,menu,"bandage_heal",2);
        t.assertTrue(count(p,cloth)==1&&count(p,ZnakharContent.item("healing_extract"))==0&&count(p,ZnakharContent.item("clay_vessel"))==1,"Herbal intermediate conservation");
        menu.removed(p);var bandage=ZnakharContent.item("bandage_heal");p.setHealth(8);hand(t,p,bandage,2);bandage.use(w,p,InteractionHand.MAIN_HAND);
        t.assertTrue(p.getHealth()==14&&count(p,bandage)==1,"Crafted bandage not usable");
        bandage.use(w,p,InteractionHand.MAIN_HAND);t.assertTrue(count(p,bandage)==1&&p.getHealth()==14,"Bandage cooldown bypass");
        for(var at:List.of(o,wheelPos,loomPos,bench,tablePos,pressPos))place(t,at,Blocks.AIR);
        System.out.println("SURVIVAL_CHAIN flax_medicine stalk=24 fiber=24 thread=12 cloth=3 bandages=2 used=1");t.succeed();
    }
    @GameTest(template="empty",batch="survival_ritual",timeoutTicks=200)
    public static void craftBookAndRitualDiscoveryWithNoRepeatedXp(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var other=player(t);var o=pos(t);var bench=o.east(3);var altarPos=o.west(3);
        seed(t,p,Items.BIRCH_LOG,2);seed(t,p,Items.STRING,3);seed(t,p,Items.BOOK,1);seed(t,p,mod("linen_thread"),3);seed(t,p,ModItems.WORMWOOD.get(),4);seed(t,p,Items.GOLD_NUGGET,2);
        t.assertTrue(ClassState.choose(p,"mage")&&ClassState.choose(other,"mage"),"Choose class");
        place(t,bench,Blocks.CRAFTING_TABLE);place(t,altarPos,ModBlocks.ALTAR.get());
        craft(t,p,bench,mod("birch_bark"),8,Items.BIRCH_LOG,Items.BIRCH_LOG,null,null,null,null,null,null,null);
        for(int i=0;i<3;i++)craft(t,p,bench,ModItems.BIRCH_BARK_SCROLL.get(),1,mod("birch_bark"),mod("birch_bark"),Items.STRING,null,null,null,null,null,null);
        craft(t,p,bench,ModItems.LORE_BOOK.get(),1,Items.BOOK,ModItems.BIRCH_BARK_SCROLL.get(),mod("linen_thread"),null,null,null,null,null,null);
        for(int i=0;i<2;i++)craft(t,p,bench,ModItems.WARDING_CHARM.get(),1,mod("linen_thread"),ModItems.WORMWOOD.get(),Items.GOLD_NUGGET,null,null,null,null,null,null);
        var altar=(AltarTileEntity)w.getBlockEntity(altarPos);p.setPos(Vec3.atCenterOf(altarPos));
        t.assertTrue(!Knowledge.knows(p,"first_ritual"),"Ritual awarded before completion");
        hand(t,p,FirstRitual.ingredient(0),1);altar.offer(p,InteractionHand.MAIN_HAND);
        t.assertTrue(altar.getStep()==1&&p.getMainHandItem().isEmpty(),"Ritual first payment");
        var restored=new AltarTileEntity(altarPos,altar.getBlockState());restored.setLevel(w);restored.loadWithComponents(altar.saveWithoutMetadata(w.registryAccess()),w.registryAccess());
        t.assertTrue(restored.getStep()==1,"Ritual checkpoint lost");
        for(int i=1;i<FirstRitual.STEPS;i++){var input=FirstRitual.ingredient(i);int before=count(p,input);hand(t,p,input,1);restored.offer(p,InteractionHand.MAIN_HAND);t.assertTrue(count(p,input)==before-1,"Ritual input "+i);}
        t.assertTrue(restored.getStep()==0&&count(p,FirstRitual.result().getItem())==1&&Knowledge.knows(p,"first_ritual"),"Ritual completion");
        TaleService.reconcile(p);var tales=TaleData.get(w);
        t.assertTrue(tales.stage(p.getUUID(),"slavicmyths:rituals")>=3&&!Knowledge.knows(other,"first_ritual"),"Ritual book discovery or player isolation");
        long once=xp(p);
        for(int i=0;i<FirstRitual.STEPS;i++){hand(t,p,FirstRitual.ingredient(i),1);restored.offer(p,InteractionHand.MAIN_HAND);}
        t.assertTrue(count(p,FirstRitual.result().getItem())==2&&xp(p)==once,"Repeat ritual should yield paid item but no repeated story XP");
        var saved=TaleData.load(tales.save(new net.minecraft.nbt.CompoundTag(),w.registryAccess()),w.registryAccess());
        t.assertTrue(saved.stage(p.getUUID(),"slavicmyths:rituals")>=3&&saved.stage(other.getUUID(),"slavicmyths:rituals")==0,"Book progress reload/player isolation");
        place(t,altarPos,Blocks.AIR);place(t,bench,Blocks.AIR);
        System.out.println("SURVIVAL_CHAIN ritual_book bark=8 scrolls=3 book=1 charms=2 ritual_rewards=2 repeated_xp=0");t.succeed();
    }
    @GameTest(template="empty",batch="survival_blocked",timeoutTicks=200)
    public static void blockedKitchenPreservesPaidInputsAndPendingOutput(GameTestHelper t){
        var w=t.getLevel();var p=player(t);var o=pos(t);place(t,o,ModBlocks.KITCHEN_TABLE.get());
        var tile=(KitchenTile)w.getBlockEntity(o);var flour=mod("rye_flour");var bread=mod("rye_bread");
        seed(t,p,flour,3);seed(t,p,Items.WATER_BUCKET,1);seed(t,p,mod("rolling_pin"),1);
        hand(t,p,mod("rolling_pin"),1);t.assertTrue(tile.install(p,InteractionHand.MAIN_HAND,0),"Tool install");
        tile.inventory.setItem(2,take(t,p,flour,3));tile.inventory.setItem(3,take(t,p,Items.WATER_BUCKET,1));
        tile.inventory.setItem(7,new ItemStack(Items.STONE,64));tile.inventory.setItem(8,new ItemStack(Items.COBBLESTONE,64));
        KitchenTile.tick(w,o,tile.getBlockState(),tile);
        t.assertTrue(!tile.busy()&&tile.inventory.getItem(2).getCount()==3&&tile.inventory.getItem(3).is(Items.WATER_BUCKET),"Blocked remainder consumed inputs");
        tile.inventory.setItem(7,ItemStack.EMPTY);KitchenTile.tick(w,o,tile.getBlockState(),tile);
        t.assertTrue(tile.busy()&&tile.inventory.getItem(2).isEmpty()&&tile.inventory.getItem(3).isEmpty(),"Unblocked transaction did not start");
        tile.inventory.setItem(6,new ItemStack(Items.STONE,64));
        for(int i=0;i<130;i++)KitchenTile.tick(w,o,tile.getBlockState(),tile);
        t.assertTrue(tile.busy()&&tile.pending.is(bread)&&tile.inventory.getItem(6).is(Items.STONE),"Blocked result was lost or overwritten");
        var restored=new KitchenTile(o,tile.getBlockState());restored.setLevel(w);restored.loadWithComponents(tile.saveWithoutMetadata(w.registryAccess()),w.registryAccess());
        restored.inventory.setItem(6,ItemStack.EMPTY);for(int i=0;i<4;i++)KitchenTile.tick(w,o,restored.getBlockState(),restored);
        t.assertTrue(!restored.busy()&&restored.pending.isEmpty()&&restored.inventory.getItem(6).is(bread)&&restored.inventory.getItem(6).getCount()==1&&restored.inventory.getItem(7).is(Items.BUCKET)&&restored.inventory.getItem(7).getCount()==1,"Resume duplicated/lost paid result");
        tile.inventory.clearContent();place(t,o,Blocks.AIR);t.succeed();
    }
}
