package org.slavicmyths.hellqa;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.furniture.*;
import org.slavicmyths.kitchen.TableTile;
import org.slavicmyths.woodcarving.*;

@GameTestHolder("slavicmyths_hellqa")
@PrefixGameTestTemplate(false)
public final class FurnitureQA {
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
        var w=t.getLevel();var p=new ServerPlayer(w.getServer(),w,new GameProfile(UUID.randomUUID(),"FurnitureQA"),ClientInformation.createDefault());
        p.connection=new TestListener(p);p.setGameMode(GameType.SURVIVAL);p.setPos(t.absoluteVec(new Vec3(3,3,3)));return p;
    }
    private static BlockPos pos(GameTestHelper t){return t.absolutePos(new BlockPos(3,3,3));}
    private static void clear(GameTestHelper t,BlockPos p){t.getLevel().setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());}
    private static List<ItemEntity> drops(GameTestHelper t,BlockPos p){return t.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(p).inflate(3));}
    private static int quantity(GameTestHelper t,BlockPos p,Item item){return drops(t,p).stream().filter(e->e.getItem().is(item)).mapToInt(e->e.getItem().getCount()).sum();}
    private static void clean(GameTestHelper t,BlockPos p){drops(t,p).forEach(Entity::discard);}
    @GameTest(template="empty")
    public static void noncombatFurnitureRegistryAndRotation(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);int count=0;
        for(var e:Furniture.BLOCKS.entrySet()){
            var key=e.getKey();
            if(key.endsWith("_weapon_rack")||key.equals("training_dummy")||key.equals("signal_bell"))continue;
            var b=(FurnitureBlock)e.getValue().get();var s=b.defaultBlockState();
            t.assertTrue(b.asItem() instanceof BlockItem&&((BlockItem)b.asItem()).getBlock()==b,"Missing matching block item "+key);
            for(int i=0;i<4;i++){
                var shape=s.getShape(w,p,CollisionContext.empty());
                t.assertTrue(!shape.isEmpty()&&shape.bounds().getXsize()>0&&shape.bounds().getYsize()>0&&shape.bounds().getZsize()>0,"Empty shape "+key);
                for(var box:shape.toAabbs())t.assertTrue(Double.isFinite(box.minX)&&Double.isFinite(box.maxY)&&box.minX>=0&&box.minZ>=0&&box.maxX<=1&&box.maxZ<=1,"Invalid shape bounds "+key);
                s=b.rotate(s,Rotation.CLOCKWISE_90);
            }
            t.assertTrue(s.equals(b.defaultBlockState()),"Rotation not reversible "+key);
            for(var mirror:List.of(Mirror.LEFT_RIGHT,Mirror.FRONT_BACK))
                t.assertTrue(b.mirror(b.mirror(s,mirror),mirror).equals(s),"Mirror not reversible "+key);
            if(key.startsWith("crimson_")||key.startsWith("warped_")||key.startsWith("stone_brick_")||key.startsWith("polished_deepslate_")||key.startsWith("sandstone_")||key.equals("posad_throne"))
                t.assertTrue(b.getFlammability(s,w,p,Direction.UP)==0&&b.getFireSpreadSpeed(s,w,p,Direction.UP)==0,"Fireproof material burns "+key);
            count++;
        }
        t.assertTrue(count>=100,"Furniture coverage unexpectedly low "+count);
        System.out.println("FURNITURE_QA registry="+count+" rotations="+(count*4));t.succeed();
    }
    @GameTest(template="empty",batch="furniture_shelf")
    public static void shelfSupportAllDirections(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var b=(FurnitureBlock)Furniture.get("pine_shelf");
        for(var face:Direction.Plane.HORIZONTAL){
            for(var d:Direction.Plane.HORIZONTAL)clear(t,p.relative(d));clear(t,p);
            var s=b.defaultBlockState().setValue(FurnitureBlock.FACING,face);var back=p.relative(face.getOpposite());
            t.assertTrue(!b.canSurvive(s,w,p),"Unsupported shelf accepted "+face);
            w.setBlockAndUpdate(back,Blocks.STONE.defaultBlockState());w.setBlockAndUpdate(p,s);
            t.assertTrue(w.getBlockState(p).is(b)&&b.canSurvive(s,w,p),"Supported shelf rejected "+face);
            w.removeBlock(back,false);
            t.assertTrue(w.getBlockState(p).isAir(),"Floating shelf after support removal "+face);
        }
        clean(t,p);t.succeed();
    }
    @GameTest(template="empty",batch="furniture_table_pair")
    public static void tablePairsDisconnectAndDoNotTripleConnect(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var b=(TableBlock)Furniture.get("pine_table");
        for(var d:Direction.Plane.HORIZONTAL){
            for(var side:Direction.Plane.HORIZONTAL)clear(t,p.relative(side));clear(t,p);
            var q=p.relative(d);w.setBlockAndUpdate(p,b.defaultBlockState());w.setBlockAndUpdate(q,b.defaultBlockState());
            t.assertTrue(w.getBlockState(p).getValue(TableBlock.CONNECTION)==TableBlock.Connection.of(d)&&w.getBlockState(q).getValue(TableBlock.CONNECTION)==TableBlock.Connection.of(d.getOpposite()),"Nonreciprocal table pair "+d);
            var third=q.relative(d);w.setBlockAndUpdate(third,b.defaultBlockState());
            t.assertTrue(w.getBlockState(third).getValue(TableBlock.CONNECTION)==TableBlock.Connection.NONE,"Third table stole existing pair");
            clear(t,third);clear(t,q);
            t.assertTrue(w.getBlockState(p).getValue(TableBlock.CONNECTION)==TableBlock.Connection.NONE,"Stale connection after removal");
            clear(t,p);
        }
        t.succeed();
    }
    @GameTest(template="empty",batch="furniture_wardrobe")
    public static void wardrobePlacementAndBothHalfBreaks(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var player=player(t);var b=(WardrobeBlock)Furniture.get("pine_wardrobe");
        for(var face:Direction.Plane.HORIZONTAL)for(boolean upper:List.of(false,true)){
            clear(t,p);clear(t,p.above());w.setBlockAndUpdate(p.below(),Blocks.STONE.defaultBlockState());clean(t,p);
            var s=b.defaultBlockState().setValue(FurnitureBlock.FACING,face);
            w.setBlock(p,s,2);b.setPlacedBy(w,p,s,player,new ItemStack(b));
            t.assertTrue(w.getBlockState(p).getValue(WardrobeBlock.HALF)==DoubleBlockHalf.LOWER&&w.getBlockState(p.above()).getValue(WardrobeBlock.HALF)==DoubleBlockHalf.UPPER&&w.getBlockState(p.above()).getValue(FurnitureBlock.FACING)==face,"Invalid wardrobe halves");
            var target=upper?p.above():p;
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));
            t.assertTrue(player.gameMode.destroyBlock(target),"Native wardrobe break failed");
            t.assertTrue(w.getBlockState(p).isAir()&&w.getBlockState(p.above()).isAir(),"Orphan wardrobe half");
            t.assertTrue(quantity(t,p,b.asItem())==1,"Wardrobe item lost or duplicated: upper="+upper+" face="+face+" count="+quantity(t,p,b.asItem()));
        }
        clean(t,p);t.succeed();
    }
    @GameTest(template="empty",batch="furniture_seat")
    public static void seatExclusivityObstructionAndCleanup(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var b=Furniture.get("pine_chair");w.setBlockAndUpdate(p,b.defaultBlockState());
        var a=player(t);var second=player(t);
        w.setBlockAndUpdate(p.above(),Blocks.STONE.defaultBlockState());
        t.assertTrue(!SeatEntity.sit(w,p,a),"Seat accepted blocked headroom");clear(t,p.above());
        t.assertTrue(SeatEntity.sit(w,p,a)&&a.getVehicle() instanceof SeatEntity,"Seat did not mount player");
        var seat=(SeatEntity)a.getVehicle();
        try{
            t.assertTrue(!SeatEntity.sit(w,p,second)&&!SeatEntity.sit(w,p.east(),a),"Seat allowed second rider or duplicate mount");
            clear(t,p);seat.tick();
            t.assertTrue(seat.isRemoved()&&!a.isPassenger(),"Seat retained rider after chair removed");
        }finally{a.stopRiding();seat.discard();}
        w.setBlockAndUpdate(p,b.defaultBlockState());t.assertTrue(SeatEntity.sit(w,p,second),"Seat unavailable after cleanup");
        var again=(SeatEntity)second.getVehicle();second.stopRiding();again.tick();
        t.assertTrue(again.isRemoved(),"Empty seat leaked entity");clear(t,p);t.succeed();
    }
    @GameTest(template="empty",batch="furniture_food")
    public static void tableFourMealsPersistAndDropExactlyOnce(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var b=Furniture.get("pine_table");w.setBlockAndUpdate(p,b.defaultBlockState());var player=player(t);
        var tile=(TableTile)w.getBlockEntity(p);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.APPLE,5));
        for(int i=0;i<4;i++){var hit=new BlockHitResult(new Vec3(p.getX()+(i%2==0?.28:.72),p.getY()+1,p.getZ()+(i/2==0?.28:.72)),Direction.UP,p,false);tile.interact(player,InteractionHand.MAIN_HAND,hit);}
        t.assertTrue(tile.food.stream().allMatch(s->s.is(Items.APPLE)&&s.getCount()==1)&&player.getMainHandItem().getCount()==1,"Food placement not conserved");
        var hit=new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false);tile.interact(player,InteractionHand.MAIN_HAND,hit);
        t.assertTrue(player.getMainHandItem().getCount()==1,"Full table consumed fifth meal");
        var restored=new TableTile(p,w.getBlockState(p));restored.loadWithComponents(tile.saveWithoutMetadata(w.registryAccess()),w.registryAccess());
        t.assertTrue(restored.food.stream().allMatch(s->s.is(Items.APPLE)&&s.getCount()==1),"Saved table food lost");
        player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);tile.interact(player,InteractionHand.MAIN_HAND,hit);
        t.assertTrue(player.getInventory().countItem(Items.APPLE)==1&&tile.food.stream().filter(s->!s.isEmpty()).count()==3,"Retrieval lost/duplicated food");
        clean(t,p);w.removeBlock(p,false);t.assertTrue(quantity(t,p,Items.APPLE)==3,"Table destruction lost/duplicated meals");
        clean(t,p);t.succeed();
    }
    @GameTest(template="empty",batch="furniture_crate")
    public static void crateQuickMoveReloadAndDestruction(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);var b=Furniture.get("wooden_crate");w.setBlockAndUpdate(p,b.defaultBlockState());var player=player(t);player.setPos(Vec3.atCenterOf(p));
        var crate=(CrateTile)w.getBlockEntity(p);var menu=crate.createMenu(42,player.getInventory(),player);
        player.getInventory().setItem(9,new ItemStack(Items.WHEAT,64));player.getInventory().setItem(10,new ItemStack(Items.APPLE,17));
        t.assertTrue(!menu.quickMoveStack(player,27).isEmpty()&&!menu.quickMoveStack(player,28).isEmpty(),"Crate quick move failed");
        t.assertTrue(player.getInventory().countItem(Items.WHEAT)==0&&player.getInventory().countItem(Items.APPLE)==0&&crate.getItem(0).getCount()==64&&crate.getItem(1).getCount()==17,"Crate transfer count");
        var copy=new CrateTile(p,w.getBlockState(p));copy.loadWithComponents(crate.saveWithoutMetadata(w.registryAccess()),w.registryAccess());
        t.assertTrue(copy.getItem(0).is(Items.WHEAT)&&copy.getItem(0).getCount()==64&&copy.getItem(1).is(Items.APPLE)&&copy.getItem(1).getCount()==17,"Crate inventory not persisted");
        clean(t,p);w.removeBlock(p,false);
        t.assertTrue(quantity(t,p,Items.WHEAT)==64&&quantity(t,p,Items.APPLE)==17&&!menu.stillValid(player),"Crate destroyed with item loss/duplication or stale menu");
        clean(t,p);t.succeed();
    }
    @GameTest(template="empty",batch="furniture_carving")
    public static void carvingCatalogAndMenuConservation(GameTestHelper t){
        var w=t.getLevel();var p=pos(t);int inputs=0;var outputs=new HashSet<Item>();
        for(var item:BuiltInRegistries.ITEM){
            var in=new ItemStack(item);if(!Woodcarving.accepts(in))continue;inputs++;
            for(int i=0;i<Woodcarving.PATTERNS.size();i++){
                var out=Woodcarving.result(in,i);
                t.assertTrue(out.getCount()==1&&out.getItem() instanceof BlockItem&&outputs.add(out.getItem()),"Missing/duplicate carved result "+in+" "+i);
            }
            t.assertTrue(Woodcarving.result(in,-1).isEmpty()&&Woodcarving.result(in,Woodcarving.PATTERNS.size()).isEmpty(),"Out-of-range carving accepted");
        }
        t.assertTrue(inputs==45&&outputs.size()==720,"Carving coverage "+inputs+"/"+outputs.size());
        w.setBlockAndUpdate(p,Woodcarving.BENCH.get().defaultBlockState());var player=player(t);player.setPos(Vec3.atCenterOf(p));var menu=new WoodcarvingMenu(42,player.getInventory(),p);
        menu.getSlot(0).set(new ItemStack(Items.OAK_PLANKS,3));
        t.assertTrue(menu.clickMenuButton(player,0),"Valid pattern rejected");
        var expected=Woodcarving.result(new ItemStack(Items.OAK_PLANKS),0);
        t.assertTrue(!menu.quickMoveStack(player,1).isEmpty()&&menu.getSlot(0).getItem().getCount()==2&&player.getInventory().countItem(expected.getItem())==1,"First carving not conserved");
        for(int i=0;i<player.getInventory().getContainerSize();i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        t.assertTrue(menu.quickMoveStack(player,1).isEmpty()&&menu.getSlot(0).getItem().getCount()==2,"Full inventory consumed carving input");
        player.getInventory().clearContent();menu.removed(player);
        t.assertTrue(player.getInventory().countItem(Items.OAK_PLANKS)==2&&player.getInventory().countItem(expected.getItem())==0,"Closing menu minted preview or lost inputs");
        clear(t,p);System.out.println("FURNITURE_QA carving inputs="+inputs+" patterns="+outputs.size());t.succeed();
    }
}
