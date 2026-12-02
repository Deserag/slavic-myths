package org.slavicmyths.verify;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.gametest.*;
import org.slavicmyths.ships.*;

@GameTestHolder("slavicmyths_ship_wood")
@PrefixGameTestTemplate(false)
public final class ShipWoodGameTest {
    @GameTest(template="empty",timeoutTicks=80,batch="wood_catalogue")
    public static void registryPaletteAndCompatibility(GameTestHelper t){
        var base=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.SMALL);
        var old=ShipModularBlockHull.localPalette(base);
        var available=ShipWoodTypes.available();
        t.assertTrue(available.contains("slavicmyths:linden_planks")&&available.contains("slavicmyths:pine_planks")&&available.contains("slavicmyths:blackwood_planks"),"Mod timber missing");
        System.out.println("SHIP_WOOD_CATALOGUE "+available);
        for(String wood:available){
            var config=base.withWood(wood);
            t.assertTrue(config.equals(ShipBuildConfiguration.load(config.save())),"Wood NBT lost: "+wood);
            t.assertTrue(config.equals(ShipBuildConfiguration.fromWire(config.wire())),"Wood metadata lost: "+wood);
            t.assertTrue(config.withSail(0,1).wood().equals(wood)&&config.resize(1,0).wood().equals(wood),"Upgrade reset timber");
            var palette=ShipModularBlockHull.localPalette(config);
            t.assertTrue(palette.keySet().equals(old.keySet()),"Timber changed geometry: "+wood);
            for(var e:old.entrySet()){
                t.assertTrue(properties(palette.get(e.getKey())).entrySet().containsAll(properties(e.getValue()).entrySet()),
                    "Timber changed block properties: "+wood+" "+e.getValue()+" -> "+palette.get(e.getKey()));
                t.assertTrue(palette.get(e.getKey()).getCollisionShape(t.getLevel(),BlockPos.ZERO).toAabbs()
                    .equals(e.getValue().getCollisionShape(t.getLevel(),BlockPos.ZERO).toAabbs()),"Timber changed collision shape: "+wood);
            }
        }
        for(var type:new ShipSectionPlan.ShipClass[]{ShipSectionPlan.ShipClass.LARGE,ShipSectionPlan.ShipClass.LARGEST}){
            var large=ShipBuildConfiguration.initial(type).withDecks(3).withCabin(true).withBridge(true);
            var expected=ShipModularBlockHull.localPalette(large);
            for(String wood:new String[]{"slavicmyths:linden_planks","slavicmyths:blackwood_planks","minecraft:bamboo_planks"}){
                var actual=ShipModularBlockHull.localPalette(large.withWood(wood));
                t.assertTrue(actual.keySet().equals(expected.keySet()),"Large hull geometry changed");
                for(var entry:expected.entrySet())t.assertTrue(properties(actual.get(entry.getKey())).entrySet().containsAll(properties(entry.getValue()).entrySet()),"Large stairs/door/axis changed");
            }
        }
        t.assertTrue(ShipBuildConfiguration.load(base.save()).wood().equals("original"),"Legacy material migration");
        boolean rejected=false;var malformed=base.save();malformed.putInt("Wood",7);
        try{ShipBuildConfiguration.load(malformed);}catch(IllegalArgumentException ex){rejected=true;}
        t.assertTrue(rejected,"Malformed material accepted");
        t.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80,batch="wood_transactions")
    public static void packedCargoAndPayment(GameTestHelper t){
        var level=t.getLevel();var p=Ocean26GameTests.player(level,"WoodRefit",net.minecraft.world.phys.Vec3.atCenterOf(t.absolutePos(new BlockPos(2,3,2))));
        p.getAbilities().instabuild=true;
        var config=ShipBuildConfiguration.initial(ShipSectionPlan.ShipClass.SMALL);
        var item=ShipyardModular.build(p,config);
        t.assertTrue(!item.isEmpty(),"Could not build test hull");
        var corrupt=item.copy();var bad=corrupt.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();
        bad.getCompound("FirstShipPack").getCompound(ShipBuildConfiguration.NBT_KEY).putString("Wood","minecraft:nonexistent_planks");
        corrupt.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(bad));
        t.assertTrue(ShipyardModular.configuration(corrupt)==null&&!RaftContent.FIRST_SHIP.get().create(level).loadPacked(corrupt),"Unsupported saved material accepted");

        ListTag cargo=null;BlockPos chestLocal=null;
        for(int y=1;y<20&&cargo==null;y++)for(int x=-2;x<=2&&cargo==null;x++)for(int z=-3;z<=3&&cargo==null;z++){
            var candidate=new BlockPos(x,y,z);
            cargo=ShipModularBlockHull.withAddedMovingCargo(level,config,new ListTag(),candidate,Blocks.CHEST.defaultBlockState());
            if(cargo!=null)chestLocal=candidate;
        }
        t.assertTrue(cargo!=null,"No safe cargo cell");
        var stacks=net.minecraft.core.NonNullList.withSize(27,ItemStack.EMPTY);stacks.set(9,new ItemStack(Items.DIAMOND,19));
        net.minecraft.world.ContainerHelper.saveAllItems(cargo.getCompound(0).getCompound("BlockEntity"),stacks,level.registryAccess());
        var root=item.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();root.getCompound("FirstShipPack").put("BlockCargo",cargo);
        item.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(root));
        var next=config.withWood("slavicmyths:linden_planks");
        int price=ShipWoodTypes.cost(config,next);t.assertTrue(price>0,"Free material swap");
        p.getAbilities().instabuild=false;p.getInventory().clearContent();
        t.assertTrue(ShipyardModular.modify(p,item,next).isEmpty(),"Unpaid refit accepted");
        int left=price;
        for(int i=0;left>0;i++){int n=Math.min(64,left);p.getInventory().setItem(i,new ItemStack(ShipWoodTypes.planks(next.wood()),n));left-=n;}
        var changed=ShipyardModular.modify(p,item,next);
        t.assertTrue(!changed.isEmpty()&&ShipyardModular.configuration(changed).equals(next),"Paid refit failed");
        t.assertTrue(p.getInventory().countItem(ShipWoodTypes.planks(next.wood()))==0,"Wrong timber payment");
        var anchor=t.absolutePos(new BlockPos(8,30,8));
        for(int x=-10;x<=10;x++)for(int z=-10;z<=10;z++){
            level.setBlock(anchor.offset(x,0,z),Blocks.WATER.defaultBlockState(),2);
            level.setBlock(anchor.offset(x,-1,z),Blocks.WATER.defaultBlockState(),2);
            for(int y=1;y<=25;y++)level.setBlock(anchor.offset(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        t.assertTrue(ShipModularBlockHull.place(level,anchor,0,next,cargo),"Colored hull placement failed");
        var body=ShipMovingContraption.prepare(level,anchor,0,next);
        t.assertTrue(body!=null&&body.detach(level,anchor),"Colored hull assembly failed");
        var loaded=ShipMovingContraption.load(body.save());
        t.assertTrue(loaded!=null&&loaded.modularConfiguration().equals(next)&&loaded.palette().equals(body.palette()),"Moving reload lost material");
        t.assertTrue(loaded.park(level),"Colored hull restore failed");
        t.assertTrue(ShipModularBlockHull.pack(level,anchor,0,next)!=null,"Restored hull became cargo or invalid");
        var third=next.withWood("minecraft:birch_planks");
        var actor=RaftContent.FIRST_SHIP.get().create(level);
        t.assertTrue(actor!=null&&actor.loadPacked(changed),"Cannot establish placed vessel");
        actor.initializeNativeHull(anchor,0);level.addFreshEntity(actor);
        var observer=Ocean26GameTests.player(level,"WoodCargoViewer",net.minecraft.world.phys.Vec3.atCenterOf(anchor.offset(6,5,0)));
        observer.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inv,viewer)->net.minecraft.world.inventory.ChestMenu.threeRows(id,inv,new net.minecraft.world.SimpleContainer(27)),net.minecraft.network.chat.Component.literal("Cargo")));
        p.getAbilities().instabuild=true;
        t.assertTrue(!actor.upgradeModularInWorld(p,third),"Refit accepted with an open cargo menu");
        observer.closeContainer();
        t.assertTrue(actor.upgradeModularInWorld(p,third),"Placed material refit failed");
        observer.discard();actor.discard();
        t.assertTrue(((net.minecraft.world.Container)level.getBlockEntity(anchor.offset(chestLocal))).getItem(9).getCount()==19,"Refit lost cargo contents");
        ShipModularBlockHull.remove(level,anchor,0,third);p.discard();t.succeed();
    }
    private static java.util.Map<String,String> properties(net.minecraft.world.level.block.state.BlockState state){
        var result=new java.util.TreeMap<String,String>();state.getValues().forEach((p,v)->result.put(p.getName(),v.toString()));return result;
    }

}
